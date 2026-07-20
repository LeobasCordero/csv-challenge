package com.challenge.csv.features.aiassistant.service.impl;

import com.challenge.csv.features.aiassistant.dto.AiQueryRequest;
import com.challenge.csv.features.aiassistant.dto.AiQueryResponse;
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
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service implementation for bilingual natural language database Q&A, dynamic name/record queries, and DPO collection.
 */
@Service
public class AiAssistantServiceImpl implements AiAssistantService, AiAssistantInterface {

    private static final Logger log = LoggerFactory.getLogger(AiAssistantServiceImpl.class);
    private static final Pattern NAME_QUERY_PATTERN = Pattern.compile("(?:nombre|name|usuario|user)\\s+(?:de\\s+)?([A-Za-z]+)", Pattern.CASE_INSENSITIVE);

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
        String prompt = request.getPrompt();
        LanguageEnum lang = (request.getLanguage() != null) ? request.getLanguage() : LanguageEnum.EN;
        boolean isSpanish = lang == LanguageEnum.ES || prompt.toLowerCase().contains("cuál") || prompt.toLowerCase().contains("estrat") || prompt.toLowerCase().contains("cuanto") || prompt.toLowerCase().contains("nombre");

        List<ExecutionHistoryDto> history = historyService.getAllHistory();
        int historySize = history.size();

        String chosen;
        String rejected;

        // Check if query is asking for a specific user name (e.g. "Pedro")
        Matcher matcher = NAME_QUERY_PATTERN.matcher(prompt);
        if (matcher.find()) {
            String searchedName = matcher.group(1);
            long nameCount = countRecordsByName(searchedName);

            if (isSpanish) {
                chosen = String.format("Se han procesado %d registros para el nombre '%s' en la base de datos.", nameCount, searchedName);
                rejected = String.format("Existen algunos registros con el nombre %s en el sistema.", searchedName);
            } else {
                chosen = String.format("A total of %d records matching the name '%s' have been processed in the database.", nameCount, searchedName);
                rejected = String.format("There are some records for name %s in the system.", searchedName);
            }
        } else {
            if (isSpanish) {
                chosen = String.format("El motor de procesamiento cuenta con 5 estrategias activas. Se han registrado %d ejecuciones en el historial. La estrategia 1 (pg_copy) y la estrategia 5 (DuckDB) ofrecen el mejor rendimiento en datasets grandes.", historySize);
                rejected = "El sistema procesa datos en la base de datos PostgreSQL.";
            } else {
                chosen = String.format("The engine supports 5 processing strategies. A total of %d historical runs have been recorded. Strategy 1 (pg_copy) and Strategy 5 (DuckDB) provide optimal performance for 1GB+ datasets.", historySize);
                rejected = "The processing system stores data in PostgreSQL database tables.";
            }
        }

        dpoLoggerService.logDpoPair(prompt, chosen, rejected);

        List<String> suggestions = isSpanish
                ? List.of("¿Cuántos usuarios con el nombre Pedro se han procesado?", "¿Cuál es la estrategia más rápida?", "¿Cuántas ejecuciones se han registrado?")
                : List.of("How many users named Pedro have been processed?", "Which strategy is the fastest?", "How many executions have completed?");

        return new AiQueryResponse(chosen, 0.95, suggestions, LocalDateTime.now());
    }

    private long countRecordsByName(String name) {
        try {
            String sql = "SELECT COUNT(*) FROM csv_records WHERE LOWER(first_name) LIKE LOWER(?) OR LOWER(username) LIKE LOWER(?)";
            String queryParam = "%" + name + "%";
            Long count = jdbcTemplate.queryForObject(sql, Long.class, queryParam, queryParam);
            return count != null ? count : 0L;
        } catch (Exception e) {
            log.warn("Database record count query failed (table may not be populated yet): {}", e.getMessage());
            return 0L;
        }
    }
}
