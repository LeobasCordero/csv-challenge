package com.challenge.csv.features.aiassistant.config;

import com.challenge.csv.features.aiassistant.agent.AiAgent;
import com.challenge.csv.features.aiassistant.agent.LangchainAssistant;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.service.AiServices;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Spring configuration class for setting up LangChain4j and Google Gemini.
 */
@Configuration
public class LangchainConfig {

    private static final Logger log = LoggerFactory.getLogger(LangchainConfig.class);

    @Bean
    public LangchainAssistantContainer langchainAssistantContainer(
            @Value("${langchain4j.google-ai.gemini.api-key:}") String apiKey,
            @Value("${langchain4j.google-ai.gemini.model-name:gemini-1.5-flash}") String modelName,
            List<AiAgent> agents) {

        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.warn("GEMINI_API_KEY is not defined. LangChain4j Gemini AI Assistant will be disabled (falling back to legacy agents).");
            return new LangchainAssistantContainer(null);
        }

        log.info("Initializing LangChain4j Gemini AI Assistant using model: {}", modelName);
        try {
            ChatLanguageModel model = GoogleAiGeminiChatModel.builder()
                    .apiKey(apiKey)
                    .modelName(modelName)
                    .build();

            LangchainAssistant assistant = AiServices.builder(LangchainAssistant.class)
                    .chatLanguageModel(model)
                    .tools(agents)
                    .build();

            return new LangchainAssistantContainer(assistant);
        } catch (Exception e) {
            log.error("Failed to build LangChain4j Gemini Assistant. Falling back to legacy agents.", e);
            return new LangchainAssistantContainer(null);
        }
    }
}
