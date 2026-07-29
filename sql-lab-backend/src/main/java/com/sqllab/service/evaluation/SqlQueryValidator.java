package com.sqllab.service.evaluation;

import com.sqllab.exception.AppException;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class SqlQueryValidator {

    private static final Pattern COMMENT_PATTERN = Pattern.compile("--|/\\*|\\*/", Pattern.CASE_INSENSITIVE);
    
    private static final Pattern BLACKLIST_PATTERN = Pattern.compile(
            "\\b(INSERT|UPDATE|DELETE|DROP|ALTER|TRUNCATE|MERGE|CREATE|GRANT|REVOKE|EXEC|CALL|COMMIT|ROLLBACK|SAVEPOINT|ALL_TABLES|USER_TABLES|DBA_[A-Z0-9_]+|V\\$[A-Z0-9_]+)\\b",
            Pattern.CASE_INSENSITIVE
    );

    public void validateSelectQuery(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            throw new AppException("Query cannot be empty.");
        }

        String trimmed = sql.trim();

        // Reject statement chaining (multiple queries separated by semicolon)
        if (trimmed.contains(";")) {
            // Remove trailing semicolon if it's the last character
            if (trimmed.endsWith(";")) {
                trimmed = trimmed.substring(0, trimmed.length() - 1).trim();
                if (trimmed.contains(";")) {
                    throw new AppException("Multiple SQL statements chained with ';' are not allowed.");
                }
            } else {
                throw new AppException("Multiple SQL statements chained with ';' are not allowed.");
            }
        }

        // Reject comment smuggling
        if (COMMENT_PATTERN.matcher(trimmed).find()) {
            throw new AppException("SQL comments ('--', '/*') are not permitted in student submissions.");
        }

        // Must start with SELECT or WITH (CTE)
        String upper = trimmed.toUpperCase();
        if (!upper.startsWith("SELECT") && !upper.startsWith("WITH")) {
            throw new AppException("Only SELECT queries are permitted for evaluation.");
        }

        // Check against blacklisted DDL/DML/System keywords
        if (BLACKLIST_PATTERN.matcher(trimmed).find()) {
            throw new AppException("Security check failed: Query contains restricted SQL keywords or system catalog access.");
        }
    }
}
