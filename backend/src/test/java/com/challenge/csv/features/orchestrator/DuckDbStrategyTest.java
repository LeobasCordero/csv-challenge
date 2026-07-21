package com.challenge.csv.features.orchestrator;

import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.orchestrator.handler.impl.DuckDbStrategyHandler;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class DuckDbStrategyTest {

    @Test
    void testSupports() {
        DuckDbStrategyHandler handler = new DuckDbStrategyHandler();
        assertTrue(handler.supports(StrategyEnum.STRATEGY_5_DUCKDB));
        assertFalse(handler.supports(StrategyEnum.STRATEGY_1_PG_COPY));
    }

    @Test
    void testExecute(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("test_duckdb.csv");
        Files.writeString(file, "id,username\n1,user1\n2,user2\n");

        com.challenge.csv.features.logs.service.LogStreamService logStreamService = org.mockito.Mockito.mock(com.challenge.csv.features.logs.service.LogStreamService.class);
        DuckDbStrategyHandler handler = new DuckDbStrategyHandler(logStreamService);
        JobHandle handle = new JobHandle("job-duck", "STRATEGY_EXECUTION", 2);

        long count = handler.execute(handle, file.toString(), 100);
        assertEquals(2, count);
        assertEquals(2, handle.getProcessedItems());
    }
}
