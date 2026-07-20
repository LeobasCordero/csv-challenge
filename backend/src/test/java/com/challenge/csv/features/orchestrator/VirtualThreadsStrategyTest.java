package com.challenge.csv.features.orchestrator;

import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.orchestrator.handler.impl.VirtualThreadsStrategyHandler;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import org.springframework.jdbc.core.JdbcTemplate;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class VirtualThreadsStrategyTest {

    @Test
    void testSupports() {
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);
        VirtualThreadsStrategyHandler handler = new VirtualThreadsStrategyHandler(jdbcTemplate);

        assertTrue(handler.supports(StrategyEnum.STRATEGY_2_VIRTUAL_THREADS));
        assertFalse(handler.supports(StrategyEnum.STRATEGY_1_PG_COPY));
    }

    @Test
    void testExecute(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("test_vt.csv");
        Files.writeString(file, "id,username\n1,user1\n2,user2\n3,user3\n");

        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);
        VirtualThreadsStrategyHandler handler = new VirtualThreadsStrategyHandler(jdbcTemplate);
        JobHandle handle = new JobHandle("job-vt", "STRATEGY_EXECUTION", 3);

        long count = handler.execute(handle, file.toString(), 2);
        assertEquals(3, count);
        assertEquals(3, handle.getProcessedItems());
    }
}
