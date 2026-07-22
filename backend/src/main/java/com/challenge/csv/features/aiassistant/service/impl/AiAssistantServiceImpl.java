package com.challenge.csv.features.aiassistant.service.impl;

import com.challenge.csv.features.aiassistant.agent.AiAgent;
import com.challenge.csv.features.aiassistant.dto.AiQueryRequest;
import com.challenge.csv.features.aiassistant.dto.AiQueryResponse;
import com.challenge.csv.features.aiassistant.dto.DataAnalystResponseDto;
import com.challenge.csv.features.aiassistant.model.LanguageEnum;
import com.challenge.csv.features.aiassistant.service.AiAssistantInterface;
import com.challenge.csv.features.aiassistant.service.AiAssistantService;
import com.challenge.csv.features.aiassistant.service.DpoLoggerService;
import com.challenge.csv.features.aiassistant.config.LangchainAssistantContainer;
import com.challenge.csv.features.aiassistant.dto.AiAgentOutput;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service orchestrator delegating analytical queries to specialized AI agents and recording DPO dataset pairs.
 */
@Service
public class AiAssistantServiceImpl implements AiAssistantService, AiAssistantInterface {

    private static final Logger log = LoggerFactory.getLogger(AiAssistantServiceImpl.class);

    private final List<AiAgent> agents;
    private final DpoLoggerService dpoLoggerService;
    private final LangchainAssistantContainer langchainContainer;

    public AiAssistantServiceImpl(List<AiAgent> agents, DpoLoggerService dpoLoggerService) {
        this(agents, dpoLoggerService, new LangchainAssistantContainer(null));
    }

    @Autowired
    public AiAssistantServiceImpl(List<AiAgent> agents, DpoLoggerService dpoLoggerService, LangchainAssistantContainer langchainContainer) {
        this.agents = agents;
        this.dpoLoggerService = dpoLoggerService;
        this.langchainContainer = langchainContainer;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public AiQueryResponse generateResponse(AiQueryRequest request) {
        return processQuery(request);
    }

    @Override
    public AiQueryResponse processQuery(AiQueryRequest request) {
        String rawPrompt = request.getPrompt();
        String prompt = sanitizePromptInput(rawPrompt);

        LanguageEnum lang = (request.getLanguage() != null) ? request.getLanguage() : LanguageEnum.EN;
        boolean isSpanish = lang == LanguageEnum.ES || prompt.toLowerCase().contains("cuál") || prompt.toLowerCase().contains("estrat") || prompt.toLowerCase().contains("cuanto") || prompt.toLowerCase().contains("nombre") || prompt.toLowerCase().contains("sueldo") || prompt.toLowerCase().contains("promedio");

        String lowerPrompt = prompt.toLowerCase();

        // 1. Try LangChain4j Gemini Tool Calling if active
        if (langchainContainer.isActive()) {
            log.info("Processing query via LangChain4j Gemini Agent: {}", prompt);
            try {
                AiAgentOutput output = langchainContainer.getAssistant().chat(prompt);

                String answer = output.getAnswer();
                String queryCategory = (output.getQueryCategory() != null) ? output.getQueryCategory() : "GENERAL";
                Double numericResult = output.getNumericResult();
                List<String> suggestions = output.getSuggestedQueries();

                String rejected = isSpanish
                        ? "El sistema procesa datos en la base de datos PostgreSQL."
                        : "The processing system stores data in PostgreSQL database tables.";

                dpoLoggerService.logDpoPair(prompt, answer, rejected);

                return new AiQueryResponse(
                        "Senior Data Analyst / Analista de Datos",
                        queryCategory,
                        numericResult,
                        answer,
                        0.98,
                        suggestions,
                        LocalDateTime.now()
                );
            } catch (Exception e) {
                log.error("LangChain4j processing failed, falling back to legacy agents", e);
            }
        }

        // 2. Fallback to Legacy Agents (Pattern Matching)
        AiAgent selectedAgent = agents.stream()
                .filter(agent -> agent.supports(prompt, lowerPrompt))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No specialized AI agent available for query processing"));

        log.debug("Delegating query processing to specialized agent: {}", selectedAgent.getClass().getSimpleName());
        DataAnalystResponseDto details = selectedAgent.process(prompt, lang, isSpanish);

        String rejected = isSpanish
                ? "El sistema procesa datos en la base de datos PostgreSQL."
                : "The processing system stores data in PostgreSQL database tables.";

        dpoLoggerService.logDpoPair(prompt, details.getAnswer(), rejected);

        return new AiQueryResponse(
                details.getRole(),
                details.getQueryCategory(),
                details.getNumericResult(),
                details.getAnswer(),
                details.getConfidenceScore(),
                details.getSuggestedQueries(),
                details.getTimestamp()
        );
    }

    private String sanitizePromptInput(String input) {
        if (input == null) {
            return "";
        }
        String trimmed = input.trim();
        if (trimmed.length() > 500) {
            trimmed = trimmed.substring(0, 500);
        }
        return trimmed.replaceAll("[\\r\\n\\t\\u0000-\\u001F]", " ");
    }
}
