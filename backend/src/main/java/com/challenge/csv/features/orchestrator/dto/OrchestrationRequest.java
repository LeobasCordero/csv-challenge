package com.challenge.csv.features.orchestrator.dto;

import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Data Transfer Object for triggering a strategy orchestration execution job.
 * Supports both standard and alias field names (strategy/strategyName, fileName/targetFileName).
 */
public class OrchestrationRequest {

    @NotBlank(message = "File name must not be blank")
    @JsonAlias({"targetFileName", "file_name", "fileName"})
    private String fileName;

    @NotNull(message = "Strategy must not be null")
    @JsonAlias({"strategyName", "strategy_name", "strategy"})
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

    @JsonProperty("targetFileName")
    public void setTargetFileName(String targetFileName) {
        if (targetFileName != null && !targetFileName.isBlank()) {
            this.fileName = targetFileName;
        }
    }

    public StrategyEnum getStrategy() {
        return strategy;
    }

    public void setStrategy(StrategyEnum strategy) {
        this.strategy = strategy;
    }

    @JsonProperty("strategyName")
    public void setStrategyName(String strategyName) {
        if (strategyName != null && !strategyName.isBlank()) {
            try {
                this.strategy = StrategyEnum.valueOf(strategyName.toUpperCase());
            } catch (Exception ignored) {
            }
        }
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }
}
