package com.challenge.csv.features.jobcontrol.service;

import com.challenge.csv.features.jobcontrol.model.JobControlAction;

/**
 * Service contract for job execution control management.
 */
public interface JobControlService {

    /**
     * Executes a control action on a target job.
     *
     * @param jobId unique identifier of target job
     * @param action control action (PAUSE, RESUME, CANCEL)
     */
    void controlJob(String jobId, JobControlAction action);
}
