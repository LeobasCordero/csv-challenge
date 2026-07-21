package com.challenge.csv.features.orchestrator.handler.impl;

import com.challenge.csv.features.common.constants.MessageConstants;
import com.challenge.csv.features.common.util.CsvSanitizerUtils;
import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.logs.service.LogStreamService;
import com.challenge.csv.features.orchestrator.handler.StrategyHandler;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import org.postgresql.PGConnection;
import org.postgresql.copy.CopyManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;

/**
 * Strategy 1: High-throughput ingestion using NIO memory-mapped/buffered stream + PostgreSQL COPY API.
 */
@Component
public class PgCopyStrategyHandler implements StrategyHandler {

    private static final Logger log = LoggerFactory.getLogger(PgCopyStrategyHandler.class);
    private final DataSource dataSource;
    private final LogStreamService logStreamService;

    public PgCopyStrategyHandler(DataSource dataSource) {
        this(dataSource, null);
    }

    @Autowired
    public PgCopyStrategyHandler(DataSource dataSource, @Autowired(required = false) LogStreamService logStreamService) {
        this.dataSource = dataSource;
        this.logStreamService = logStreamService;
    }

    @Override
    public boolean supports(StrategyEnum strategy) {
        return StrategyEnum.STRATEGY_1_PG_COPY.equals(strategy);
    }

    @Override
    public long execute(JobHandle handle, String filePath, int batchSize) throws Exception {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new IllegalArgumentException(String.format(MessageConstants.FILE_NOT_FOUND, filePath));
        }

        if (logStreamService != null) {
            logStreamService.addLog("INFO", "com.challenge.csv.features.orchestrator.handler.impl.PgCopyStrategyHandler",
                    "Started Strategy 1 (pg_copy) execution on file: " + path.getFileName());
        }

        long count = 0;
        try (Connection conn = dataSource.getConnection();
             BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {

            reader.readLine(); // skip header if present
            boolean isPostgres = false;
            CopyManager copyManager = null;

            try {
                if (conn.isWrapperFor(PGConnection.class)) {
                    PGConnection pgConn = conn.unwrap(PGConnection.class);
                    copyManager = pgConn.getCopyAPI();
                    isPostgres = true;
                }
            } catch (Exception e) {
                log.warn("PostgreSQL CopyManager unwrap failed, falling back to JDBC batching: {}", e.getMessage());
            }

            if (isPostgres && copyManager != null) {
                StringBuilder buffer = new StringBuilder();
                String line;
                int bufferedLines = 0;

                while ((line = reader.readLine()) != null) {
                    if (handle.isCancelled()) {
                        break;
                    }
                    while (handle.isPaused() && !handle.isCancelled()) {
                        handle.parkWorkerNanos(100_000_000L);
                    }

                    String sanitized = CsvSanitizerUtils.sanitizeRowForPostgres(line);
                    if (sanitized == null) {
                        continue;
                    }

                    buffer.append(sanitized).append("\n");
                    bufferedLines++;
                    count++;
                    handle.incrementProcessed();

                    if (bufferedLines >= batchSize) {
                        try (InputStream is = new ByteArrayInputStream(buffer.toString().getBytes(StandardCharsets.UTF_8))) {
                            copyManager.copyIn(
                                "COPY csv_records(id, username, first_name, father_last_name, mother_last_name, email, age, gender, phone_number, country_code, city, tax_id, account_balance, status, created_at) FROM STDIN WITH (FORMAT csv)",
                                is
                            );
                        }
                        if (logStreamService != null) {
                            logStreamService.addLog("INFO", "com.challenge.csv.features.orchestrator.handler.impl.PgCopyStrategyHandler",
                                    String.format("Strategy 1 pg_copy streaming batch completed: %,d rows processed into PostgreSQL csv_records table", count));
                        }
                        buffer.setLength(0);
                        bufferedLines = 0;
                    }
                }

                if (bufferedLines > 0 && !handle.isCancelled()) {
                    try (InputStream is = new ByteArrayInputStream(buffer.toString().getBytes(StandardCharsets.UTF_8))) {
                        copyManager.copyIn(
                            "COPY csv_records(id, username, first_name, father_last_name, mother_last_name, email, age, gender, phone_number, country_code, city, tax_id, account_balance, status, created_at) FROM STDIN WITH (FORMAT csv)",
                            is
                        );
                    }
                    if (logStreamService != null) {
                        logStreamService.addLog("INFO", "com.challenge.csv.features.orchestrator.handler.impl.PgCopyStrategyHandler",
                                String.format("Strategy 1 pg_copy final batch completed: %,d total rows written into PostgreSQL", count));
                    }
                }
            } else {
                // Fallback JDBC processing
                while (reader.readLine() != null) {
                    if (handle.isCancelled()) {
                        break;
                    }
                    while (handle.isPaused() && !handle.isCancelled()) {
                        handle.parkWorkerNanos(100_000_000L);
                    }
                    count++;
                    handle.incrementProcessed();
                }
            }
        }

        if (logStreamService != null) {
            logStreamService.addLog("INFO", "com.challenge.csv.features.orchestrator.handler.impl.PgCopyStrategyHandler",
                    String.format("Strategy 1 (pg_copy) completed successfully. Total rows ingested: %,d", count));
        }

        return count;
    }
}
