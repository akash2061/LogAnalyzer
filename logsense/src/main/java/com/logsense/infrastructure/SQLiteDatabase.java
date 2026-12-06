package com.logsense.infrastructure;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;

public final class SQLiteDatabase {
    private final String jdbcUrl;

    public SQLiteDatabase(Path databaseFile) throws Exception {
        Path absolutePath = databaseFile.toAbsolutePath();
        Files.createDirectories(absolutePath.getParent());
        this.jdbcUrl = "jdbc:sqlite:" + absolutePath;
        initializeSchema();
    }

    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    private void initializeSchema() throws SQLException {
        String[] statements = {
                """
                CREATE TABLE IF NOT EXISTS analysis_runs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    file_name TEXT NOT NULL,
                    file_hash TEXT NOT NULL,
                    log_format TEXT NOT NULL,
                    analyzed_at TEXT NOT NULL,
                    total_lines INTEGER NOT NULL,
                    error_count INTEGER NOT NULL
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS log_events (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    analysis_id INTEGER NOT NULL,
                    line_number INTEGER NOT NULL,
                    event_type TEXT NOT NULL,
                    log_level TEXT NOT NULL,
                    message TEXT,
                    FOREIGN KEY (analysis_id) REFERENCES analysis_runs(id)
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS governor_metrics (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    analysis_id INTEGER NOT NULL,
                    metric_name TEXT NOT NULL,
                    consumed_value REAL NOT NULL,
                    limit_value REAL NOT NULL,
                    unit TEXT,
                    FOREIGN KEY (analysis_id) REFERENCES analysis_runs(id)
                )
                """
        };

        try (Connection connection = openConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            for (String sql : statements) {
                statement.execute(sql);
            }
        }
    }
}
