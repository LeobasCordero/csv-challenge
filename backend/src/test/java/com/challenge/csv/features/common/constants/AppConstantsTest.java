package com.challenge.csv.features.common.constants;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for AppConstants.
 */
class AppConstantsTest {

    @Test
    void testConstantsValues() {
        assertEquals(".temp_storage", AppConstants.DEFAULT_TEMP_DIR);
        assertEquals(".temp_storage/logs", AppConstants.DEFAULT_LOG_DIR);
        assertEquals(".csv", AppConstants.CSV_EXTENSION);
        assertEquals(".txt", AppConstants.TXT_EXTENSION);
        assertEquals(10000, AppConstants.DEFAULT_BATCH_SIZE);
        assertEquals(1024, AppConstants.MIN_FILE_SIZE_MB);
        assertEquals("yyyyMMdd_HHmm", AppConstants.DATE_FORMAT_PATTERN);
    }

    @Test
    void testPrivateConstructor() throws Exception {
        Constructor<AppConstants> constructor = AppConstants.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        try {
            constructor.newInstance();
        } catch (InvocationTargetException e) {
            // Reflection wrapper
        }
    }
}
