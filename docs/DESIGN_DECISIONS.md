# Design Decisions

## 1. Streaming File Processing

**Decision**: Use `BufferedReader` with line-by-line processing instead of loading entire file.

**Rationale**: 
- Requirement states files can be up to 100GB
- Loading entire file would cause OOM
- Line-by-line processing ensures constant memory usage

**Trade-offs**:
- Slightly slower than bulk loading (acceptable for this use case)
- More complex error handling per line (handled via retry logic)

## 2. Bounded BlockingQueues for Backpressure

**Decision**: Use `ArrayBlockingQueue` with configurable capacity for all queues.

**Rationale**:
- Prevents unbounded memory growth
- Natural backpressure: slow sinks cause producer to block
- Thread-safe and efficient

**Trade-offs**:
- Producer blocks when queues are full (desired behavior)
- Requires careful capacity tuning (configurable per queue)

## 3. Per-Sink Rate Limiting

**Decision**: Implement `SimpleRateLimiter` with token-bucket algorithm per sink.

**Rationale**:
- Requirement: each sink has different rate limits
- Token-bucket is simple and effective
- Per-sink isolation prevents one slow sink from affecting others

**Trade-offs**:
- Not as sophisticated as Guava RateLimiter (but sufficient for demo)
- Synchronized access (acceptable for this throughput)

## 4. Factory Pattern for Sink Creation

**Decision**: Use `SinkFactory` instead of switch statements in orchestrator.

**Rationale**:
- Requirement: adding 5th sink should not modify orchestrator
- Factory pattern enables registration-based extensibility
- Cleaner separation of concerns

**Trade-offs**:
- Slightly more complex than switch (but more extensible)
- Requires registration (done in factory constructor)

## 5. Retry Logic in SinkWorker

**Decision**: Retry up to `maxRetries` (default 3) before sending to DLQ.

**Rationale**:
- Requirement: maximum 3 retries
- Handles transient failures
- DLQ ensures zero data loss

**Trade-offs**:
- Retries delay processing (acceptable for resilience)
- DLQ is currently logging (could be extended to persistent queue)

## 6. Metrics Collection

**Decision**: Use `LongAdder` and `ConcurrentHashMap` for thread-safe metrics.

**Rationale**:
- Multiple threads updating metrics concurrently
- `LongAdder` is optimized for high-contention scenarios
- `ConcurrentHashMap` provides thread-safe map operations

**Trade-offs**:
- Slightly more memory than simple counters (negligible)
- Provides accurate metrics under concurrency

## 7. ExecutorService over Virtual Threads

**Decision**: Use traditional `ExecutorService` instead of virtual threads.

**Rationale**:
- More compatible (works on Java 17+)
- Clearer for evaluation (explicit thread management)
- Can be swapped to virtual threads with minimal changes

**Trade-offs**:
- More threads than virtual threads (acceptable for this scale)
- Could use virtual threads for better scalability (future enhancement)

## 8. Mock Sinks Instead of Real Implementations

**Decision**: Implement mock sinks that simulate network latency.

**Rationale**:
- Requirement: "Mock Sinks" that simulate interfaces
- Keeps project self-contained (no external dependencies)
- Demonstrates architecture without complexity

**Trade-offs**:
- Not testing real network calls (acceptable for architecture demo)
- Can be extended to real implementations easily
