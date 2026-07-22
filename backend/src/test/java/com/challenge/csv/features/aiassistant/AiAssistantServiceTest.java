package com.challenge.csv.features.aiassistant;

import com.challenge.csv.features.aiassistant.agent.impl.DataSizeConversionAgent;
import com.challenge.csv.features.aiassistant.agent.impl.FinancialAggregationAgent;
import com.challenge.csv.features.aiassistant.agent.impl.RecordFilterAgent;
import com.challenge.csv.features.aiassistant.agent.impl.SystemMetricsAgent;
import com.challenge.csv.features.aiassistant.dto.AiQueryRequest;
import com.challenge.csv.features.aiassistant.dto.AiQueryResponse;
import com.challenge.csv.features.aiassistant.model.LanguageEnum;
import com.challenge.csv.features.aiassistant.service.DpoLoggerService;
import com.challenge.csv.features.aiassistant.service.impl.AiAssistantServiceImpl;
import com.challenge.csv.features.history.service.HistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.jdbc.core.JdbcTemplate;
import com.challenge.csv.features.aiassistant.dto.DataAnalystResponseDto;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AiAssistantServiceTest {

    private HistoryService historyService;
    private DpoLoggerService dpoLoggerService;
    private JdbcTemplate jdbcTemplate;
    private AiAssistantServiceImpl service;

    @BeforeEach
    void setUp() {
        historyService = Mockito.mock(HistoryService.class);
        dpoLoggerService = Mockito.mock(DpoLoggerService.class);
        jdbcTemplate = Mockito.mock(JdbcTemplate.class);

        Mockito.when(historyService.getAllHistory()).thenReturn(Collections.emptyList());

        FinancialAggregationAgent financialAgent = new FinancialAggregationAgent(jdbcTemplate);
        DataSizeConversionAgent sizeAgent = new DataSizeConversionAgent();
        RecordFilterAgent filterAgent = new RecordFilterAgent(jdbcTemplate);
        SystemMetricsAgent metricsAgent = new SystemMetricsAgent(historyService);

        service = new AiAssistantServiceImpl(List.of(financialAgent, sizeAgent, filterAgent, metricsAgent), dpoLoggerService);
    }

    @Test
    void testIsAvailableAndGenerateResponse() {
        assertTrue(service.isAvailable());
        AiQueryRequest request = new AiQueryRequest("Test prompt", LanguageEnum.EN);
        AiQueryResponse response = service.generateResponse(request);
        assertNotNull(response);
    }

    @Test
    void testProcessQueryEnglishDataAnalystRole() {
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
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Double.class), Mockito.any(Object[].class)))
                .thenReturn(12500.50);

        AiQueryRequest request = new AiQueryRequest("¿Cuál es el promedio de sueldo de usuarios del pais MX?", LanguageEnum.ES);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertEquals("FINANCIAL_AGGREGATION", response.getQueryCategory());
        assertEquals(12500.50, response.getNumericResult());
        assertTrue(response.getAnswer().contains("12500.50 USD"));
    }

    @Test
    void testProcessQueryFinancialSum() {
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Double.class), Mockito.any(Object[].class)))
                .thenReturn(500000.0);

        AiQueryRequest request = new AiQueryRequest("What is the sum of balance for active users?", LanguageEnum.EN);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertEquals("FINANCIAL_AGGREGATION", response.getQueryCategory());
        assertEquals(500000.0, response.getNumericResult());
    }

    @Test
    void testProcessQuerySizeConversion() {
        AiQueryRequest request = new AiQueryRequest("¿Cuántos registros equivalen a 100 MB?", LanguageEnum.ES);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertEquals("DATA_SIZE_CONVERSION", response.getQueryCategory());
        assertNotNull(response.getNumericResult());
        assertTrue(response.getAnswer().contains("100 MB equivalen"));
    }

    @Test
    void testProcessQuerySizeConversionGBAndKB() {
        AiQueryResponse resGb = service.processQuery(new AiQueryRequest("How many records in 1 GB?", LanguageEnum.EN));
        assertEquals("DATA_SIZE_CONVERSION", resGb.getQueryCategory());
        assertNotNull(resGb.getNumericResult());

        AiQueryResponse resKb = service.processQuery(new AiQueryRequest("How many records in 500 KB?", LanguageEnum.EN));
        assertEquals("DATA_SIZE_CONVERSION", resKb.getQueryCategory());
        assertNotNull(resKb.getNumericResult());
    }

    @Test
    void testProcessQuerySizeConversionRecords() {
        AiQueryRequest request = new AiQueryRequest("¿A cuántos MB equivalen 500000 registros?", LanguageEnum.ES);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertEquals("DATA_SIZE_CONVERSION", response.getQueryCategory());
        assertNotNull(response.getNumericResult());
        assertTrue(response.getAnswer().contains("registros equivalen"));
    }

    @Test
    void testProcessQueryRecordFilter() {
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Long.class), Mockito.any(Object[].class)))
                .thenReturn(42L);

        AiQueryRequest request = new AiQueryRequest("¿Cuántos usuarios con el nombre Pedro y estatus VALID se han procesado?", LanguageEnum.ES);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertEquals("RECORD_FILTER", response.getQueryCategory());
        assertEquals(42.0, response.getNumericResult());
        assertTrue(response.getAnswer().contains("42 registros"));
    }

    @Test
    void testProcessQueryRecordFilterLastNameAndCountry() {
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Long.class), Mockito.any(Object[].class)))
                .thenReturn(15L);

        AiQueryRequest request = new AiQueryRequest("How many records for last name Perez in country US with status INVALID?", LanguageEnum.EN);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertEquals("RECORD_FILTER", response.getQueryCategory());
        assertEquals(15.0, response.getNumericResult());
    }

    @Test
    void testProcessQueryDatabaseExceptionFallback() {
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Long.class), Mockito.any(Object[].class)))
                .thenThrow(new RuntimeException("Database error"));

        AiQueryRequest request = new AiQueryRequest("How many records for name John?", LanguageEnum.EN);

        AiQueryResponse response = service.processQuery(request);
        assertNotNull(response);
        assertEquals("RECORD_FILTER", response.getQueryCategory());
        assertEquals(0.0, response.getNumericResult());
    }

    @Test
    void testAgentToolCallingDirectly() {
        // Test DataSizeConversionAgent tools
        DataSizeConversionAgent sizeAgent = new DataSizeConversionAgent();
        assertEquals(582542L, sizeAgent.convertSizeToRecords(100.0, "MB"));
        assertEquals(100.0, sizeAgent.convertRecordsToMb(582542.0), 0.1);

        // Test FinancialAggregationAgent tools
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Double.class), Mockito.any(Object[].class)))
                .thenReturn(15000.0);
        FinancialAggregationAgent financialAgent = new FinancialAggregationAgent(jdbcTemplate);
        Double result = financialAgent.calculateFinancialMetric("AVG", "John", "Doe", "US", "VALID");
        assertEquals(15000.0, result);

        // Test RecordFilterAgent tools
        Mockito.when(jdbcTemplate.queryForObject(Mockito.anyString(), Mockito.eq(Long.class), Mockito.any(Object[].class)))
                .thenReturn(100L);
        RecordFilterAgent filterAgent = new RecordFilterAgent(jdbcTemplate);
        long count = filterAgent.countFilteredRecords("John", "Doe", "US", "VALID");
        assertEquals(100L, count);

        // Test SystemMetricsAgent tools and process paths
        SystemMetricsAgent metricsAgent = new SystemMetricsAgent(historyService);
        assertEquals(0, metricsAgent.getHistoricalRunsCount());
        assertEquals(5, metricsAgent.getActiveStrategiesCount());

        JdbcTemplate mockJdbc = Mockito.mock(JdbcTemplate.class);
        com.challenge.csv.features.generator.service.GeneratorService mockGenerator = Mockito.mock(com.challenge.csv.features.generator.service.GeneratorService.class);
        Mockito.when(mockJdbc.queryForObject(Mockito.eq("SELECT COUNT(*) FROM csv_records"), Mockito.eq(Long.class)))
                .thenReturn(150L);
        Mockito.when(mockGenerator.getAvailableFiles())
                .thenReturn(List.of("dataset_10MB_COMPLETED.csv", "dataset_50MB_COMPLETED.csv", "dataset_10MB_CANCELLED.csv"));

        SystemMetricsAgent fullMetricsAgent = new SystemMetricsAgent(historyService, mockJdbc, mockGenerator);

        // 1. Tool testing
        assertEquals(150L, fullMetricsAgent.getDatabaseRecordCount());
        assertEquals(2, fullMetricsAgent.getFilesCountBySize("10MB"));
        assertEquals(0, metricsAgent.getDatabaseRecordCount());
        assertEquals(0, metricsAgent.getFilesCountBySize("10MB"));

        // 2. Process path testing (Legacy pattern-matching)
        // Database info query
        DataAnalystResponseDto resDbEs = fullMetricsAgent.process("¿Hay información disponible en la base de datos?", LanguageEnum.ES, true);
        assertTrue(resDbEs.getAnswer().contains("Sí, hay información disponible"));
        assertTrue(resDbEs.getAnswer().contains("150"));

        DataAnalystResponseDto resDbEn = fullMetricsAgent.process("is there database information available?", LanguageEnum.EN, false);
        assertTrue(resDbEn.getAnswer().contains("Yes, there is information available"));

        // Empty database info query
        Mockito.when(mockJdbc.queryForObject(Mockito.eq("SELECT COUNT(*) FROM csv_records"), Mockito.eq(Long.class)))
                .thenReturn(0L);
        DataAnalystResponseDto resDbEsEmpty = fullMetricsAgent.process("¿Hay información disponible en la base de datos?", LanguageEnum.ES, true);
        assertTrue(resDbEsEmpty.getAnswer().contains("No, actualmente no hay información"));

        // File count query
        DataAnalystResponseDto resFilesEs = fullMetricsAgent.process("¿cuántos archivos de 10mb tenemos?", LanguageEnum.ES, true);
        assertTrue(resFilesEs.getAnswer().contains("tenemos 2 archivos de 10MB"));

        DataAnalystResponseDto resFilesEn = fullMetricsAgent.process("how many 10mb files do we have?", LanguageEnum.EN, false);
        assertTrue(resFilesEn.getAnswer().contains("We currently have 2 files of 10MB"));
    }
}
