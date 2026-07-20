package com.challenge.csv.features.orchestrator.dto;

import com.challenge.csv.features.jobcontrol.model.JobStatus;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for responding to strategy orchestration job requests.
 */
public class OrchestrationResponse {

    private String jobId;
    private StrategyEnum strategy;
    private JobStatus status;
    private String message;
    private LocalDateTime startTime;

    public OrchestrationResponse() {
    }

    public OrchestrationResponse(String jobId, StrategyEnum strategy, JobStatus status, String message, LocalDateTime startTime) {
        this.jobId = jobId;
        this.strategy = strategy;
        this.status = status;
        this.message = message;
        this.startTime = startTime;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public StrategyEnum getStrategy() {
        return strategy;
    }

    public void setStrategy(StrategyEnum strategy) {
        this.strategy = strategy;
    }

    public JobStatus getStatus() {
        return status;
    }

    public void setStatus(JobStatus status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
}
