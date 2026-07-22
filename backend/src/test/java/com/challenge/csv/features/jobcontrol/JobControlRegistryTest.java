package com.challenge.csv.features.jobcontrol;

import com.challenge.csv.features.jobcontrol.model.JobStatus;
import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.jobcontrol.registry.JobRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JobControlRegistryTest {

    private JobRegistry jobRegistry;

    @BeforeEach
    void setUp() {
        jobRegistry = new JobRegistry();
    }

    @Test
    void shouldRegisterAndRetrieveJobHandle() {
        JobHandle handle = new JobHandle("job-001", "INGESTION_PG_COPY", 5000);
        jobRegistry.registerJob(handle);

        Optional<JobHandle> retrieved = jobRegistry.getJob("job-001");
        assertTrue(retrieved.isPresent());
        assertEquals("job-001", retrieved.get().getJobId());
        assertEquals(JobStatus.RUNNING, retrieved.get().getStatus());
    }

    @Test
    void shouldTrackProcessedItemsUpdates() {
        JobHandle handle = new JobHandle("job-002", "VIRTUAL_THREADS", 10000);
        jobRegistry.registerJob(handle);

        handle.addProcessed(2500);
        assertEquals(2500, handle.getProcessedItems());

        handle.addProcessed(2500);
        assertEquals(5000, handle.getProcessedItems());
    }

    @Test
    void shouldHandleStateTransitions() {
        JobHandle handle = new JobHandle("job-003", "REDPANDA_STREAM", 1000);
        jobRegistry.registerJob(handle);

        assertTrue(jobRegistry.pauseJob("job-003"));
        assertEquals(JobStatus.PAUSED, handle.getStatus());

        assertTrue(jobRegistry.resumeJob("job-003"));
        assertEquals(JobStatus.RUNNING, handle.getStatus());

        assertTrue(jobRegistry.cancelJob("job-003"));
        assertEquals(JobStatus.CANCELLED, handle.getStatus());
    }

    @Test
    void shouldTrackCustomMetricsOnJobHandle() {
        JobHandle handle = new JobHandle("job-004", "TEST_METRICS", 1000);
        handle.setTotalItems(2000);
        assertEquals(2000, handle.getTotalItems());

        handle.incrementProcessed();
        assertEquals(1, handle.getProcessedItems());

        long duration = handle.getDurationMs();
        assertTrue(duration >= 0);

        long throughput = handle.getThroughputRowsPerSec();
        double mbPerSec = handle.getThroughputMbPerSec();
        assertTrue(throughput >= 0);
        assertTrue(mbPerSec >= 0);

        handle.setStatus(JobStatus.COMPLETED);
        long endDuration = handle.getDurationMs();
        try {
            Thread.sleep(10);
        } catch (InterruptedException ignored) {}
        assertEquals(endDuration, handle.getDurationMs());
    }
}
