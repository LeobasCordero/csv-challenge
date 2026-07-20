package com.challenge.csv.features.aiassistant.service;

/**
 * Interface for writing Direct Preference Optimization (DPO) training data log entries.
 */
public interface DpoLoggerService {

    /**
     * Appends a prompt, chosen response, and rejected response entry to the DPO dataset JSONL file.
     *
     * @param prompt user prompt
     * @param chosen preferred answer
     * @param rejected non-preferred baseline answer
     */
    void logDpoPair(String prompt, String chosen, String rejected);
}
