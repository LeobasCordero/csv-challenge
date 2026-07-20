package com.challenge.csv.features.orchestrator.dto;

import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Data Transfer Object for triggering a strategy orchestration execution job.
 */
public class OrchestrationRequest {

    @NotBlank(message = "File name must not be blank")
    private String fileName;

    @NotNull(message = "Strategy must not be null")
    private StrategyEnum strategy;

    private int batchSize = 5000;

    public OrchestrationRequest() {
    }

    public OrchestrationRequest(String fileName, StrategyEnum strategy, int batchSize) {
        this.fileName = fileName;
        this.strategy = strategy;
        this.batchSize = batchSize;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public StrategyEnum getStrategy() {
        return strategy;
    }

    public void setStrategy(StrategyEnum strategy) {
        this.strategy = strategy;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }
}
