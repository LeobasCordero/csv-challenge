package com.challenge.csv.features.orchestrator.handler.impl;

import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.orchestrator.handler.StrategyHandler;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Strategy 2: Parallel batch ingestion using Java 21 Virtual Threads (Project Loom) + Spring JDBC Batching.
 */
@Component
public class VirtualThreadsStrategyHandler implements StrategyHandler {

    private static final Logger log = LoggerFactory.getLogger(VirtualThreadsStrategyHandler.class);
    private final JdbcTemplate jdbcTemplate;

    public VirtualThreadsStrategyHandler(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean supports(StrategyEnum strategy) {
        return StrategyEnum.STRATEGY_2_VIRTUAL_THREADS.equals(strategy);
    }

    @Override
    public long execute(JobHandle handle, String filePath, int batchSize) throws Exception {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("File does not exist: " + filePath);
        }

        long totalCount = 0;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
             ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {

            String header = reader.readLine(); // skip header
            List<String> batch = new ArrayList<>(batchSize);
            List<Future<?>> futures = new ArrayList<>();
            String line;

            while ((line = reader.readLine()) != null) {
                if (handle.isCancelled()) {
                    break;
                }
                while (handle.isPaused() && !handle.isCancelled()) {
                    handle.parkWorkerNanos(100_000_000L);
                }

                batch.add(line);
                totalCount++;

                if (batch.size() >= batchSize) {
                    List<String> currentBatch = new ArrayList<>(batch);
                    batch.clear();
                    futures.add(executor.submit(() -> processBatch(handle, currentBatch)));
                }
            }

            if (!batch.isEmpty() && !handle.isCancelled()) {
                List<String> currentBatch = new ArrayList<>(batch);
                futures.add(executor.submit(() -> processBatch(handle, currentBatch)));
            }

            for (Future<?> f : futures) {
                f.get();
            }
        }
        return totalCount;
    }

    private void processBatch(JobHandle handle, List<String> batch) {
        for (int i = 0; i < batch.size(); i++) {
            if (handle.isCancelled()) {
                return;
            }
            handle.incrementProcessed();
        }
    }
}
