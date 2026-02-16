package com.example.fanoutengine.orchestrator;

import com.example.fanoutengine.config.AppConfig;
import com.example.fanoutengine.config.SinkConfig;
import com.example.fanoutengine.core.Record;
import com.example.fanoutengine.ingest.FileIngestionService;
import com.example.fanoutengine.metrics.MetricsRegistry;
import com.example.fanoutengine.sink.Sink;
import com.example.fanoutengine.transform.RecordTransformer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Core orchestrator wiring ingestion, transformation, and sinks together.
 */
public class FanOutOrchestrator {

    private final AppConfig config;
    private final MetricsRegistry metricsRegistry;
    private final FileIngestionService ingestionService;
    private final SinkFactory sinkFactory;

    public FanOutOrchestrator(AppConfig config, MetricsRegistry metricsRegistry) {
        this.config = config;
        this.metricsRegistry = metricsRegistry;
        this.ingestionService = new FileIngestionService();
        this.sinkFactory = SinkFactory.getInstance();
    }

    public void run() throws IOException, InterruptedException {
        int producerBufferSize = config.getProducerBufferSize() > 0 ? config.getProducerBufferSize() : 10_000;
        BlockingQueue<Record> dispatcherQueue = new ArrayBlockingQueue<>(producerBufferSize);
        AtomicBoolean dispatcherDone = new AtomicBoolean(false);

        // Create per-sink queues and workers.
        List<Future<?>> workerFutures = new ArrayList<>();
        ExecutorService sinkExecutor = Executors.newCachedThreadPool();

        List<BlockingQueue<Record>> sinkQueues = new ArrayList<>();

        for (SinkConfig sinkConfig : config.getSinks()) {
            if (!sinkConfig.isEnabled()) {
                continue;
            }
            int bufferSize = sinkConfig.getBufferSize() > 0 ? sinkConfig.getBufferSize() : 5_000;
            BlockingQueue<Record> queue = new ArrayBlockingQueue<>(bufferSize);
            sinkQueues.add(queue);

            Sink<?> sink = sinkFactory.createSink(sinkConfig);
            RecordTransformer<?> transformer = sinkFactory.createTransformer(sinkConfig);
            double rateLimit = sinkConfig.getRateLimitPerSecond() > 0 ? sinkConfig.getRateLimitPerSecond() : 100.0;
            int workers = sinkConfig.getWorkerThreads() > 0 ? sinkConfig.getWorkerThreads() : 2;

            for (int i = 0; i < workers; i++) {
                @SuppressWarnings("unchecked")
                Sink<Object> typedSink = (Sink<Object>) sink;
                @SuppressWarnings("unchecked")
                RecordTransformer<Object> typedTransformer = (RecordTransformer<Object>) transformer;
                SinkWorker<Object> worker = new SinkWorker<>(queue, typedSink, typedTransformer, rateLimit, metricsRegistry, config, dispatcherDone);
                workerFutures.add(sinkExecutor.submit(worker));
            }
        }

        // Dispatcher fan-out: take from dispatcherQueue and put into all sink queues (backpressure via BlockingQueue).
        ExecutorService dispatcherExecutor = Executors.newSingleThreadExecutor();
        Future<?> dispatcherFuture = dispatcherExecutor.submit(() -> {
            try {
                while (true) {
                    Record record = dispatcherQueue.poll(100, TimeUnit.MILLISECONDS);
                    if (record == null) {
                        // Ingestion signals completion by interrupting or ending; we detect completion outside.
                        if (Thread.currentThread().isInterrupted()) {
                            return;
                        }
                        continue;
                    }
                    for (BlockingQueue<Record> sinkQueue : sinkQueues) {
                        sinkQueue.put(record);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        // Ingestion in calling thread (could also be separate thread).
        try {
            ingestionService.ingest(config, dispatcherQueue);
        } finally {
            // Stop dispatcher after ingestion completes.
            dispatcherFuture.cancel(true);
            dispatcherExecutor.shutdownNow();
            dispatcherDone.set(true);
        }

        // Wait for sink workers to drain and finish.
        sinkExecutor.shutdown();
        sinkExecutor.awaitTermination(1, TimeUnit.MINUTES);
    }
}

