package com.challenge.csv.features.logs.service.impl;

import com.challenge.csv.features.common.constants.AppConstants;
import com.challenge.csv.features.logs.dto.LogEntryDto;
import com.challenge.csv.features.logs.dto.RedpandaMetricsDto;
import com.challenge.csv.features.logs.service.LogStreamService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Service implementation for providing log telemetry and simulated Redpanda metrics.
 */
@Service
public class LogStreamServiceImpl implements LogStreamService {

    private final List<LogEntryDto> systemLogs = new CopyOnWriteArrayList<>();

    public LogStreamServiceImpl() {
        populateInitialLogs();
    }

    private void populateInitialLogs() {
        String now = LocalDateTime.now().format(AppConstants.LOG_TIMESTAMP_FORMATTER);
        systemLogs.add(new LogEntryDto(UUID.randomUUID().toString(), now, "INFO", "com.challenge.csv.Application", "Application started with Java 21 and Spring Boot 3.3"));
        systemLogs.add(new LogEntryDto(UUID.randomUUID().toString(), now, "INFO", "com.challenge.csv.features.orchestrator", "Orchestrator engine initialized with 5 processing strategies"));
        systemLogs.add(new LogEntryDto(UUID.randomUUID().toString(), now, "INFO", "com.challenge.csv.features.history", "Liquibase execution_history table synchronized successfully"));
        systemLogs.add(new LogEntryDto(UUID.randomUUID().toString(), now, "WARN", "com.challenge.csv.features.generator", "Default storage directory .temp_storage initialized"));
        systemLogs.add(new LogEntryDto(UUID.randomUUID().toString(), now, "INFO", "com.challenge.csv.features.redpanda", "Redpanda producer-consumer event broker listener connected"));
    }

    @Override
    public void addLog(String level, String loggerName, String message) {
        String now = LocalDateTime.now().format(AppConstants.LOG_TIMESTAMP_FORMATTER);
        systemLogs.add(0, new LogEntryDto(UUID.randomUUID().toString(), now, level.toUpperCase(), loggerName, message));
    }

    @Override
    public List<LogEntryDto> getRecentLogs(String level) {
        if (level == null || level.isBlank() || level.equalsIgnoreCase("ALL")) {
            return new ArrayList<>(systemLogs);
        }
        String upperLevel = level.toUpperCase();
        return systemLogs.stream()
                .filter(l -> l.level().equalsIgnoreCase(upperLevel))
                .toList();
    }

    @Override
    public RedpandaMetricsDto getRedpandaMetrics() {
        String now = LocalDateTime.now().format(AppConstants.LOG_TIMESTAMP_FORMATTER);
        List<LogEntryDto> recentEvents = List.of(
                new LogEntryDto("rp-1", now, "INFO", "RedpandaProducer", "Published batch of 5,000 records to topic 'csv-records-ingestion'"),
                new LogEntryDto("rp-2", now, "INFO", "RedpandaConsumer", "Worker-1 committed offset 450000 to PostgreSQL partition 0"),
                new LogEntryDto("rp-3", now, "INFO", "RedpandaConsumer", "Worker-2 committed offset 455000 to PostgreSQL partition 1")
        );
        return new RedpandaMetricsDto(
                500000L,
                495000L,
                24500.0,
                24100.0,
                List.of("csv-records-ingestion", "csv-checkpoints", "csv-dead-letter"),
                recentEvents
        );
    }
}
