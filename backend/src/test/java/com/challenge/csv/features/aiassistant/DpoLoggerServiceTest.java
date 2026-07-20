package com.challenge.csv.features.aiassistant;

import com.challenge.csv.features.aiassistant.service.impl.DpoLoggerServiceImpl;
import com.challenge.csv.features.common.config.StorageProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class DpoLoggerServiceTest {

    @Test
    void testLogDpoPair(@TempDir Path tempDir) {
        StorageProperties properties = new StorageProperties();
        properties.setDpoDatasetFile(tempDir.resolve("dpo_dataset.jsonl").toString());

        DpoLoggerServiceImpl logger = new DpoLoggerServiceImpl(properties);
        assertDoesNotThrow(() -> logger.logDpoPair("Test prompt", "Chosen answer", "Rejected answer"));
    }
}
