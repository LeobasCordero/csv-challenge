package com.challenge.csv.features.orchestrator;

import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.orchestrator.handler.impl.PgCopyStrategyHandler;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import org.postgresql.PGConnection;
import org.postgresql.copy.CopyManager;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.io.InputStream;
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
    void testExecuteWithPgCopyManager(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("test_pg.csv");
        Files.writeString(file, "id,username\n1,user1\n2,user2\n3,user3\n");

        DataSource dataSource = Mockito.mock(DataSource.class);
        Connection conn = Mockito.mock(Connection.class);
        PGConnection pgConn = Mockito.mock(PGConnection.class);
        CopyManager copyManager = Mockito.mock(CopyManager.class);

        Mockito.when(dataSource.getConnection()).thenReturn(conn);
        Mockito.when(conn.isWrapperFor(PGConnection.class)).thenReturn(true);
        Mockito.when(conn.unwrap(PGConnection.class)).thenReturn(pgConn);
        Mockito.when(pgConn.getCopyAPI()).thenReturn(copyManager);

        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);
        PgCopyStrategyHandler handler = new PgCopyStrategyHandler(dataSource, jdbcTemplate);
        JobHandle handle = new JobHandle("job-pg", "STRATEGY_EXECUTION", 3);

        long count = handler.execute(handle, file.toString(), 2);
        assertEquals(3, count);
        Mockito.verify(copyManager, Mockito.atLeastOnce()).copyIn(Mockito.anyString(), Mockito.any(InputStream.class));
    }

    @Test
    void testExecuteCancelled(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("test_cancel.csv");
        Files.writeString(file, "id,username\n1,user1\n2,user2\n");

        DataSource dataSource = Mockito.mock(DataSource.class);
        Connection conn = Mockito.mock(Connection.class);
        Mockito.when(dataSource.getConnection()).thenReturn(conn);
        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);

        PgCopyStrategyHandler handler = new PgCopyStrategyHandler(dataSource, jdbcTemplate);
        JobHandle handle = new JobHandle("job-cancel", "STRATEGY_EXECUTION", 2);
        handle.setCancelled(true);

        long count = handler.execute(handle, file.toString(), 100);
        assertEquals(0, count);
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
