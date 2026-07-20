package com.challenge.csv.features.logs.controller;

import com.challenge.csv.features.logs.dto.LogEntryDto;
import com.challenge.csv.features.logs.dto.RedpandaMetricsDto;
import com.challenge.csv.features.logs.service.LogStreamService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST Controller for real-time log viewing and Redpanda stream monitoring.
 */
@RestController
@RequestMapping("/api/v1")
public class LogStreamController {

    private final LogStreamService logStreamService;

    public LogStreamController(LogStreamService logStreamService) {
        this.logStreamService = logStreamService;
    }

    /**
     * Retrieves application logs with optional level filtering.
     *
     * @param level optional level filter (INFO, WARN, ERROR)
     * @return list of LogEntryDto
     */
    @GetMapping("/logs")
    public ResponseEntity<List<LogEntryDto>> getLogs(@RequestParam(name = "level", required = false) String level) {
        List<LogEntryDto> logs = logStreamService.getRecentLogs(level);
        return ResponseEntity.ok(logs);
    }

    /**
     * Retrieves live Redpanda producer and consumer stream telemetry.
     *
     * @return RedpandaMetricsDto
     */
    @GetMapping("/redpanda/metrics")
    public ResponseEntity<RedpandaMetricsDto> getRedpandaMetrics() {
        RedpandaMetricsDto metrics = logStreamService.getRedpandaMetrics();
        return ResponseEntity.ok(metrics);
    }
}
