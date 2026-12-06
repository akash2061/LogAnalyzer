package com.logsense.domain;

import java.sql.SQLException;

public interface AnalysisRepository {
    long save(AnalysisResult result) throws SQLException;
}
