package com.logsense.reporting;

import com.logsense.application.LogAnalysisService.SavedAnalysis;
import com.logsense.domain.GovernorMetric;
import com.logsense.domain.LogEvent;
import com.logsense.domain.LogLevel;

public final class ConsoleReport {
    public void print(SavedAnalysis saved) {
        var result = saved.result();
        System.out.println();
        System.out.println("================================================");
        System.out.println("                 LOGSENSE v1.0");
        System.out.println("================================================");
        System.out.printf("File: %-42s%n", result.fileName());
        System.out.println("Format: " + result.format());
        System.out.println();
        System.out.println("---------------- ANALYSIS ----------------------");
        System.out.println("Database Analysis ID: " + saved.databaseId());
        System.out.println("Total Lines:           " + result.totalLines());
        System.out.println("Events Extracted:      " + result.events().size());
        System.out.println();
        System.out.println("---------------- SALESFORCE EVENTS -------------");
        System.out.println("SOQL Query Starts:     " + result.soqlCount());
        System.out.println("DML Operation Starts:  " + result.dmlCount());
        System.out.println("Fatal Errors:          " + result.fatalErrorCount());
        System.out.println("Exceptions:            " + result.exceptionCount());
        System.out.println("Error-level Events:    " + result.countByLevel(LogLevel.ERROR));
        System.out.println();
        System.out.println("---------------- GOVERNOR METRICS --------------");
        if (result.metrics().isEmpty()) {
            System.out.println("No supported CPU/heap metrics found.");
        } else {
            for (GovernorMetric metric : result.metrics()) {
                System.out.printf("%s: %.0f / %.0f %s (%.1f%%)%n",
                        metric.name(), metric.consumedValue(), metric.limitValue(),
                        metric.unit(), metric.utilizationPercent());
            }
        }
        System.out.println();
        System.out.println("---------------- SAMPLE EVENTS -----------------");
        result.events().stream().limit(10).forEach(this::printEvent);
        if (result.events().size() > 10) {
            System.out.println("... " + (result.events().size() - 10) + " more events saved.");
        }
        System.out.println("------------------------------------------------");
        System.out.println("Analysis completed. Results saved to SQLite.");
        System.out.println("================================================");
    }

    private void printEvent(LogEvent event) {
        System.out.printf("Line %-6d %-8s %-24s %s%n",
                event.lineNumber(), event.level(), event.eventType(), event.message());
    }
}
