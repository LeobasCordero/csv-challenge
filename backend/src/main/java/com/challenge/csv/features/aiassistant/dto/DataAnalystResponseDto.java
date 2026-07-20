package com.challenge.csv.features.aiassistant.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Data Transfer Object for Data Analyst AI Assistant structured response.
 */
public class DataAnalystResponseDto {

    private String role = "Senior Data Analyst / Analista de Datos";
    private String queryCategory;
    private Double numericResult;
    private String answer;
    private double confidenceScore;
    private List<String> suggestedQueries;
    private LocalDateTime timestamp;

    public DataAnalystResponseDto() {
    }

    public DataAnalystResponseDto(String role, String queryCategory, Double numericResult, String answer, double confidenceScore, List<String> suggestedQueries, LocalDateTime timestamp) {
        this.role = role;
        this.queryCategory = queryCategory;
        this.numericResult = numericResult;
        this.answer = answer;
        this.confidenceScore = confidenceScore;
        this.suggestedQueries = suggestedQueries;
        this.timestamp = timestamp;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getQueryCategory() {
        return queryCategory;
    }

    public void setQueryCategory(String queryCategory) {
        this.queryCategory = queryCategory;
    }

    public Double getNumericResult() {
        return numericResult;
    }

    public void setNumericResult(Double numericResult) {
        this.numericResult = numericResult;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public double getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public List<String> getSuggestedQueries() {
        return suggestedQueries;
    }

    public void setSuggestedQueries(List<String> suggestedQueries) {
        this.suggestedQueries = suggestedQueries;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
