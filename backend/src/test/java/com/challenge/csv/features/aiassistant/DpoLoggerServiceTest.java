package com.challenge.csv.features.aiassistant;

import com.challenge.csv.features.aiassistant.service.impl.DpoLoggerServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class DpoLoggerServiceTest {

    @Test
    void testLogDpoPair() {
        DpoLoggerServiceImpl logger = new DpoLoggerServiceImpl();
        assertDoesNotThrow(() -> logger.logDpoPair("Test prompt", "Chosen answer", "Rejected answer"));
    }
}
