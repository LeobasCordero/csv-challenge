package com.challenge.csv.features.orchestrator.service;

import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.orchestrator.dto.OrchestrationRequest;
import com.challenge.csv.features.orchestrator.dto.OrchestrationResponse;

import java.util.Optional;

/**
 * Service interface for strategy orchestration execution and status tracking.
 */
public interface OrchestratorService {

    /**
     * Triggers asynchronous background execution of a strategy job.
     *
     * @param request configuration details (file name, strategy type, batch size)
     * @return OrchestrationResponse containing job ID and initial status
     */
    OrchestrationResponse executeStrategy(OrchestrationRequest request);

    /**
     * Retrieves job handle for an active or completed strategy execution job.
     *
     * @param jobId unique job identifier
     * @return optional JobHandle
     */
    Optional<JobHandle> getJobHandle(String jobId);
}
