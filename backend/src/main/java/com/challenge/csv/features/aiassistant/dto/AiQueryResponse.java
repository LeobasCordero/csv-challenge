package com.challenge.csv.features.aiassistant.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Data Transfer Object for responding to AI Assistant queries with Data Analyst details.
 */
public class AiQueryResponse {

    private String role = "Senior Data Analyst / Analista de Datos";
    private String queryCategory = "GENERAL";
    private Double numericResult;
    private String answer;
    private double confidenceScore;
    private List<String> suggestedQueries;
    private LocalDateTime timestamp;
    private DataAnalystResponseDto dataAnalystDetails;

    public AiQueryResponse() {
    }

    public AiQueryResponse(String answer, double confidenceScore, List<String> suggestedQueries, LocalDateTime timestamp) {
        this.answer = answer;
        this.confidenceScore = confidenceScore;
        this.suggestedQueries = suggestedQueries;
        this.timestamp = timestamp;
        this.dataAnalystDetails = new DataAnalystResponseDto(role, queryCategory, null, answer, confidenceScore, suggestedQueries, timestamp);
    }

    public AiQueryResponse(String role, String queryCategory, Double numericResult, String answer, double confidenceScore, List<String> suggestedQueries, LocalDateTime timestamp) {
        this.role = role;
        this.queryCategory = queryCategory;
        this.numericResult = numericResult;
        this.answer = answer;
        this.confidenceScore = confidenceScore;
        this.suggestedQueries = suggestedQueries;
        this.timestamp = timestamp;
        this.dataAnalystDetails = new DataAnalystResponseDto(role, queryCategory, numericResult, answer, confidenceScore, suggestedQueries, timestamp);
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

    public DataAnalystResponseDto getDataAnalystDetails() {
        return dataAnalystDetails;
    }

    public void setDataAnalystDetails(DataAnalystResponseDto dataAnalystDetails) {
        this.dataAnalystDetails = dataAnalystDetails;
    }
}
