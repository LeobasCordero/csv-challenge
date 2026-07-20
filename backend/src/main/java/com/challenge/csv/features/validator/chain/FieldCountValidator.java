package com.challenge.csv.features.validator.chain;

/**
 * Concrete handler verifying expected column count (15 columns).
 */
public class FieldCountValidator extends ValidationHandler {

    private static final int EXPECTED_COLUMN_COUNT = 15;

    @Override
    public ValidationResult validate(String rawLine, String[] tokens) {
        if (tokens == null || tokens.length != EXPECTED_COLUMN_COUNT) {
            int count = (tokens == null) ? 0 : tokens.length;
            return ValidationResult.invalid("Invalid column count: expected " + EXPECTED_COLUMN_COUNT + ", got " + count);
        }
        return checkNext(rawLine, tokens);
    }
}
