# LogSense --- Antigravity Project Implementation Brief

**Project:** LogSense\
**Version:** 1.0\
**Language:** Java 21\
**Build:** Maven\
**Application type:** Console application with both interactive menu and
CLI commands\
**Primary use case:** Salesforce Debug Log analysis\
**Architecture goal:** Salesforce-first, extensible to additional log
formats\
**Database:** SQLite\
**Audience:** A developer building a maintainable project for a Clean
Code / OOP training demonstration

------------------------------------------------------------------------

## 1. Instructions to Antigravity

Act as a senior Java engineer and implement LogSense in the currently
opened workspace.

Treat this document as the project specification. First inspect the
existing repository and its files. Do not blindly overwrite working
code. Preserve useful implementation, identify defects, and improve the
project in small, verifiable steps.

### Required working style

1.  Start by inspecting the complete project structure, `pom.xml`,
    source files, tests, and README.
2.  Check whether Java 21 and Maven are available in the environment.
3.  Establish a baseline by running `mvn clean test`.
4.  Report existing compilation or test failures before changing code.
5.  Implement the project incrementally, keeping the application
    runnable after each meaningful change.
6.  Prefer simple, readable Java over clever abstractions.
7.  Use meaningful names, small methods, explicit error handling, and
    immutable domain objects where appropriate.
8.  Add tests with each feature. Do not postpone all testing until the
    end.
9.  Do not claim a build or test passed unless you actually ran it and
    observed success.
10. If a requirement is ambiguous, make the safest practical decision,
    document it, and continue. Ask only when a decision blocks
    implementation.
11. Do not introduce Spring Boot, a web server, a GUI, cloud services,
    AI APIs, or a network dependency unless explicitly requested.
12. Do not add features just to demonstrate a design pattern. Use
    patterns only where they solve a real design problem.

At the end of each milestone, provide: - What was implemented. -
Important design decisions and their Clean Code / SOLID rationale. -
Files added or changed. - Build and test commands executed, with actual
results. - Known limitations and the next recommended milestone.

------------------------------------------------------------------------

## 2. Product vision

LogSense is a local-first Java console application that reads log files,
extracts structured events and useful metrics, analyzes the extracted
information, and stores analysis history in SQLite.

The first specialist format is **Salesforce Apex Debug Logs**. The
architecture must make it possible to add Java application logs, JSON
logs, and other text-based log formats without rewriting the application
workflow.

LogSense is not merely a line counter or keyword search utility. It
should progressively become a practical developer troubleshooting tool.

### Core workflow

1.  User supplies a log file.
2.  LogSense validates the path and readability.
3.  LogSense detects the format or uses the explicitly requested format.
4.  The selected parser reads the file incrementally.
5.  The parser converts source lines into normalized domain events and
    metrics.
6.  Independent analyzers inspect the parsed information.
7.  The application creates an analysis result.
8.  The result and extracted data are saved transactionally to SQLite.
9.  A console report is displayed.
10. The user can later search or inspect stored analyses.

### Non-goals for the initial version

- No web UI.
- No Salesforce API connection or authentication.
- No automatic upload of logs.
- No remote database.
- No AI-generated root-cause claims.
- No deletion or modification of the original log file.
- No execution of commands found inside log files.

All processing should happen locally.

------------------------------------------------------------------------

## 3. Technology and dependency requirements

Use:

  -----------------------------------------------------------------------
  Area                                Required choice
  ----------------------------------- -----------------------------------
  Language                            Java 21

  Build                               Maven

  Database                            SQLite

  JDBC driver                         Xerial SQLite JDBC

  Logging API                         SLF4J

  Logging implementation              Logback

  Unit testing                        JUnit Jupiter 5

  Mocking                             Mockito only when useful

  JSON support                        Jackson when JSON parsing/export is
                                      implemented

  CLI parsing                         Picocli is optional; a small
                                      hand-written parser is acceptable
                                      initially
  -----------------------------------------------------------------------

Use current stable, mutually compatible dependency versions when
implementing. Pin dependency versions in `pom.xml`; do not use version
ranges or `LATEST`.

Keep the initial dependency set small. Avoid adding a library for
functionality that can be implemented simply and safely with the JDK.

### Maven requirements

The Maven build must: - Compile with Java release 21. - Run unit tests
through Surefire. - Build an executable shaded JAR. - Set
`com.logsense.cli.Main` as the main class. - Keep tests out of the
production artifact where appropriate. - Build reproducibly.

Expected commands:

