package com.challenge.csv.features.orchestrator;

import com.challenge.csv.features.jobcontrol.model.JobStatus;
import com.challenge.csv.features.orchestrator.dto.OrchestrationRequest;
import com.challenge.csv.features.orchestrator.dto.OrchestrationResponse;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class OrchestrationDtoTest {

    @Test
    void testOrchestrationRequestGettersSetters() {
        OrchestrationRequest request = new OrchestrationRequest();
        request.setFileName("file.csv");
        request.setStrategy(StrategyEnum.STRATEGY_1_PG_COPY);
        request.setBatchSize(2000);

        assertEquals("file.csv", request.getFileName());
        assertEquals(StrategyEnum.STRATEGY_1_PG_COPY, request.getStrategy());
        assertEquals(2000, request.getBatchSize());

        OrchestrationRequest request2 = new OrchestrationRequest("file2.csv", StrategyEnum.STRATEGY_2_VIRTUAL_THREADS, 5000);
        assertEquals("file2.csv", request2.getFileName());
    }

    @Test
    void testOrchestrationResponseGettersSetters() {
        OrchestrationResponse response = new OrchestrationResponse();
        response.setJobId("j-1");
        response.setStrategy(StrategyEnum.STRATEGY_3_REDPANDA);
        response.setStatus(JobStatus.RUNNING);
        response.setMessage("Msg");
        LocalDateTime now = LocalDateTime.now();
        response.setStartTime(now);

        assertEquals("j-1", response.getJobId());
        assertEquals(StrategyEnum.STRATEGY_3_REDPANDA, response.getStrategy());
        assertEquals(JobStatus.RUNNING, response.getStatus());
        assertEquals("Msg", response.getMessage());
        assertEquals(now, response.getStartTime());
    }
}
