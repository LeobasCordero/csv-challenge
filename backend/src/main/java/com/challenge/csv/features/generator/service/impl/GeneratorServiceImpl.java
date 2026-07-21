package com.challenge.csv.features.generator.service.impl;

import com.challenge.csv.features.common.config.StorageProperties;
import com.challenge.csv.features.common.constants.AppConstants;
import com.challenge.csv.features.common.constants.MessageConstants;
import com.challenge.csv.features.common.model.FileStatus;
import com.challenge.csv.features.common.util.FileNameUtils;
import com.challenge.csv.features.generator.dto.GenerationRequest;
import com.challenge.csv.features.generator.dto.JobResponse;
import com.challenge.csv.features.generator.model.Gender;
import com.challenge.csv.features.generator.model.RecordStatus;
import com.challenge.csv.features.generator.service.GeneratorService;
import com.challenge.csv.features.generator.util.GeneratorBufferUtils;
import com.challenge.csv.features.generator.util.SyntheticDataCatalog;
import com.challenge.csv.features.history.dto.ExecutionHistoryDto;
import com.challenge.csv.features.history.service.HistoryService;
import com.challenge.csv.features.jobcontrol.model.JobStatus;
import com.challenge.csv.features.jobcontrol.model.JobType;
import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.jobcontrol.registry.JobRegistry;
import com.challenge.csv.features.logs.service.LogStreamService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Refactored implementation of GeneratorService using StorageProperties, MessageConstants,
 * FileStatus and JobType Enums, dynamic System Instant timestamps, thread parking,
 * live telemetry logs during generation, and execution history recording.
 */
@Service
public class GeneratorServiceImpl implements GeneratorService {

    private static final Logger log = LoggerFactory.getLogger(GeneratorServiceImpl.class);
    private static final String CSV_HEADER = "id,username,firstName,fatherLastName,motherLastName,email,age,gender,phoneNumber,countryCode,city,taxId,accountBalance,status,createdAt";
    private static final long PAUSE_PARK_NANOS = 100_000_000L;

    private final JobRegistry jobRegistry;
    private final StorageProperties storageProperties;
    private final LogStreamService logStreamService;
    private final HistoryService historyService;

    public GeneratorServiceImpl(
            JobRegistry jobRegistry,
            StorageProperties storageProperties,
            LogStreamService logStreamService,
            HistoryService historyService
    ) {
        this.jobRegistry = jobRegistry;
        this.storageProperties = storageProperties;
        this.logStreamService = logStreamService;
        this.historyService = historyService;
    }

    @Override
    public JobResponse generateDataset(GenerationRequest request) {
        String jobId = "gen-" + UUID.randomUUID().toString().substring(0, 8);
        long targetSizeBytes = (long) request.targetSizeMb() * 1024 * 1024;
        JobHandle handle = new JobHandle(jobId, JobType.DATASET_GENERATOR, targetSizeBytes);
        jobRegistry.registerJob(handle);

        CompletableFuture.runAsync(() -> executeGeneration(handle, request, targetSizeBytes));
        if (logStreamService != null) {
            logStreamService.addLog("INFO", "com.challenge.csv.features.generator", "Started dataset generation job " + jobId + " for " + request.targetSizeMb() + "MB");
        }

        return new JobResponse(jobId, JobStatus.RUNNING.name(), MessageConstants.DATASET_GENERATION_STARTED_BG);
    }

    @Override
    public List<String> getAvailableFiles() {
        List<String> filesList = new ArrayList<>();
        try {
            Path storagePath = Paths.get(storageProperties.getTempDir());
            if (Files.exists(storagePath)) {
                try (var stream = Files.list(storagePath)) {
                    stream.filter(p -> !Files.isDirectory(p))
                          .map(p -> p.getFileName().toString())
                          .filter(name -> name.endsWith(".csv") || name.endsWith(".txt"))
                          .sorted(Collections.reverseOrder())
                          .forEach(filesList::add);
                }
            }
        } catch (IOException e) {
            log.error("Failed to list files in storage directory", e);
        }
        return filesList;
    }

