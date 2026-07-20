package com.challenge.csv.features.history.controller;

import com.challenge.csv.features.history.dto.ExecutionHistoryDto;
import com.challenge.csv.features.history.service.HistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST Controller for execution history management.
 */
@RestController
@RequestMapping("/api/v1/history")
public class HistoryController {

    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    /**
     * Retrieves all recorded strategy execution history records.
     *
     * @param strategy optional strategy name filter
     * @return list of execution history DTOs
     */
    @GetMapping
    public ResponseEntity<List<ExecutionHistoryDto>> getExecutionHistory(
            @RequestParam(name = "strategy", required = false) String strategy) {
        List<ExecutionHistoryDto> history = (strategy != null && !strategy.isBlank())
                ? historyService.getHistoryByStrategy(strategy)
                : historyService.getAllHistory();
        return ResponseEntity.ok(history);
    }

    /**
     * Retrieves details of a specific execution run by ID.
     *
     * @param id history entry ID
     * @return ExecutionHistoryDto or 404
     */
    @GetMapping("/{id}")
    public ResponseEntity<ExecutionHistoryDto> getHistoryById(@PathVariable("id") String id) {
        return historyService.getHistoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
