package com.challenge.csv.features.validator.chain;

import java.util.regex.Pattern;

/**
 * Concrete handler verifying domain business constraints (email format, non-empty username/taxId).
 */
public class BusinessConstraintValidator extends ValidationHandler {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");

    @Override
    public ValidationResult validate(String rawLine, String[] tokens) {
        String username = tokens[1].trim();
        if (username.isEmpty()) {
            return ValidationResult.invalid("Username cannot be empty");
        }

        String email = tokens[5].trim();
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return ValidationResult.invalid("Invalid email format: " + email);
        }

        String taxId = tokens[11].trim();
        if (taxId.isEmpty()) {
            return ValidationResult.invalid("Tax ID cannot be empty");
        }

        return checkNext(rawLine, tokens);
    }
}
