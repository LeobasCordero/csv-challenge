package com.challenge.csv.features.orchestrator;

import com.challenge.csv.features.jobcontrol.registry.JobHandle;
import com.challenge.csv.features.orchestrator.handler.impl.RedpandaStrategyHandler;
import com.challenge.csv.features.orchestrator.model.StrategyEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import org.springframework.kafka.core.KafkaTemplate;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RedpandaStrategyTest {

    @Test
    void testSupports() {
        RedpandaStrategyHandler handler = new RedpandaStrategyHandler(Optional.empty());
        assertTrue(handler.supports(StrategyEnum.STRATEGY_3_REDPANDA));
        assertFalse(handler.supports(StrategyEnum.STRATEGY_4_UNIX_SHELL));
    }

    @Test
    void testExecuteWithFallback(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("test_redpanda.csv");
        Files.writeString(file, "id,username\n1,user1\n2,user2\n");

        RedpandaStrategyHandler handler = new RedpandaStrategyHandler(Optional.empty());
        JobHandle handle = new JobHandle("job-rp", "STRATEGY_EXECUTION", 2);

        long count = handler.execute(handle, file.toString(), 100);
        assertEquals(2, count);
        assertEquals(2, handle.getProcessedItems());
    }

    @Test
    void testExecuteWithKafkaTemplate(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("test_redpanda_kafka.csv");
        Files.writeString(file, "id,username\n1,user1\n");

        @SuppressWarnings("unchecked")
        KafkaTemplate<String, String> kafkaTemplate = Mockito.mock(KafkaTemplate.class);
        RedpandaStrategyHandler handler = new RedpandaStrategyHandler(Optional.of(kafkaTemplate));
        JobHandle handle = new JobHandle("job-rp-k", "STRATEGY_EXECUTION", 1);

        long count = handler.execute(handle, file.toString(), 100);
        assertEquals(1, count);
        Mockito.verify(kafkaTemplate, Mockito.times(1)).send(Mockito.eq("csv-ingestion-events"), Mockito.anyString(), Mockito.anyString());
    }

    @Test
    void testExecuteWithKafkaTemplateErrorFallback(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("test_redpanda_err.csv");
        Files.writeString(file, "id,username\n1,user1\n2,user2\n");

        @SuppressWarnings("unchecked")
        KafkaTemplate<String, String> kafkaTemplate = Mockito.mock(KafkaTemplate.class);
        com.challenge.csv.features.logs.service.LogStreamService logStreamService = Mockito.mock(com.challenge.csv.features.logs.service.LogStreamService.class);
        Mockito.when(kafkaTemplate.send(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenThrow(new RuntimeException("Kafka unreachable"));

        RedpandaStrategyHandler handler = new RedpandaStrategyHandler(Optional.of(kafkaTemplate), logStreamService);
        JobHandle handle = new JobHandle("job-rp-err", "STRATEGY_EXECUTION", 2);

        long count = handler.execute(handle, file.toString(), 100);
        assertEquals(2, count);
    }

    @Test
    void testExecuteCancelled(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("test_redpanda_cancel.csv");
        Files.writeString(file, "id,username\n1,user1\n");

        RedpandaStrategyHandler handler = new RedpandaStrategyHandler(Optional.empty());
        JobHandle handle = new JobHandle("job-rp-cancel", "STRATEGY_EXECUTION", 1);
        handle.setCancelled(true);

        long count = handler.execute(handle, file.toString(), 100);
        assertEquals(0, count);
    }
}
