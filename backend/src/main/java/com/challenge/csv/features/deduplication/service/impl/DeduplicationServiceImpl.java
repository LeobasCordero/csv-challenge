package com.challenge.csv.features.deduplication.service.impl;

import com.challenge.csv.features.common.config.StorageProperties;
import com.challenge.csv.features.common.constants.AppConstants;
import com.challenge.csv.features.common.constants.MessageConstants;
import com.challenge.csv.features.common.model.FileStatus;
import com.challenge.csv.features.common.util.FileNameUtils;
import com.challenge.csv.features.deduplication.dto.DeduplicationRequest;
import com.challenge.csv.features.deduplication.service.DeduplicationService;
import com.challenge.csv.features.generator.dto.JobResponse;
import com.challenge.csv.features.history.dto.ExecutionHistoryDto;
import com.challenge.csv.features.history.service.HistoryService;
import com.challenge.csv.features.jobcontrol.model.JobStatus;
import com.challenge.csv.features.jobcontrol.model.JobType;
import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.jobcontrol.registry.JobRegistry;
import com.challenge.csv.features.logs.service.LogStreamService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Implementation of DeduplicationService utilizing Redis set lookup, ID DESC output sorting,
 * StorageProperties, JobType & FileStatus Enums, and MessageConstants.
 */
@Service
public class DeduplicationServiceImpl implements DeduplicationService {

    private static final Logger log = LoggerFactory.getLogger(DeduplicationServiceImpl.class);

    private final RedisTemplate<String, String> redisTemplate;
    private final JobRegistry jobRegistry;
    private final StorageProperties storageProperties;
    private final LogStreamService logStreamService;
    private final HistoryService historyService;

    public DeduplicationServiceImpl(
            RedisTemplate<String, String> redisTemplate,
            JobRegistry jobRegistry,
            StorageProperties storageProperties,
            LogStreamService logStreamService,
            HistoryService historyService
    ) {
        this.redisTemplate = redisTemplate;
        this.jobRegistry = jobRegistry;
        this.storageProperties = storageProperties;
        this.logStreamService = logStreamService;
        this.historyService = historyService;
    }

    @Override
    public JobResponse deduplicateFile(DeduplicationRequest request) {
        String jobId = "dedup-" + UUID.randomUUID().toString().substring(0, 8);
        JobHandle handle = new JobHandle(jobId, JobType.DEDUPLICATOR, 0);
        jobRegistry.registerJob(handle);

        CompletableFuture.runAsync(() -> executeDeduplication(handle, request));

        if (logStreamService != null) {
            logStreamService.addLog("INFO", "com.challenge.csv.features.deduplication", "Started deduplication job " + jobId + " on file " + request.fileName());
        }

        return new JobResponse(jobId, JobStatus.RUNNING.name(), MessageConstants.DEDUPLICATION_STARTED_BG);
    }

    public void executeDeduplication(JobHandle handle, DeduplicationRequest request) {
        long startMs = System.currentTimeMillis();
        String cleanFileName = Paths.get(request.fileName()).getFileName().toString();
        Path inputPath = Paths.get(storageProperties.getTempDir(), cleanFileName);
        File inputFile = inputPath.toFile();

        if (!inputFile.exists()) {
            log.error("Input file for deduplication not found: {}", inputPath.toAbsolutePath());
            handle.setStatus(JobStatus.FAILED);
            if (logStreamService != null) {
                logStreamService.addLog("ERROR", "com.challenge.csv.features.deduplication", "Deduplication failed. File not found: " + cleanFileName);
            }
            return;
        }

        String timestamp = LocalDateTime.now().format(AppConstants.FILE_TIMESTAMP_FORMATTER);
        String targetExt = (request.targetFormat() != null && !request.targetFormat().isBlank())
                ? request.targetFormat().toLowerCase()
                : FileNameUtils.getExtension(request.fileName());

        String baseName = FileNameUtils.removeExtension(cleanFileName);
        String outputFileName = FileNameUtils.generateFileName(baseName, FileStatus.DEDUPLICATED, timestamp, targetExt);
        Path outputPath = Paths.get(storageProperties.getTempDir(), outputFileName);

        String redisSetKey = "dedup:set:" + handle.getJobId();
        Set<String> inMemorySet = new HashSet<>();

        List<String> validRows = new ArrayList<>();
        String headerLine = null;

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            String line;
            boolean isHeader = true;
            long readCount = 0;

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;

                if (isHeader) {
                    headerLine = line;
                    isHeader = false;
                    continue;
                }

                String[] tokens = line.split(",");
                if (tokens.length > 0) {
                    String recordId = tokens[0].trim();
                    boolean isNew = isUniqueRecord(redisSetKey, recordId, inMemorySet);
                    if (isNew) {
                        validRows.add(line);
                    }
                }

                readCount++;
                if (readCount % 5000 == 0 && logStreamService != null) {
                    logStreamService.addLog("INFO", "com.challenge.csv.features.deduplication",
                            String.format("Deduplicating %s: %,d rows processed (%,d unique)", cleanFileName, readCount, validRows.size()));
                }
            }

            // Sort output records by ID DESCENDING
            validRows.sort(Comparator.comparing((String row) -> row.split(",")[0].trim()).reversed());

            // Write deduplicated sorted output file
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath.toFile()))) {
                if (headerLine != null) {
                    writer.write(headerLine);
                    writer.newLine();
                }
                for (String row : validRows) {
                    writer.write(row);
                    writer.newLine();
                }
                writer.flush();
            }

            handle.setStatus(JobStatus.COMPLETED);
            long durationMs = Math.max(1, System.currentTimeMillis() - startMs);

            log.info("Deduplication completed. Filtered {} unique records into {}", validRows.size(), outputFileName);
            if (logStreamService != null) {
                logStreamService.addLog("INFO", "com.challenge.csv.features.deduplication",
                        "Deduplication completed. Filtered " + validRows.size() + " unique records into " + outputFileName);
            }

            if (historyService != null) {
                ExecutionHistoryDto historyDto = new ExecutionHistoryDto(
                        handle.getJobId(),
                        "DATASET_DEDUPLICATOR",
                        outputFileName,
                        (long) validRows.size(),
                        (long) validRows.size(),
                        0L,
                        durationMs,
                        "COMPLETED",
                        LocalDateTime.now()
                );
                historyService.recordExecution(historyDto);
            }

        } catch (Exception e) {
            log.error("Error during deduplication processing", e);
            handle.setStatus(JobStatus.FAILED);
            if (logStreamService != null) {
                logStreamService.addLog("ERROR", "com.challenge.csv.features.deduplication", "Deduplication failed: " + e.getMessage());
            }
        } finally {
            cleanupRedisSet(redisSetKey);
        }
    }

    private boolean isUniqueRecord(String redisSetKey, String recordId, Set<String> fallbackSet) {
        try {
            if (redisTemplate != null && redisTemplate.opsForSet() != null) {
                Long added = redisTemplate.opsForSet().add(redisSetKey, recordId);
                if (added != null) {
                    return added > 0;
                }
            }
        } catch (Exception e) {
            log.debug("Redis operation unavailable, using in-memory set fallback: {}", e.getMessage());
        }
        return fallbackSet.add(recordId);
    }

    private void cleanupRedisSet(String redisSetKey) {
        try {
            redisTemplate.delete(redisSetKey);
        } catch (Exception e) {
            log.debug("Failed to clean up Redis set: {}", e.getMessage());
        }
    }
}
