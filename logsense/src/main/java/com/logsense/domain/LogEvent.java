package com.logsense.domain;

public record LogEvent(
        long lineNumber,
        String eventType,
        LogLevel level,
        String message
) {
    public LogEvent {
        if (lineNumber < 1) {
            throw new IllegalArgumentException("lineNumber must be positive");
        }
        eventType = eventType == null || eventType.isBlank() ? "UNKNOWN" : eventType;
        level = level == null ? LogLevel.UNKNOWN : level;
        message = message == null ? "" : message;
    }
}
