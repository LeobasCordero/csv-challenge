package com.challenge.csv.features.aiassistant.agent.impl;

import com.challenge.csv.features.aiassistant.agent.AiAgent;
import com.challenge.csv.features.aiassistant.dto.DataAnalystResponseDto;
import com.challenge.csv.features.aiassistant.model.LanguageEnum;
import com.challenge.csv.features.history.dto.ExecutionHistoryDto;
import com.challenge.csv.features.history.service.HistoryService;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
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

    public SystemMetricsAgent(HistoryService historyService) {
        this.historyService = historyService;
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

    @Override
    public DataAnalystResponseDto process(String prompt, LanguageEnum lang, boolean isSpanish) {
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
