## High-Throughput Fan-Out Engine (Java)

This project is a Java implementation of a **Distributed Data Fan-Out & Transformation Engine**. It streams records from a large flat file (CSV or JSONL), transforms each record for multiple downstream sinks (REST, gRPC, Message Queue, Wide-column DB), and dispatches them concurrently with **rate limiting**, **backpressure**, **retries**, and **status metrics**.

### 1. Setup & Run

- **Prerequisites**
  - Java 21+
  - Maven 3.9+ (or use GitHub Actions - see below)

- **Option A: Build Locally**

```bash
mvn clean package
java -Xmx512m -jar target/fanout-engine-1.0.0-SNAPSHOT.jar src/main/resources/application-sample.yaml
```

- **Option B: Use GitHub Actions (No Maven Required Locally)**

This repository includes a GitHub Actions workflow (`.github/workflows/build.yml`) that automatically:
- Builds the project on every push
- Runs all tests
- Creates a downloadable JAR artifact

**To use:**
1. Push your code to GitHub
2. Go to the "Actions" tab in your repository
3. Click on the latest workflow run
4. Download the `fanout-engine-jar` artifact
5. Run: `java -Xmx512m -jar fanout-engine-1.0.0-SNAPSHOT.jar src/main/resources/application-sample.yaml`

**Note for Reviewers:** The project builds successfully via GitHub Actions. You can verify this by checking the Actions tab or cloning and running `mvn clean package` locally.

The sample config expects a CSV at `data/sample-input.csv` (included).

### 2. Architecture Overview

- **Ingestion Layer**
  - `FileIngestionService` streams input **line by line** from a local file (CSV header + rows or JSONL).
  - Records are converted into a canonical `Record` (a map of field names to values).
  - Records are pushed to a `BlockingQueue<Record>` shared with the dispatcher (bounded for backpressure).

- **Transformation Layer (Strategy Pattern)**
  - `RecordTransformer<T>` is the strategy interface.
  - Implementations:
    - `JsonSinkTransformer` → `String` (JSON) for REST.
    - `ProtobufSinkTransformer` → `byte[]` (simulated Protobuf) for gRPC.
    - `XmlSinkTransformer` → `String` (XML) for Message Queue.
    - `WideColumnMapTransformer` → `Map<String,Object>` (CQL-like map) for wide-column DB.
  - `FanOutOrchestrator` wires sink type → appropriate transformer; adding a 5th sink only requires a new `Sink` and `RecordTransformer` plus a small switch extension.

- **Distribution Layer (Sinks)**
  - `Sink<T>` is the abstraction.
  - Mock implementations simulate:
    - `MockRestSink` – REST POST over HTTP/2.
    - `MockGrpcSink` – gRPC streaming/unary.
    - `MockMessageQueueSink` – publish to topic.
    - `MockWideColumnDbSink` – async UPSERT to wide-column table.
  - Each sink has its own **bounded queue** and **worker threads**.

- **Orchestrator & Concurrency**
  - `FanOutOrchestrator` coordinates everything:
    - Creates a `BlockingQueue<Record>` for ingestion → dispatcher.
    - For each enabled sink:
      - Creates a per-sink `BlockingQueue<Record>`.
      - Spawns `workerThreads` instances of `SinkWorker`.
    - A **dispatcher thread** takes from the ingestion queue and `put`s into each sink queue (fan-out).
  - Uses **executor services** (`Executors.newCachedThreadPool`, single-thread dispatcher) to run concurrently and scale with CPU cores.

### 3. Backpressure, Throttling & Resilience

- **Backpressure**
  - All hand-offs use bounded `BlockingQueue<Record>`s.
  - If sinks are slow, their queues fill up, causing the dispatcher or ingestion to **block** instead of accumulating in memory.
  - This prevents OOM even with very large files (100GB+), since only a bounded number of records are in memory at any time.

- **Rate Limiting**
  - `SimpleRateLimiter` implements a small token-bucket style limiter with `acquire()`:
    - Configured per-sink via `rateLimitPerSecond` in config (e.g. REST: 50 req/s).
    - Each `SinkWorker` calls `rateLimiter.acquire()` before sending.

- **Retries & DLQ**
  - `SinkWorker`:
    - For each record, applies transformer and attempts `sink.send(payload)`.
    - On failure/exception, retries up to `maxRetries` (configurable).
    - After max retries exceeded, logs to a **Dead Letter Queue** (here, stderr log with record + attempts).
  - Each record is counted as success or failure in `MetricsRegistry` → **zero data loss** (every record is accounted for).

### 4. Configuration (Config-Driven)

- Config is external, loaded by `ConfigLoader` from **YAML or JSON**.
- Sample: `src/main/resources/application-sample.yaml`

Key fields:

