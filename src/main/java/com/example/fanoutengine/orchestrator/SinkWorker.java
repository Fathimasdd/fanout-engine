package com.example.fanoutengine.orchestrator;

import com.example.fanoutengine.config.AppConfig;
import com.example.fanoutengine.core.Record;
import com.example.fanoutengine.metrics.MetricsRegistry;
import com.example.fanoutengine.sink.SimpleRateLimiter;
import com.example.fanoutengine.sink.Sink;
import com.example.fanoutengine.transform.RecordTransformer;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Worker that pulls records from its queue, applies the transformer, and sends to a sink with rate limiting and retries.
 */
public class SinkWorker<T> implements Runnable {

    private final BlockingQueue<Record> queue;
    private final Sink<T> sink;
    private final RecordTransformer<T> transformer;
    private final SimpleRateLimiter rateLimiter;
    private final MetricsRegistry metrics;
    private final AppConfig appConfig;
    private final AtomicBoolean dispatcherDone;

    public SinkWorker(BlockingQueue<Record> queue,
                      Sink<T> sink,
                      RecordTransformer<T> transformer,
                      double rateLimitPerSecond,
                      MetricsRegistry metrics,
                      AppConfig appConfig,
                      AtomicBoolean dispatcherDone) {
        this.queue = queue;
        this.sink = sink;
        this.transformer = transformer;
        this.rateLimiter = new SimpleRateLimiter(rateLimitPerSecond);
        this.metrics = metrics;
        this.appConfig = appConfig;
        this.dispatcherDone = dispatcherDone;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Record record = queue.poll();
                if (record == null) {
                    if (dispatcherDone.get() && queue.isEmpty()) {
                        // Graceful shutdown when dispatcher finished and queue drained.
                        break;
                    }
                    // Avoid busy spin.
                    Thread.sleep(5L);
                    continue;
                }

                int maxRetries = Math.max(0, appConfig.getMaxRetries());
                int attempt = 0;
                boolean success = false;
                Exception lastException = null;
                while (attempt <= maxRetries && !success) {
                    attempt++;
                    try {
                        rateLimiter.acquire();
                        T payload = transformer.transform(record);
                        boolean sent = sink.send(payload);
                        if (sent) {
                            metrics.recordSuccess(sink.getName());
                            success = true;
                        } else {
                            // Retry on failure if attempts remain
                            if (attempt > maxRetries) {
                                metrics.recordFailure(sink.getName());
                                logDlq(record, attempt);
                            }
                        }
                    } catch (Exception e) {
                        lastException = e;
                        if (attempt > maxRetries) {
                            metrics.recordFailure(sink.getName());
                            logDlq(record, attempt);
                        }
                    }
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void logDlq(Record record, int attempts) {
        System.err.println("DLQ[" + sink.getName() + "]: record=" + record + ", attempts=" + attempts);
    }
}

