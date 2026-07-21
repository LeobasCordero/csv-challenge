package com.challenge.csv.features.generator;

import com.challenge.csv.features.common.config.StorageProperties;
import com.challenge.csv.features.generator.dto.GenerationRequest;
import com.challenge.csv.features.generator.dto.JobResponse;
import com.challenge.csv.features.generator.service.GeneratorService;
import com.challenge.csv.features.generator.service.impl.GeneratorServiceImpl;
import com.challenge.csv.features.jobcontrol.model.JobStatus;
import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.jobcontrol.registry.JobRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneratorServiceTest {

    private JobRegistry jobRegistry;
    private StorageProperties storageProperties;
    private GeneratorService generatorService;

    @BeforeEach
    void setUp() {
        jobRegistry = new JobRegistry();
        storageProperties = new StorageProperties();
        com.challenge.csv.features.logs.service.LogStreamService logStreamService = org.mockito.Mockito.mock(com.challenge.csv.features.logs.service.LogStreamService.class);
        com.challenge.csv.features.history.service.HistoryService historyService = org.mockito.Mockito.mock(com.challenge.csv.features.history.service.HistoryService.class);
        generatorService = new GeneratorServiceImpl(jobRegistry, storageProperties, logStreamService, historyService);
    }

    @Test
    void shouldInitiateDatasetGenerationJob() throws Exception {
        GenerationRequest request = new GenerationRequest(1, 10.0, "CSV");

        JobResponse response = generatorService.generateDataset(request);

        assertNotNull(response);
        assertNotNull(response.jobId());
        assertTrue(response.jobId().startsWith("gen-"));
        assertEquals(JobStatus.RUNNING.name(), response.status());

        assertTrue(jobRegistry.getJob(response.jobId()).isPresent());

        // Wait brief moment for background execution to run
        Thread.sleep(500);

        JobHandle handle = jobRegistry.getJob(response.jobId()).orElseThrow();
        assertTrue(handle.getStatus() == JobStatus.RUNNING || handle.getStatus() == JobStatus.COMPLETED);
    }

    @Test
    void shouldSupportCancellationDuringGeneration() throws Exception {
        GenerationRequest request = new GenerationRequest(50, 0.0, "CSV");

        JobResponse response = generatorService.generateDataset(request);
        String jobId = response.jobId();

        // Cancel job immediately
        jobRegistry.cancelJob(jobId);

        Thread.sleep(200);

        JobHandle handle = jobRegistry.getJob(jobId).orElseThrow();
        assertEquals(JobStatus.CANCELLED, handle.getStatus());
    }

    @Test
    void shouldRetrieveAvailableFiles() {
        java.util.List<String> files = generatorService.getAvailableFiles();
        assertNotNull(files);
    }

    @Test
    void shouldCleanStorageFiles() {
        int deleted = generatorService.cleanStorageFiles();
        assertTrue(deleted >= 0);
    }
}
