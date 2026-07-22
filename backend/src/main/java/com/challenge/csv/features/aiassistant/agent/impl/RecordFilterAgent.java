package com.challenge.csv.features.aiassistant.agent.impl;

import com.challenge.csv.features.aiassistant.agent.AiAgent;
import com.challenge.csv.features.aiassistant.dto.DataAnalystResponseDto;
import com.challenge.csv.features.aiassistant.model.LanguageEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.P;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Specialized AI Agent for multi-field record filtering queries.
 */
@Component
@Order(30)
public class RecordFilterAgent implements AiAgent {

    private static final Logger log = LoggerFactory.getLogger(RecordFilterAgent.class);
    private static final String ROLE = "Senior Data Analyst / Analista de Datos";
    public static final String CATEGORY = "RECORD_FILTER";

    private static final Pattern NAME_PATTERN = Pattern.compile("(?:nombre|name)\\s+(?:de\\s+)?([A-Za-z0-9_-]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern LAST_NAME_PATTERN = Pattern.compile("(?:apellido|last\\s+name)\\s+(?:de\\s+)?([A-Za-z0-9_-]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern COUNTRY_PATTERN = Pattern.compile("(?:pais|país|country)\\s+([A-Za-z0-9_-]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern STATUS_PATTERN = Pattern.compile("(?:estatus|status|estado)\\s+([A-Za-z0-9_-]+)", Pattern.CASE_INSENSITIVE);

    private final JdbcTemplate jdbcTemplate;

    public RecordFilterAgent(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean supports(String prompt, String lowerPrompt) {
        return lowerPrompt.contains("nombre") || lowerPrompt.contains("name") || lowerPrompt.contains("apellido")
                || lowerPrompt.contains("estatus") || lowerPrompt.contains("status") || lowerPrompt.contains("pais")
                || lowerPrompt.contains("país") || lowerPrompt.contains("country") || lowerPrompt.contains("procesad");
    }

    @Override
    public String getCategoryName() {
        return CATEGORY;
    }

    @Override
    public DataAnalystResponseDto process(String prompt, LanguageEnum lang, boolean isSpanish) {
        long count = executeFilteredRecordCount(prompt);
        Double numericResult = (double) count;

        String chosen;
        if (isSpanish) {
            chosen = String.format("Como Analista de Datos, reporto que se han procesado %,d registros que cumplen con los criterios especificados. Todas las 5 estrategias de procesamiento (pg_copy, Virtual Threads, Redpanda, Unix Shell y DuckDB) tienen acceso a este conjunto de datos.", count);
        } else {
            chosen = String.format("As Senior Data Analyst, I report that %,d records matching your criteria have been processed in the database across the 5 available processing strategies.", count);
        }

        List<String> suggestions = isSpanish
                ? List.of("¿Cuántos usuarios con el nombre Pedro y estatus VALID se han procesado?", "¿Cuál es el promedio de sueldo de usuarios de Mexico?", "¿Cuántos registros equivalen a 100 MB?")
                : List.of("How many users named Pedro with status VALID have been processed?", "What is the average balance for users in MX?", "How many records equal 100 MB?");

        return new DataAnalystResponseDto(ROLE, CATEGORY, numericResult, chosen, 0.98, suggestions, LocalDateTime.now());
    }

    @Tool("Counts the number of records in the database matching specified filter criteria.")
    public long countFilteredRecords(
            @P("Optional name filter to search by first name or username") String name,
            @P("Optional last name filter to search by father or mother last name") String lastName,
            @P("Optional country code filter (e.g. MX, US, BR)") String country,
            @P("Optional status filter (e.g. VALID, INVALID, PENDING)") String status
    ) {
        try {
            StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM csv_records WHERE 1=1");
            List<Object> params = new ArrayList<>();

            if (name != null && !name.isBlank()) {
                String sanitized = sanitizeParam(name);
                sql.append(" AND (LOWER(first_name) LIKE LOWER(?) OR LOWER(username) LIKE LOWER(?))");
                params.add("%" + sanitized + "%");
                params.add("%" + sanitized + "%");
            }
            if (lastName != null && !lastName.isBlank()) {
                String sanitized = sanitizeParam(lastName);
                sql.append(" AND (LOWER(father_last_name) LIKE LOWER(?) OR LOWER(mother_last_name) LIKE LOWER(?))");
                params.add("%" + sanitized + "%");
                params.add("%" + sanitized + "%");
            }
            if (country != null && !country.isBlank()) {
                String sanitized = sanitizeParam(country);
                sql.append(" AND LOWER(country_code) LIKE LOWER(?)");
                params.add("%" + sanitized + "%");
            }
            if (status != null && !status.isBlank()) {
                String sanitized = sanitizeParam(status);
                sql.append(" AND LOWER(status) LIKE LOWER(?)");
                params.add("%" + sanitized + "%");
            }

            Long count = jdbcTemplate.queryForObject(sql.toString(), Long.class, params.toArray());
            return count != null ? count : 0L;
        } catch (Exception e) {
            log.warn("Database record count tool query failed: {}", e.getMessage());
            return 0L;
        }
    }

    private long executeFilteredRecordCount(String prompt) {
        try {
            StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM csv_records WHERE 1=1");
            List<Object> params = new ArrayList<>();

            appendFilterParams(sql, params, prompt);

            Long count = jdbcTemplate.queryForObject(sql.toString(), Long.class, params.toArray());
            return count != null ? count : 0L;
        } catch (Exception e) {
            log.warn("Filtered record count query failed (table may not be populated yet): {}", e.getMessage());
            return 0L;
        }
    }

    private void appendFilterParams(StringBuilder sql, List<Object> params, String prompt) {
        Matcher nameMatch = NAME_PATTERN.matcher(prompt);
        if (nameMatch.find()) {
            String name = sanitizeParam(nameMatch.group(1));
            if (!name.isBlank()) {
                sql.append(" AND (LOWER(first_name) LIKE LOWER(?) OR LOWER(username) LIKE LOWER(?))");
                params.add("%" + name + "%");
                params.add("%" + name + "%");
            }
        }

        Matcher lastNameMatch = LAST_NAME_PATTERN.matcher(prompt);
        if (lastNameMatch.find()) {
            String lastName = sanitizeParam(lastNameMatch.group(1));
            if (!lastName.isBlank()) {
                sql.append(" AND (LOWER(father_last_name) LIKE LOWER(?) OR LOWER(mother_last_name) LIKE LOWER(?))");
                params.add("%" + lastName + "%");
                params.add("%" + lastName + "%");
            }
        }

        Matcher countryMatch = COUNTRY_PATTERN.matcher(prompt);
        if (countryMatch.find()) {
            String country = sanitizeParam(countryMatch.group(1));
            if (!country.isBlank()) {
                sql.append(" AND LOWER(country_code) LIKE LOWER(?)");
                params.add("%" + country + "%");
            }
        }

        Matcher statusMatch = STATUS_PATTERN.matcher(prompt);
        if (statusMatch.find()) {
            String status = sanitizeParam(statusMatch.group(1));
            if (!status.isBlank()) {
                sql.append(" AND LOWER(status) LIKE LOWER(?)");
                params.add("%" + status + "%");
            }
        }
    }

    private String sanitizeParam(String raw) {
        if (raw == null) return "";
        return raw.replaceAll("[^a-zA-Z0-9_-]", "");
    }
}