``` bash
mvn clean test
mvn clean package
java -jar target/logsense.jar
```

If the shaded JAR name or output differs, update the README and commands
consistently.

------------------------------------------------------------------------

## 4. Application interfaces

LogSense must support both interactive and command-line use.

### Interactive mode

Running without arguments:

``` bash
java -jar target/logsense.jar
```

Displays a menu similar to:

``` text
================================================
                 LOGSENSE
          UNIVERSAL LOG INTELLIGENCE
================================================

1. Analyze a log file
2. Analyze multiple log files
3. Search stored analyses
4. View an analysis by ID
5. View error summary
6. View governor limit report
7. Compare two analyses
8. Export a report
9. Settings
0. Exit

Select an option:
```

Menu entries that are not implemented yet must be visibly marked as
planned or unavailable. Do not show non-functional menu choices as if
they work.

### CLI mode

Initial commands:

``` bash
logsense analyze <file>
logsense analyze <file> --format auto
logsense analyze <file> --format salesforce
logsense analyze <file> --format text
logsense history
logsense show <analysis-id>
logsense --help
```

If a native executable launcher named `logsense` is not available,
document the equivalent:

``` bash
java -jar target/logsense.jar analyze <file>
```

CLI requirements: - Validate missing arguments. - Validate unsupported
format values. - Return a non-zero exit code for command failures. -
Print concise errors to stderr. - Do not expose stack traces to normal
users by default. - Provide a help/usage command.

The interactive and CLI interfaces must call the same application
services. Business logic must not be duplicated in the menu and command
handler.

------------------------------------------------------------------------

## 5. Architecture

Use a small layered architecture with dependency inversion.

``` text
com.logsense
├── cli
│   ├── Main
│   ├── InteractiveConsole
│   └── CommandLineHandler
│
├── application
│   ├── LogAnalysisService
│   ├── SearchService
│   ├── AnalysisHistoryService
│   └── ReportExportService
│
├── domain
│   ├── model
│   │   ├── AnalysisResult
│   │   ├── LogEvent
│   │   ├── GovernorMetric
│   │   ├── SourceLocation
│   │   └── AnalysisWarning
│   ├── enums
│   │   ├── LogFormat
│   │   ├── LogLevel
│   │   └── EventCategory
│   └── port
│       ├── LogParser
│       └── AnalysisRepository
│
├── parser
│   ├── ParserFactory
│   ├── FormatDetector
│   ├── salesforce
│   │   └── SalesforceLogParser
│   ├── text
│   │   └── PlainTextLogParser
│   └── json
│       └── JsonLogParser (future)
│
├── analyzer
│   ├── LogAnalyzer
│   ├── ErrorAnalyzer
│   ├── GovernorLimitAnalyzer
│   └── PerformanceAnalyzer
│
├── infrastructure
│   ├── database
│   │   ├── SQLiteDatabase
│   │   ├── SQLiteAnalysisRepository
│   │   └── DatabaseMigrator
│   └── filesystem
│       └── LogFileReader
│
└── reporting
    ├── ConsoleReport
    ├── JsonReportExporter
    └── CsvReportExporter
```

This is a target structure, not a requirement to create empty classes
for every future feature. Add a class when there is real behavior and a
clear responsibility for it.

### Dependency direction

- CLI depends on application services.
- Application services depend on domain models and domain interfaces.
- Parsers implement the parser abstraction.
- SQLite infrastructure implements repository abstractions.
- Domain code must not depend on JDBC, SQLite, console input/output, or
  a CLI framework.
- The application layer must not construct concrete infrastructure
  dependencies internally.
- Wire dependencies in one composition root, such as `Main` or an
  application bootstrap class.

Use constructor injection. Avoid service locators and global mutable
state.

------------------------------------------------------------------------

## 6. Domain model requirements

Use Java records for simple immutable value objects where suitable. Use
regular classes when lifecycle, invariants, or behavior make a class
clearer.

### LogFormat

Initial values:

``` java
AUTO
SALESFORCE
PLAIN_TEXT
JSON
```

JSON may remain unimplemented in the first milestone, but the
application must reject it clearly rather than silently parsing it as
text.

### LogLevel

Initial values:

``` java
TRACE
DEBUG
INFO
WARNING
ERROR
FATAL
UNKNOWN
```

Do not assume Salesforce event names map perfectly to generic severity
levels. Keep the original event type as well as any normalized level.

### LogEvent

Must preserve: - Source line number. - Original event type / normalized
event category. - Normalized severity where available. - Extracted
message or payload. - Optional timestamp when it can be parsed
reliably. - Optional source/context fields when available.

