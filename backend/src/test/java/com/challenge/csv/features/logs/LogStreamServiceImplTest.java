package com.challenge.csv.features.logs;

import com.challenge.csv.features.logs.dto.LogEntryDto;
import com.challenge.csv.features.logs.dto.RedpandaMetricsDto;
import com.challenge.csv.features.logs.service.impl.LogStreamServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class LogStreamServiceImplTest {

    private LogStreamServiceImpl logStreamService;

    @BeforeEach
    void setUp() {
        logStreamService = new LogStreamServiceImpl();
    }

    @Test
    void testGetRecentLogsFilters() {
        List<LogEntryDto> allLogs = logStreamService.getRecentLogs(null);
        assertNotNull(allLogs);
        assertFalse(allLogs.isEmpty());

        List<LogEntryDto> infoLogs = logStreamService.getRecentLogs("INFO");
        assertNotNull(infoLogs);
        assertFalse(infoLogs.isEmpty());

        List<LogEntryDto> warnLogs = logStreamService.getRecentLogs("WARN");
        assertNotNull(warnLogs);
        assertFalse(warnLogs.isEmpty());

        List<LogEntryDto> errorLogs = logStreamService.getRecentLogs("ERROR");
        assertNotNull(errorLogs);
    }

    @Test
    void testGetRedpandaMetrics() {
        RedpandaMetricsDto metrics = logStreamService.getRedpandaMetrics();
        assertNotNull(metrics);
        assertEquals(500000L, metrics.totalProducedEvents());
        assertEquals(495000L, metrics.totalConsumedEvents());
        assertNotNull(metrics.activeTopics());
        assertNotNull(metrics.recentEvents());
    }
}
