package com.logsense.domain;

import java.time.Instant;
import java.util.List;

public record AnalysisResult(
        String fileName,
        String fileHash,
        LogFormat format,
        long totalLines,
        List<LogEvent> events,
        List<GovernorMetric> metrics,
        Instant analyzedAt
) {
    public AnalysisResult {
        events = List.copyOf(events);
        metrics = List.copyOf(metrics);
    }

    public long countByType(String eventType) {
        return events.stream()
                .filter(event -> event.eventType().equals(eventType))
                .count();
    }

    public long countByLevel(LogLevel level) {
        return events.stream()
                .filter(event -> event.level() == level)
                .count();
    }

    public long soqlCount() {
        return countByType("SOQL_EXECUTE_BEGIN");
    }

    public long dmlCount() {
        return countByType("DML_BEGIN");
    }

    public long fatalErrorCount() {
        return countByLevel(LogLevel.FATAL);
    }

    public long exceptionCount() {
        return countByType("EXCEPTION_THROWN");
    }
}
