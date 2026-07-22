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
 * Specialized AI Agent for financial aggregations (average and sum of account balance).
 */
@Component
@Order(10)
public class FinancialAggregationAgent implements AiAgent {

    private static final Logger log = LoggerFactory.getLogger(FinancialAggregationAgent.class);
    private static final String ROLE = "Senior Data Analyst / Analista de Datos";
    public static final String CATEGORY = "FINANCIAL_AGGREGATION";

    private static final Pattern NAME_PATTERN = Pattern.compile("(?:nombre|name)\\s+(?:de\\s+)?([A-Za-z0-9_-]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern LAST_NAME_PATTERN = Pattern.compile("(?:apellido|last\\s+name)\\s+(?:de\\s+)?([A-Za-z0-9_-]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern COUNTRY_PATTERN = Pattern.compile("(?:pais|país|country)\\s+([A-Za-z0-9_-]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern STATUS_PATTERN = Pattern.compile("(?:estatus|status|estado)\\s+([A-Za-z0-9_-]+)", Pattern.CASE_INSENSITIVE);

    private final JdbcTemplate jdbcTemplate;

    public FinancialAggregationAgent(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean supports(String prompt, String lowerPrompt) {
        return lowerPrompt.contains("promedio") || lowerPrompt.contains("average") || lowerPrompt.contains("avg")
                || lowerPrompt.contains("sumatoria") || lowerPrompt.contains("sum") || lowerPrompt.contains("sueldo") || lowerPrompt.contains("saldo");
    }

    @Override
    public String getCategoryName() {
        return CATEGORY;
    }

    @Override
    public DataAnalystResponseDto process(String prompt, LanguageEnum lang, boolean isSpanish) {
        String lowerPrompt = prompt.toLowerCase();
        boolean isSum = lowerPrompt.contains("sumatoria") || lowerPrompt.contains("sum");
        Double numericResult = calculateFinancialMetric(isSum, prompt);

        String chosen;
        if (isSpanish) {
            String typeStr = isSum ? "la sumatoria" : "el promedio";
            chosen = String.format("Como Analista de Datos, informo que %s del saldo (sueldo) para el filtro especificado es de $%.2f USD.", typeStr, numericResult);
        } else {
            String typeStr = isSum ? "sum" : "average";
            chosen = String.format("As Senior Data Analyst, I report that the %s account balance for the requested criteria is $%.2f USD.", typeStr, numericResult);
        }

        List<String> suggestions = isSpanish
                ? List.of("¿Cuál es el promedio de sueldo de usuarios de Mexico?", "¿Cuál es la sumatoria de saldo de usuarios activos?", "¿Cuántos usuarios con el nombre Pedro se han procesado?")
                : List.of("What is the average balance for users in MX?", "What is the total balance of active users?", "How many users named Pedro have been processed?");

        return new DataAnalystResponseDto(ROLE, CATEGORY, numericResult, chosen, 0.98, suggestions, LocalDateTime.now());
    }

    @Tool("Calculates a financial metric (AVG for average or SUM for sum/total) of account balance (sueldo/saldo) from the CSV records database with optional filters.")
    public Double calculateFinancialMetric(
            @P("The aggregation metric type, either 'AVG' (average) or 'SUM' (sum/total)") String metricType,
            @P("Optional name filter to search by first name or username") String name,
            @P("Optional last name filter to search by father or mother last name") String lastName,
            @P("Optional country code filter (e.g. MX, US, BR)") String country,
            @P("Optional status filter (e.g. VALID, INVALID, PENDING)") String status
    ) {
        try {
            boolean isSum = "SUM".equalsIgnoreCase(metricType);
            StringBuilder sql = new StringBuilder(isSum ? "SELECT SUM(account_balance) FROM csv_records WHERE 1=1" : "SELECT AVG(account_balance) FROM csv_records WHERE 1=1");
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

            Double val = jdbcTemplate.queryForObject(sql.toString(), Double.class, params.toArray());
            return val != null ? val : 0.0;
        } catch (Exception e) {
            log.warn("Database financial aggregation tool query failed: {}", e.getMessage());
            return 0.0;
        }
    }

    private Double calculateFinancialMetric(boolean isSum, String prompt) {
        try {
            StringBuilder sql = new StringBuilder(isSum ? "SELECT SUM(account_balance) FROM csv_records WHERE 1=1" : "SELECT AVG(account_balance) FROM csv_records WHERE 1=1");
            List<Object> params = new ArrayList<>();

            appendFilterParams(sql, params, prompt);

            Double val = jdbcTemplate.queryForObject(sql.toString(), Double.class, params.toArray());
            return val != null ? val : 0.0;
        } catch (Exception e) {
            log.warn("Database financial calculation query failed (table may not be populated yet): {}", e.getMessage());
            return 0.0;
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
