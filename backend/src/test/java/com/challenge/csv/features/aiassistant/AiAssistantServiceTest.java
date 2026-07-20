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
    void testProcessQueryEnglishDataAnalystRole() {
        HistoryService historyService = Mockito.mock(HistoryService.class);
        Mockito.when(historyService.getAllHistory()).thenReturn(Collections.emptyList());
        DpoLoggerService dpoLoggerService = Mockito.mock(DpoLoggerService.class);
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);

        AiAssistantServiceImpl service = new AiAssistantServiceImpl(historyService, dpoLoggerService, jdbcTemplate);
        AiQueryRequest request = new AiQueryRequest("Which strategy is fastest?", LanguageEnum.EN);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertEquals("Senior Data Analyst / Analista de Datos", response.getRole());
        assertEquals("SYSTEM_METRICS", response.getQueryCategory());
        assertTrue(response.getAnswer().contains("As Senior Data Analyst"));
        assertEquals(0.98, response.getConfidenceScore());
    }

    @Test
    void testProcessQueryFinancialAggregation() {
        HistoryService historyService = Mockito.mock(HistoryService.class);
        DpoLoggerService dpoLoggerService = Mockito.mock(DpoLoggerService.class);
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);

        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Double.class))).thenReturn(12500.50);
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Double.class), Mockito.<Object[]>any())).thenReturn(12500.50);
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Double.class), Mockito.any())).thenReturn(12500.50);
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Double.class), Mockito.any(), Mockito.any())).thenReturn(12500.50);

        AiAssistantServiceImpl service = new AiAssistantServiceImpl(historyService, dpoLoggerService, jdbcTemplate);
        AiQueryRequest request = new AiQueryRequest("¿Cuál es el promedio de sueldo de usuarios del pais MX?", LanguageEnum.ES);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertEquals("FINANCIAL_AGGREGATION", response.getQueryCategory());
        assertEquals(12500.50, response.getNumericResult());
        assertTrue(response.getAnswer().contains("12500.50 USD"));
    }

    @Test
    void testProcessQueryFinancialSum() {
        HistoryService historyService = Mockito.mock(HistoryService.class);
        DpoLoggerService dpoLoggerService = Mockito.mock(DpoLoggerService.class);
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);

        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Double.class))).thenReturn(500000.0);
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Double.class), Mockito.<Object[]>any())).thenReturn(500000.0);
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Double.class), Mockito.any())).thenReturn(500000.0);
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Double.class), Mockito.any(), Mockito.any())).thenReturn(500000.0);

        AiAssistantServiceImpl service = new AiAssistantServiceImpl(historyService, dpoLoggerService, jdbcTemplate);
        AiQueryRequest request = new AiQueryRequest("What is the sum of balance for active users?", LanguageEnum.EN);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertEquals("FINANCIAL_AGGREGATION", response.getQueryCategory());
        assertEquals(500000.0, response.getNumericResult());
    }

    @Test
    void testProcessQuerySizeConversion() {
        HistoryService historyService = Mockito.mock(HistoryService.class);
        DpoLoggerService dpoLoggerService = Mockito.mock(DpoLoggerService.class);
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);

        AiAssistantServiceImpl service = new AiAssistantServiceImpl(historyService, dpoLoggerService, jdbcTemplate);
        AiQueryRequest request = new AiQueryRequest("¿Cuántos registros equivalen a 100 MB?", LanguageEnum.ES);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertEquals("DATA_SIZE_CONVERSION", response.getQueryCategory());
        assertNotNull(response.getNumericResult());
        assertTrue(response.getAnswer().contains("100 MB equivalen"));
    }

    @Test
    void testProcessQuerySizeConversionGBAndKB() {
        HistoryService historyService = Mockito.mock(HistoryService.class);
        DpoLoggerService dpoLoggerService = Mockito.mock(DpoLoggerService.class);
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);

        AiAssistantServiceImpl service = new AiAssistantServiceImpl(historyService, dpoLoggerService, jdbcTemplate);

        AiQueryResponse resGb = service.processQuery(new AiQueryRequest("How many records in 1 GB?", LanguageEnum.EN));
        assertEquals("DATA_SIZE_CONVERSION", resGb.getQueryCategory());
        assertNotNull(resGb.getNumericResult());

        AiQueryResponse resKb = service.processQuery(new AiQueryRequest("How many records in 500 KB?", LanguageEnum.EN));
        assertEquals("DATA_SIZE_CONVERSION", resKb.getQueryCategory());
        assertNotNull(resKb.getNumericResult());
    }

    @Test
    void testProcessQuerySizeConversionRecords() {
        HistoryService historyService = Mockito.mock(HistoryService.class);
        DpoLoggerService dpoLoggerService = Mockito.mock(DpoLoggerService.class);
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);

        AiAssistantServiceImpl service = new AiAssistantServiceImpl(historyService, dpoLoggerService, jdbcTemplate);
        AiQueryRequest request = new AiQueryRequest("¿A cuántos MB equivalen 500000 registros?", LanguageEnum.ES);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertEquals("DATA_SIZE_CONVERSION", response.getQueryCategory());
        assertNotNull(response.getNumericResult());
        assertTrue(response.getAnswer().contains("registros equivalen"));
    }

    @Test
    void testProcessQueryRecordFilter() {
        HistoryService historyService = Mockito.mock(HistoryService.class);
        DpoLoggerService dpoLoggerService = Mockito.mock(DpoLoggerService.class);
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);

        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Long.class))).thenReturn(42L);
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Long.class), Mockito.<Object[]>any())).thenReturn(42L);
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Long.class), Mockito.any())).thenReturn(42L);
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Long.class), Mockito.any(), Mockito.any())).thenReturn(42L);

        AiAssistantServiceImpl service = new AiAssistantServiceImpl(historyService, dpoLoggerService, jdbcTemplate);
        AiQueryRequest request = new AiQueryRequest("¿Cuántos usuarios con el nombre Pedro y estatus VALID se han procesado?", LanguageEnum.ES);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertEquals("RECORD_FILTER", response.getQueryCategory());
        assertEquals(42.0, response.getNumericResult());
        assertTrue(response.getAnswer().contains("42 registros"));
    }

    @Test
    void testProcessQueryRecordFilterLastNameAndCountry() {
        HistoryService historyService = Mockito.mock(HistoryService.class);
        DpoLoggerService dpoLoggerService = Mockito.mock(DpoLoggerService.class);
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);

        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Long.class))).thenReturn(15L);
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Long.class), Mockito.<Object[]>any())).thenReturn(15L);
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Long.class), Mockito.any())).thenReturn(15L);
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Long.class), Mockito.any(), Mockito.any())).thenReturn(15L);

        AiAssistantServiceImpl service = new AiAssistantServiceImpl(historyService, dpoLoggerService, jdbcTemplate);
        AiQueryRequest request = new AiQueryRequest("How many records for last name Perez in country US with status INVALID?", LanguageEnum.EN);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertEquals("RECORD_FILTER", response.getQueryCategory());
        assertEquals(15.0, response.getNumericResult());
    }

    @Test
    void testProcessQueryDatabaseExceptionFallback() {
        HistoryService historyService = Mockito.mock(HistoryService.class);
        DpoLoggerService dpoLoggerService = Mockito.mock(DpoLoggerService.class);
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);

        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Long.class))).thenThrow(new RuntimeException("Database error"));
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Long.class), Mockito.<Object[]>any())).thenThrow(new RuntimeException("Database error"));

        AiAssistantServiceImpl service = new AiAssistantServiceImpl(historyService, dpoLoggerService, jdbcTemplate);
        AiQueryRequest request = new AiQueryRequest("How many records for name John?", LanguageEnum.EN);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertEquals("RECORD_FILTER", response.getQueryCategory());
        assertEquals(0.0, response.getNumericResult());
    }
}