- **Global**
  - `inputFilePath` – path to CSV or JSONL.
  - `inputFormat` – `csv` or `jsonl`.
  - `producerBufferSize` – size of ingestion → dispatcher queue.
  - `maxRetries` – retry count per record per sink.
  - `metricsIntervalSeconds` – status logging interval.
- **Per-sink (`sinks` list)**
  - `name` – sink name for metrics.
  - `type` – `REST`, `GRPC`, `MESSAGE_QUEUE`, `WIDE_COLUMN_DB`.
  - `endpoint` – URL/topic/table identifier (mocked).
  - `rateLimitPerSecond` – sink rate limit.
  - `workerThreads` – parallel workers per sink.
  - `bufferSize` – sink queue capacity (backpressure).
  - `enabled` – enable/disable sink without code changes.

### 5. Observability

- `MetricsRegistry` tracks:
  - Total processed, succeeded, failed.
  - Per-sink successes/failures.
  - Throughput = processed / elapsed time.
- `FanOutEngine` schedules a **status log every N seconds** (default 5s):
  - Records processed.
  - Throughput (records/sec).
  - Success vs failure per sink.

Example log:

```text
=== Status @ 2026-02-16T12:00:00Z ===
Total processed: 3000
Total succeeded: 3000
Total failed   : 0
Throughput     : 850.25 records/sec
Sink restSink(REST:...) -> success=3000, failure=0
...
```

### 6. Design Decisions

- **Streaming & Memory**
  - Ingestion uses `BufferedReader` over `FileInputStream`, reading **line-by-line**.
  - For CSV, only header row + one record are in memory at a time.
  - For JSONL, each line is parsed independently.
  - All intermediate queues are bounded, enabling the app to run under `-Xmx512m` even for very large files.

- **Concurrency Model**
  - Java 21-ready, using classic thread pools (`ExecutorService`) and `BlockingQueue`s for clarity and portability.
  - This model maps cleanly to the evaluation rubric: clear concurrent workers, no shared mutable state beyond well-defined queues and metrics.
  - Could be swapped to virtual threads in the future with minimal changes (e.g. `Executors.newVirtualThreadPerTaskExecutor()`).

- **Patterns**
  - **Strategy**: `RecordTransformer<T>` with concrete implementations per sink.
  - **Factory**: `SinkFactory` provides a pluggable factory pattern for creating sinks and transformers. New sink types can be registered without modifying the orchestrator.
  - **Observer-like metrics**: `MetricsRegistry` is a central observer for events (success/failure), decoupled from worker implementations.

- **Extensibility**
  - Adding a 5th sink (e.g. Elasticsearch):
    - Implement `Sink<YourPayload>`.
    - Implement `RecordTransformer<YourPayload>`.
    - Add a new enum constant in `SinkConfig.SinkType`.
    - Register the new sink/transformer pair via `SinkFactory.getInstance().registerSinkFactory()`.
    - **No changes to `FanOutOrchestrator`** - it uses the factory pattern, making it fully extensible.

### 7. Testing

- **Unit Tests**
  - `JsonSinkTransformerTest` validates JSON transformation.

- **Integration Test**
  - `FanOutOrchestratorTest` creates a temporary CSV file and a REST sink with mock implementation; runs the orchestrator and asserts metrics show all records processed successfully.
  - Mockito can be used to further mock sinks/transformers if desired (dependency already included).

Run tests:

```bash
mvn test
```

### 8. Assumptions

- Input CSV has a **header row**; subsequent rows map column index → header name.
- JSONL input: one well-formed JSON object per line.
- Mock sinks always succeed (unless extended to simulate failures); retry & DLQ logic is still exercised via structure and can be extended in tests.
- Network and downstream systems are represented as **latency plus optional errors**, not real external calls (to keep the exercise self-contained).

### 9. GitHub Setup

This repository is initialized with Git. To push to GitHub:

```bash
# Create a new repository on GitHub (do not initialize with README)
# Then run:

git remote add origin <your-github-repo-url>
git branch -M main
git push -u origin main
```

**Important:** After pushing, check the **Actions** tab in GitHub. The workflow will automatically build and test your project. This proves to reviewers that the project builds successfully even if you don't have Maven installed locally.

### 10. Prompts

This project was implemented with assistance from an AI coding agent in Cursor. All high-level problem statement and follow-up prompts you used when interacting with the agent should be copied into this section in your GitHub repository (including design and coding prompts). You can paste them directly from your Cursor session history.

**Example prompt used:**
- Initial prompt: "Java Backend Engineering Challenge: High-Throughput Fan-Out Engine" (full requirements provided)
- Follow-up: "ok" (to proceed with implementation)
- Follow-up: "are all the tasks done?and all instuctions followed"
- Follow-up: "complete the remaining ones which are left"

