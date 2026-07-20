package com.challenge.csv.features.history.service;

import com.challenge.csv.features.history.dto.ExecutionHistoryDto;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing and querying strategy execution history logs.
 */
public interface HistoryService {

    /**
     * Records a new execution history entry.
     *
     * @param dto execution details to persist
     * @return saved execution history DTO
     */
    ExecutionHistoryDto recordExecution(ExecutionHistoryDto dto);

    /**
     * Retrieves all recorded execution history entries ordered by date descending.
     *
     * @return list of execution history entries
     */
    List<ExecutionHistoryDto> getAllHistory();

    /**
     * Retrieves execution history entries filtered by strategy name.
     *
     * @param strategyName strategy identifier filter
     * @return filtered list of execution history entries
     */
    List<ExecutionHistoryDto> getHistoryByStrategy(String strategyName);

    /**
     * Retrieves detailed execution history entry by ID.
     *
     * @param id history entry ID
     * @return optional ExecutionHistoryDto
     */
    Optional<ExecutionHistoryDto> getHistoryById(String id);
}
