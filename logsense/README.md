# LogSense v1.0

A Java 21 console application for parsing Salesforce debug logs, extracting events and selected governor-limit metrics, and persisting analysis results in SQLite.

## Requirements
- JDK 21
- Maven 3.9+
- No separately installed database server (SQLite is embedded)

Check versions:
```bash
java -version
mvn -version
```

## Build
```bash
mvn clean test package
```

The executable JAR is created at:
```text
target/logsense.jar
```

## Run
Interactive mode:
```bash
java -jar target/logsense.jar
```

CLI mode:
```bash
java -jar target/logsense.jar analyze path/to/salesforce-debug.log
java -jar target/logsense.jar analyze path/to/application.log --format text
java -jar target/logsense.jar analyze path/to/salesforce-debug.log --format salesforce
```

`--format` accepts `auto`, `salesforce`, or `text`. Auto detection is intentionally conservative and uses Salesforce event markers.

The SQLite database is created at `./data/logsense.db`.

## Current milestone
- Reads files line by line (does not load the entire file into memory).
- Parses common Salesforce debug-log event markers.
- Extracts CPU and heap maximum/limit values when present.
- Parses generic text logs for common error/fatal/exception indicators.
- Saves analysis runs, events, and metrics to SQLite.
- Supports interactive and command-line execution.

## Current limitations
This is the initial vertical slice, not yet a complete Salesforce log specification implementation. Salesforce logs contain nested execution contexts and event-specific structures. The current parser extracts a useful subset and preserves source line numbers; later milestones will add structured transaction trees, SOQL text extraction, DML details, Flow/Apex attribution, richer governor-limit handling, search, and exports.

Raw log contents are not stored as a whole file. Extracted event messages may still contain sensitive data. Use sanitized logs and do not commit real customer logs or the generated `data/` directory.

## Project structure
```text
src/main/java/com/logsense/
  cli/                 Console and command-line entry points
  application/          Use-case orchestration
  domain/               Immutable domain models and ports
  parser/                Format-specific parsers and selection
  infrastructure/        SQLite persistence
  reporting/             Console report rendering
```
