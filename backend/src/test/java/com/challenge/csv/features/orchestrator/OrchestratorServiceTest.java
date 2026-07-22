package com.challenge.csv.features.orchestrator;

import com.challenge.csv.features.common.config.StorageProperties;
import com.challenge.csv.features.history.service.HistoryService;
import com.challenge.csv.features.jobcontrol.model.JobStatus;
import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.jobcontrol.registry.JobRegistry;
import com.challenge.csv.features.orchestrator.dto.OrchestrationRequest;
import com.challenge.csv.features.orchestrator.dto.OrchestrationResponse;
import com.challenge.csv.features.orchestrator.handler.StrategyHandler;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import com.challenge.csv.features.orchestrator.service.impl.OrchestratorServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class OrchestratorServiceTest {

    @Test
    void testExecuteStrategySuccess(@TempDir Path tempDir) throws Exception {
        StrategyHandler handler = Mockito.mock(StrategyHandler.class);
        Mockito.when(handler.supports(StrategyEnum.STRATEGY_1_PG_COPY)).thenReturn(true);
        Mockito.when(handler.execute(Mockito.any(), Mockito.anyString(), Mockito.anyInt())).thenReturn(10L);

        JobRegistry jobRegistry = new JobRegistry();
        HistoryService historyService = Mockito.mock(HistoryService.class);
        StorageProperties properties = new StorageProperties();
        properties.setTempDir(tempDir.toString());

        OrchestratorServiceImpl service = new OrchestratorServiceImpl(
                List.of(handler), jobRegistry, historyService, properties
        );

        java.nio.file.Files.writeString(tempDir.resolve("dataset.csv"), "id,username\n1,user\n");
        OrchestrationRequest request = new OrchestrationRequest("dataset.csv", StrategyEnum.STRATEGY_1_PG_COPY, 1000);
        OrchestrationResponse response = service.executeStrategy(request);

        assertNotNull(response.getJobId());
        assertEquals(StrategyEnum.STRATEGY_1_PG_COPY, response.getStrategy());
        assertEquals(JobStatus.RUNNING, response.getStatus());

        Optional<JobHandle> handleOpt = service.getJobHandle(response.getJobId());
        assertTrue(handleOpt.isPresent());
        JobHandle handle = handleOpt.get();

        long limit = System.currentTimeMillis() + 2000;
        while (handle.getStatus() == JobStatus.RUNNING && System.currentTimeMillis() < limit) {
            Thread.sleep(50);
        }
        assertEquals(1, handle.getTotalItems());
    }

    @Test
    void testExecuteStrategyFailed(@TempDir Path tempDir) throws Exception {
        StrategyHandler handler = Mockito.mock(StrategyHandler.class);
        Mockito.when(handler.supports(StrategyEnum.STRATEGY_2_VIRTUAL_THREADS)).thenReturn(true);
        Mockito.when(handler.execute(Mockito.any(), Mockito.anyString(), Mockito.anyInt()))
                .thenThrow(new RuntimeException("Execution failed error"));

        JobRegistry jobRegistry = new JobRegistry();
        HistoryService historyService = Mockito.mock(HistoryService.class);
        StorageProperties properties = new StorageProperties();
        properties.setTempDir(tempDir.toString());

        OrchestratorServiceImpl service = new OrchestratorServiceImpl(
                List.of(handler), jobRegistry, historyService, properties
        );

        java.nio.file.Files.writeString(tempDir.resolve("fail_dataset.csv"), "id,username\n1,user\n");
        OrchestrationRequest request = new OrchestrationRequest("fail_dataset.csv", StrategyEnum.STRATEGY_2_VIRTUAL_THREADS, 1000);
        OrchestrationResponse response = service.executeStrategy(request);

        assertNotNull(response.getJobId());
    }

    @Test
    void testExecuteUnsupportedStrategy() {
        JobRegistry jobRegistry = new JobRegistry();
        HistoryService historyService = Mockito.mock(HistoryService.class);
        StorageProperties properties = new StorageProperties();

        OrchestratorServiceImpl service = new OrchestratorServiceImpl(
                List.of(), jobRegistry, historyService, properties
        );

        OrchestrationRequest request = new OrchestrationRequest("dataset.csv", StrategyEnum.STRATEGY_1_PG_COPY, 1000);
        assertThrows(IllegalArgumentException.class, () -> service.executeStrategy(request));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.EnumSource(StrategyEnum.class)
    void shouldRouteAllSupportedStrategies(StrategyEnum strategy, @TempDir Path tempDir) throws Exception {
        StrategyHandler handler = Mockito.mock(StrategyHandler.class);
        Mockito.when(handler.supports(strategy)).thenReturn(true);
        Mockito.when(handler.execute(Mockito.any(), Mockito.anyString(), Mockito.anyInt())).thenReturn(100L);

        JobRegistry jobRegistry = new JobRegistry();
        HistoryService historyService = Mockito.mock(HistoryService.class);
        StorageProperties properties = new StorageProperties();
        properties.setTempDir(tempDir.toString());

        OrchestratorServiceImpl service = new OrchestratorServiceImpl(
                List.of(handler), jobRegistry, historyService, properties
        );

        java.nio.file.Files.writeString(tempDir.resolve("test.csv"), "id,username\n1,user\n");

        OrchestrationRequest request = new OrchestrationRequest("test.csv", strategy, 500);
        OrchestrationResponse response = service.executeStrategy(request);

        assertNotNull(response.getJobId());
        assertEquals(strategy, response.getStrategy());
    }

    @Test
    void testExecuteStrategyLargeFileEstimate(@TempDir Path tempDir) throws Exception {
        StrategyHandler handler = Mockito.mock(StrategyHandler.class);
        Mockito.when(handler.supports(StrategyEnum.STRATEGY_1_PG_COPY)).thenReturn(true);
        Mockito.when(handler.execute(Mockito.any(), Mockito.anyString(), Mockito.anyInt())).thenReturn(1000L);

        JobRegistry jobRegistry = new JobRegistry();
        HistoryService historyService = Mockito.mock(HistoryService.class);
        StorageProperties properties = new StorageProperties();
        properties.setTempDir(tempDir.toString());

        OrchestratorServiceImpl service = new OrchestratorServiceImpl(
                List.of(handler), jobRegistry, historyService, properties
        );

        java.io.File largeFile = tempDir.resolve("large_dataset.csv").toFile();
        try (java.io.RandomAccessFile raf = new java.io.RandomAccessFile(largeFile, "rw")) {
            raf.setLength(54_000_000L); // 54MB
        }

        OrchestrationRequest request = new OrchestrationRequest("large_dataset.csv", StrategyEnum.STRATEGY_1_PG_COPY, 1000);
        OrchestrationResponse response = service.executeStrategy(request);

        Optional<JobHandle> handleOpt = service.getJobHandle(response.getJobId());
        assertTrue(handleOpt.isPresent());
        JobHandle handle = handleOpt.get();

        long limit = System.currentTimeMillis() + 2000;
        while (handle.getStatus() == JobStatus.RUNNING && System.currentTimeMillis() < limit) {
            Thread.sleep(50);
        }
        assertEquals(300000L, handle.getTotalItems());
    }
}
