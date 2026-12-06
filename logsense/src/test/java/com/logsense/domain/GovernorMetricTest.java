package com.logsense.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GovernorMetricTest {
    @Test
    void calculatesUtilizationPercentage() {
        GovernorMetric metric = new GovernorMetric("CPU_TIME", 4500, 10000, "ms");
        assertEquals(45.0, metric.utilizationPercent(), 0.001);
    }
}
