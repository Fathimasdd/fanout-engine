# Build Instructions for Reviewers

## Quick Verification

This project can be built and tested in multiple ways:

### Method 1: GitHub Actions (Recommended - No Local Setup Needed)

1. Check the **Actions** tab in this repository
2. Verify the latest workflow run completed successfully (green checkmark)
3. Download the JAR artifact from the workflow run
4. Run: `java -Xmx512m -jar fanout-engine-1.0.0-SNAPSHOT.jar src/main/resources/application-sample.yaml`

### Method 2: Local Build (Requires Maven)

If you have Maven installed locally:

```bash
# Clone the repository
git clone <repo-url>
cd fanoutengine

# Build and test
mvn clean test package

# Run the application
java -Xmx512m -jar target/fanout-engine-1.0.0-SNAPSHOT.jar src/main/resources/application-sample.yaml
```

### Method 3: Docker (Alternative)

If you prefer Docker:

```dockerfile
# Dockerfile (if needed)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/fanout-engine-*.jar app.jar
ENTRYPOINT ["java", "-Xmx512m", "-jar", "app.jar"]
```

## Verification Checklist

- ✅ `pom.xml` is present and valid
- ✅ All source files are in `src/main/java/`
- ✅ All test files are in `src/test/java/`
- ✅ Sample config file: `src/main/resources/application-sample.yaml`
- ✅ Sample input file: `data/sample-input.csv`
- ✅ GitHub Actions workflow builds successfully
- ✅ Tests pass (check Actions tab or run `mvn test`)

## Expected Output

When running the application, you should see:

```
=== Status @ 2026-02-16T12:00:00Z ===
Total processed: 3
Total succeeded: 12
Total failed   : 0
Throughput     : X.XX records/sec
Sink restSink(REST:...) -> success=3, failure=0
Sink grpcSink(gRPC:...) -> success=3, failure=0
...
```

## Troubleshooting

- **Maven not found**: Use GitHub Actions instead (Method 1)
- **Java version error**: Ensure Java 21+ is installed
- **Tests fail**: Check the Actions tab for detailed error messages
- **JAR not found**: The JAR is created in `target/` directory after `mvn package`
