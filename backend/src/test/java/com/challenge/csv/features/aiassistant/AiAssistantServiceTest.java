package com.challenge.csv.features.aiassistant;

import com.challenge.csv.features.aiassistant.dto.AiQueryRequest;
import com.challenge.csv.features.aiassistant.dto.AiQueryResponse;
import com.challenge.csv.features.aiassistant.service.DpoLoggerService;
import com.challenge.csv.features.aiassistant.service.impl.AiAssistantServiceImpl;
import com.challenge.csv.features.history.service.HistoryService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class AiAssistantServiceTest {

    @Test
    void testProcessQueryEnglish() {
        HistoryService historyService = Mockito.mock(HistoryService.class);
        Mockito.when(historyService.getAllHistory()).thenReturn(Collections.emptyList());
        DpoLoggerService dpoLoggerService = Mockito.mock(DpoLoggerService.class);

        AiAssistantServiceImpl service = new AiAssistantServiceImpl(historyService, dpoLoggerService);
        AiQueryRequest request = new AiQueryRequest("Which strategy is fastest?", "EN");

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertTrue(response.getAnswer().contains("The engine supports 5 processing strategies"));
        assertEquals(0.95, response.getConfidenceScore());
        Mockito.verify(dpoLoggerService, Mockito.times(1)).logDpoPair(Mockito.anyString(), Mockito.anyString(), Mockito.anyString());
    }

    @Test
    void testProcessQuerySpanish() {
        HistoryService historyService = Mockito.mock(HistoryService.class);
        Mockito.when(historyService.getAllHistory()).thenReturn(Collections.emptyList());
        DpoLoggerService dpoLoggerService = Mockito.mock(DpoLoggerService.class);

        AiAssistantServiceImpl service = new AiAssistantServiceImpl(historyService, dpoLoggerService);
        AiQueryRequest request = new AiQueryRequest("¿Cuál es la estrategia más rápida?", "ES");

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertTrue(response.getAnswer().contains("estrategias activas"));
    }
}