    @Override
    public int cleanStorageFiles() {
        int deletedCount = 0;
        try {
            Path storagePath = Paths.get(storageProperties.getTempDir());
            if (Files.exists(storagePath)) {
                try (var stream = Files.list(storagePath)) {
                    List<Path> filesToDelete = stream
                            .filter(p -> !Files.isDirectory(p))
                            .filter(p -> {
                                String name = p.getFileName().toString().toLowerCase();
                                return name.endsWith(".csv") || name.endsWith(".txt");
                            })
                            .toList();

                    for (Path file : filesToDelete) {
                        try {
                            Files.delete(file);
                            deletedCount++;
                        } catch (IOException e) {
                            log.warn("Failed to delete file {}: {}", file.getFileName(), e.getMessage());
                        }
                    }
                }
            }
            log.info("Cleaned {} dataset files from storage directory", deletedCount);
            if (logStreamService != null) {
                logStreamService.addLog("INFO", "com.challenge.csv.features.generator", "Cleaned " + deletedCount + " dataset files from storage directory");
            }
        } catch (IOException e) {
            log.error("Failed to list files for cleanup", e);
        }
        return deletedCount;
    }

    private void executeGeneration(JobHandle handle, GenerationRequest request, long targetSizeBytes) {
        long startMs = System.currentTimeMillis();
        String timestamp = LocalDateTime.now().format(AppConstants.FILE_TIMESTAMP_FORMATTER);
        String ext = request.fileFormat().toLowerCase();
        String prefix = (request.filePrefix() != null && !request.filePrefix().isBlank()) ? request.filePrefix() : "dataset";
        String baseName = prefix + "_" + request.targetSizeMb() + "MB";

        Path storagePath = Paths.get(storageProperties.getTempDir());
        boolean dirCreated = ensureStorageDirectoryExists(storagePath);
        if (!dirCreated) {
            handle.setStatus(JobStatus.FAILED);
            return;
        }

        String inProgressName = FileNameUtils.generateFileName(baseName, FileStatus.IN_PROGRESS, timestamp, ext);
        File inProgressFile = storagePath.resolve(inProgressName).toFile();
        int dynamicBufferSize = GeneratorBufferUtils.calculateDynamicBufferSize(request.targetSizeMb());

        writeDatasetToFile(inProgressFile, dynamicBufferSize, targetSizeBytes, handle, request, baseName, timestamp, ext, startMs);
    }

    private boolean ensureStorageDirectoryExists(Path storagePath) {
        try {
            if (!Files.exists(storagePath)) {
                Files.createDirectories(storagePath);
            }
            return true;
        } catch (IOException e) {
            log.error("Failed to create storage directory", e);
            return false;
        }
    }

    private void writeDatasetToFile(
            File inProgressFile, int bufferSize, long targetSizeBytes,
            JobHandle handle, GenerationRequest request,
            String baseName, String timestamp, String ext,
            long startMs
    ) {
        Random random = new Random();
        long currentSizeBytes = 0;
        long rowCount = 0;

        try {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(inProgressFile), bufferSize)) {
                writer.write(CSV_HEADER);
                writer.newLine();
                currentSizeBytes += CSV_HEADER.getBytes().length + 1;

                while (currentSizeBytes < targetSizeBytes) {
                    if (handle.isCancelled()) {
                        log.info("Job generation cancelled");
                        writer.flush();
                        break;
                    }

                    while (handle.isPaused() && !handle.isCancelled()) {
                        handle.parkWorkerNanos(PAUSE_PARK_NANOS);
                    }

                    boolean isInvalid = random.nextDouble() * 100 < request.invalidRecordPercentage();
                    String row = generateRow(random, isInvalid);
                    writer.write(row);
                    writer.newLine();

                    long rowBytes = row.getBytes().length + 1;
                    currentSizeBytes += rowBytes;
                    handle.addProcessed(rowBytes);
                    rowCount++;

                    if (rowCount > 0 && rowCount % 2500 == 0) {
                        int percent = (int) Math.min(99, (currentSizeBytes * 100) / targetSizeBytes);
                        String progressMsg = String.format("Generating records: %,d rows written (%d%% - %.2f MB)",
                                rowCount, percent, (double) currentSizeBytes / (1024 * 1024));
                        log.info(progressMsg);
                        if (logStreamService != null) {
                            logStreamService.addLog("INFO", "com.challenge.csv.features.generator", progressMsg);
                        }
                    }
                }

                writer.flush();
            }

