package com.challenge.csv.features.logs.service;

import com.challenge.csv.features.logs.dto.LogEntryDto;
import com.challenge.csv.features.logs.dto.RedpandaMetricsDto;

import java.util.List;

/**
 * Service interface for log viewing and Redpanda stream monitoring.
 */
public interface LogStreamService {

    /**
     * Retrieves recent application logs filtered by optional log level.
     *
     * @param level optional filter (INFO, WARN, ERROR)
     * @return list of log entries
     */
    List<LogEntryDto> getRecentLogs(String level);

    /**
     * Retrieves real-time Redpanda stream metrics.
     *
     * @return RedpandaMetricsDto
     */
    RedpandaMetricsDto getRedpandaMetrics();
}
