package com.example.fanoutengine.sink;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SimpleRateLimiterTest {

    @Test
    void respectsRateLimit() throws InterruptedException {
        double permitsPerSecond = 10.0;
        SimpleRateLimiter limiter = new SimpleRateLimiter(permitsPerSecond);

        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 5; i++) {
            limiter.acquire();
        }
        long elapsed = System.currentTimeMillis() - startTime;

        // Should take at least some time (not instant)
        // With 10 permits/sec, 5 permits should take roughly 0.5 seconds
        assertTrue(elapsed >= 400, "Rate limiter should throttle requests");
    }

    @Test
    void allowsConcurrentAcquisition() throws InterruptedException {
        double permitsPerSecond = 100.0;
        SimpleRateLimiter limiter = new SimpleRateLimiter(permitsPerSecond);
        int threads = 5;
        int permitsPerThread = 10;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threads);
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < threads; i++) {
            new Thread(() -> {
                try {
                    startLatch.await();
                    for (int j = 0; j < permitsPerThread; j++) {
                        limiter.acquire();
                        successCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        startLatch.countDown();
        boolean completed = doneLatch.await(5, TimeUnit.SECONDS);

        assertTrue(completed, "All threads should complete");
        assertTrue(successCount.get() == threads * permitsPerThread, "All permits should be acquired");
    }
}
