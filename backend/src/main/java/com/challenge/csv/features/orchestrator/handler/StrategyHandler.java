package com.challenge.csv.features.orchestrator.handler;

import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;

/**
 * Strategy interface for dataset processing engines.
 */
public interface StrategyHandler {

    /**
     * Determines whether this handler supports the specified strategy.
     *
     * @param strategy strategy enumeration
     * @return true if supported
     */
    boolean supports(StrategyEnum strategy);

    /**
     * Executes the ingestion strategy on the specified file.
     *
     * @param handle job handle tracking status, pause/cancel flags, and metrics
     * @param filePath path to the source CSV/TXT dataset file
     * @param batchSize batch size configuration
     * @return total processed records count
     * @throws Exception on execution error
     */
    long execute(JobHandle handle, String filePath, int batchSize) throws Exception;
}
