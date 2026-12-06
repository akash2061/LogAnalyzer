package com.logsense.parser;

import com.logsense.domain.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class PlainTextLogParser implements LogParser {
    @Override
    public ParsedLog parse(Path file) throws IOException {
        List<LogEvent> events = new ArrayList<>();
        long lineNumber = 0;

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                LogLevel level = detectLevel(line);
                if (level != LogLevel.UNKNOWN) {
                    events.add(new LogEvent(lineNumber, level.name(), level, line));
                }
            }
        }
        return new ParsedLog(lineNumber, events, List.of());
    }

    private LogLevel detectLevel(String line) {
        String upper = line.toUpperCase(Locale.ROOT);
        if (upper.contains("FATAL")) return LogLevel.FATAL;
        if (upper.contains("ERROR") || upper.contains("EXCEPTION")) return LogLevel.ERROR;
        if (upper.contains("WARN")) return LogLevel.WARNING;
        if (upper.contains("INFO")) return LogLevel.INFO;
        return LogLevel.UNKNOWN;
    }
}
