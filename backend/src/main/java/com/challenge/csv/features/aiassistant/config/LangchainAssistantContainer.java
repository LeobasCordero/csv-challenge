package com.challenge.csv.features.aiassistant.config;

import com.challenge.csv.features.aiassistant.agent.LangchainAssistant;

/**
 * Container class that holds an active instance of LangchainAssistant.
 * Used to conditionally disable the LLM service if no API key is provided, without causing dependency injection errors.
 */
public class LangchainAssistantContainer {

    private final LangchainAssistant assistant;

    public LangchainAssistantContainer(LangchainAssistant assistant) {
        this.assistant = assistant;
    }

    /**
     * Checks if the Langchain assistant is configured and active.
     *
     * @return true if assistant is active, false if legacy fallback should be used.
     */
    public boolean isActive() {
        return assistant != null;
    }

    /**
     * Gets the Langchain assistant instance.
     *
     * @return the assistant, or null if inactive.
     */
    public LangchainAssistant getAssistant() {
        return assistant;
    }
}
