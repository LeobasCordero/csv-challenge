package com.challenge.csv.features.common.constants;

/**
 * System response and log message string constants.
 */
public final class MessageConstants {

    public static final String DEDUPLICATION_STARTED_BG = "Deduplication started in background";
    public static final String DATASET_GENERATION_STARTED_BG = "Dataset generation started in background";
    public static final String JOB_CONTROL_PROCESSED = "PROCESSED";
    public static final String JOB_TRANSITION_FAILED = "Job ID %s cannot be transitioned using action: %s";

    public static final String INVALID_COLUMN_COUNT = "Invalid column count: expected %d, got %d";
    public static final String INVALID_UUID_FORMAT = "Invalid UUID format for ID: %s";
    public static final String AGE_OUT_OF_RANGE = "Age out of valid range (0-150): %d";
    public static final String INVALID_AGE_FORMAT = "Invalid numeric format for age: %s";
    public static final String INVALID_BALANCE_FORMAT = "Invalid numeric format for account balance: %s";
    public static final String EMPTY_USERNAME = "Username cannot be empty";
    public static final String INVALID_EMAIL_FORMAT = "Invalid email format: %s";
    public static final String EMPTY_TAX_ID = "Tax ID cannot be empty";

    public static final String FILE_NOT_FOUND = "File does not exist: %s";
    public static final String DPO_DATASET_LOG_ERROR = "Failed to append DPO dataset record: {}";

    private MessageConstants() {
        // Private constructor for utility class
    }
}
