package com.challenge.csv.features.aiassistant.model;

/**
 * Supported natural languages for AI Assistant queries.
 */
public enum LanguageEnum {
    EN,
    ES;

    /**
     * Parses string input to LanguageEnum with fallback to EN.
     *
     * @param val language string
     * @return resolved LanguageEnum
     */
    public static LanguageEnum fromString(String val) {
        if (val == null || val.isBlank()) {
            return EN;
        }
        try {
            return LanguageEnum.valueOf(val.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return EN;
        }
    }
}
