package com.challenge.csv.features.validator.service;

import com.challenge.csv.features.validator.chain.ValidationResult;

/**
 * Service contract for stream validation execution.
 */
public interface ValidationService {

    /**
     * Validates a single record row using the Chain of Responsibility pipeline.
     *
     * @param rawLine row string
     * @return validation result
     */
    ValidationResult validateRow(String rawLine);
}
