package com.challenge.csv.features.common.util;

import java.time.Instant;
import java.util.UUID;

/**
 * Utility for parsing and sanitizing CSV dataset rows prior to database ingestion.
 * Ensures data types (integer age, numeric balance, timestamp created_at) are strictly valid
 * for PostgreSQL COPY and batch INSERT operations.
 */
public final class CsvSanitizerUtils {

    private CsvSanitizerUtils() {
    }

    /**
     * Sanitizes raw CSV line so that PostgreSQL COPY or JDBC batch insert does not fail on invalid data types.
     *
     * @param line raw CSV line
     * @return sanitized CSV line or null if line is empty/unparseable
     */
    public static String sanitizeRowForPostgres(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }

        String[] tokens = line.split(",", -1);
        if (tokens.length < 15) {
            // Reconstruct minimal 15-token array if missing fields
            String[] padded = new String[15];
            System.arraycopy(tokens, 0, padded, 0, Math.min(tokens.length, 15));
            for (int i = tokens.length; i < 15; i++) {
                padded[i] = "";
            }
            tokens = padded;
        }

        String id = (tokens[0] != null && !tokens[0].isBlank()) ? tokens[0].trim() : UUID.randomUUID().toString();
        String username = sanitizeString(tokens[1], "user_" + id.substring(0, Math.min(8, id.length())));
        String firstName = sanitizeString(tokens[2], "User");
        String fatherLastName = sanitizeString(tokens[3], "Doe");
        String motherLastName = sanitizeString(tokens[4], "Smith");
        String email = sanitizeString(tokens[5], username + "@example.com");

        String ageStr = sanitizeInteger(tokens[6], "30");
        String gender = sanitizeString(tokens[7], "UNKNOWN");
        String phone = sanitizeString(tokens[8], "+10000000000");
        String country = sanitizeString(tokens[9], "US");
        String city = sanitizeString(tokens[10], "City");
        String taxId = sanitizeString(tokens[11], "TAX000000");

        String balanceStr = sanitizeDouble(tokens[12], "0.00");
        String status = sanitizeString(tokens[13], "ACTIVE");
        String createdAt = sanitizeTimestamp(tokens[14]);

        return String.join(",",
                id, username, firstName, fatherLastName, motherLastName, email,
                ageStr, gender, phone, country, city, taxId,
                balanceStr, status, createdAt
        );
    }

    private static String sanitizeString(String val, String defaultVal) {
        if (val == null || val.isBlank()) {
            return defaultVal;
        }
        return val.trim().replace(",", " ");
    }

    private static String sanitizeInteger(String val, String defaultVal) {
        if (val == null || val.isBlank()) {
            return defaultVal;
        }
        try {
            int parsed = Integer.parseInt(val.trim());
            return String.valueOf(parsed);
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private static String sanitizeDouble(String val, String defaultVal) {
        if (val == null || val.isBlank()) {
            return defaultVal;
        }
        try {
            double parsed = Double.parseDouble(val.trim());
            return String.valueOf(parsed);
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private static String sanitizeTimestamp(String val) {
        if (val == null || val.isBlank()) {
            return Instant.now().toString();
        }
        String trimmed = val.trim();
        try {
            Instant.parse(trimmed);
            return trimmed;
        } catch (Exception e) {
            return Instant.now().toString();
        }
    }
}
