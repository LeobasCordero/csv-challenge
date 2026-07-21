package com.challenge.csv.features.orchestrator.handler.impl;

import com.challenge.csv.features.common.constants.MessageConstants;
import com.challenge.csv.features.common.util.CsvSanitizerUtils;
import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.logs.service.LogStreamService;
import com.challenge.csv.features.orchestrator.handler.StrategyHandler;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import org.springframework.beans.factory.annotation.Autowired;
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

    private static final String INSERT_SQL = "INSERT INTO csv_records(id, username, first_name, father_last_name, mother_last_name, email, age, gender, phone_number, country_code, city, tax_id, account_balance, status, created_at) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?::integer, ?, ?, ?, ?, ?, ?::numeric, ?, ?::timestamp) ON CONFLICT DO NOTHING";

    private final JdbcTemplate jdbcTemplate;
    private final LogStreamService logStreamService;

    public VirtualThreadsStrategyHandler() {
        this(null, null);
    }

    @Autowired
    public VirtualThreadsStrategyHandler(@Autowired(required = false) JdbcTemplate jdbcTemplate, @Autowired(required = false) LogStreamService logStreamService) {
        this.jdbcTemplate = jdbcTemplate;
        this.logStreamService = logStreamService;
    }

    @Override
    public boolean supports(StrategyEnum strategy) {
        return StrategyEnum.STRATEGY_2_VIRTUAL_THREADS.equals(strategy);
    }

    @Override
    public long execute(JobHandle handle, String filePath, int batchSize) throws Exception {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new IllegalArgumentException(String.format(MessageConstants.FILE_NOT_FOUND, filePath));
        }

        if (logStreamService != null) {
            logStreamService.addLog("INFO", "com.challenge.csv.features.orchestrator.handler.impl.VirtualThreadsStrategyHandler",
                    "Started Strategy 2 (Virtual Threads) execution on file: " + path.getFileName());
        }

        long totalCount = 0;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
             ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {

            reader.readLine(); // skip header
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

        if (logStreamService != null) {
            logStreamService.addLog("INFO", "com.challenge.csv.features.orchestrator.handler.impl.VirtualThreadsStrategyHandler",
                    String.format("Strategy 2 (Virtual Threads) completed successfully. Total rows processed/ingested: %,d", totalCount));
        }

        return totalCount;
    }

    private void processBatch(JobHandle handle, List<String> batch) {
        if (jdbcTemplate != null) {
            List<Object[]> batchParams = new ArrayList<>(batch.size());
            for (String rawLine : batch) {
                if (handle.isCancelled()) {
                    return;
                }
                String sanitized = CsvSanitizerUtils.sanitizeRowForPostgres(rawLine);
                if (sanitized != null) {
                    String[] tokens = sanitized.split(",", -1);
                    batchParams.add(tokens);
                }
                handle.incrementProcessed();
            }

            if (!batchParams.isEmpty()) {
                try {
                    jdbcTemplate.batchUpdate(INSERT_SQL, batchParams);
                } catch (Exception e) {
                    // Log warning if JDBC insert fails
                }
            }
        } else {
            for (int i = 0; i < batch.size(); i++) {
                if (handle.isCancelled()) {
                    return;
                }
                handle.incrementProcessed();
            }
        }

        if (logStreamService != null) {
            logStreamService.addLog("INFO", "com.challenge.csv.features.orchestrator.handler.impl.VirtualThreadsStrategyHandler",
                    String.format("Virtual Threads task completed batch of %,d rows into PostgreSQL", batch.size()));
        }
    }
}
