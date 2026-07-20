package com.challenge.csv.features.generator.dto;

/**
 * Data transfer object for background job initiation responses.
 */
public record JobResponse(
        String jobId,
        String status,
        String message
) {}
