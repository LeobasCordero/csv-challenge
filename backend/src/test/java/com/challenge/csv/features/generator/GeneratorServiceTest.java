package com.challenge.csv.features.generator;

import com.challenge.csv.features.generator.dto.GenerationRequest;
import com.challenge.csv.features.generator.dto.JobResponse;
import com.challenge.csv.features.generator.service.GeneratorService;
import com.challenge.csv.features.generator.service.impl.GeneratorServiceImpl;
import com.challenge.csv.features.jobcontrol.model.JobStatus;
import com.challenge.csv.features.jobcontrol.registry.JobRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneratorServiceTest {

    private JobRegistry jobRegistry;
    private GeneratorService generatorService;

    @BeforeEach
    void setUp() {
        jobRegistry = new JobRegistry();
        generatorService = new GeneratorServiceImpl(jobRegistry);
    }

    @Test
    void shouldInitiateDatasetGenerationJob() {
        GenerationRequest request = new GenerationRequest(1, 5.0, "CSV");

        JobResponse response = generatorService.generateDataset(request);

        assertNotNull(response);
        assertNotNull(response.jobId());
        assertTrue(response.jobId().startsWith("gen-"));
        assertEquals(JobStatus.RUNNING.name(), response.status());

        assertTrue(jobRegistry.getJob(response.jobId()).isPresent());
    }
}