            long durationMs = Math.max(1, System.currentTimeMillis() - startMs);

            if (handle.isCancelled()) {
                String cancelName = FileNameUtils.generateFileName(baseName, FileStatus.CANCELLED, timestamp, ext);
                renameFile(inProgressFile, cancelName);
            } else {
                handle.setStatus(JobStatus.COMPLETED);
                String completedName = FileNameUtils.generateFileName(baseName, FileStatus.COMPLETED, timestamp, ext);
                renameFile(inProgressFile, completedName);
                log.info("Dataset generation completed. Generated {} rows into {}", rowCount, completedName);
                if (logStreamService != null) {
                    logStreamService.addLog("INFO", "com.challenge.csv.features.generator", "Dataset generation completed. Generated " + rowCount + " rows into " + completedName);
                }

                if (historyService != null) {
                    ExecutionHistoryDto historyDto = new ExecutionHistoryDto(
                            handle.getJobId(),
                            "DATASET_GENERATOR",
                            completedName,
                            rowCount,
                            rowCount,
                            0L,
                            durationMs,
                            "COMPLETED",
                            LocalDateTime.now()
                    );
                    historyService.recordExecution(historyDto);
                }
            }

        } catch (IOException e) {
            log.error("Error during dataset generation for job {}", handle.getJobId(), e);
            handle.setStatus(JobStatus.FAILED);
            String failedName = FileNameUtils.generateFileName(baseName, FileStatus.FAILED, timestamp, ext);
            renameFile(inProgressFile, failedName);
            if (logStreamService != null) {
                logStreamService.addLog("ERROR", "com.challenge.csv.features.generator", "Failed to generate dataset for job " + handle.getJobId());
            }
        }
    }

    private String generateRow(Random random, boolean isInvalid) {
        if (isInvalid) {
            return generateCorruptRow(random);
        }

        String id = UUID.randomUUID().toString();
        String firstName = SyntheticDataCatalog.getRandomFirstName(random);
        String fatherLastName = SyntheticDataCatalog.getRandomLastName(random);
        String motherLastName = SyntheticDataCatalog.getRandomLastName(random);
        String username = (firstName + "." + fatherLastName + random.nextInt(1000)).toLowerCase();
        String email = username + "@" + SyntheticDataCatalog.getRandomEmailDomain(random);
        int age = 18 + random.nextInt(62);
        Gender gender = SyntheticDataCatalog.getRandomGender(random);
        String phone = "+1555" + (1000000 + random.nextInt(9000000));
        String country = SyntheticDataCatalog.getRandomCountry(random);
        String city = "City_" + random.nextInt(100);
        String taxId = "TAX" + (100000 + random.nextInt(900000));
        double balance = Math.round((100.0 + random.nextDouble() * 9900.0) * 100.0) / 100.0;
        RecordStatus status = SyntheticDataCatalog.getRandomStatus(random);
        String createdAt = Instant.now().toString();

        return String.join(",", id, username, firstName, fatherLastName, motherLastName, email,
                String.valueOf(age), gender.name(), phone, country, city, taxId,
                String.valueOf(balance), status.name(), createdAt);
    }

    private String generateCorruptRow(Random random) {
        int corruptionType = random.nextInt(3);
        return switch (corruptionType) {
            case 0 -> UUID.randomUUID() + ",corrupt_user_missing_fields";
            case 1 -> UUID.randomUUID() + ",user" + random.nextInt(1000) + ",John,Doe,Smith,invalid-email,invalid_age,M,+123,US,NY,TAX123,invalid_bal,ACTIVE,2026-01-01";
            default -> AppConstants.CORRUPT_RAW_STREAM_DATA;
        };
    }

    private void renameFile(File file, String newName) {
        if (file.exists()) {
            try {
                Path targetPath = file.toPath().getParent().resolve(newName);
                Files.move(file.toPath(), targetPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                log.info("Successfully renamed dataset file {} to {}", file.getName(), newName);
            } catch (IOException e) {
                log.warn("Could not rename dataset file {} to {}: {}", file.getName(), newName, e.getMessage());
            }
        }
    }
}
