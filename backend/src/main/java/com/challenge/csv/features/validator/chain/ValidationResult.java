package com.challenge.csv.features.validator.chain;

/**
 * Result record containing row validation status and reason if invalid.
 */
public record ValidationResult(
        boolean valid,
        String reason
) {
    public static ValidationResult valid() {
        return new ValidationResult(true, null);
    }

    public static ValidationResult invalid(String reason) {
        return new ValidationResult(false, reason);
    }
}
