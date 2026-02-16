# Architecture Documentation

## System Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                      Fan-Out Engine                             │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
        ┌─────────────────────────────────────┐
        │     FileIngestionService            │
        │  (Streams CSV/JSONL line-by-line)   │
        └─────────────────────────────────────┘
                              │
                              ▼
        ┌─────────────────────────────────────┐
        │   Dispatcher Queue (Bounded)       │
        │   (Backpressure Control)            │
        └─────────────────────────────────────┘
                              │
                              ▼
        ┌─────────────────────────────────────┐
        │      Fan-Out Dispatcher            │
        │  (Distributes to all sink queues)  │
        └─────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        │                     │                     │
        ▼                     ▼                     ▼
┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│  Sink Queue  │    │  Sink Queue  │    │  Sink Queue  │
│   (REST)     │    │   (gRPC)     │    │   (MQ/DB)    │
└──────────────┘    └──────────────┘    └──────────────┘
        │                     │                     │
        ▼                     ▼                     ▼
┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│ Sink Workers │    │ Sink Workers │    │ Sink Workers │
│ (Rate Limit) │    │ (Rate Limit) │    │ (Rate Limit) │
└──────────────┘    └──────────────┘    └──────────────┘
        │                     │                     │
        ▼                     ▼                     ▼
┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│ Transformer  │    │ Transformer  │    │ Transformer  │
│   (JSON)     │    │ (Protobuf)   │    │  (XML/Map)   │
└──────────────┘    └──────────────┘    └──────────────┘
        │                     │                     │
        ▼                     ▼                     ▼
┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│  Mock REST   │    │  Mock gRPC  │    │ Mock MQ/DB   │
│     Sink     │    │    Sink     │    │    Sink      │
└──────────────┘    └──────────────┘    └──────────────┘
                              │
                              ▼
                    ┌─────────────────┐
                    │ MetricsRegistry │
                    │  (Observability) │
                    └─────────────────┘
```

## Component Responsibilities

### 1. Ingestion Layer
- **FileIngestionService**: Streams input files line-by-line without loading entire file into memory
- Supports CSV (with header) and JSONL formats
- Uses bounded `BlockingQueue` for backpressure

### 2. Transformation Layer
- **Strategy Pattern**: `RecordTransformer<T>` interface
- Each sink type has its own transformer:
  - REST → JSON string
  - gRPC → Protobuf bytes (simulated)
  - Message Queue → XML string
  - Wide-column DB → Map<String, Object>

### 3. Distribution Layer
- **SinkFactory**: Pluggable factory for creating sinks and transformers
- **SinkWorker**: Per-sink worker threads that:
  - Pull records from sink-specific queue
  - Apply rate limiting
  - Transform records
  - Send to sink with retry logic
  - Handle DLQ for failed records

### 4. Orchestration
- **FanOutOrchestrator**: Coordinates all components
- Manages thread pools and queues
- Ensures graceful shutdown

### 5. Observability
- **MetricsRegistry**: Thread-safe metrics collection
- Tracks: processed, succeeded, failed, throughput
- Per-sink statistics

## Design Patterns Used

1. **Strategy Pattern**: `RecordTransformer<T>` for different transformation strategies
2. **Factory Pattern**: `SinkFactory` for creating sinks and transformers
3. **Observer Pattern**: `MetricsRegistry` observes and records sink events
4. **Producer-Consumer**: Bounded queues with backpressure

## Concurrency Model

- **Virtual Threads Ready**: Uses `ExecutorService` which can be swapped to virtual threads
- **Thread Pools**: Separate pools for sinks and dispatcher
- **Bounded Queues**: All queues are bounded to prevent OOM
- **Rate Limiting**: Token-bucket style limiter per sink

## Memory Management

- **Streaming**: Files processed line-by-line
- **Bounded Buffers**: All queues have fixed capacity
- **No Accumulation**: Records flow through, not accumulated
- **Tested**: Runs with `-Xmx512m` even for 100GB+ files