Never invent a timestamp or field that is absent from the source.

### GovernorMetric

Must preserve: - Metric name. - Consumed value. - Limit value, if
present. - Unit. - Source line number. - Whether the metric is measured,
inferred, or unavailable.

Provide a utilization calculation only when the limit is known and
greater than zero.

### AnalysisResult

Must preserve: - File name. - SHA-256 file hash. - Detected/selected
format. - Analysis timestamp. - Total line count. - Parsed events. -
Metrics. - Warnings and parser diagnostics. - Summary counts.

Use defensive copies for collections. Avoid mutable collections leaking
from domain objects.

### AnalysisWarning

Use this for non-fatal issues, such as: - Unrecognized event line. -
Malformed line. - Unsupported event type. - Missing metric. - Truncated
or incomplete input.

The application should continue parsing when one line is malformed,
where safe to do so.

------------------------------------------------------------------------

## 7. Parser design

Define a parser abstraction that is independent of the console and
database.

A possible interface:

``` java
public interface LogParser {
    LogFormat format();
    ParsedLog parse(Path file) throws IOException;
}
```

A parser may use a streaming reader and produce a parsed result. For
large files, do not read the entire file into memory.

### Parser selection

Implement a `FormatDetector` and `ParserFactory`.

Requirements: - `--format salesforce` forces Salesforce parsing. -
`--format text` forces plain-text parsing. - `--format auto` detects
conservatively. - Do not infer Salesforce format from a single arbitrary
pipe character. - Detection should examine a bounded sample of lines for
known Salesforce event markers. - If auto-detection is inconclusive,
either select plain text with a visible warning or ask for an explicit
format in interactive mode. - Never silently select an unrelated parser.

### Salesforce parser

The Salesforce parser must preserve source line numbers and recognize
common event markers, including where present:

- `EXECUTION_STARTED`
- `EXECUTION_FINISHED`
- `CODE_UNIT_STARTED`
- `CODE_UNIT_FINISHED`
- `METHOD_ENTRY`
- `METHOD_EXIT`
- `CONSTRUCTOR_ENTRY`
- `CONSTRUCTOR_EXIT`
- `SOQL_EXECUTE_BEGIN`
- `SOQL_EXECUTE_END`
- `SOSL_EXECUTE_BEGIN`
- `SOSL_EXECUTE_END`
- `DML_BEGIN`
- `DML_END`
- `CALLOUT_REQUEST`
- `CALLOUT_RESPONSE`
- `FLOW_START_INTERVIEW`
- `FLOW_START_INTERVIEW_BEGIN`
- `FLOW_START_INTERVIEW_END`
- `FLOW_ELEMENT_BEGIN`
- `FLOW_ELEMENT_END`
- `EXCEPTION_THROWN`
- `FATAL_ERROR`
- `USER_DEBUG`
- `LIMIT_USAGE`
- `LIMIT_USAGE_FOR_NS`

The exact event inventory may vary by Salesforce log version and
execution context. Preserve unknown event types rather than discarding
all information about them.

### Salesforce line parsing

Salesforce debug log lines commonly contain timestamp, elapsed-time
information, event type, and event-specific fields separated by pipe
delimiters.

Do not assume every line has the same number of fields. Do not split and
discard trailing fields. Parse defensively and preserve the original
line or a safely truncated representation for diagnostics.

Support event lines with varying field counts. Keep parsing logic
isolated and test it against realistic fixtures.

### Governor metrics

Extract only values actually present in the log. Begin with CPU time and
heap size if their summary forms are present, and add other governor
metrics when their source representation is understood.

Potential metrics include: - CPU time. - Heap size. - SOQL query
count. - SOQL query rows. - SOSL queries. - DML statements. - DML
rows. - Callouts. - Future calls. - Queueable jobs. - Email invocations.

Important: - Salesforce governor limits can vary by context and platform
behavior. - Do not hardcode a single universal limit and claim it
applies to every transaction. - If a source line provides
`consumed out of limit`, preserve both values. - If only consumed usage
is present, store the consumed value and leave the limit unknown. -
Never report missing metrics as zero. - Never report a possible warning
as a confirmed governor-limit violation.

------------------------------------------------------------------------

## 8. Analysis engine

Parsing and interpretation must be separate.

The parser extracts facts. Analyzers interpret those facts.

Define an abstraction such as:

``` java
public interface LogAnalyzer {
    AnalysisFindings analyze(ParsedLog parsedLog);
}
```

