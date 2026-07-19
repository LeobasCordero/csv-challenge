package com.challenge.csv.features.common.constants;

/**
 * Error message constants for exceptions.
 */
public final class ErrorMessageConstants {

    public static final String FILE_NOT_FOUND = "Target dataset file not found.";
    public static final String INVALID_FILE_FORMAT = "Invalid file format. Only CSV and TXT are supported.";
    public static final String JOB_ALREADY_ACTIVE = "A processing or generation job is already active.";
    public static final String INVALID_STRATEGY = "The selected processing strategy is invalid.";
    public static final String FILE_READ_ERROR = "An error occurred while reading the file stream.";
    public static final String DATABASE_WRITE_ERROR = "An error occurred during database batch ingestion.";
    public static final String INTERNAL_SERVER_ERROR = "An unexpected internal server error occurred.";

    private ErrorMessageConstants() {
        // Private constructor for utility class
    }
}
