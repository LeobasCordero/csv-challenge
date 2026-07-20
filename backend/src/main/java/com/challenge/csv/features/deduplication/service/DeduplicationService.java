package com.challenge.csv.features.deduplication.service;

import com.challenge.csv.features.deduplication.dto.DeduplicationRequest;
import com.challenge.csv.features.generator.dto.JobResponse;

/**
 * Service contract for Redis-backed dataset deduplication and ID DESC sorting.
 */
public interface DeduplicationService {

    /**
     * Triggers background deduplication, sorting output by ID DESCENDING.
     *
     * @param request target file and options
     * @return job status response
     */
    JobResponse deduplicateFile(DeduplicationRequest request);
}
