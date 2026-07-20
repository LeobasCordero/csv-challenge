package com.challenge.csv.features.history;

import com.challenge.csv.features.history.dto.ExecutionHistoryDto;
import com.challenge.csv.features.history.model.ExecutionHistory;
import com.challenge.csv.features.history.repository.ExecutionHistoryRepository;
import com.challenge.csv.features.history.service.impl.HistoryServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class HistoryServiceTest {

    @Test
    void testRecordExecution() {
        ExecutionHistoryRepository repository = Mockito.mock(ExecutionHistoryRepository.class);
        HistoryServiceImpl service = new HistoryServiceImpl(repository);

        ExecutionHistoryDto dto = new ExecutionHistoryDto(
                "h-1", "STRATEGY_1_PG_COPY", "file.csv", 100L, 100L, 0L, 500L, "COMPLETED", null
        );

        Mockito.when(repository.save(Mockito.any())).thenAnswer(inv -> inv.getArgument(0));

        ExecutionHistoryDto result = service.recordExecution(dto);
        assertNotNull(result);
        assertEquals("h-1", result.getId());
        assertNotNull(result.getExecutedAt());
    }

    @Test
    void testGetAllHistory() {
        ExecutionHistoryRepository repository = Mockito.mock(ExecutionHistoryRepository.class);
        HistoryServiceImpl service = new HistoryServiceImpl(repository);

        ExecutionHistory entity = new ExecutionHistory(
                "h-1", "STRATEGY_1_PG_COPY", "file.csv", 100L, 100L, 0L, 500L, "COMPLETED", LocalDateTime.now()
        );
        Mockito.when(repository.findAllByOrderByExecutedAtDesc()).thenReturn(List.of(entity));

        List<ExecutionHistoryDto> list = service.getAllHistory();
        assertEquals(1, list.size());
        assertEquals("h-1", list.get(0).getId());
    }

    @Test
    void testGetHistoryByStrategy() {
        ExecutionHistoryRepository repository = Mockito.mock(ExecutionHistoryRepository.class);
        HistoryServiceImpl service = new HistoryServiceImpl(repository);

        ExecutionHistory entity = new ExecutionHistory(
                "h-1", "STRATEGY_1_PG_COPY", "file.csv", 100L, 100L, 0L, 500L, "COMPLETED", LocalDateTime.now()
        );
        Mockito.when(repository.findByStrategyNameOrderByExecutedAtDesc("STRATEGY_1_PG_COPY")).thenReturn(List.of(entity));

        List<ExecutionHistoryDto> list = service.getHistoryByStrategy("STRATEGY_1_PG_COPY");
        assertEquals(1, list.size());
        assertEquals("STRATEGY_1_PG_COPY", list.get(0).getStrategyName());
    }

    @Test
    void testGetHistoryById() {
        ExecutionHistoryRepository repository = Mockito.mock(ExecutionHistoryRepository.class);
        HistoryServiceImpl service = new HistoryServiceImpl(repository);

        ExecutionHistory entity = new ExecutionHistory(
                "h-1", "STRATEGY_1_PG_COPY", "file.csv", 100L, 100L, 0L, 500L, "COMPLETED", LocalDateTime.now()
        );
        Mockito.when(repository.findById("h-1")).thenReturn(Optional.of(entity));

        Optional<ExecutionHistoryDto> dto = service.getHistoryById("h-1");
        assertTrue(dto.isPresent());
        assertEquals("h-1", dto.get().getId());
    }
}
