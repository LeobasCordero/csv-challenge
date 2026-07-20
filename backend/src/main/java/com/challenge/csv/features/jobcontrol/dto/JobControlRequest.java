package com.challenge.csv.features.jobcontrol.dto;

import com.challenge.csv.features.jobcontrol.model.JobControlAction;
import jakarta.validation.constraints.NotNull;

/**
 * Data transfer object for job control commands.
 */
public record JobControlRequest(
        @NotNull(message = "Action is required")
        JobControlAction action
) {}
