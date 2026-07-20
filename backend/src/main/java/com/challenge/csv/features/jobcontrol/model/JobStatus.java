package com.challenge.csv.features.jobcontrol.model;

/**
 * Represents the lifecycle status of a background processing or generation job.
 */
public enum JobStatus {
    RUNNING,
    PAUSED,
    CANCELLED,
    COMPLETED,
    FAILED
}
