package com.challenge.csv.features.validator.chain;

import com.challenge.csv.features.common.constants.MessageConstants;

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
            return ValidationResult.invalid(MessageConstants.EMPTY_USERNAME);
        }

        String email = tokens[5].trim();
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return ValidationResult.invalid(String.format(MessageConstants.INVALID_EMAIL_FORMAT, email));
        }

        String taxId = tokens[11].trim();
        if (taxId.isEmpty()) {
            return ValidationResult.invalid(MessageConstants.EMPTY_TAX_ID);
        }

        return checkNext(rawLine, tokens);
    }
}
