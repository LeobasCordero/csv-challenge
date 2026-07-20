package com.challenge.csv.features.aiassistant.service;

import com.challenge.csv.features.aiassistant.dto.AiQueryRequest;
import com.challenge.csv.features.aiassistant.dto.AiQueryResponse;

/**
 * Interface for AI Assistant natural language processing and database statistics Q&A.
 */
public interface AiAssistantService {

    /**
     * Processes a user query and returns structured answers in requested language.
     *
     * @param request user query request
     * @return AiQueryResponse containing answer, confidence score, and follow-ups
     */
    AiQueryResponse processQuery(AiQueryRequest request);
}
