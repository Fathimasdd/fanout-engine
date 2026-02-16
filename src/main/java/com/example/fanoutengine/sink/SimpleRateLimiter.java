package com.example.fanoutengine.sink;

import java.util.concurrent.TimeUnit;

/**
 * Token-bucket style rate limiter.
 * Simple implementation for throttling requests per sink.
 */
public class SimpleRateLimiter {

    private final double permitsPerSecond;
    private double storedPermits;
    private long lastRefillTimeNanos;

    public SimpleRateLimiter(double permitsPerSecond) {
        if (permitsPerSecond <= 0) {
            throw new IllegalArgumentException("permitsPerSecond must be > 0");
        }
        this.permitsPerSecond = permitsPerSecond;
        this.storedPermits = permitsPerSecond;
        this.lastRefillTimeNanos = System.nanoTime();
    }

    public void acquire() throws InterruptedException {
        while (true) {
            double waitSeconds;
            synchronized (this) {
                refill();
                if (storedPermits >= 1.0) {
                    storedPermits -= 1.0;
                    return;
                }
                double missing = 1.0 - storedPermits;
                waitSeconds = missing / permitsPerSecond;
            }
            long sleepNanos = (long) (waitSeconds * 1_000_000_000L);
            if (sleepNanos > 0) {
                TimeUnit.NANOSECONDS.sleep(sleepNanos);
            }
        }
    }

    private void refill() {
        long now = System.nanoTime();
        double elapsedSeconds = (now - lastRefillTimeNanos) / 1_000_000_000.0;
        if (elapsedSeconds <= 0) {
            return;
        }
        double addedPermits = elapsedSeconds * permitsPerSecond;
        storedPermits = Math.min(permitsPerSecond, storedPermits + addedPermits);
        lastRefillTimeNanos = now;
    }
}

