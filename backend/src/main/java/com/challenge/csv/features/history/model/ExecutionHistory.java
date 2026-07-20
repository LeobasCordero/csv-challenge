package com.challenge.csv.features.history.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * JPA Entity mapping execution history records in PostgreSQL.
 */
@Entity
@Table(name = "execution_history")
public class ExecutionHistory {

    @Id
    @Column(name = "id", nullable = false, length = 64)
    private String id;

    @Column(name = "strategy_name", nullable = false, length = 50)
    private String strategyName;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "total_records")
    private Long totalRecords;

    @Column(name = "success_count")
    private Long successCount;

    @Column(name = "failed_count")
    private Long failedCount;

    @Column(name = "duration_ms", nullable = false)
    private Long durationMs;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "executed_at", nullable = false)
    private LocalDateTime executedAt;

    public ExecutionHistory() {
    }

    public ExecutionHistory(String id, String strategyName, String fileName, Long totalRecords, Long successCount, Long failedCount, Long durationMs, String status, LocalDateTime executedAt) {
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
