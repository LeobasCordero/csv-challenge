package com.challenge.csv.features.orchestrator;

import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.logs.service.LogStreamService;
import com.challenge.csv.features.orchestrator.handler.impl.UnixShellStrategyHandler;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class UnixShellStrategyTest {

    @Test
    void testSupports() {
        UnixShellStrategyHandler handler = new UnixShellStrategyHandler();
        assertTrue(handler.supports(StrategyEnum.STRATEGY_4_UNIX_SHELL));
        assertFalse(handler.supports(StrategyEnum.STRATEGY_5_DUCKDB));
    }

    @Test
    void testExecuteFallback(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("test_shell.csv");
        Files.writeString(file, "id,username\n1,user1\n2,user2\n");

        LogStreamService logStreamService = Mockito.mock(LogStreamService.class);
        UnixShellStrategyHandler handler = new UnixShellStrategyHandler(logStreamService);
        JobHandle handle = new JobHandle("job-sh", "STRATEGY_EXECUTION", 2);

        long count = handler.execute(handle, file.toString(), 100);
        assertEquals(2, count);
        assertEquals(2, handle.getProcessedItems());
    }
}
