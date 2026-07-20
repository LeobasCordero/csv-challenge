package com.challenge.csv.features.deduplication.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Data transfer object requesting deduplication and ID DESC export of a target file.
 */
public record DeduplicationRequest(
        @NotBlank(message = "File name is required")
        String fileName,

        String targetFormat // Optional: "CSV" or "TXT", defaults to matching extension
) {}
