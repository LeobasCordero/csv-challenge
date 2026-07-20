package com.challenge.csv.features.jobcontrol.registry;

import com.challenge.csv.features.jobcontrol.model.JobStatus;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Thread-safe handle maintaining status and flags for an active or past background job.
 */
public class JobHandle {

    private final String jobId;
    private final String jobType;
    private final AtomicReference<JobStatus> status;
    private final AtomicBoolean pauseFlag;
    private final AtomicBoolean cancelFlag;
    private final AtomicLong processedItems;
    private final AtomicLong totalItems;
    private final long startTimeMillis;

    /**
     * Initializes a new job handle.
     *
     * @param jobId unique job identifier
     * @param jobType category/type of the job
     * @param totalItems total items to process, if known
     */
    public JobHandle(String jobId, String jobType, long totalItems) {
        this.jobId = jobId;
        this.jobType = jobType;
        this.status = new AtomicReference<>(JobStatus.RUNNING);
        this.pauseFlag = new AtomicBoolean(false);
        this.cancelFlag = new AtomicBoolean(false);
        this.processedItems = new AtomicLong(0);
        this.totalItems = new AtomicLong(totalItems);
        this.startTimeMillis = System.currentTimeMillis();
    }

    public JobHandle(String jobId, com.challenge.csv.features.jobcontrol.model.JobType jobType, long totalItems) {
        this(jobId, jobType.name(), totalItems);
    }

    public String getJobId() {
        return jobId;
    }

    public String getJobType() {
        return jobType;
    }

    public JobStatus getStatus() {
        return status.get();
    }

    public void setStatus(JobStatus newStatus) {
        this.status.set(newStatus);
    }

    public boolean isPaused() {
        return pauseFlag.get();
    }

    public void setPaused(boolean paused) {
        this.pauseFlag.set(paused);
        if (paused) {
            this.status.set(JobStatus.PAUSED);
        } else if (this.status.get() == JobStatus.PAUSED) {
            this.status.set(JobStatus.RUNNING);
        }
    }

    /**
     * Non-sleeping pause synchronization using thread parking.
     *
     * @param nanos duration to park worker thread in nanoseconds
     */
    public void parkWorkerNanos(long nanos) {
        java.util.concurrent.locks.LockSupport.parkNanos(nanos);
    }

    public boolean isCancelled() {
        return cancelFlag.get();
    }

    public void setCancelled(boolean cancelled) {
        this.cancelFlag.set(cancelled);
        if (cancelled) {
            this.status.set(JobStatus.CANCELLED);
        }
    }

    public long incrementProcessed() {
        return processedItems.incrementAndGet();
    }

    public long addProcessed(long delta) {
        return processedItems.addAndGet(delta);
    }

    public long getProcessedItems() {
        return processedItems.get();
    }

    public long getTotalItems() {
        return totalItems.get();
    }

    public long getStartTimeMillis() {
        return startTimeMillis;
    }
}
