package com.challenge.csv.features.generator.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Data transfer object for triggering dataset generation.
 */
public record GenerationRequest(
        @NotNull(message = "Target size in MB is required")
        @Min(value = 1, message = "Target size must be at least 1 MB")
        Integer targetSizeMb,

        @NotNull(message = "Invalid record percentage is required")
        @Min(value = 0, message = "Percentage cannot be negative")
        @Max(value = 50, message = "Percentage cannot exceed 50%")
        Double invalidRecordPercentage,

        @NotNull(message = "File format is required")
        @Pattern(regexp = "^(?i)(CSV|TXT)$", message = "File format must be CSV or TXT")
        String fileFormat,

        String filePrefix
) {
    public GenerationRequest(Integer targetSizeMb, Double invalidRecordPercentage, String fileFormat) {
        this(targetSizeMb, invalidRecordPercentage, fileFormat, "dataset");
    }
}
