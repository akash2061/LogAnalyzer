package com.logsense.parser;

import com.logsense.domain.LogFormat;
import com.logsense.domain.LogParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class ParserFactory {
    private final LogParser salesforceParser;
    private final LogParser plainTextParser;

    public ParserFactory(LogParser salesforceParser, LogParser plainTextParser) {
        this.salesforceParser = salesforceParser;
        this.plainTextParser = plainTextParser;
    }

    public LogParser forFile(Path file, LogFormat requestedFormat) throws IOException {
        LogFormat format = requestedFormat == LogFormat.AUTO
                ? detectFormat(file)
                : requestedFormat;

        return switch (format) {
            case SALESFORCE -> salesforceParser;
            case PLAIN_TEXT -> plainTextParser;
            case AUTO -> throw new IllegalStateException("AUTO must be resolved before selecting a parser");
        };
    }

    public LogFormat detectFormat(Path file) throws IOException {
        try (var lines = Files.lines(file, StandardCharsets.UTF_8)) {
            List<String> sample = lines.limit(100).toList();
            boolean hasSalesforceMarkers = sample.stream().anyMatch(line ->
                    line.matches(".*\\|[A-Z][A-Z0-9_]+\\|.*")
                            && (line.contains("CODE_UNIT_")
                            || line.contains("SOQL_EXECUTE_")
                            || line.contains("DML_")
                            || line.contains("FATAL_ERROR")
                            || line.contains("EXCEPTION_THROWN")
                            || line.contains("LIMIT_USAGE")));
            return hasSalesforceMarkers ? LogFormat.SALESFORCE : LogFormat.PLAIN_TEXT;
        }
    }
}
