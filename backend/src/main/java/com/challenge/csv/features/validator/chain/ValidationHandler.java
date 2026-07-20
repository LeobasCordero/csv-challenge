package com.challenge.csv.features.validator.chain;

/**
 * Abstract base handler in the Chain of Responsibility validation pipeline.
 */
public abstract class ValidationHandler {

    protected ValidationHandler nextHandler;

    public ValidationHandler linkWith(ValidationHandler next) {
        this.nextHandler = next;
        return next;
    }

    /**
     * Validates a raw line of record data.
     *
     * @param rawLine comma-separated row string
     * @param tokens parsed row tokens
     * @return validation result
     */
    public abstract ValidationResult validate(String rawLine, String[] tokens);

    protected ValidationResult checkNext(String rawLine, String[] tokens) {
        if (nextHandler == null) {
            return ValidationResult.valid();
        }
        return nextHandler.validate(rawLine, tokens);
    }
}
