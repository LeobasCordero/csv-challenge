package com.challenge.csv.features.jobcontrol;

import com.challenge.csv.features.jobcontrol.model.JobControlAction;
import com.challenge.csv.features.jobcontrol.model.JobStatus;
import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.jobcontrol.registry.JobRegistry;
import com.challenge.csv.features.jobcontrol.service.JobControlService;
import com.challenge.csv.features.jobcontrol.service.impl.JobControlServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JobControlServiceTest {

    private JobRegistry jobRegistry;
    private JobControlService jobControlService;

    @BeforeEach
    void setUp() {
        jobRegistry = new JobRegistry();
        jobControlService = new JobControlServiceImpl(jobRegistry);
    }

    @Test
    void shouldPauseRunningJob() {
        JobHandle handle = new JobHandle("job-101", "GENERATOR", 1000);
        jobRegistry.registerJob(handle);

        jobControlService.controlJob("job-101", JobControlAction.PAUSE);

        assertEquals(JobStatus.PAUSED, handle.getStatus());
        assertTrue(handle.isPaused());
    }

    @Test
    void shouldResumePausedJob() {
        JobHandle handle = new JobHandle("job-102", "GENERATOR", 1000);
        jobRegistry.registerJob(handle);
        jobRegistry.pauseJob("job-102");

        jobControlService.controlJob("job-102", JobControlAction.RESUME);

        assertEquals(JobStatus.RUNNING, handle.getStatus());
    }

    @Test
    void shouldCancelRunningJob() {
        JobHandle handle = new JobHandle("job-103", "GENERATOR", 1000);
        jobRegistry.registerJob(handle);

        jobControlService.controlJob("job-103", JobControlAction.CANCEL);

        assertEquals(JobStatus.CANCELLED, handle.getStatus());
        assertTrue(handle.isCancelled());
    }

    @Test
    void shouldThrowExceptionWhenJobNotFound() {
        assertThrows(IllegalArgumentException.class, () ->
                jobControlService.controlJob("non-existent-job", JobControlAction.PAUSE));
    }
}
