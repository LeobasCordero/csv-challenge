package com.challenge.csv.features.history.service.impl;

import com.challenge.csv.features.history.dto.ExecutionHistoryDto;
import com.challenge.csv.features.history.model.ExecutionHistory;
import com.challenge.csv.features.history.repository.ExecutionHistoryRepository;
import com.challenge.csv.features.history.service.HistoryService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service implementation for persisting and querying execution history entries in PostgreSQL.
 */
@Service
public class HistoryServiceImpl implements HistoryService {

    private final ExecutionHistoryRepository repository;

    public HistoryServiceImpl(ExecutionHistoryRepository repository) {
        this.repository = repository;
    }

    @Override
    public ExecutionHistoryDto recordExecution(ExecutionHistoryDto dto) {
        if (dto.getExecutedAt() == null) {
            dto.setExecutedAt(LocalDateTime.now());
        }
        if (dto.getId() == null || dto.getId().isBlank()) {
            dto.setId(UUID.randomUUID().toString());
        }
        ExecutionHistory entity = mapToEntity(dto);
        ExecutionHistory saved = repository.save(entity);
        return mapToDto(saved);
    }

    @Override
    public List<ExecutionHistoryDto> getAllHistory() {
        return repository.findAllByOrderByExecutedAtDesc().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ExecutionHistoryDto> getHistoryByStrategy(String strategyName) {
        return repository.findByStrategyNameOrderByExecutedAtDesc(strategyName).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<ExecutionHistoryDto> getHistoryById(String id) {
        return repository.findById(id).map(this::mapToDto);
    }

    private ExecutionHistory mapToEntity(ExecutionHistoryDto dto) {
        return new ExecutionHistory(
                dto.getId(),
                dto.getStrategyName(),
                dto.getFileName(),
                dto.getTotalRecords(),
                dto.getSuccessCount(),
                dto.getFailedCount(),
                dto.getDurationMs(),
                dto.getStatus(),
                dto.getExecutedAt()
        );
    }

    private ExecutionHistoryDto mapToDto(ExecutionHistory entity) {
        return new ExecutionHistoryDto(
                entity.getId(),
                entity.getStrategyName(),
                entity.getFileName(),
                entity.getTotalRecords(),
                entity.getSuccessCount(),
                entity.getFailedCount(),
                entity.getDurationMs(),
                entity.getStatus(),
                entity.getExecutedAt()
        );
    }
}
