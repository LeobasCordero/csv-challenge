package com.challenge.csv.features.validator.chain;

import com.challenge.csv.features.common.constants.MessageConstants;

/**
 * Concrete handler verifying expected column count (15 columns).
 */
public class FieldCountValidator extends ValidationHandler {

    private static final int EXPECTED_COLUMN_COUNT = 15;

    @Override
    public ValidationResult validate(String rawLine, String[] tokens) {
        if (tokens == null || tokens.length != EXPECTED_COLUMN_COUNT) {
            int count = (tokens == null) ? 0 : tokens.length;
            return ValidationResult.invalid(String.format(MessageConstants.INVALID_COLUMN_COUNT, EXPECTED_COLUMN_COUNT, count));
        }
        return checkNext(rawLine, tokens);
    }
}
