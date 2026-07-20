package com.challenge.csv.features.deduplication;

import com.challenge.csv.features.common.config.StorageProperties;
import com.challenge.csv.features.deduplication.dto.DeduplicationRequest;
import com.challenge.csv.features.deduplication.service.DeduplicationService;
import com.challenge.csv.features.deduplication.service.impl.DeduplicationServiceImpl;
import com.challenge.csv.features.generator.dto.JobResponse;
import com.challenge.csv.features.jobcontrol.model.JobStatus;
import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.jobcontrol.registry.JobRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.redis.core.RedisTemplate;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeduplicationServiceTest {

    private RedisTemplate<String, String> redisTemplate;
    private JobRegistry jobRegistry;
    private StorageProperties storageProperties;
    private DeduplicationService deduplicationService;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        redisTemplate = Mockito.mock(RedisTemplate.class);
        jobRegistry = new JobRegistry();
        storageProperties = new StorageProperties();
        com.challenge.csv.features.logs.service.LogStreamService logStreamService = Mockito.mock(com.challenge.csv.features.logs.service.LogStreamService.class);
        com.challenge.csv.features.history.service.HistoryService historyService = Mockito.mock(com.challenge.csv.features.history.service.HistoryService.class);
        deduplicationService = new DeduplicationServiceImpl(redisTemplate, jobRegistry, storageProperties, logStreamService, historyService);
    }

    @Test
    void shouldInitiateDeduplicationJob() {
        DeduplicationRequest request = new DeduplicationRequest("test_dataset.csv", "CSV");

        JobResponse response = deduplicationService.deduplicateFile(request);

        assertNotNull(response);
        assertNotNull(response.jobId());
        assertTrue(response.jobId().startsWith("dedup-"));
        assertEquals(JobStatus.RUNNING.name(), response.status());

        assertTrue(jobRegistry.getJob(response.jobId()).isPresent());
    }

    @Test
    void shouldProcessFileDeduplicationAndSorting() throws Exception {
        String dirPath = (storageProperties != null && storageProperties.getTempDir() != null) ? storageProperties.getTempDir() : ".temp_storage";
        Path tempDir = Paths.get(dirPath);
        if (!Files.exists(tempDir)) {
            Files.createDirectories(tempDir);
        }

        File sampleFile = tempDir.resolve("sample_dedup_test.csv").toFile();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(sampleFile))) {
            writer.write("id,username,firstName,fatherLastName,motherLastName,email,age,gender,phoneNumber,countryCode,city,taxId,accountBalance,status,createdAt\n");
            writer.write("11111111-1111-1111-1111-111111111111,user1,John,S,M,j@ex.com,30,MALE,+155,USA,NY,T1,100,ACTIVE,2026-01-01\n");
            writer.write("11111111-1111-1111-1111-111111111111,user1,John,S,M,j@ex.com,30,MALE,+155,USA,NY,T1,100,ACTIVE,2026-01-01\n"); // Duplicate
            writer.write("99999999-9999-9999-9999-999999999999,user2,Jane,S,M,j2@ex.com,25,FEMALE,+155,USA,LA,T2,200,ACTIVE,2026-01-01\n");
        }

        DeduplicationRequest request = new DeduplicationRequest("sample_dedup_test.csv", "TXT");
        JobResponse response = deduplicationService.deduplicateFile(request);

        JobHandle handle = jobRegistry.getJob(response.jobId()).orElseThrow();
        ((DeduplicationServiceImpl) deduplicationService).executeDeduplication(handle, request);

        assertEquals(JobStatus.COMPLETED, handle.getStatus());

        // Clean up sample test file
        sampleFile.delete();
    }

    @Test
    void shouldHandleMissingFileDeduplication() {
        DeduplicationRequest request = new DeduplicationRequest("non_existent_file_9999.csv", "CSV");
        JobResponse response = deduplicationService.deduplicateFile(request);

        JobHandle handle = jobRegistry.getJob(response.jobId()).orElseThrow();
        ((DeduplicationServiceImpl) deduplicationService).executeDeduplication(handle, request);

        assertEquals(JobStatus.FAILED, handle.getStatus());
    }
}
