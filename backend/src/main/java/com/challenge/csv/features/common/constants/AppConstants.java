package com.challenge.csv.features.common.constants;

/**
 * System-wide constants.
 */
public final class AppConstants {

    public static final String DEFAULT_TEMP_DIR = ".temp_storage";
    public static final String DEFAULT_LOG_DIR = ".temp_storage/logs";
    public static final String CSV_EXTENSION = ".csv";
    public static final String TXT_EXTENSION = ".txt";

    public static final int DEFAULT_BATCH_SIZE = 10000;
    public static final int MIN_FILE_SIZE_MB = 1024;

    public static final String DATE_FORMAT_PATTERN = "yyyyMMdd_HHmm";
    public static final String CORRUPT_RAW_STREAM_DATA = "CORRUPT_RAW_STREAM_DATA_STRING_WITHOUT_DELIMITERS";

    private AppConstants() {
        // Private constructor for utility class
    }
}
