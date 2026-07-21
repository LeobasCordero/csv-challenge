package com.challenge.csv.features.generator;

import com.challenge.csv.features.generator.controller.GeneratorController;
import com.challenge.csv.features.generator.dto.GenerationRequest;
import com.challenge.csv.features.generator.dto.JobResponse;
import com.challenge.csv.features.generator.service.GeneratorService;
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

@WebMvcTest(GeneratorController.class)
@AutoConfigureMockMvc(addFilters = false)
class GeneratorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private GeneratorService generatorService;

    @Test
    void shouldTriggerGeneration() throws Exception {
        GenerationRequest request = new GenerationRequest(10, 5.0, "CSV");
        JobResponse response = new JobResponse("gen-123", JobStatus.RUNNING.name(), "Dataset generation started in background");

        when(generatorService.generateDataset(any(GenerationRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/generator/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.jobId").value("gen-123"))
                .andExpect(jsonPath("$.status").value("RUNNING"));
    }

    @Test
    void shouldReturnAvailableFiles() throws Exception {
        when(generatorService.getAvailableFiles()).thenReturn(java.util.List.of("dataset_10MB_COMPLETED_20260720_1515.csv"));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/generator/files"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("dataset_10MB_COMPLETED_20260720_1515.csv"));
    }

    @Test
    void shouldCleanStorageFiles() throws Exception {
        when(generatorService.cleanStorageFiles()).thenReturn(5);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/v1/generator/files"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deletedCount").value(5));
    }
}
