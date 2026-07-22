package com.challenge.csv.features.aiassistant.agent.impl;

import com.challenge.csv.features.aiassistant.agent.AiAgent;
import com.challenge.csv.features.aiassistant.dto.DataAnalystResponseDto;
import com.challenge.csv.features.aiassistant.model.LanguageEnum;
import com.challenge.csv.features.history.dto.ExecutionHistoryDto;
import com.challenge.csv.features.history.service.HistoryService;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import com.challenge.csv.features.generator.service.GeneratorService;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.P;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Specialized AI Agent for engine performance overview and historical execution metrics.
 */
@Component
@Order(100)
public class SystemMetricsAgent implements AiAgent {

    private static final String ROLE = "Senior Data Analyst / Analista de Datos";
    public static final String CATEGORY = "SYSTEM_METRICS";

    private final HistoryService historyService;
    private final JdbcTemplate jdbcTemplate;
    private final GeneratorService generatorService;

    public SystemMetricsAgent(HistoryService historyService) {
        this(historyService, null, null);
    }

    @Autowired
    public SystemMetricsAgent(HistoryService historyService, JdbcTemplate jdbcTemplate, GeneratorService generatorService) {
        this.historyService = historyService;
        this.jdbcTemplate = jdbcTemplate;
        this.generatorService = generatorService;
    }

    @Override
    public boolean supports(String prompt, String lowerPrompt) {
        // Fallback default agent for general engine questions
        return true;
    }

    @Override
    public String getCategoryName() {
        return CATEGORY;
    }

    @Tool("Returns the count of historical processing runs recorded in the system database.")
    public int getHistoricalRunsCount() {
        return historyService.getAllHistory().size();
    }

    @Tool("Returns the count of active processing strategies supported by the CSV ingestion engine.")
    public int getActiveStrategiesCount() {
        return 5;
    }

    @Tool("Returns the number of CSV records currently stored in the PostgreSQL database table.")
    public long getDatabaseRecordCount() {
        if (jdbcTemplate == null) return 0L;
        try {
            Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM csv_records", Long.class);
            return count != null ? count : 0L;
        } catch (Exception e) {
            return 0L;
        }
    }

    @Tool("Returns the count of generated dataset files in storage that match a specific size designation (e.g. '10MB', '50MB').")
    public int getFilesCountBySize(@P("The target file size string to count, e.g. '10MB'") String size) {
        if (generatorService == null) return 0;
        try {
            List<String> files = generatorService.getAvailableFiles();
            String targetPattern = size.toUpperCase();
            int count = 0;
            for (String file : files) {
                if (file.toUpperCase().contains(targetPattern)) {
                    count++;
                }
            }
            return count;
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public DataAnalystResponseDto process(String prompt, LanguageEnum lang, boolean isSpanish) {
        String lowerPrompt = prompt.toLowerCase();

        // 1. Check for database information query
        if (lowerPrompt.contains("informacion disponible") || lowerPrompt.contains("información disponible") ||
            (lowerPrompt.contains("base de datos") && (lowerPrompt.contains("informacion") || lowerPrompt.contains("información") || lowerPrompt.contains("hay"))) ||
            lowerPrompt.contains("database information available") || lowerPrompt.contains("records in db")) {

            long recordCount = getDatabaseRecordCount();
            boolean hasInfo = recordCount > 0;
            String chosen;
            if (isSpanish) {
                if (hasInfo) {
                    chosen = String.format("Sí, hay información disponible en la base de datos. Actualmente se encuentran registrados %,d registros.", recordCount);
                } else {
                    chosen = "No, actualmente no hay información disponible en la base de datos (0 registros).";
                }
            } else {
                if (hasInfo) {
                    chosen = String.format("Yes, there is information available in the database. Currently, there are %,d records registered.", recordCount);
                } else {
                    chosen = "No, currently there is no information available in the database (0 records).";
                }
            }

            List<String> suggestions = isSpanish
                    ? List.of("¿Cuántos archivos de 10MB tenemos?", "¿Cuál es el promedio de saldo de los usuarios?", "¿Cuántas ejecuciones se han registrado?")
                    : List.of("How many 10MB files do we have?", "What is the average account balance?", "How many executions have completed?");

            return new DataAnalystResponseDto(ROLE, CATEGORY, (double) recordCount, chosen, 0.98, suggestions, LocalDateTime.now());
        }

        // 2. Check for 10mb file count query
        if ((lowerPrompt.contains("archivos de") && lowerPrompt.contains("10mb")) ||
            (lowerPrompt.contains("10mb") && lowerPrompt.contains("archivo")) ||
            (lowerPrompt.contains("10mb") && lowerPrompt.contains("file"))) {

            int count = getFilesCountBySize("10MB");
            String chosen;
            if (isSpanish) {
                chosen = String.format("Actualmente tenemos %d archivos de 10MB en el almacenamiento.", count);
            } else {
                chosen = String.format("We currently have %d files of 10MB in storage.", count);
            }

            List<String> suggestions = isSpanish
                    ? List.of("¿Hay información disponible de base de datos?", "¿Cuál es la estrategia más rápida?", "¿Cuántas ejecuciones se han registrado?")
                    : List.of("Is there database information available?", "Which strategy is the fastest?", "How many executions have completed?");

            return new DataAnalystResponseDto(ROLE, CATEGORY, (double) count, chosen, 0.98, suggestions, LocalDateTime.now());
        }

        // Fallback default system metrics
        List<ExecutionHistoryDto> history = historyService.getAllHistory();
        int historySize = history.size();

        String chosen;
        if (isSpanish) {
            chosen = String.format("Como Analista de Datos del sistema, informo que el motor cuenta con 5 estrategias activas. Se han registrado %d ejecuciones en el historial. Las estrategias 1 (pg_copy) y 5 (DuckDB) ofrecen el mejor rendimiento para datasets de 1GB+.", historySize);
        } else {
            chosen = String.format("As Senior Data Analyst, I report that the engine supports 5 processing strategies with %d historical runs. Strategy 1 (pg_copy) and Strategy 5 (DuckDB) yield optimal throughput for 1GB+ scale datasets.", historySize);
        }

        List<String> suggestions = isSpanish
                ? List.of("¿Cuántos usuarios con el nombre Pedro se han procesado?", "¿Cuál es la estrategia más rápida?", "¿Cuántas ejecuciones se han registrado?")
                : List.of("How many users named Pedro have been processed?", "Which strategy is the fastest?", "How many executions have completed?");

        return new DataAnalystResponseDto(ROLE, CATEGORY, null, chosen, 0.98, suggestions, LocalDateTime.now());
    }
}
