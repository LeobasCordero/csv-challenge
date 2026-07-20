package com.challenge.csv.features.generator.util;

/**
 * Utility helper class for generator buffer size calculations.
 */
public final class GeneratorBufferUtils {

    private static final int MIN_BUFFER_BYTES = 8 * 1024;   // 8 KB
    private static final int MAX_BUFFER_BYTES = 64 * 1024;  // 64 KB

    private GeneratorBufferUtils() {
        // Private constructor for utility class
    }

    /**
     * Calculates dynamic write buffer size based on dataset target size in MB.
     *
     * @param targetSizeMb target size in megabytes
     * @return dynamic buffer size in bytes
     */
    public static int calculateDynamicBufferSize(int targetSizeMb) {
        int calculated = targetSizeMb * 1024;
        return Math.min(MAX_BUFFER_BYTES, Math.max(MIN_BUFFER_BYTES, calculated));
    }
}
