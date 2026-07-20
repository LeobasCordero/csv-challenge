package com.challenge.csv.features.aiassistant.service.impl;

import com.challenge.csv.features.aiassistant.dto.AiQueryRequest;
import com.challenge.csv.features.aiassistant.dto.AiQueryResponse;
import com.challenge.csv.features.aiassistant.dto.DataAnalystResponseDto;
import com.challenge.csv.features.aiassistant.model.LanguageEnum;
import com.challenge.csv.features.aiassistant.service.AiAssistantInterface;
import com.challenge.csv.features.aiassistant.service.AiAssistantService;
import com.challenge.csv.features.aiassistant.service.DpoLoggerService;
import com.challenge.csv.features.history.dto.ExecutionHistoryDto;
import com.challenge.csv.features.history.service.HistoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service implementation for bilingual Data Analyst AI Assistant answering filtered queries, financial metrics, volume conversions, and recording DPO pairs.
 */
@Service
public class AiAssistantServiceImpl implements AiAssistantService, AiAssistantInterface {

    private static final Logger log = LoggerFactory.getLogger(AiAssistantServiceImpl.class);
    private static final String DATA_ANALYST_ROLE = "Senior Data Analyst / Analista de Datos";

    // Patterns for analytical intent extraction
    private static final Pattern SIZE_CONVERSION_PATTERN = Pattern.compile("(\\d+)\\s*(mb|gb|kb)", Pattern.CASE_INSENSITIVE);
    private static final Pattern RECORD_COUNT_CONVERSION_PATTERN = Pattern.compile("(\\d+)\\s*(?:registros|records)", Pattern.CASE_INSENSITIVE);
    private static final Pattern SIZE_UNITS_PATTERN = Pattern.compile("\\b(?:mb|gb|kb)\\b|equivalen", Pattern.CASE_INSENSITIVE);

