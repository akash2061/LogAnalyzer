package com.logsense.parser;

import com.logsense.domain.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SalesforceLogParser implements LogParser {
    private static final Pattern CPU_PATTERN =
            Pattern.compile("Maximum CPU time:\\s*(\\d+)\\s+out of\\s+(\\d+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern HEAP_PATTERN =
            Pattern.compile("Maximum heap size:\\s*(\\d+)\\s+out of\\s+(\\d+)", Pattern.CASE_INSENSITIVE);

    @Override
    public ParsedLog parse(Path file) throws IOException {
        List<LogEvent> events = new ArrayList<>();
        List<GovernorMetric> metrics = new ArrayList<>();
        long lineNumber = 0;

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                parseEvent(line, lineNumber).ifPresent(events::add);
                extractMetric(line, CPU_PATTERN, "CPU_TIME", "ms").ifPresent(metrics::add);
                extractMetric(line, HEAP_PATTERN, "HEAP_SIZE", "bytes").ifPresent(metrics::add);
            }
        }
        return new ParsedLog(lineNumber, events, metrics);
    }

    private java.util.Optional<LogEvent> parseEvent(String line, long lineNumber) {
        String[] parts = line.split("\\|", 4);
        if (parts.length < 3 || parts[1].isBlank()) {
            return java.util.Optional.empty();
        }

        String eventType = parts[1].trim();
        if (!isRecognizedEvent(eventType)) {
            return java.util.Optional.empty();
        }

        String message = parts.length == 4 ? parts[3].trim() : line.trim();
        return java.util.Optional.of(new LogEvent(
                lineNumber, eventType, determineLevel(eventType, message), message));
    }

    private boolean isRecognizedEvent(String eventType) {
        return eventType.endsWith("_BEGIN")
                || eventType.endsWith("_END")
                || eventType.equals("FATAL_ERROR")
                || eventType.equals("EXCEPTION_THROWN")
                || eventType.equals("USER_DEBUG")
                || eventType.equals("LIMIT_USAGE")
                || eventType.equals("LIMIT_USAGE_FOR_NS")
                || eventType.equals("CODE_UNIT_STARTED")
                || eventType.equals("CODE_UNIT_FINISHED");
    }

    private LogLevel determineLevel(String eventType, String message) {
        if (eventType.equals("FATAL_ERROR")) return LogLevel.FATAL;
        if (eventType.equals("EXCEPTION_THROWN")) return LogLevel.ERROR;
        if (eventType.equals("USER_DEBUG")) {
            String upper = message.toUpperCase();
            if (upper.contains("ERROR")) return LogLevel.ERROR;
            if (upper.contains("WARN")) return LogLevel.WARNING;
        }
        return LogLevel.INFO;
    }

    private java.util.Optional<GovernorMetric> extractMetric(
            String line, Pattern pattern, String name, String unit) {
        Matcher matcher = pattern.matcher(line);
        if (!matcher.find()) return java.util.Optional.empty();

        return java.util.Optional.of(new GovernorMetric(
                name,
                Double.parseDouble(matcher.group(1)),
                Double.parseDouble(matcher.group(2)),
                unit
        ));
    }
}
