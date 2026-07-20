package com.challenge.csv.features.jobcontrol.controller;

import com.challenge.csv.features.common.constants.MessageConstants;
import com.challenge.csv.features.jobcontrol.dto.JobControlRequest;
import com.challenge.csv.features.jobcontrol.service.JobControlService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST controller for submitting job control commands (PAUSE, RESUME, CANCEL).
 */
@RestController
@RequestMapping("/api/v1/processing/control")
public class JobControlController {

    private final JobControlService jobControlService;

    public JobControlController(JobControlService jobControlService) {
        this.jobControlService = jobControlService;
    }

    /**
     * Handles control action requests for active background jobs.
     *
     * @param jobId path parameter targeting job ID
     * @param request body containing action (PAUSE, RESUME, CANCEL)
     * @return status message response
     */
    @PostMapping("/{jobId}")
    public ResponseEntity<Map<String, String>> controlJob(
            @PathVariable String jobId,
            @Valid @RequestBody JobControlRequest request
    ) {
        jobControlService.controlJob(jobId, request.action());
        return ResponseEntity.ok(Map.of(
                "jobId", jobId,
                "action", request.action().name(),
                "status", MessageConstants.JOB_CONTROL_PROCESSED
        ));
    }
}
