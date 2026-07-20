package com.challenge.csv.features.orchestrator.handler.impl;

import com.challenge.csv.features.common.constants.MessageConstants;
import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.orchestrator.handler.StrategyHandler;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Strategy 5: High-speed vectorized in-memory query processing using embedded DuckDB JDBC driver.
 */
@Component
public class DuckDbStrategyHandler implements StrategyHandler {

    private static final Logger log = LoggerFactory.getLogger(DuckDbStrategyHandler.class);
    private static final String DUCKDB_JDBC_URL = "jdbc:duckdb:";

    @Override
    public boolean supports(StrategyEnum strategy) {
        return StrategyEnum.STRATEGY_5_DUCKDB.equals(strategy);
    }

    @Override
    public long execute(JobHandle handle, String filePath, int batchSize) throws Exception {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new IllegalArgumentException(String.format(MessageConstants.FILE_NOT_FOUND, filePath));
        }

        long count = 0;
        // Standardize file path for DuckDB SQL query string
        String normalizedPath = filePath.replace("\\", "/");

        try {
            Class.forName("org.duckdb.DuckDBDriver");
            try (Connection conn = DriverManager.getConnection(DUCKDB_JDBC_URL);
                 PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM read_csv_auto(?)")) {
                stmt.setString(1, normalizedPath);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        count = rs.getLong(1);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("DuckDB query failed or driver unavailable, running stream count fallback: {}", e.getMessage());
            count = Files.lines(path).count();
            if (count > 0) {
                count--; // subtract header line
            }
        }

        handle.addProcessed(count);
        return count;
    }
}
