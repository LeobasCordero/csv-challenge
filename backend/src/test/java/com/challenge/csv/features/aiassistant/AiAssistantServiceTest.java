package com.challenge.csv.features.aiassistant;

import com.challenge.csv.features.aiassistant.dto.AiQueryRequest;
import com.challenge.csv.features.aiassistant.dto.AiQueryResponse;
import com.challenge.csv.features.aiassistant.model.LanguageEnum;
import com.challenge.csv.features.aiassistant.service.DpoLoggerService;
import com.challenge.csv.features.aiassistant.service.impl.AiAssistantServiceImpl;
import com.challenge.csv.features.history.service.HistoryService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class AiAssistantServiceTest {

    @Test
    void testProcessQueryEnglish() {
        HistoryService historyService = Mockito.mock(HistoryService.class);
        Mockito.when(historyService.getAllHistory()).thenReturn(Collections.emptyList());
        DpoLoggerService dpoLoggerService = Mockito.mock(DpoLoggerService.class);
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);

        AiAssistantServiceImpl service = new AiAssistantServiceImpl(historyService, dpoLoggerService, jdbcTemplate);
        AiQueryRequest request = new AiQueryRequest("Which strategy is fastest?", LanguageEnum.EN);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertTrue(response.getAnswer().contains("The engine supports 5 processing strategies"));
        assertEquals(0.95, response.getConfidenceScore());
        assertTrue(service.isAvailable());
        assertNotNull(service.generateResponse(request));
    }

    @Test
    void testProcessQuerySpanish() {
        HistoryService historyService = Mockito.mock(HistoryService.class);
        Mockito.when(historyService.getAllHistory()).thenReturn(Collections.emptyList());
        DpoLoggerService dpoLoggerService = Mockito.mock(DpoLoggerService.class);
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);

        AiAssistantServiceImpl service = new AiAssistantServiceImpl(historyService, dpoLoggerService, jdbcTemplate);
        AiQueryRequest request = new AiQueryRequest("¿Cuál es la estrategia más rápida?", LanguageEnum.ES);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertTrue(response.getAnswer().contains("estrategias activas"));
    }

    @Test
    void testProcessQueryDynamicNameSearch() {
        HistoryService historyService = Mockito.mock(HistoryService.class);
        DpoLoggerService dpoLoggerService = Mockito.mock(DpoLoggerService.class);
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);

        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Long.class), Mockito.any(), Mockito.any()))
                .thenReturn(42L);

        AiAssistantServiceImpl service = new AiAssistantServiceImpl(historyService, dpoLoggerService, jdbcTemplate);
        AiQueryRequest request = new AiQueryRequest("¿Cuántos usuarios con el nombre Pedro se han procesado?", LanguageEnum.ES);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertTrue(response.getAnswer().contains("42 registros para el nombre 'Pedro'"));
    }
}
