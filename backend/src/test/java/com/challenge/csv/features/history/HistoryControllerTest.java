package com.challenge.csv.features.history;

import com.challenge.csv.features.history.controller.HistoryController;
import com.challenge.csv.features.history.dto.ExecutionHistoryDto;
import com.challenge.csv.features.history.service.HistoryService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HistoryController.class)
@AutoConfigureMockMvc(addFilters = false)
class HistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HistoryService historyService;

    @Test
    void testGetAllHistory() throws Exception {
        ExecutionHistoryDto dto = new ExecutionHistoryDto(
                "h-1", "STRATEGY_1_PG_COPY", "file.csv", 100L, 100L, 0L, 500L, "COMPLETED", LocalDateTime.now()
        );
        Mockito.when(historyService.getAllHistory()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("h-1"));
    }

    @Test
    void testGetHistoryByStrategyFilter() throws Exception {
        ExecutionHistoryDto dto = new ExecutionHistoryDto(
                "h-1", "STRATEGY_1_PG_COPY", "file.csv", 100L, 100L, 0L, 500L, "COMPLETED", LocalDateTime.now()
        );
        Mockito.when(historyService.getHistoryByStrategy("STRATEGY_1_PG_COPY")).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/history?strategy=STRATEGY_1_PG_COPY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("h-1"));
    }

    @Test
    void testGetHistoryByIdFound() throws Exception {
        ExecutionHistoryDto dto = new ExecutionHistoryDto(
                "h-1", "STRATEGY_1_PG_COPY", "file.csv", 100L, 100L, 0L, 500L, "COMPLETED", LocalDateTime.now()
        );
        Mockito.when(historyService.getHistoryById("h-1")).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/api/v1/history/h-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("h-1"));
    }

    @Test
    void testGetHistoryByIdNotFound() throws Exception {
        Mockito.when(historyService.getHistoryById("h-99")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/history/h-99"))
                .andExpect(status().isNotFound());
    }
}
