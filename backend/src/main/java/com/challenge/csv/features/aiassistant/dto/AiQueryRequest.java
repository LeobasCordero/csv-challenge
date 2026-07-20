package com.challenge.csv.features.aiassistant.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Data Transfer Object for AI Assistant natural language database queries.
 */
public class AiQueryRequest {

    @NotBlank(message = "Prompt must not be blank")
    private String prompt;

    private String language = "EN";

    public AiQueryRequest() {
    }

    public AiQueryRequest(String prompt, String language) {
        this.prompt = prompt;
        this.language = language;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
}
