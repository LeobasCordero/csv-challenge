package com.challenge.csv.features.deduplication;

import com.challenge.csv.features.deduplication.controller.DeduplicationController;
import com.challenge.csv.features.deduplication.dto.DeduplicationRequest;
import com.challenge.csv.features.deduplication.service.DeduplicationService;
import com.challenge.csv.features.generator.dto.JobResponse;
import com.challenge.csv.features.jobcontrol.model.JobStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DeduplicationController.class)
@AutoConfigureMockMvc(addFilters = false)
class DeduplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DeduplicationService deduplicationService;

    @Test
    void shouldTriggerDeduplication() throws Exception {
        DeduplicationRequest request = new DeduplicationRequest("dataset.csv", "CSV");
        JobResponse response = new JobResponse("dedup-123", JobStatus.RUNNING.name(), "Deduplication started in background");

        when(deduplicationService.deduplicateFile(any(DeduplicationRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/deduplication/clean")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.jobId").value("dedup-123"))
                .andExpect(jsonPath("$.status").value("RUNNING"));
    }
}
