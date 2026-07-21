package com.challenge.csv.features.orchestrator;

import com.challenge.csv.features.orchestrator.dto.OrchestrationRequest;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrchestrationRequestTest {

    @Test
    void testOrchestrationRequestGettersAndSetters() {
        OrchestrationRequest request = new OrchestrationRequest();
        request.setFileName("file.csv");
        request.setStrategy(StrategyEnum.STRATEGY_1_PG_COPY);
        request.setBatchSize(2000);

        assertEquals("file.csv", request.getFileName());
        assertEquals(StrategyEnum.STRATEGY_1_PG_COPY, request.getStrategy());
        assertEquals(2000, request.getBatchSize());

        request.setTargetFileName("alias_file.csv");
        assertEquals("alias_file.csv", request.getFileName());

        request.setStrategyName("STRATEGY_2_VIRTUAL_THREADS");
        assertEquals(StrategyEnum.STRATEGY_2_VIRTUAL_THREADS, request.getStrategy());

        request.setStrategyName("INVALID");
        assertEquals(StrategyEnum.STRATEGY_2_VIRTUAL_THREADS, request.getStrategy());
    }
}
