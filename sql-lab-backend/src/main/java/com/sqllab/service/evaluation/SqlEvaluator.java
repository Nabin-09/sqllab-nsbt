package com.sqllab.service.evaluation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sqllab.exception.AppException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SqlEvaluator {

    private final DataSource sandboxDataSource;
    private final SqlQueryValidator validator;
    private final ObjectMapper objectMapper;
    private final Set<Long> loadedDemoSets = ConcurrentHashMap.newKeySet();

    public SqlEvaluator(@Qualifier("sandboxDataSource") DataSource sandboxDataSource,
                        SqlQueryValidator validator,
                        ObjectMapper objectMapper) {
        this.sandboxDataSource = sandboxDataSource;
        this.validator = validator;
        this.objectMapper = objectMapper;
    }

    public record EvaluationResult(BigDecimal score, String studentQuery, String resultSnapshot, String errorMessage) {}

    public void ensureDemoSetLoaded(Long demoSetId, String ddlScript, String seedScript) {
        if (demoSetId == null || loadedDemoSets.contains(demoSetId)) {
            return;
        }

        synchronized (loadedDemoSets) {
            if (loadedDemoSets.contains(demoSetId)) {
                return;
            }
            try (Connection conn = sandboxDataSource.getConnection();
                 Statement stmt = conn.createStatement()) {
                
                // Execute DDL statements
                if (ddlScript != null && !ddlScript.isBlank()) {
                    for (String ddl : ddlScript.split(";")) {
                        if (!ddl.trim().isEmpty()) {
                            stmt.execute(ddl.trim());
                        }
                    }
                }
                // Execute Seed statements
                if (seedScript != null && !seedScript.isBlank()) {
                    for (String seed : seedScript.split(";")) {
                        if (!seed.trim().isEmpty()) {
                            stmt.execute(seed.trim());
                        }
                    }
                }
                loadedDemoSets.add(demoSetId);
            } catch (SQLException e) {
                throw new AppException("Failed to initialize sandbox demo dataset: " + e.getMessage(), e);
            }
        }
    }

    public EvaluationResult evaluate(Long demoSetId, String ddlScript, String seedScript,
                                     String correctQuery, String studentQuery,
                                     BigDecimal maxMarks, boolean orderSensitive) {
        if (demoSetId != null) {
            ensureDemoSetLoaded(demoSetId, ddlScript, seedScript);
        }

        try {
            validator.validateSelectQuery(studentQuery);
        } catch (AppException e) {
            return new EvaluationResult(BigDecimal.ZERO, studentQuery, null, e.getMessage());
        }

        List<Map<String, Object>> expectedRows;
        List<Map<String, Object>> studentRows;

        try {
            expectedRows = executeSelect(correctQuery);
        } catch (SQLException e) {
            throw new AppException("Instructor's reference query failed in sandbox: " + e.getMessage(), e);
        }

        try {
            studentRows = executeSelect(studentQuery);
        } catch (SQLException e) {
            return new EvaluationResult(BigDecimal.ZERO, studentQuery, null, "SQL Execution Error: " + e.getMessage());
        }

        // Snapshot student output as JSON
        String snapshotJson;
        try {
            snapshotJson = objectMapper.writeValueAsString(studentRows);
        } catch (Exception e) {
            snapshotJson = "[]";
        }

        BigDecimal score = calculateScore(expectedRows, studentRows, maxMarks, orderSensitive);
        return new EvaluationResult(score, studentQuery, snapshotJson, null);
    }

    private List<Map<String, Object>> executeSelect(String query) throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        
        try (Connection conn = sandboxDataSource.getConnection()) {
            conn.setReadOnly(true);
            try (Statement stmt = conn.createStatement()) {
                stmt.setQueryTimeout(5);
                stmt.setMaxRows(5000);

                // Clean semicolon if present at the end
                String cleanQuery = query.trim();
                if (cleanQuery.endsWith(";")) {
                    cleanQuery = cleanQuery.substring(0, cleanQuery.length() - 1);
                }

                try (ResultSet rs = stmt.executeQuery(cleanQuery)) {
                    ResultSetMetaData md = rs.getMetaData();
                    int columns = md.getColumnCount();

                    while (rs.next()) {
                        Map<String, Object> row = new LinkedHashMap<>();
                        for (int i = 1; i <= columns; i++) {
                            String colName = md.getColumnLabel(i).toUpperCase();
                            Object val = rs.getObject(i);
                            row.put(colName, val != null ? val.toString() : null);
                        }
                        results.add(row);
                    }
                }
            }
        }
        return results;
    }

    private BigDecimal calculateScore(List<Map<String, Object>> expected, List<Map<String, Object>> actual,
                                      BigDecimal maxMarks, boolean orderSensitive) {
        if (expected.isEmpty()) {
            return actual.isEmpty() ? maxMarks : BigDecimal.ZERO;
        }

        if (orderSensitive) {
            if (expected.size() != actual.size()) {
                int minSize = Math.min(expected.size(), actual.size());
                int matches = 0;
                for (int i = 0; i < minSize; i++) {
                    if (expected.get(i).equals(actual.get(i))) {
                        matches++;
                    }
                }
                double ratio = (double) matches / expected.size();
                return maxMarks.multiply(BigDecimal.valueOf(ratio)).setScale(2, RoundingMode.HALF_UP);
            }

            int matches = 0;
            for (int i = 0; i < expected.size(); i++) {
                if (expected.get(i).equals(actual.get(i))) {
                    matches++;
                }
            }
            double ratio = (double) matches / expected.size();
            return maxMarks.multiply(BigDecimal.valueOf(ratio)).setScale(2, RoundingMode.HALF_UP);
        } else {
            // Order-insensitive multiset comparison
            Map<Map<String, Object>, Integer> expectedFreq = new HashMap<>();
            for (Map<String, Object> row : expected) {
                expectedFreq.put(row, expectedFreq.getOrDefault(row, 0) + 1);
            }

            int matches = 0;
            for (Map<String, Object> row : actual) {
                if (expectedFreq.containsKey(row) && expectedFreq.get(row) > 0) {
                    matches++;
                    expectedFreq.put(row, expectedFreq.get(row) - 1);
                }
            }

            double ratio = (double) matches / Math.max(expected.size(), actual.size());
            return maxMarks.multiply(BigDecimal.valueOf(ratio)).setScale(2, RoundingMode.HALF_UP);
        }
    }
}
