package com.challenge.csv.features.aiassistant.agent;

import com.challenge.csv.features.aiassistant.dto.DataAnalystResponseDto;
import com.challenge.csv.features.aiassistant.model.LanguageEnum;

/**
 * Interface defining a specialized AI Agent component for analytical query processing.
 */
public interface AiAgent {

    /**
     * Determines if this agent supports processing the given user query.
     *
     * @param prompt      the raw user prompt string
     * @param lowerPrompt the lowercased prompt string
     * @return true if this agent can process the query, false otherwise
     */
    boolean supports(String prompt, String lowerPrompt);

    /**
     * Returns the query category identifier for this agent.
     *
     * @return category identifier string
     */
    String getCategoryName();

    /**
     * Processes the user query and produces a structured Data Analyst response DTO.
     *
     * @param prompt    the raw prompt string
     * @param lang      the language enum
     * @param isSpanish true if request is in Spanish, false for English
     * @return populated DataAnalystResponseDto
     */
    DataAnalystResponseDto process(String prompt, LanguageEnum lang, boolean isSpanish);
}
