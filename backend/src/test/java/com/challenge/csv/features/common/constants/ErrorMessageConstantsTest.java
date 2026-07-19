package com.challenge.csv.features.common.constants;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Unit tests for ErrorMessageConstants.
 */
class ErrorMessageConstantsTest {

    @Test
    void testConstantsNotNull() {
        assertNotNull(ErrorMessageConstants.FILE_NOT_FOUND);
        assertNotNull(ErrorMessageConstants.INVALID_FILE_FORMAT);
        assertNotNull(ErrorMessageConstants.JOB_ALREADY_ACTIVE);
        assertNotNull(ErrorMessageConstants.INVALID_STRATEGY);
        assertNotNull(ErrorMessageConstants.FILE_READ_ERROR);
        assertNotNull(ErrorMessageConstants.DATABASE_WRITE_ERROR);
        assertNotNull(ErrorMessageConstants.INTERNAL_SERVER_ERROR);
    }

    @Test
    void testPrivateConstructor() throws Exception {
        Constructor<ErrorMessageConstants> constructor = ErrorMessageConstants.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        try {
            constructor.newInstance();
        } catch (InvocationTargetException e) {
            // Reflection wrapper
        }
    }
}
