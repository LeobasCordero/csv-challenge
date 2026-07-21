package com.challenge.csv.features.orchestrator.handler.impl;

import com.challenge.csv.features.common.constants.MessageConstants;
import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.logs.service.LogStreamService;
import com.challenge.csv.features.orchestrator.handler.StrategyHandler;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Strategy 4: External process pipeline execution via ProcessBuilder with Java
 * process fallback for non-POSIX environments.
 */
@Component
public class UnixShellStrategyHandler implements StrategyHandler {

    private static final Logger log = LoggerFactory.getLogger(UnixShellStrategyHandler.class);
    private final LogStreamService logStreamService;

    public UnixShellStrategyHandler() {
        this(null);
    }

    @Autowired
    public UnixShellStrategyHandler(@Autowired(required = false) LogStreamService logStreamService) {
        this.logStreamService = logStreamService;
    }

    @Override
    public boolean supports(StrategyEnum strategy) {
        return StrategyEnum.STRATEGY_4_UNIX_SHELL.equals(strategy);
    }

    @Override
    public long execute(JobHandle handle, String filePath, int batchSize) throws Exception {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new IllegalArgumentException(String.format(MessageConstants.FILE_NOT_FOUND, filePath));
        }

        if (logStreamService != null) {
            logStreamService.addLog("INFO", "com.challenge.csv.features.orchestrator.handler.impl.UnixShellStrategyHandler",
                    "Started Strategy 4 (Unix Shell Pipeline) execution on file: " + path.getFileName());
        }

        boolean processStarted = false;
        long count = 0;

        // Try executing native command safely without shell string interpolation to prevent command injection
        boolean isPosix = !System.getProperty("os.name").toLowerCase().contains("win");
        if (isPosix) {
            try {
                if (logStreamService != null) {
                    logStreamService.addLog("INFO", "com.challenge.csv.features.orchestrator.handler.impl.UnixShellStrategyHandler",
                            "Launching POSIX process: wc -l " + path.getFileName());
                }
                ProcessBuilder pb = new ProcessBuilder("wc", "-l", path.toAbsolutePath().toString());
                pb.redirectErrorStream(true);
                Process process = pb.start();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                    String outputLine = br.readLine();
                    if (outputLine != null) {
                        String[] parts = outputLine.trim().split("\\s+");
                        if (parts.length > 0 && parts[0].matches("\\d+")) {
                            count = Math.max(0, Long.parseLong(parts[0]) - 1);
                            handle.addProcessed(count);
                            processStarted = true;
                            if (logStreamService != null) {
                                logStreamService.addLog("INFO", "com.challenge.csv.features.orchestrator.handler.impl.UnixShellStrategyHandler",
                                        "Native POSIX process completed: counted " + count + " rows via wc -l");
                            }
                        }
                    }
                }
                process.waitFor();
            } catch (Exception e) {
                log.warn("Unix process execution failed, executing Java process runner fallback: {}", e.getMessage());
                if (logStreamService != null) {
                    logStreamService.addLog("WARN", "com.challenge.csv.features.orchestrator.handler.impl.UnixShellStrategyHandler",
                            "Native POSIX process execution unavailable (" + e.getMessage() + "), using Java process runner fallback");
                }
            }
        }

        if (!processStarted) {
            // Java Process Runner Fallback
            if (logStreamService != null) {
                logStreamService.addLog("INFO", "com.challenge.csv.features.orchestrator.handler.impl.UnixShellStrategyHandler",
                        "Executing Java Process Runner fallback pipeline for file: " + path.getFileName());
            }
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                reader.readLine(); // skip header
                while (reader.readLine() != null) {
                    if (handle.isCancelled()) {
                        break;
                    }
                    while (handle.isPaused() && !handle.isCancelled()) {
                        handle.parkWorkerNanos(100_000_000L);
                    }
                    count++;
                    handle.incrementProcessed();

                    if (count % 10000 == 0 && logStreamService != null) {
                        logStreamService.addLog("INFO", "com.challenge.csv.features.orchestrator.handler.impl.UnixShellStrategyHandler",
                                String.format("Strategy 4 progress: %,d rows processed in pipeline", count));
                    }
                }
            }
        }

        if (logStreamService != null) {
            logStreamService.addLog("INFO", "com.challenge.csv.features.orchestrator.handler.impl.UnixShellStrategyHandler",
                    String.format("Strategy 4 (Unix Shell Pipeline) completed successfully. Total rows processed: %,d", count));
        }

        return count;
    }
}
