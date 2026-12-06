package com.logsense.infrastructure;

import com.logsense.domain.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class SQLiteAnalysisRepository implements AnalysisRepository {
    private final SQLiteDatabase database;

    public SQLiteAnalysisRepository(SQLiteDatabase database) {
        this.database = database;
    }

    @Override
    public long save(AnalysisResult result) throws SQLException {
        try (Connection connection = database.openConnection()) {
            connection.setAutoCommit(false);
            try {
                long analysisId = insertAnalysis(connection, result);
                insertEvents(connection, analysisId, result);
                insertMetrics(connection, analysisId, result);
                connection.commit();
                return analysisId;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    private long insertAnalysis(Connection connection, AnalysisResult result) throws SQLException {
        String sql = """
                INSERT INTO analysis_runs
                (file_name, file_hash, log_format, analyzed_at, total_lines, error_count)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, result.fileName());
            statement.setString(2, result.fileHash());
            statement.setString(3, result.format().name());
            statement.setString(4, result.analyzedAt().toString());
            statement.setLong(5, result.totalLines());
            statement.setLong(6, result.countByLevel(LogLevel.ERROR) + result.countByLevel(LogLevel.FATAL));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
        }
        throw new SQLException("Could not retrieve generated analysis ID");
    }

    private void insertEvents(Connection connection, long analysisId, AnalysisResult result)
            throws SQLException {
        String sql = """
                INSERT INTO log_events
                (analysis_id, line_number, event_type, log_level, message)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (LogEvent event : result.events()) {
                statement.setLong(1, analysisId);
                statement.setLong(2, event.lineNumber());
                statement.setString(3, event.eventType());
                statement.setString(4, event.level().name());
                statement.setString(5, event.message());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void insertMetrics(Connection connection, long analysisId, AnalysisResult result)
            throws SQLException {
        String sql = """
                INSERT INTO governor_metrics
                (analysis_id, metric_name, consumed_value, limit_value, unit)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (GovernorMetric metric : result.metrics()) {
                statement.setLong(1, analysisId);
                statement.setString(2, metric.name());
                statement.setDouble(3, metric.consumedValue());
                statement.setDouble(4, metric.limitValue());
                statement.setString(5, metric.unit());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }
}
