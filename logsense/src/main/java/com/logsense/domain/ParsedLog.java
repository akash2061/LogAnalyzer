package com.logsense.domain;

import java.util.List;

public record ParsedLog(
        long totalLines,
        List<LogEvent> events,
        List<GovernorMetric> metrics
) {
    public ParsedLog {
        events = List.copyOf(events);
        metrics = List.copyOf(metrics);
    }
}
