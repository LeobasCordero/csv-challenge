package com.challenge.csv.features.history.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object representing execution history metrics.
 */
public class ExecutionHistoryDto {

    private String id;
    private String strategyName;
    private String fileName;
    private Long totalRecords;
    private Long successCount;
    private Long failedCount;
    private Long durationMs;
    private String status;
    private LocalDateTime executedAt;

    public ExecutionHistoryDto() {
    }

    public ExecutionHistoryDto(String id, String strategyName, String fileName, Long totalRecords, Long successCount, Long failedCount, Long durationMs, String status, LocalDateTime executedAt) {
        this.id = id;
        this.strategyName = strategyName;
        this.fileName = fileName;
        this.totalRecords = totalRecords;
        this.successCount = successCount;
        this.failedCount = failedCount;
        this.durationMs = durationMs;
        this.status = status;
        this.executedAt = executedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStrategyName() {
        return strategyName;
    }

    public void setStrategyName(String strategyName) {
        this.strategyName = strategyName;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Long getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(Long totalRecords) {
        this.totalRecords = totalRecords;
    }

    public Long getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(Long successCount) {
        this.successCount = successCount;
    }

    public Long getFailedCount() {
        return failedCount;
    }

    public void setFailedCount(Long failedCount) {
        this.failedCount = failedCount;
    }

    public Long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(Long durationMs) {
        this.durationMs = durationMs;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getExecutedAt() {
        return executedAt;
    }

    public void setExecutedAt(LocalDateTime executedAt) {
        this.executedAt = executedAt;
    }
}
