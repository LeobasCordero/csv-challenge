package com.challenge.csv.features.aiassistant.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Data Transfer Object for responding to AI Assistant queries.
 */
public class AiQueryResponse {

    private String answer;
    private double confidenceScore;
    private List<String> suggestedQueries;
    private LocalDateTime timestamp;

    public AiQueryResponse() {
    }

    public AiQueryResponse(String answer, double confidenceScore, List<String> suggestedQueries, LocalDateTime timestamp) {
        this.answer = answer;
        this.confidenceScore = confidenceScore;
        this.suggestedQueries = suggestedQueries;
        this.timestamp = timestamp;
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