Initial analyzers:

### ErrorAnalyzer

- Count fatal errors and exceptions.
- Group identical or normalized error messages.
- Preserve the source line of each occurrence.
- Identify repeated errors.
- Avoid treating ordinary text containing the word "error" as a
  confirmed exception in Salesforce mode.

### GovernorLimitAnalyzer

- Summarize known metrics.
- Calculate utilization only when the denominator is known.
- Classify configurable warning thresholds.
- Distinguish warning from confirmed limit exhaustion.
- Include evidence and source line information.

### PerformanceAnalyzer

- Begin with evidence-based observations only.
- Identify high CPU utilization when both consumed and limit values are
  known.
- Identify repeated expensive operations only when timing evidence
  exists.
- Do not claim an operation is slow without a valid basis.
- Make heuristic thresholds configurable and label heuristic findings as
  potential issues.

Each finding should contain: - Finding type. - Severity. - Short
title. - Explanation. - Evidence/source line references. - Whether it is
confirmed or heuristic.

------------------------------------------------------------------------

## 9. SQLite persistence

Use SQLite through JDBC. Do not add an ORM.

Database location by default:

``` text
./data/logsense.db
```

Create the data directory automatically.

### Initial schema

Use schema migrations or a versioned migration mechanism. At minimum,
create:

#### analysis_runs

- `id` INTEGER PRIMARY KEY AUTOINCREMENT
- `file_name` TEXT NOT NULL
- `file_hash` TEXT NOT NULL
- `log_format` TEXT NOT NULL
- `analyzed_at` TEXT NOT NULL
- `total_lines` INTEGER NOT NULL
- `event_count` INTEGER NOT NULL
- `error_count` INTEGER NOT NULL

#### log_events

- `id` INTEGER PRIMARY KEY AUTOINCREMENT
- `analysis_id` INTEGER NOT NULL
- `line_number` INTEGER NOT NULL
- `event_type` TEXT NOT NULL
- `log_level` TEXT NOT NULL
- `message` TEXT
- Foreign key to `analysis_runs(id)`

#### governor_metrics

- `id` INTEGER PRIMARY KEY AUTOINCREMENT
- `analysis_id` INTEGER NOT NULL
- `metric_name` TEXT NOT NULL
- `consumed_value` REAL NOT NULL
- `limit_value` REAL NULL
- `unit` TEXT
- `line_number` INTEGER NULL
- Foreign key to `analysis_runs(id)`

#### analysis_findings

- `id` INTEGER PRIMARY KEY AUTOINCREMENT
- `analysis_id` INTEGER NOT NULL
- `finding_type` TEXT NOT NULL
- `severity` TEXT NOT NULL
- `title` TEXT NOT NULL
- `description` TEXT
- `evidence` TEXT
- `is_heuristic` INTEGER NOT NULL
- Foreign key to `analysis_runs(id)`

Add indexes for `analysis_id`, `event_type`, `log_level`, and file hash
where useful.

### Database requirements

- Use prepared statements for all user/file-derived values.
- Use transactions when saving an analysis and its child records.
- Roll back if any insert fails.
- Enable SQLite foreign-key enforcement on every connection.
- Close JDBC resources with try-with-resources.
- Do not concatenate untrusted input into SQL.
- Add a database schema version.
- Repository methods should expose domain types, not JDBC `ResultSet` or
  `Connection`.

### File hash

Calculate SHA-256 by streaming the file. Do not load the entire file
into memory just to hash it.

A repeated hash should be visible in the report or history. Do not
silently skip an analysis unless the user explicitly requests
deduplication.

------------------------------------------------------------------------

## 10. Security and privacy

Log files can contain sensitive customer information, bearer tokens,
session IDs, email addresses, and other secrets.

Requirements: - Process files locally. - Do not transmit log contents. -
Do not persist the entire raw log by default. - Store extracted messages
only as needed for the product's features. - Add a configurable message
truncation limit for database storage and console display. - Provide a
redaction strategy before export. - Never log full sensitive lines to
application logs by default. - Do not commit real Salesforce logs or
database files. - Add `data/`, `*.db`, and log fixtures containing
sensitive information to `.gitignore` as appropriate. - Include a
warning in the README to use sanitized sample logs.

Redaction should be designed as a replaceable component. Do not claim
that a basic regex removes every possible secret.

------------------------------------------------------------------------

## 11. Console report

An analysis report should show:

