package com.challenge.csv.features.orchestrator;

import com.challenge.csv.features.jobcontrol.model.JobStatus;
import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.orchestrator.controller.OrchestratorController;
import com.challenge.csv.features.orchestrator.dto.OrchestrationRequest;
import com.challenge.csv.features.orchestrator.dto.OrchestrationResponse;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import com.challenge.csv.features.orchestrator.service.OrchestratorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrchestratorController.class)
@AutoConfigureMockMvc(addFilters = false)
class OrchestratorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrchestratorService orchestratorService;

    @Test
    void testExecuteStrategy() throws Exception {
        OrchestrationRequest request = new OrchestrationRequest("test.csv", StrategyEnum.STRATEGY_1_PG_COPY, 1000);
        OrchestrationResponse response = new OrchestrationResponse("job-123", StrategyEnum.STRATEGY_1_PG_COPY, JobStatus.RUNNING, "Started", LocalDateTime.now());

        Mockito.when(orchestratorService.executeStrategy(Mockito.any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/orchestrator/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.jobId").value("job-123"))
                .andExpect(jsonPath("$.strategy").value("STRATEGY_1_PG_COPY"));
    }

    @Test
    void testExecuteStrategyWithAliasPayload() throws Exception {
        String jsonPayload = """
                {
                    "strategyName": "STRATEGY_1_PG_COPY",
                    "targetFileName": "001_10MB_COMPLETED_20260720_1823.csv",
                    "batchSize": 10000
                }
                """;
        OrchestrationResponse response = new OrchestrationResponse("job-456", StrategyEnum.STRATEGY_1_PG_COPY, JobStatus.RUNNING, "Started", LocalDateTime.now());

        Mockito.when(orchestratorService.executeStrategy(Mockito.any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/orchestrator/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.jobId").value("job-456"))
                .andExpect(jsonPath("$.strategy").value("STRATEGY_1_PG_COPY"));
    }

    @Test
    void testGetJobStatusFound() throws Exception {
        JobHandle handle = new JobHandle("job-123", "STRATEGY_EXECUTION", 100);
        Mockito.when(orchestratorService.getJobHandle("job-123")).thenReturn(Optional.of(handle));

        mockMvc.perform(get("/api/v1/orchestrator/status/job-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobId").value("job-123"));
    }

    @Test
    void testGetJobStatusNotFound() throws Exception {
        Mockito.when(orchestratorService.getJobHandle("job-999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/orchestrator/status/job-999"))
                .andExpect(status().isNotFound());
    }
}
