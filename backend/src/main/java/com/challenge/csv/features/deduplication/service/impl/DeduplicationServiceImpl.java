package com.challenge.csv.features.deduplication.service.impl;

import com.challenge.csv.features.common.util.FileNameUtils;
import com.challenge.csv.features.deduplication.dto.DeduplicationRequest;
import com.challenge.csv.features.deduplication.service.DeduplicationService;
import com.challenge.csv.features.generator.dto.JobResponse;
import com.challenge.csv.features.jobcontrol.model.JobStatus;
import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.jobcontrol.registry.JobRegistry;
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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Implementation of DeduplicationService utilizing Redis set lookup, ID DESC output sorting,
 * FileNameUtils helpers, and single try-catch blocks per method.
 */
@Service
public class DeduplicationServiceImpl implements DeduplicationService {

    private static final Logger log = LoggerFactory.getLogger(DeduplicationServiceImpl.class);
    private static final String STORAGE_DIR = ".temp_storage";
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmm");

    private final RedisTemplate<String, String> redisTemplate;
    private final JobRegistry jobRegistry;

    public DeduplicationServiceImpl(RedisTemplate<String, String> redisTemplate, JobRegistry jobRegistry) {
        this.redisTemplate = redisTemplate;
        this.jobRegistry = jobRegistry;
    }

    @Override
    public JobResponse deduplicateFile(DeduplicationRequest request) {
        String jobId = "dedup-" + UUID.randomUUID().toString().substring(0, 8);
        JobHandle handle = new JobHandle(jobId, "DEDUPLICATOR", 0);
        jobRegistry.registerJob(handle);

        CompletableFuture.runAsync(() -> executeDeduplication(handle, request));

        return new JobResponse(jobId, JobStatus.RUNNING.name(), "Deduplication started in background");
    }

    private void executeDeduplication(JobHandle handle, DeduplicationRequest request) {
        Path inputPath = Paths.get(STORAGE_DIR, request.fileName());
        File inputFile = inputPath.toFile();

        if (!inputFile.exists()) {
            log.error("Input file for deduplication not found: {}", inputPath.toAbsolutePath());
            handle.setStatus(JobStatus.FAILED);
            return;
        }

        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);
        String targetExt = (request.targetFormat() != null && !request.targetFormat().isBlank())
                ? request.targetFormat().toLowerCase()
                : FileNameUtils.getExtension(request.fileName());

        String baseName = FileNameUtils.removeExtension(request.fileName());
        String outputFileName = FileNameUtils.generateFileName(baseName, "DEDUPLICATED", timestamp, targetExt);
        Path outputPath = Paths.get(STORAGE_DIR, outputFileName);

        String redisSetKey = "dedup:set:" + handle.getJobId();
        Set<String> inMemorySet = new HashSet<>();
        List<String> validRows = new ArrayList<>();

        String headerLine = readUniqueRecordsFromFile(inputFile, redisSetKey, inMemorySet, validRows);
        if (headerLine == null && validRows.isEmpty()) {
            handle.setStatus(JobStatus.FAILED);
            cleanupRedisSet(redisSetKey);
            return;
        }

        // Sort output records by ID DESCENDING
        validRows.sort(Comparator.comparing((String row) -> row.split(",")[0].trim()).reversed());

        boolean writeSuccess = writeSortedOutputToFile(outputPath, headerLine, validRows);
        if (writeSuccess) {
            handle.setStatus(JobStatus.COMPLETED);
            log.info("Deduplication completed. Filtered {} unique records into {}", validRows.size(), outputFileName);
        } else {
            handle.setStatus(JobStatus.FAILED);
        }

        cleanupRedisSet(redisSetKey);
    }

    private String readUniqueRecordsFromFile(File inputFile, String redisSetKey, Set<String> inMemorySet, List<String> validRows) {
        String headerLine = null;
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            String line;
            boolean isHeader = true;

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
            }
            return headerLine;
        } catch (IOException e) {
            log.error("Error reading input file for deduplication", e);
            return null;
        }
    }

    private boolean writeSortedOutputToFile(Path outputPath, String headerLine, List<String> validRows) {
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
            return true;
        } catch (IOException e) {
            log.error("Error writing deduplicated output file", e);
            return false;
        }
    }

    private boolean isUniqueRecord(String redisSetKey, String recordId, Set<String> fallbackSet) {
        try {
            Long added = redisTemplate.opsForSet().add(redisSetKey, recordId);
            return added != null && added > 0;
        } catch (Exception e) {
            log.debug("Redis operation unavailable, using in-memory set fallback: {}", e.getMessage());
            return fallbackSet.add(recordId);
        }
    }

    private void cleanupRedisSet(String redisSetKey) {
        try {
            redisTemplate.delete(redisSetKey);
        } catch (Exception e) {
            log.debug("Failed to clean up Redis set: {}", e.getMessage());
        }
    }
}
