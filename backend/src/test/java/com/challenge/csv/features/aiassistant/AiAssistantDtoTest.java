package com.challenge.csv.features.aiassistant;

import com.challenge.csv.features.aiassistant.dto.AiQueryRequest;
import com.challenge.csv.features.aiassistant.dto.AiQueryResponse;
import com.challenge.csv.features.aiassistant.model.LanguageEnum;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AiAssistantDtoTest {

    @Test
    void testAiQueryRequest() {
        AiQueryRequest request = new AiQueryRequest();
        request.setPrompt("Prompt");
        request.setLanguage(LanguageEnum.ES);

        assertEquals("Prompt", request.getPrompt());
        assertEquals(LanguageEnum.ES, request.getLanguage());

        AiQueryRequest request2 = new AiQueryRequest("Prompt", "ES");
        assertEquals(LanguageEnum.ES, request2.getLanguage());

        assertEquals(LanguageEnum.EN, LanguageEnum.fromString("INVALID"));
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
