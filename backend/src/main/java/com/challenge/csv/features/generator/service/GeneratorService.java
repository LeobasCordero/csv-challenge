package com.challenge.csv.features.generator.service;

import com.challenge.csv.features.generator.dto.GenerationRequest;
import com.challenge.csv.features.generator.dto.JobResponse;

/**
 * Service contract for parametric multithreaded dataset generation.
 */
public interface GeneratorService {

    /**
     * Triggers asynchronous background dataset generation.
     *
     * @param request dataset generation configuration
     * @return job status response containing job ID
     */
    JobResponse generateDataset(GenerationRequest request);
}
