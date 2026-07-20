package com.challenge.csv.features.validator.chain;

import com.challenge.csv.features.common.constants.MessageConstants;

import java.util.UUID;

/**
 * Concrete handler verifying field data types (UUID format, numeric age, numeric account balance).
 */
public class DataTypeValidator extends ValidationHandler {

    @Override
    public ValidationResult validate(String rawLine, String[] tokens) {
        // Validate UUID ID (index 0)
        try {
            UUID.fromString(tokens[0].trim());
        } catch (IllegalArgumentException e) {
            return ValidationResult.invalid(String.format(MessageConstants.INVALID_UUID_FORMAT, tokens[0]));
        }

        // Validate Integer Age (index 6)
        try {
            int age = Integer.parseInt(tokens[6].trim());
            if (age < 0 || age > 150) {
                return ValidationResult.invalid(String.format(MessageConstants.AGE_OUT_OF_RANGE, age));
            }
        } catch (NumberFormatException e) {
            return ValidationResult.invalid(String.format(MessageConstants.INVALID_AGE_FORMAT, tokens[6]));
        }

        // Validate Double Account Balance (index 12)
        try {
            Double.parseDouble(tokens[12].trim());
        } catch (NumberFormatException e) {
            return ValidationResult.invalid(String.format(MessageConstants.INVALID_BALANCE_FORMAT, tokens[12]));
        }

        return checkNext(rawLine, tokens);
    }
}
