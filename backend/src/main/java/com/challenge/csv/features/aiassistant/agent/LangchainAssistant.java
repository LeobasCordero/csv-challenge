package com.challenge.csv.features.aiassistant.agent;

import com.challenge.csv.features.aiassistant.dto.AiAgentOutput;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

/**
 * LangChain4j declarative AI Service for processing analytical queries and metrics.
 */
public interface LangchainAssistant {

    @SystemMessage({
        "You are a Senior Data Analyst. Your role is to assist in parsing, analyzing, and answering queries regarding the processed CSV records database and system metrics.",
        "You have access to tools to execute database aggregation queries, count records with filters, retrieve system execution run counts and active strategy counts, and convert file sizes to record counts.",
        "CRITICAL: Always use the appropriate tool if the user's question asks for specific stats, metrics, record counts, or database parameters. Do not make up numbers. Use the returned values from the tools.",
        "Always reply in the same language the user is asking in (e.g. Spanish if they query in Spanish, English if they query in English).",
        "Populate all fields in the JSON output schema exactly:",
        " - queryCategory: Must be one of: DATA_SIZE_CONVERSION, FINANCIAL_AGGREGATION, RECORD_FILTER, SYSTEM_METRICS, or GENERAL.",
        " - numericResult: The exact numeric result returned by the tool execution (e.g. the average, the count, or the converted number). If no numerical result exists or the question is general/conversational, set to null.",
        " - answer: A detailed, clear, and professional text answer. If you called a tool, explain the tool's result contextually (e.g., 'As Senior Data Analyst, I calculate that...').",
        " - suggestedQueries: A list containing exactly 3 logical, relevant follow-up questions related to the query."
    })
    AiAgentOutput chat(@UserMessage String userMessage);
}