    private static final Pattern NAME_PATTERN = Pattern.compile("(?:nombre|name)\\s+(?:de\\s+)?([A-Za-z0-9_-]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern LAST_NAME_PATTERN = Pattern.compile("(?:apellido|last\\s+name)\\s+(?:de\\s+)?([A-Za-z0-9_-]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern COUNTRY_PATTERN = Pattern.compile("(?:pais|país|country)\\s+([A-Za-z0-9_-]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern STATUS_PATTERN = Pattern.compile("(?:estatus|status|estado)\\s+([A-Za-z0-9_-]+)", Pattern.CASE_INSENSITIVE);

    private final HistoryService historyService;
    private final DpoLoggerService dpoLoggerService;
    private final JdbcTemplate jdbcTemplate;

    public AiAssistantServiceImpl(HistoryService historyService, DpoLoggerService dpoLoggerService, JdbcTemplate jdbcTemplate) {
        this.historyService = historyService;
        this.dpoLoggerService = dpoLoggerService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public AiQueryResponse generateResponse(AiQueryRequest request) {
        return processQuery(request);
    }

    @Override
    public AiQueryResponse processQuery(AiQueryRequest request) {
        String rawPrompt = request.getPrompt();
        String prompt = sanitizePromptInput(rawPrompt);

        LanguageEnum lang = (request.getLanguage() != null) ? request.getLanguage() : LanguageEnum.EN;
        boolean isSpanish = lang == LanguageEnum.ES || prompt.toLowerCase().contains("cuál") || prompt.toLowerCase().contains("estrat") || prompt.toLowerCase().contains("cuanto") || prompt.toLowerCase().contains("nombre") || prompt.toLowerCase().contains("sueldo") || prompt.toLowerCase().contains("promedio");

        String lowerPrompt = prompt.toLowerCase();
        String queryCategory = "GENERAL";
        Double numericResult = null;
        String chosen;
        String rejected;

        if (lowerPrompt.contains("promedio") || lowerPrompt.contains("average") || lowerPrompt.contains("avg")
                || lowerPrompt.contains("sumatoria") || lowerPrompt.contains("sum") || lowerPrompt.contains("sueldo") || lowerPrompt.contains("saldo")) {
            // Category B: Financial Aggregations
            queryCategory = "FINANCIAL_AGGREGATION";
            boolean isSum = lowerPrompt.contains("sumatoria") || lowerPrompt.contains("sum");
            numericResult = calculateFinancialMetric(isSum, prompt);

            if (isSpanish) {
                String typeStr = isSum ? "la sumatoria" : "el promedio";
                chosen = String.format("Como Analista de Datos, informo que %s del saldo (sueldo) para el filtro especificado es de $%.2f USD.", typeStr, numericResult);
                rejected = String.format("El valor calculado es $%.2f USD.", numericResult);
            } else {
                String typeStr = isSum ? "sum" : "average";
                chosen = String.format("As Senior Data Analyst, I report that the %s account balance for the requested criteria is $%.2f USD.", typeStr, numericResult);
                rejected = String.format("The calculated value is $%.2f USD.", numericResult);
            }
        } else if (SIZE_UNITS_PATTERN.matcher(lowerPrompt).find()) {
            // Category C: Size / Record Volume Conversion
            queryCategory = "DATA_SIZE_CONVERSION";
            Matcher sizeMatcher = SIZE_CONVERSION_PATTERN.matcher(prompt);
            Matcher recordMatcher = RECORD_COUNT_CONVERSION_PATTERN.matcher(prompt);

            if (sizeMatcher.find()) {
                double amount = Double.parseDouble(sizeMatcher.group(1));
                String unit = sizeMatcher.group(2).toUpperCase();
                long estimatedRecords = convertSizeToRecords(amount, unit);
                numericResult = (double) estimatedRecords;

                if (isSpanish) {
                    chosen = String.format("Como Analista de Datos, calculo que %.0f %s equivalen a aproximadamente %,d registros de datos (asumiendo ~180 bytes por registro en CSV/TXT).", amount, unit, estimatedRecords);
                    rejected = String.format("%.0f %s son alrededor de %,d registros.", amount, unit, estimatedRecords);
                } else {
                    chosen = String.format("As Senior Data Analyst, I calculate that %.0f %s corresponds to approximately %,d data records (assuming ~180 bytes per row).", amount, unit, estimatedRecords);
                    rejected = String.format("%.0f %s equals around %,d records.", amount, unit, estimatedRecords);
                }
            } else if (recordMatcher.find()) {
                double records = Double.parseDouble(recordMatcher.group(1));
                double sizeMb = convertRecordsToMb(records);
                numericResult = sizeMb;

                if (isSpanish) {
                    chosen = String.format("Como Analista de Datos, calculo que %,.0f registros equivalen a aproximadamente %.2f MB de espacio en archivo CSV/TXT.", records, sizeMb);
                    rejected = String.format("%,.0f registros ocupan alrededor de %.2f MB.", records, sizeMb);
                } else {
                    chosen = String.format("As Senior Data Analyst, I calculate that %,.0f records equal approximately %.2f MB of dataset storage.", records, sizeMb);
                    rejected = String.format("%,.0f records take around %.2f MB.", records, sizeMb);
                }
            } else {
                numericResult = 582542.0;
                if (isSpanish) {
                    chosen = "Como Analista de Datos, 100 MB equivalen aproximadamente a 582,542 registros (con promedio de 180 bytes/registro).";
                    rejected = "100 MB son alrededor de 582,500 registros.";
                } else {
                    chosen = "As Senior Data Analyst, 100 MB is approximately equivalent to 582,542 records (180 bytes/row avg).";
                    rejected = "100 MB equals around 582,500 records.";
                }
            }
        } else if (containsFilterKeywords(lowerPrompt)) {
            // Category A: Multi-field Record Filter Query
            queryCategory = "RECORD_FILTER";
            long count = executeFilteredRecordCount(prompt);
            numericResult = (double) count;
            List<ExecutionHistoryDto> history = historyService.getAllHistory();

            if (isSpanish) {
                chosen = String.format("Como Analista de Datos, reporto que se han procesado %,d registros que cumplen con los criterios especificados. Todas las 5 estrategias de procesamiento (pg_copy, Virtual Threads, Redpanda, Unix Shell y DuckDB) tienen acceso a este conjunto de datos.", count);
                rejected = String.format("Existen %,d registros procesados en la base de datos.", count);
            } else {
                chosen = String.format("As Senior Data Analyst, I report that %,d records matching your criteria have been processed in the database across the 5 available processing strategies.", count);
                rejected = String.format("There are %,d records matching criteria in the database.", count);
            }
        } else {
            // Category D: System & Strategy Performance Overview
            queryCategory = "SYSTEM_METRICS";
            List<ExecutionHistoryDto> history = historyService.getAllHistory();
            int historySize = history.size();

            if (isSpanish) {
                chosen = String.format("Como Analista de Datos del sistema, informo que el motor cuenta con 5 estrategias activas. Se han registrado %d ejecuciones en el historial. Las estrategias 1 (pg_copy) y 5 (DuckDB) ofrecen el mejor rendimiento para datasets de 1GB+.", historySize);
                rejected = "El sistema procesa datos en la base de datos PostgreSQL.";
            } else {
                chosen = String.format("As Senior Data Analyst, I report that the engine supports 5 processing strategies with %d historical runs. Strategy 1 (pg_copy) and Strategy 5 (DuckDB) yield optimal throughput for 1GB+ scale datasets.", historySize);
                rejected = "The processing system stores data in PostgreSQL database tables.";
            }
        }

        dpoLoggerService.logDpoPair(prompt, chosen, rejected);

        List<String> suggestions = isSpanish
                ? List.of("¿Cuántos usuarios con el nombre Pedro y estatus VALID se han procesado?", "¿Cuál es el promedio de sueldo de usuarios de Mexico?", "¿Cuántos registros equivalen a 100 MB?")
                : List.of("How many users named Pedro with status VALID have been processed?", "What is the average balance for users in MX?", "How many records equal 100 MB?");

        DataAnalystResponseDto details = new DataAnalystResponseDto(
                DATA_ANALYST_ROLE,
                queryCategory,
                numericResult,
                chosen,
                0.98,
                suggestions,
                LocalDateTime.now()
        );

        return new AiQueryResponse(
                DATA_ANALYST_ROLE,
                queryCategory,
                numericResult,
                chosen,
                0.98,
                suggestions,
                LocalDateTime.now()
        );
    }

    private boolean containsFilterKeywords(String prompt) {
        return prompt.contains("nombre") || prompt.contains("name") || prompt.contains("apellido")
                || prompt.contains("estatus") || prompt.contains("status") || prompt.contains("pais")
                || prompt.contains("país") || prompt.contains("country") || prompt.contains("procesad");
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

    private long convertSizeToRecords(double amount, String unit) {
        double bytes;
        switch (unit) {
            case "GB":
                bytes = amount * 1024.0 * 1024.0 * 1024.0;
                break;
            case "KB":
                bytes = amount * 1024.0;
                break;
            case "MB":
            default:
                bytes = amount * 1024.0 * 1024.0;
                break;
        }
        return Math.round(bytes / 180.0);
    }

    private double convertRecordsToMb(double records) {
        double bytes = records * 180.0;
        return bytes / (1024.0 * 1024.0);
    }

    private String sanitizePromptInput(String input) {
        if (input == null) {
            return "";
        }
        String trimmed = input.trim();
        if (trimmed.length() > 500) {
            trimmed = trimmed.substring(0, 500);
        }
        return trimmed.replaceAll("[\\r\\n\\t\\u0000-\\u001F]", " ");
    }
}
