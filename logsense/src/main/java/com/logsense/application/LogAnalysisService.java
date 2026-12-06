package com.logsense.application;

import com.logsense.domain.*;
import com.logsense.parser.ParserFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.time.Instant;
import java.util.HexFormat;

public final class LogAnalysisService {
    private final ParserFactory parserFactory;
    private final AnalysisRepository repository;

    public LogAnalysisService(ParserFactory parserFactory, AnalysisRepository repository) {
        this.parserFactory = parserFactory;
        this.repository = repository;
    }

    public SavedAnalysis analyze(Path file, LogFormat requestedFormat)
            throws IOException, SQLException {
        if (!Files.isRegularFile(file) || !Files.isReadable(file)) {
            throw new IOException("File does not exist or is not readable: " + file);
        }

        LogFormat actualFormat = requestedFormat == LogFormat.AUTO
                ? parserFactory.detectFormat(file)
                : requestedFormat;

        ParsedLog parsed = parserFactory.forFile(file, actualFormat).parse(file);
        AnalysisResult result = new AnalysisResult(
                file.getFileName().toString(),
                calculateSha256(file),
                actualFormat,
                parsed.totalLines(),
                parsed.events(),
                parsed.metrics(),
                Instant.now()
        );

        long analysisId = repository.save(result);
        return new SavedAnalysis(analysisId, result);
    }

    private String calculateSha256(Path file) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (var input = Files.newInputStream(file)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = input.read(buffer)) != -1) {
                    digest.update(buffer, 0, bytesRead);
                }
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    public record SavedAnalysis(long databaseId, AnalysisResult result) {}
}
