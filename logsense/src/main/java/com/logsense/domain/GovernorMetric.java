package com.logsense.domain;

public record GovernorMetric(
        String name,
        double consumedValue,
        double limitValue,
        String unit
) {
    public GovernorMetric {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Metric name is required");
        }
        unit = unit == null ? "" : unit;
    }

    public double utilizationPercent() {
        if (limitValue <= 0) {
            return 0;
        }
        return consumedValue / limitValue * 100.0;
    }
}
