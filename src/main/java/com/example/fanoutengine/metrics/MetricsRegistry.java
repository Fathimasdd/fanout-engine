package com.example.fanoutengine.metrics;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LongAdder;

/**
 * Thread-safe metrics registry tracking per-sink statistics.
 */
public class MetricsRegistry {

    private final LongAdder totalProcessed = new LongAdder();
    private final LongAdder totalFailed = new LongAdder();
    private final LongAdder totalSucceeded = new LongAdder();

    private final Map<String, LongAdder> sinkSuccess = new ConcurrentHashMap<>();
    private final Map<String, LongAdder> sinkFailure = new ConcurrentHashMap<>();

    private final long startTimeMillis = System.currentTimeMillis();

    public void recordSuccess(String sinkName) {
        totalProcessed.increment();
        totalSucceeded.increment();
        sinkSuccess.computeIfAbsent(sinkName, k -> new LongAdder()).increment();
    }

    public void recordFailure(String sinkName) {
        totalProcessed.increment();
        totalFailed.increment();
        sinkFailure.computeIfAbsent(sinkName, k -> new LongAdder()).increment();
    }

    public long getTotalProcessed() {
        return totalProcessed.sum();
    }

    public long getTotalFailed() {
        return totalFailed.sum();
    }

    public long getTotalSucceeded() {
        return totalSucceeded.sum();
    }

    public double getThroughputPerSecond() {
        long elapsedMillis = Math.max(1L, System.currentTimeMillis() - startTimeMillis);
        return (getTotalProcessed() * 1000.0) / elapsedMillis;
    }

    public Map<String, LongAdder> getSinkSuccess() {
        return sinkSuccess;
    }

    public Map<String, LongAdder> getSinkFailure() {
        return sinkFailure;
    }
}

