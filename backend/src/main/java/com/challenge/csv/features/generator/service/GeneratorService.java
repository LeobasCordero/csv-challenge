package com.challenge.csv.features.generator.service;

import com.challenge.csv.features.generator.dto.GenerationRequest;
import com.challenge.csv.features.generator.dto.JobResponse;

import java.util.List;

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

    /**
     * Scans storage directory and retrieves list of available generated CSV/TXT files.
     *
     * @return list of file names
     */
    List<String> getAvailableFiles();

    /**
     * Purges all generated .csv and .txt files from storage directory.
     *
     * @return count of deleted files
     */
    int cleanStorageFiles();
}
