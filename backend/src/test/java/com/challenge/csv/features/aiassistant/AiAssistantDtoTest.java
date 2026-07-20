package com.challenge.csv.features.aiassistant;

import com.challenge.csv.features.aiassistant.dto.AiQueryRequest;
import com.challenge.csv.features.aiassistant.dto.AiQueryResponse;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AiAssistantDtoTest {

    @Test
    void testAiQueryRequest() {
        AiQueryRequest request = new AiQueryRequest();
        request.setPrompt("Prompt");
        request.setLanguage("ES");

        assertEquals("Prompt", request.getPrompt());
        assertEquals("ES", request.getLanguage());
    }

    @Test
    void testAiQueryResponse() {
        LocalDateTime now = LocalDateTime.now();
        AiQueryResponse response = new AiQueryResponse("Ans", 0.9, List.of("s1"), now);
        response.setAnswer("Ans2");
        response.setConfidenceScore(0.95);
        response.setSuggestedQueries(List.of("s2"));
        response.setTimestamp(now);

        assertEquals("Ans2", response.getAnswer());
        assertEquals(0.95, response.getConfidenceScore());
        assertEquals("s2", response.getSuggestedQueries().get(0));
        assertEquals(now, response.getTimestamp());
    }
}
