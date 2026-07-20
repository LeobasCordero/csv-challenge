package com.challenge.csv.features.jobcontrol;

import com.challenge.csv.features.jobcontrol.controller.JobControlController;
import com.challenge.csv.features.jobcontrol.dto.JobControlRequest;
import com.challenge.csv.features.jobcontrol.model.JobControlAction;
import com.challenge.csv.features.jobcontrol.service.JobControlService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JobControlController.class)
@AutoConfigureMockMvc(addFilters = false)
class JobControlControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private JobControlService jobControlService;

    @Test
    void shouldSubmitPauseControlAction() throws Exception {
        JobControlRequest request = new JobControlRequest(JobControlAction.PAUSE);
        doNothing().when(jobControlService).controlJob("job-1", JobControlAction.PAUSE);

        mockMvc.perform(post("/api/v1/processing/control/job-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobId").value("job-1"))
                .andExpect(jsonPath("$.action").value("PAUSE"))
                .andExpect(jsonPath("$.status").value("PROCESSED"));
    }
}
