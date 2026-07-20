package com.challenge.csv.features.jobcontrol.registry;

import com.challenge.csv.features.jobcontrol.model.JobStatus;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe registry store managing active and completed background job handles.
 */
@Component
public class JobRegistry {

    private final Map<String, JobHandle> activeJobs = new ConcurrentHashMap<>();

    /**
     * Registers a new job handle in the system.
     *
     * @param handle job handle to register
     */
    public void registerJob(JobHandle handle) {
        activeJobs.put(handle.getJobId(), handle);
    }

    /**
     * Retrieves a job handle by ID.
     *
     * @param jobId unique job identifier
     * @return optional job handle if registered
     */
    public Optional<JobHandle> getJob(String jobId) {
        return Optional.ofNullable(activeJobs.get(jobId));
    }

    /**
     * Pauses an active job if registered and running.
     *
     * @param jobId unique job identifier
     * @return true if successfully paused
     */
    public boolean pauseJob(String jobId) {
        JobHandle handle = activeJobs.get(jobId);
        if (handle != null && handle.getStatus() == JobStatus.RUNNING) {
            handle.setPaused(true);
            return true;
        }
        return false;
    }

    /**
     * Resumes a paused job if registered and paused.
     *
     * @param jobId unique job identifier
     * @return true if successfully resumed
     */
    public boolean resumeJob(String jobId) {
        JobHandle handle = activeJobs.get(jobId);
        if (handle != null && handle.getStatus() == JobStatus.PAUSED) {
            handle.setPaused(false);
            return true;
        }
        return false;
    }

    /**
     * Cancels an active or paused job.
     *
     * @param jobId unique job identifier
     * @return true if successfully cancelled
     */
    public boolean cancelJob(String jobId) {
        JobHandle handle = activeJobs.get(jobId);
        if (handle != null && (handle.getStatus() == JobStatus.RUNNING || handle.getStatus() == JobStatus.PAUSED)) {
            handle.setCancelled(true);
            return true;
        }
        return false;
    }
}
