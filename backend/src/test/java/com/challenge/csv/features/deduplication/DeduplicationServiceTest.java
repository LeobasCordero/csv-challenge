package com.challenge.csv.features.deduplication;

import com.challenge.csv.features.deduplication.dto.DeduplicationRequest;
import com.challenge.csv.features.deduplication.service.DeduplicationService;
import com.challenge.csv.features.deduplication.service.impl.DeduplicationServiceImpl;
import com.challenge.csv.features.generator.dto.JobResponse;
import com.challenge.csv.features.jobcontrol.model.JobStatus;
import com.challenge.csv.features.jobcontrol.registry.JobRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.redis.core.RedisTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class DeduplicationServiceTest {

    private RedisTemplate<String, String> redisTemplate;
    private JobRegistry jobRegistry;
    private DeduplicationService deduplicationService;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        redisTemplate = Mockito.mock(RedisTemplate.class);
        jobRegistry = new JobRegistry();
        deduplicationService = new DeduplicationServiceImpl(redisTemplate, jobRegistry);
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
}
