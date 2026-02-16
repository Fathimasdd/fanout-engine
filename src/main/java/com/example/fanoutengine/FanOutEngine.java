package com.example.fanoutengine;

import com.example.fanoutengine.config.AppConfig;
import com.example.fanoutengine.config.ConfigLoader;
import com.example.fanoutengine.metrics.MetricsRegistry;
import com.example.fanoutengine.orchestrator.FanOutOrchestrator;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Application entrypoint.
 */
public class FanOutEngine {

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage: java -jar fanout-engine.jar <path-to-config.yaml>");
            System.exit(1);
        }
        String configPath = args[0];
        AppConfig config = loadConfig(configPath);
        MetricsRegistry metrics = new MetricsRegistry();

        FanOutOrchestrator orchestrator = new FanOutOrchestrator(config, metrics);

        int intervalSeconds = config.getMetricsIntervalSeconds() > 0 ? config.getMetricsIntervalSeconds() : 5;
        ScheduledExecutorService metricsScheduler = Executors.newSingleThreadScheduledExecutor();
        metricsScheduler.scheduleAtFixedRate(() -> printMetrics(metrics), intervalSeconds, intervalSeconds, TimeUnit.SECONDS);

        try {
            orchestrator.run();
        } finally {
            // Give metrics a chance to print final snapshot.
            printMetrics(metrics);
            metricsScheduler.shutdownNow();
        }
    }

    private static AppConfig loadConfig(String path) throws IOException {
        return ConfigLoader.load(path);
    }

    private static void printMetrics(MetricsRegistry metrics) {
        System.out.println("=== Status @ " + Instant.now() + " ===");
        System.out.println("Total processed: " + metrics.getTotalProcessed());
        System.out.println("Total succeeded: " + metrics.getTotalSucceeded());
        System.out.println("Total failed   : " + metrics.getTotalFailed());
        System.out.printf("Throughput     : %.2f records/sec%n", metrics.getThroughputPerSecond());

        // Collect all sink names from both success and failure maps
        java.util.Set<String> allSinks = new java.util.HashSet<>(metrics.getSinkSuccess().keySet());
        allSinks.addAll(metrics.getSinkFailure().keySet());

        for (String sink : allSinks) {
            long succ = metrics.getSinkSuccess().getOrDefault(sink, new java.util.concurrent.LongAdder()).sum();
            long fail = metrics.getSinkFailure().getOrDefault(sink, new java.util.concurrent.LongAdder()).sum();
            System.out.println("Sink " + sink + " -> success=" + succ + ", failure=" + fail);
        }
    }
}

