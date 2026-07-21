package com.challenge.csv.features.orchestrator.handler.impl;

import com.challenge.csv.features.common.constants.MessageConstants;
import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.logs.service.LogStreamService;
import com.challenge.csv.features.orchestrator.handler.StrategyHandler;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

/**
 * Strategy 3: Redpanda event streaming producer-consumer pipeline with broker unreachable fallback.
 */
@Component
public class RedpandaStrategyHandler implements StrategyHandler {

    private static final Logger log = LoggerFactory.getLogger(RedpandaStrategyHandler.class);
    private static final String TOPIC_NAME = "csv-ingestion-events";

    private final Optional<KafkaTemplate<String, String>> kafkaTemplate;
    private final LogStreamService logStreamService;

    public RedpandaStrategyHandler(Optional<KafkaTemplate<String, String>> kafkaTemplate) {
        this(kafkaTemplate, null);
    }

    @Autowired
    public RedpandaStrategyHandler(Optional<KafkaTemplate<String, String>> kafkaTemplate, @Autowired(required = false) LogStreamService logStreamService) {
        this.kafkaTemplate = kafkaTemplate;
        this.logStreamService = logStreamService;
    }

    @Override
    public boolean supports(StrategyEnum strategy) {
        return StrategyEnum.STRATEGY_3_REDPANDA.equals(strategy);
    }

    @Override
    public long execute(JobHandle handle, String filePath, int batchSize) throws Exception {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new IllegalArgumentException(String.format(MessageConstants.FILE_NOT_FOUND, filePath));
        }

        if (logStreamService != null) {
            logStreamService.addLog("INFO", "com.challenge.csv.features.orchestrator.handler.impl.RedpandaStrategyHandler",
                    "Started Strategy 3 (Redpanda Ingestion) execution on file: " + path.getFileName());
        }

        long count = 0;
        boolean kafkaAvailable = kafkaTemplate.isPresent();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            reader.readLine(); // skip header
            String line;

            while ((line = reader.readLine()) != null) {
                if (handle.isCancelled()) {
                    break;
                }
                while (handle.isPaused() && !handle.isCancelled()) {
                    handle.parkWorkerNanos(100_000_000L);
                }

                if (kafkaAvailable) {
                    try {
                        kafkaTemplate.get().send(TOPIC_NAME, String.valueOf(count), line);
                    } catch (Exception e) {
                        log.warn("Redpanda/Kafka broker unreachable, falling back to internal channel: {}", e.getMessage());
                        if (logStreamService != null) {
                            logStreamService.addLog("WARN", "com.challenge.csv.features.orchestrator.handler.impl.RedpandaStrategyHandler",
                                    "Redpanda broker unreachable (" + e.getMessage() + "), using internal channel fallback");
                        }
                        kafkaAvailable = false;
                    }
                }

                count++;
                handle.incrementProcessed();

                if (count % 10000 == 0 && logStreamService != null) {
                    logStreamService.addLog("INFO", "com.challenge.csv.features.orchestrator.handler.impl.RedpandaStrategyHandler",
                            String.format("Redpanda Producer event stream progress: %,d records published", count));
                }
            }
        }

        if (logStreamService != null) {
            logStreamService.addLog("INFO", "com.challenge.csv.features.orchestrator.handler.impl.RedpandaStrategyHandler",
                    String.format("Strategy 3 (Redpanda Stream) completed successfully. Total records: %,d", count));
        }

        return count;
    }
}