``` text
================================================
                 LOGSENSE
================================================

File: sample-salesforce.log
Format: SALESFORCE
Analysis ID: 12

---------------- OVERVIEW -----------------------
Total lines:                 1250
Events extracted:             148
Warnings:                       2

---------------- EXECUTION ----------------------
Execution started:           Yes
Execution finished:          Yes
Code units observed:           3
Method entries:               12

---------------- DATABASE -----------------------
SOQL operations observed:      18
DML operations observed:        4

---------------- ERRORS -------------------------
Fatal errors:                   1
Exceptions:                     2

---------------- GOVERNOR METRICS ---------------
CPU time:              4500 / 10000 ms (45.0%)
Heap size:          3500000 / 6000000 bytes (58.3%)

---------------- FINDINGS -----------------------
[HIGH] Null pointer exception observed at line 412
[WARN] CPU utilization is elevated (if configured threshold is met)

------------------------------------------------
Analysis saved successfully.
================================================
```

The values above are illustrative only. The implementation must derive
output from the actual input.

Rules: - Show unavailable values as `Not present` or `Unknown`, not as
zero. - Do not show Salesforce-only sections for generic logs unless
relevant. - Keep output readable and avoid dumping thousands of lines. -
Show a limited sample of events/findings and indicate how many more
exist.

------------------------------------------------------------------------

## 12. Testing requirements

Use JUnit 5. Tests should not depend on the developer's real Salesforce
logs or machine-specific paths.

### Unit tests

At minimum: - Salesforce event line parsing. - Salesforce lines with
missing optional fields. - Unknown Salesforce event type handling. -
Malformed line handling. - CPU metric extraction. - Heap metric
extraction. - Missing metric behavior. - Plain-text severity
detection. - Format auto-detection. - Explicit format selection. -
SHA-256 consistency. - Governor metric utilization. - Error grouping and
finding classification.

### Integration tests

At minimum: - Create a temporary SQLite database. - Save an analysis. -
Verify the analysis row and child event/metric rows exist. - Verify a
failed transaction does not leave partial child records. - Verify
history retrieval. - Verify foreign-key enforcement.

### Test quality

- Use temporary directories and temporary database files.
- Do not use production `data/logsense.db` in tests.
- Avoid tests that depend on execution order.
- Test edge cases and negative paths.
- Keep test names descriptive.
- Prefer behavior assertions over testing private methods.

------------------------------------------------------------------------

## 13. Sample fixtures

Create sanitized fixtures under:

``` text
src/test/resources/logs/
```

Include: - A small valid Salesforce debug log. - A Salesforce log with
exceptions. - A Salesforce log with CPU and heap metrics. - A Salesforce
log containing unknown event markers. - A malformed/truncated Salesforce
log. - A generic plain-text application log. - An empty log file.

Fixtures must contain synthetic data only. Do not download or commit
company/customer logs.

------------------------------------------------------------------------

## 14. Implementation milestones

Implement in this order. Do not attempt to build every future feature in
one huge change.

### Milestone 0 --- Repository audit and build baseline

- Inspect existing source.
- Run build and tests.
- Identify defects.
- Confirm Java 21 and Maven setup.
- Produce a short audit report.

**Exit criteria:** Existing project state is understood and baseline
failures are documented.

### Milestone 1 --- Reliable vertical slice

- Make Maven build cleanly.
- Implement domain records and interfaces.
- Implement streaming file reading.
- Implement Salesforce parser for the initial event subset.
- Implement plain-text parser.
- Implement conservative format detection.
- Implement analysis service.
- Implement SQLite schema and repository.
- Implement interactive analyze command.
- Implement CLI analyze command.
- Implement console report.
- Add parser, service, and repository tests.

**Exit criteria:** A synthetic Salesforce log can be parsed, summarized,
and saved to SQLite using both CLI and interactive modes.

### Milestone 2 --- Salesforce intelligence

- Expand event coverage.
- Parse event-specific payloads safely.
- Extract SOQL statements and DML details.
- Track Apex method and code-unit entry/exit events.
- Build an execution hierarchy where the source data supports it.
- Improve exception and stack trace extraction.
- Improve governor metric coverage.
- Preserve unknown events and diagnostics.

**Exit criteria:** Report useful, traceable Salesforce transaction
information with source line references.

### Milestone 3 --- Analysis findings

- Implement independent analyzers.
- Add configurable thresholds.
- Group repeated errors.
- Identify evidence-backed performance concerns.
- Distinguish confirmed facts from heuristics.
- Persist findings.
- Add tests for each analyzer.

