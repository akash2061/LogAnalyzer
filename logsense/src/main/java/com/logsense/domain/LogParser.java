package com.logsense.domain;

import java.io.IOException;
import java.nio.file.Path;

public interface LogParser {
    ParsedLog parse(Path file) throws IOException;
}
