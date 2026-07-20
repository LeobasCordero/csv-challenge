package com.challenge.csv.features.deduplication.controller;

import com.challenge.csv.features.deduplication.dto.DeduplicationRequest;
import com.challenge.csv.features.deduplication.service.DeduplicationService;
import com.challenge.csv.features.generator.dto.JobResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for dataset deduplication operations.
 */
@RestController
@RequestMapping("/api/v1/deduplication")
public class DeduplicationController {

    private final DeduplicationService deduplicationService;

    public DeduplicationController(DeduplicationService deduplicationService) {
        this.deduplicationService = deduplicationService;
    }

    /**
     * Accepts a deduplication and export job request.
     *
     * @param request configuration details (target file name, format)
     * @return Accepted 202 response with job ID
     */
    @PostMapping("/clean")
    public ResponseEntity<JobResponse> cleanFile(@Valid @RequestBody DeduplicationRequest request) {
        JobResponse response = deduplicationService.deduplicateFile(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }
}
