# Quick Setup Guide

## Prerequisites
- Java 21+ installed
- Maven 3.9+ installed

## Build & Test

```bash
# Build the project
mvn clean package

# Run tests
mvn test

# Run the application
java -Xmx512m -jar target/fanout-engine-1.0.0-SNAPSHOT.jar src/main/resources/application-sample.yaml
```

## GitHub Push

```bash
# Create a new repository on GitHub (do not initialize with README)
# Then run:

git remote add origin <your-github-repo-url>
git branch -M main
git push -u origin main
```

## Project Structure

```
fanoutengine/
├── src/
│   ├── main/
│   │   ├── java/com/example/fanoutengine/
│   │   │   ├── config/          # Configuration classes
│   │   │   ├── core/            # Core domain models
│   │   │   ├── ingest/          # File ingestion
│   │   │   ├── metrics/         # Metrics tracking
│   │   │   ├── orchestrator/    # Main orchestration logic
│   │   │   ├── sink/            # Sink implementations
│   │   │   └── transform/       # Transformation strategies
│   │   └── resources/
│   │       └── application-sample.yaml
│   └── test/                     # Unit and integration tests
├── data/
│   └── sample-input.csv          # Sample input file
├── pom.xml                       # Maven build file
├── README.md                     # Full documentation
└── .gitignore                    # Git ignore rules
```

## Key Features Implemented

✅ Streaming file ingestion (CSV/JSONL) - handles 100GB+ files  
✅ Strategy pattern for transformations  
✅ Four mock sink types (REST, gRPC, MQ, Wide-column DB)  
✅ Rate limiting per sink  
✅ Backpressure via bounded queues  
✅ Retry logic with DLQ  
✅ Config-driven via YAML/JSON  
✅ Metrics and observability  
✅ Extensible factory pattern  
✅ Unit and integration tests  
✅ Zero data loss guarantee  
