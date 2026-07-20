package com.challenge.csv.features.logs;

import com.challenge.csv.features.logs.controller.LogStreamController;
import com.challenge.csv.features.logs.dto.LogEntryDto;
import com.challenge.csv.features.logs.dto.RedpandaMetricsDto;
import com.challenge.csv.features.logs.service.LogStreamService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;

class LogStreamControllerTest {

    @Test
    void testGetLogsAndMetrics() {
        LogStreamService service = Mockito.mock(LogStreamService.class);
        LogEntryDto logEntry = new LogEntryDto("1", "2026-07-20 12:00:00", "INFO", "testLogger", "Test message");
        RedpandaMetricsDto metricsDto = new RedpandaMetricsDto(100L, 95L, 10.0, 9.5, List.of("topic1"), List.of(logEntry));

        Mockito.when(service.getRecentLogs(anyString())).thenReturn(List.of(logEntry));
        Mockito.when(service.getRedpandaMetrics()).thenReturn(metricsDto);

        LogStreamController controller = new LogStreamController(service);

        ResponseEntity<List<LogEntryDto>> logsResponse = controller.getLogs("INFO");
        assertNotNull(logsResponse);
        assertEquals(200, logsResponse.getStatusCode().value());
        assertEquals(1, logsResponse.getBody().size());

        ResponseEntity<RedpandaMetricsDto> metricsResponse = controller.getRedpandaMetrics();
        assertNotNull(metricsResponse);
        assertEquals(200, metricsResponse.getStatusCode().value());
        assertEquals(100L, metricsResponse.getBody().totalProducedEvents());
    }
}
