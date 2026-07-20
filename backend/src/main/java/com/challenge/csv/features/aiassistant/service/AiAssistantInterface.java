package com.challenge.csv.features.aiassistant.service;

import com.challenge.csv.features.aiassistant.dto.AiQueryRequest;
import com.challenge.csv.features.aiassistant.dto.AiQueryResponse;

/**
 * Interface contract for AI provider adapters (Spring AI, LLM ChatClient, or Database AI Engines).
 */
public interface AiAssistantInterface {

    /**
     * Determines whether this AI provider engine is available/enabled.
     *
     * @return true if active
     */
    boolean isAvailable();

    /**
     * Generates a structured response for a natural language prompt.
     *
     * @param request query request
     * @return AiQueryResponse
     */
    AiQueryResponse generateResponse(AiQueryRequest request);
}