**Exit criteria:** Analysis produces useful findings with evidence and
no unsupported claims.

### Milestone 4 --- History, search, and comparison

- List previous analyses.
- Retrieve analysis by ID.
- Search by event type, severity, message, and file.
- Compare two analyses.
- Show changes in event counts and metrics.
- Handle missing metrics explicitly.

**Exit criteria:** Users can use SQLite-backed history to investigate
prior runs.

### Milestone 5 --- Export and universal formats

- JSON export.
- CSV export.
- Redaction before export.
- JSON log parser.
- Additional generic log formats only when a concrete use case and
  fixture exist.

**Exit criteria:** Exported reports are valid and additional parsers can
be registered without rewriting application services.

------------------------------------------------------------------------

## 15. Clean Code and SOLID expectations

The project is being built as part of a Clean Code training exercise.
Make the design easy to explain.

### Single Responsibility Principle

A parser parses. An analyzer analyzes. A repository persists. A
formatter formats. A CLI handler handles user interaction.

### Open/Closed Principle

Adding a new parser or analyzer should not require modifying the central
analysis workflow. Use interfaces and composition where appropriate.

### Liskov Substitution Principle

Implementations of `LogParser` and `AnalysisRepository` must honor their
contracts. Do not create subclasses with surprising behavior.

### Interface Segregation Principle

Keep interfaces focused. Avoid one large interface containing parsing,
persistence, reporting, and user interaction methods.

### Dependency Inversion Principle

High-level application services depend on abstractions. Concrete SQLite
and filesystem implementations are wired at the application boundary.

### Additional Clean Code rules

- Avoid giant classes and methods.
- Avoid vague names such as `DataManager`, `Helper`, or `Processor` when
  a more specific name exists.
- Avoid boolean parameters that make calls unclear.
- Avoid duplicated parsing rules.
- Avoid deeply nested conditionals.
- Prefer early validation and clear error messages.
- Use exceptions for exceptional failures, not normal control flow.
- Do not catch exceptions and silently ignore them.
- Keep comments focused on why, not restating what the code does.
- Avoid unnecessary design patterns and speculative abstractions.
- Keep public APIs small.
- Keep domain logic independent of infrastructure.

------------------------------------------------------------------------

## 16. Definition of Done for the first usable release

LogSense v1.0 is ready for a demonstration when all of the following are
true:

- [ ] Builds with JDK 21 and Maven.
- [ ] `mvn clean test` passes.
- [ ] Executable JAR is produced.
- [ ] Application starts in interactive mode.
- [ ] CLI analyze command works.
- [ ] Invalid paths produce a helpful error.
- [ ] Salesforce format can be explicitly selected.
- [ ] Auto-detection recognizes known Salesforce event markers.
- [ ] Plain-text parsing works.
- [ ] Files are read incrementally.
- [ ] Source line numbers are preserved.
- [ ] Supported events are extracted.
- [ ] CPU and heap metrics are extracted only when present.
- [ ] Unknown and malformed lines do not crash the entire parse
  unnecessarily.
- [ ] Analysis is saved transactionally to SQLite.
- [ ] Database foreign keys are enabled.
- [ ] Console report uses actual parsed values.
- [ ] No raw full log is stored by default.
- [ ] Tests use synthetic fixtures and temporary databases.
- [ ] README explains setup, usage, limitations, and privacy.

------------------------------------------------------------------------

## 17. First task: execute now

Start with **Milestone 0 and Milestone 1**.

Do not stop after producing a plan or a list of suggested files. Make
the actual code changes in the workspace.

Recommended sequence:

1.  Audit current files and build state.
2.  Fix Maven configuration and compile/test failures.
3.  Align packages with the architecture in this brief.
4.  Implement domain models and parser interfaces.
5.  Implement reliable streaming Salesforce and plain-text parsers.
6.  Implement conservative format detection.
7.  Implement the analysis service and SHA-256 hashing.
8.  Implement SQLite schema initialization and transactional repository.
9.  Implement both CLI and interactive entry points.
10. Implement console reporting.
11. Add synthetic fixtures and automated tests.
12. Run `mvn clean test package`.
13. Fix all failures you can reproduce.
14. Update README with commands that match the actual implementation.
15. Summarize the completed work and clearly identify anything not
    finished.

Do not move to advanced Salesforce execution-tree reconstruction until
the first vertical slice is stable and tested.

**Final instruction:** Build a maintainable, honest, testable developer
tool. Correctness, traceability, and clear responsibilities are more
important than feature count.
