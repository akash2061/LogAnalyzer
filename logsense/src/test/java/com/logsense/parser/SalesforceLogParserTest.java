package com.logsense.parser;

import com.logsense.domain.LogLevel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SalesforceLogParserTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void extractsSalesforceEventsAndGovernorMetrics() throws Exception {
        Path log = temporaryDirectory.resolve("sample.log");
        Files.writeString(log, """
                12:00:00.0 (100)|CODE_UNIT_STARTED|[EXTERNAL]|01pExample
                12:00:00.1 (200)|SOQL_EXECUTE_BEGIN|[5]|Aggregations:0|SELECT Id FROM Account
                12:00:00.2 (300)|DML_BEGIN|[8]|Op:Insert|Type:Contact|Rows:1
                12:00:00.3 (400)|EXCEPTION_THROWN|[10]|System.NullPointerException
                12:00:00.4 (500)|FATAL_ERROR|System failure
                Maximum CPU time: 4500 out of 10000
                Maximum heap size: 3500000 out of 6000000
                """);

        var parsed = new SalesforceLogParser().parse(log);

        assertEquals(7, parsed.totalLines());
        assertEquals(5, parsed.events().size());
        assertEquals(1, parsed.events().stream()
                .filter(event -> event.level() == LogLevel.FATAL).count());
        assertEquals(2, parsed.metrics().size());
    }
}
