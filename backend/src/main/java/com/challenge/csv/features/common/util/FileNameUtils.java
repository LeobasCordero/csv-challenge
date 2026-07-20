package com.challenge.csv.features.common.util;

/**
 * Utility helper class for file name formatting and extension manipulation.
 */
public final class FileNameUtils {

    private FileNameUtils() {
        // Private constructor for utility class
    }

    /**
     * Generates a standard dataset file name using format: prefix_STATUS_timestamp.ext
     *
     * @param prefix base file prefix or name
     * @param status status tag (IN_PROGRESS, COMPLETED, CANCELLED, FAILED, DEDUPLICATED)
     * @param timestamp formatted date time string
     * @param extension file extension (csv, txt)
     * @return formatted file name string
     */
    public static String generateFileName(String prefix, String status, String timestamp, String extension) {
        String ext = extension.startsWith(".") ? extension.substring(1) : extension;
        return String.format("%s_%s_%s.%s", prefix, status, timestamp, ext);
    }

    public static String generateFileName(String prefix, com.challenge.csv.features.common.model.FileStatus status, String timestamp, String extension) {
        return generateFileName(prefix, status.name(), timestamp, extension);
    }

    /**
     * Extracts file extension from file name.
     *
     * @param fileName file name string
     * @return extension without leading dot, default 'csv'
     */
    public static String getExtension(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "csv";
        }
        int dotIndex = fileName.lastIndexOf('.');
        return (dotIndex == -1) ? "csv" : fileName.substring(dotIndex + 1);
    }

    /**
     * Strips extension from file name.
     *
     * @param fileName file name string
     * @return base file name without extension
     */
    public static String removeExtension(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "";
        }
        int dotIndex = fileName.lastIndexOf('.');
        return (dotIndex == -1) ? fileName : fileName.substring(0, dotIndex);
    }
}
