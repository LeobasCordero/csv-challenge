package com.challenge.csv.features.validator.chain;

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
            return ValidationResult.invalid("Invalid UUID format for ID: " + tokens[0]);
        }

        // Validate Integer Age (index 6)
        try {
            int age = Integer.parseInt(tokens[6].trim());
            if (age < 0 || age > 150) {
                return ValidationResult.invalid("Age out of valid range (0-150): " + age);
            }
        } catch (NumberFormatException e) {
            return ValidationResult.invalid("Invalid numeric format for age: " + tokens[6]);
        }

        // Validate Double Account Balance (index 12)
        try {
            Double.parseDouble(tokens[12].trim());
        } catch (NumberFormatException e) {
            return ValidationResult.invalid("Invalid numeric format for account balance: " + tokens[12]);
        }

        return checkNext(rawLine, tokens);
    }
}
