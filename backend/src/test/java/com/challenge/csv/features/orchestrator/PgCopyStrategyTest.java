package com.challenge.csv.features.orchestrator;

import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.orchestrator.handler.impl.PgCopyStrategyHandler;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

class PgCopyStrategyTest {

    @Test
    void testSupports() {
        DataSource dataSource = Mockito.mock(DataSource.class);
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);
        PgCopyStrategyHandler handler = new PgCopyStrategyHandler(dataSource, jdbcTemplate);

        assertTrue(handler.supports(StrategyEnum.STRATEGY_1_PG_COPY));
        assertFalse(handler.supports(StrategyEnum.STRATEGY_2_VIRTUAL_THREADS));
    }

    @Test
    void testExecuteWithFallback(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("test.csv");
        Files.writeString(file, "id,username\n1,user1\n2,user2\n");

        DataSource dataSource = Mockito.mock(DataSource.class);
        Connection conn = Mockito.mock(Connection.class);
        Mockito.when(dataSource.getConnection()).thenReturn(conn);
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);

        PgCopyStrategyHandler handler = new PgCopyStrategyHandler(dataSource, jdbcTemplate);
        JobHandle handle = new JobHandle("job-1", "STRATEGY_EXECUTION", 2);

        long count = handler.execute(handle, file.toString(), 100);
        assertEquals(2, count);
        assertEquals(2, handle.getProcessedItems());
    }

    @Test
    void testExecuteFileNotFound() {
        DataSource dataSource = Mockito.mock(DataSource.class);
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);
        PgCopyStrategyHandler handler = new PgCopyStrategyHandler(dataSource, jdbcTemplate);
        JobHandle handle = new JobHandle("job-1", "STRATEGY_EXECUTION", 0);

        assertThrows(IllegalArgumentException.class, () -> handler.execute(handle, "nonexistent.csv", 100));
    }
}
