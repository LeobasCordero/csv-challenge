package com.challenge.csv.features.aiassistant.service.impl;

import com.challenge.csv.features.aiassistant.service.DpoLoggerService;
import com.challenge.csv.features.common.config.StorageProperties;
import com.challenge.csv.features.common.constants.MessageConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Service implementation for logging DPO preference pairs to JSONL file in storage directory.
 */
@Service
public class DpoLoggerServiceImpl implements DpoLoggerService {

    private static final Logger log = LoggerFactory.getLogger(DpoLoggerServiceImpl.class);
    private final StorageProperties storageProperties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DpoLoggerServiceImpl(StorageProperties storageProperties) {
        this.storageProperties = storageProperties;
    }

    @Override
    public synchronized void logDpoPair(String prompt, String chosen, String rejected) {
        try {
            Path path = Paths.get(storageProperties.getDpoDatasetFile());
            if (path.getParent() != null && !Files.exists(path.getParent())) {
                Files.createDirectories(path.getParent());
            }

            Map<String, String> entry = new LinkedHashMap<>();
            entry.put("prompt", prompt);
            entry.put("chosen", chosen);
            entry.put("rejected", rejected);

            String jsonLine = objectMapper.writeValueAsString(entry) + "\n";

            try (BufferedWriter writer = Files.newBufferedWriter(
                    path,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {
                writer.write(jsonLine);
            }
        } catch (Exception e) {
            log.error(MessageConstants.DPO_DATASET_LOG_ERROR, e.getMessage(), e);
        }
    }
}
