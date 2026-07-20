package com.challenge.csv.features.aiassistant;

import com.challenge.csv.features.aiassistant.dto.AiQueryRequest;
import com.challenge.csv.features.aiassistant.dto.AiQueryResponse;
import com.challenge.csv.features.aiassistant.dto.DataAnalystResponseDto;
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
    void testDataAnalystResponseDto() {
        LocalDateTime now = LocalDateTime.now();
        DataAnalystResponseDto dto = new DataAnalystResponseDto("Role", "CATEGORY", 100.0, "Answer", 0.98, List.of("q1"), now);

        assertEquals("Role", dto.getRole());
        assertEquals("CATEGORY", dto.getQueryCategory());
        assertEquals(100.0, dto.getNumericResult());
        assertEquals("Answer", dto.getAnswer());
        assertEquals(0.98, dto.getConfidenceScore());
        assertEquals("q1", dto.getSuggestedQueries().get(0));
        assertEquals(now, dto.getTimestamp());
    }

    @Test
    void testAiQueryResponseWithAnalystDetails() {
        LocalDateTime now = LocalDateTime.now();
        AiQueryResponse response = new AiQueryResponse("Senior Data Analyst", "RECORD_FILTER", 42.0, "Ans", 0.98, List.of("s1"), now);

        assertEquals("Senior Data Analyst", response.getRole());
        assertEquals("RECORD_FILTER", response.getQueryCategory());
        assertEquals(42.0, response.getNumericResult());
        assertNotNull(response.getDataAnalystDetails());
    }
}
