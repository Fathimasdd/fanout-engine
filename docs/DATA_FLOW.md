# Data Flow Diagram

## End-to-End Flow

```
Input File (CSV/JSONL)
    │
    ▼
[FileIngestionService]
    │ (line-by-line)
    ▼
[Record Object] ────┐
    │                │
    ▼                │
[Dispatcher Queue]   │ (bounded, backpressure)
    │                │
    ▼                │
[Fan-Out Dispatcher] │
    │                │
    ├────────┬───────┴───────┬────────┐
    │        │               │        │
    ▼        ▼               ▼        ▼
[Sink Q1] [Sink Q2]     [Sink Q3] [Sink Q4]
    │        │               │        │
    ▼        ▼               ▼        ▼
[Worker]  [Worker]       [Worker]  [Worker]
    │        │               │        │
    ▼        ▼               ▼        ▼
[Rate     [Rate          [Rate     [Rate
 Limiter] Limiter]       Limiter]  Limiter]
    │        │               │        │
    ▼        ▼               ▼        ▼
[Transform][Transform]   [Transform][Transform]
    │        │               │        │
    ▼        ▼               ▼        ▼
[Sink]    [Sink]         [Sink]    [Sink]
    │        │               │        │
    └────────┴───────────────┴────────┘
                    │
                    ▼
            [MetricsRegistry]
                    │
                    ▼
            [Status Logging]
```

## Record Lifecycle

1. **Ingestion**: File line → `Record` object (Map<String, Object>)
2. **Dispatch**: `Record` → All sink queues (fan-out)
3. **Transformation**: `Record` → Sink-specific payload (JSON/Protobuf/XML/Map)
4. **Rate Limiting**: Wait for permit before sending
5. **Sending**: Payload → Mock sink (with retry on failure)
6. **Metrics**: Success/failure recorded
7. **DLQ**: Failed records after max retries logged

## Queue Sizes and Backpressure

- **Dispatcher Queue**: Default 10,000 records
- **Per-Sink Queue**: Default 5,000 records (configurable)
- **Backpressure**: When queue is full, `put()` blocks until space available
- **Memory**: Maximum ~(10,000 + 5,000 × N sinks) records in memory

## Rate Limiting Flow

```
Worker Thread
    │
    ▼
[Acquire Permit] ──→ [Rate Limiter]
    │                      │
    │ (wait if needed)     │ (refill tokens)
    ▼                      │
[Permit Acquired] ←─────────┘
    │
    ▼
[Transform Record]
    │
    ▼
[Send to Sink]
```

## Error Handling Flow

```
Send to Sink
    │
    ▼
[Success?] ──Yes──→ [Record Success]
    │
   No
    │
    ▼
[Retry Count < Max?] ──Yes──→ [Retry]
    │                              │
   No                              │
    │                              │
    ▼                              │
[Record Failure] ←─────────────────┘
    │
    ▼
[Log to DLQ]
```
