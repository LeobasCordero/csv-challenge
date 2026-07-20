package com.challenge.csv.features.jobcontrol.service.impl;

import com.challenge.csv.features.common.exception.GlobalExceptionHandler;
import com.challenge.csv.features.jobcontrol.model.JobControlAction;
import com.challenge.csv.features.jobcontrol.registry.JobRegistry;
import com.challenge.csv.features.jobcontrol.service.JobControlService;
import org.springframework.stereotype.Service;

/**
 * Implementation of JobControlService operating on the thread-safe JobRegistry.
 */
@Service
public class JobControlServiceImpl implements JobControlService {

    private final JobRegistry jobRegistry;

    public JobControlServiceImpl(JobRegistry jobRegistry) {
        this.jobRegistry = jobRegistry;
    }

    @Override
    public void controlJob(String jobId, JobControlAction action) {
        boolean success;
        switch (action) {
            case PAUSE -> success = jobRegistry.pauseJob(jobId);
            case RESUME -> success = jobRegistry.resumeJob(jobId);
            case CANCEL -> success = jobRegistry.cancelJob(jobId);
            default -> throw new IllegalArgumentException("Unsupported control action: " + action);
        }

        if (!success) {
            throw new IllegalArgumentException("Job ID " + jobId + " cannot be transitioned using action: " + action);
        }
    }
}
