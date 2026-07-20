package com.challenge.csv.features.aiassistant.dto;

import com.challenge.csv.features.aiassistant.model.LanguageEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for AI Assistant natural language database queries with prompt size limits.
 */
public class AiQueryRequest {

    @NotBlank(message = "Prompt must not be blank")
    @Size(max = 500, message = "Prompt length must not exceed 500 characters")
    private String prompt;

    private LanguageEnum language = LanguageEnum.EN;

    public AiQueryRequest() {
    }

    public AiQueryRequest(String prompt, LanguageEnum language) {
        this.prompt = prompt;
        this.language = language;
    }

    public AiQueryRequest(String prompt, String languageStr) {
        this.prompt = prompt;
        this.language = LanguageEnum.fromString(languageStr);
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public LanguageEnum getLanguage() {
        return language;
    }

    public void setLanguage(LanguageEnum language) {
        this.language = language;
    }
}
