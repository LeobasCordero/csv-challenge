package com.challenge.csv.features.orchestrator.controller;

import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.orchestrator.dto.OrchestrationRequest;
import com.challenge.csv.features.orchestrator.dto.OrchestrationResponse;
import com.challenge.csv.features.orchestrator.service.OrchestratorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for dataset strategy execution orchestration.
 */
@RestController
@RequestMapping("/api/v1/orchestrator")
public class OrchestratorController {

    private final OrchestratorService orchestratorService;

    public OrchestratorController(OrchestratorService orchestratorService) {
        this.orchestratorService = orchestratorService;
    }

    /**
     * Triggers asynchronous dataset ingestion via selected strategy.
     *
     * @param request configuration details (file name, strategy type, batch size)
     * @return Accepted 202 response with job response DTO
     */
    @PostMapping("/execute")
    public ResponseEntity<OrchestrationResponse> executeStrategy(@Valid @RequestBody OrchestrationRequest request) {
        OrchestrationResponse response = orchestratorService.executeStrategy(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    /**
     * Retrieves current job execution handle status.
     *
     * @param jobId unique job identifier
     * @return JobHandle or 404
     */
    @GetMapping("/status/{jobId}")
    public ResponseEntity<JobHandle> getJobStatus(@PathVariable("jobId") String jobId) {
        return orchestratorService.getJobHandle(jobId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
