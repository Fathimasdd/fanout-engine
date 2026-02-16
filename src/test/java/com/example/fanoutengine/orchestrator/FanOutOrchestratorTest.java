package com.example.fanoutengine.orchestrator;

import com.example.fanoutengine.config.AppConfig;
import com.example.fanoutengine.config.SinkConfig;
import com.example.fanoutengine.metrics.MetricsRegistry;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FanOutOrchestratorTest {

    @Test
    void runsEndToEndWithMockSinks() throws Exception {
        // Create a small temporary CSV file.
        File temp = File.createTempFile("fanout-test", ".csv");
        try (FileWriter writer = new FileWriter(temp)) {
            writer.write("id,name\n");
            writer.write("1,Alice\n");
            writer.write("2,Bob\n");
        }

        AppConfig config = new AppConfig();
        config.setInputFilePath(temp.getAbsolutePath());
        config.setInputFormat("csv");
        config.setProducerBufferSize(10);
        config.setMaxRetries(1);
        config.setMetricsIntervalSeconds(1);

        SinkConfig restSink = new SinkConfig();
        restSink.setName("restSink");
        restSink.setType(SinkConfig.SinkType.REST);
        restSink.setEndpoint("http://localhost/mock");
        restSink.setRateLimitPerSecond(100);
        restSink.setWorkerThreads(1);
        restSink.setBufferSize(10);

        config.setSinks(List.of(restSink));

        MetricsRegistry metrics = new MetricsRegistry();
        FanOutOrchestrator orchestrator = new FanOutOrchestrator(config, metrics);

        orchestrator.run();

        assertTrue(metrics.getTotalProcessed() >= 2);
        assertTrue(metrics.getTotalSucceeded() >= 2);
    }
}

