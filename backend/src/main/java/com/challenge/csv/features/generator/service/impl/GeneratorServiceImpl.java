package com.challenge.csv.features.generator.service.impl;

import com.challenge.csv.features.generator.dto.GenerationRequest;
import com.challenge.csv.features.generator.dto.JobResponse;
import com.challenge.csv.features.generator.service.GeneratorService;
import com.challenge.csv.features.jobcontrol.model.JobStatus;
import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.jobcontrol.registry.JobRegistry;
import org.slf me.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Implementation of GeneratorService for background dataset synthesis with dynamic chunk buffers.
 */
@Service
public class GeneratorServiceImpl implements GeneratorService {

    private static final Logger log = LoggerFactory.getLogger(GeneratorServiceImpl.class);
    private static final String STORAGE_DIR = ".temp_storage";
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmm");
    private static final String CSV_HEADER = "id,username,firstName,fatherLastName,motherLastName,email,age,gender,phoneNumber,countryCode,city,taxId,accountBalance,status,createdAt";

    private final JobRegistry jobRegistry;

    public GeneratorServiceImpl(JobRegistry jobRegistry) {
        this.jobRegistry = jobRegistry;
    }

    @Override
    public JobResponse generateDataset(GenerationRequest request) {
        String jobId = "gen-" + UUID.randomUUID().toString().substring(0, 8);
        long targetSizeBytes = (long) request.targetSizeMb() * 1024 * 1024;
        JobHandle handle = new JobHandle(jobId, "DATASET_GENERATOR", targetSizeBytes);
        jobRegistry.registerJob(handle);

        CompletableFuture.runAsync(() -> executeGeneration(handle, request, targetSizeBytes));

        return new JobResponse(jobId, JobStatus.RUNNING.name(), "Dataset generation started in background");
    }

    private void executeGeneration(JobHandle handle, GenerationRequest request, long targetSizeBytes) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);
        String ext = request.fileFormat().toLowerCase();
        String baseName = "dataset_" + request.targetSizeMb() + "MB";
        
        Path storagePath = Paths.get(STORAGE_DIR);
        try {
            if (!Files.exists(storagePath)) {
                Files.createDirectories(storagePath);
            }
        } catch (IOException e) {
            log.error("Failed to create storage directory", e);
            handle.setStatus(JobStatus.FAILED);
            return;
        }

        File inProgressFile = storagePath.resolve(baseName + "_IN_PROGRESS_" + timestamp + "." + ext).toFile();
        Random random = new Random();

        // Calculate dynamic chunk buffer size: larger datasets use larger buffer writes (up to 64KB per write block)
        int dynamicBufferSize = Math.min(64 * 1024, Math.max(8 * 1024, request.targetSizeMb() * 1024));

        long currentSizeBytes = 0;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(inProgressFile), dynamicBufferSize)) {
            writer.write(CSV_HEADER);
            writer.newLine();
            currentSizeBytes += CSV_HEADER.getBytes().length + 1;

            long rowCount = 0;
            while (currentSizeBytes < targetSizeBytes) {
                // Check job control signals
                if (handle.isCancelled()) {
                    log.info("Job {} cancelled", handle.getJobId());
                    writer.flush();
                    renameFile(inProgressFile, baseName + "_CANCELLED_" + timestamp + "." + ext);
                    return;
                }

                while (handle.isPaused()) {
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        handle.setStatus(JobStatus.FAILED);
                        return;
                    }
                    if (handle.isCancelled()) {
                        renameFile(inProgressFile, baseName + "_CANCELLED_" + timestamp + "." + ext);
                        return;
                    }
                }

                boolean isInvalid = random.nextDouble() * 100 < request.invalidRecordPercentage();
                String row = generateRow(random, isInvalid);
                writer.write(row);
                writer.newLine();

                long rowBytes = row.getBytes().length + 1;
                currentSizeBytes += rowBytes;
                handle.addProcessed(rowBytes);
                rowCount++;
            }

            writer.flush();
            handle.setStatus(JobStatus.COMPLETED);
            renameFile(inProgressFile, baseName + "_COMPLETED_" + timestamp + "." + ext);
            log.info("Dataset generation completed. Generated {} rows into {}", rowCount, inProgressFile.getName());

        } catch (IOException e) {
            log.error("Error during dataset generation for job {}", handle.getJobId(), e);
            handle.setStatus(JobStatus.FAILED);
            renameFile(inProgressFile, baseName + "_FAILED_" + timestamp + "." + ext);
        }
    }

    private String generateRow(Random random, boolean isInvalid) {
        if (isInvalid) {
            // Random corrupt/invalid row pattern
            int corruptionType = random.nextInt(3);
            return switch (corruptionType) {
                case 0 -> UUID.randomUUID() + ",corrupt_user_missing_fields"; // Malformed column count
                case 1 -> UUID.randomUUID() + ",user" + random.nextInt(1000) + ",John,Doe,Smith,invalid-email,invalid_age,M,+123,US,NY,TAX123,invalid_bal,ACTIVE,2026-01-01"; // Invalid data types
                default -> "CORRUPT_RAW_STREAM_DATA_STRING_WITHOUT_DELIMITERS";
            };
        }

        String id = UUID.randomUUID().toString();
        String username = "user_" + random.nextInt(10000);
        String firstName = "User" + random.nextInt(500);
        String fatherLastName = "Smith" + random.nextInt(500);
        String motherLastName = "Johnson" + random.nextInt(500);
        String email = username + "@example.com";
        int age = 18 + random.nextInt(62);
        String gender = random.nextBoolean() ? "MALE" : "FEMALE";
        String phone = "+1555" + (1000000 + random.nextInt(9000000));
        String country = "USA";
        String city = "City" + random.nextInt(100);
        String taxId = "TAX" + (100000 + random.nextInt(900000));
        double balance = Math.round((100.0 + random.nextDouble() * 9900.0) * 100.0) / 100.0;
        String status = "ACTIVE";
        String createdAt = "2026-07-20T10:00:00Z";

        return String.join(",", id, username, firstName, fatherLastName, motherLastName, email,
                String.valueOf(age), gender, phone, country, city, taxId,
                String.valueOf(balance), status, createdAt);
    }

    private void renameFile(File file, String newName) {
        if (file.exists()) {
            File target = new File(file.getParent(), newName);
            boolean renamed = file.renameTo(target);
            if (!renamed) {
                log.warn("Could not rename dataset file {} to {}", file.getName(), newName);
            }
        }
    }
}
