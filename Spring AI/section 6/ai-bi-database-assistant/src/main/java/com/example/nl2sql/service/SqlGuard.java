package com.example.nl2sql.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Safety guard: the SQL written by the model is never trusted. Only one read-only
 * SELECT on allowed tables is accepted, and a LIMIT is added when it is missing.
 */
@Component
public class SqlGuard {

    public static class UnsafeSqlException extends RuntimeException {
        public UnsafeSqlException(String message) {
            super(message);
        }
    }

    private static final Pattern START = Pattern.compile("^(select|with)\\b", Pattern.CASE_INSENSITIVE);

    private static final Pattern FORBIDDEN = Pattern.compile(
            "\\b(insert|update|delete|drop|alter|truncate|create|grant|revoke|rename|call|exec|execute|handler|load|lock|unlock"
                    + "|set|use|show|describe|explain|into|outfile|dumpfile|load_file|sleep|benchmark|get_lock|release_lock"
                    + "|information_schema|performance_schema|mysql|sys)\\b",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern TABLE_REF = Pattern.compile(
            "\\b(?:from|join)\\s+`?([A-Za-z0-9_$.]+)`?", Pattern.CASE_INSENSITIVE);

    // "FROM orders o, customers c" (comma join) is blocked so every table is checked through JOIN
    private static final Pattern COMMA_JOIN = Pattern.compile(
            "\\bfrom\\s+`?\\w+`?(?:\\s+(?:as\\s+)?\\w+)?\\s*,", Pattern.CASE_INSENSITIVE);

    private static final Pattern CTE_NAME = Pattern.compile(
            "(?:\\bwith|,)\\s*`?(\\w+)`?\\s+as\\s*\\(", Pattern.CASE_INSENSITIVE);

    private static final Pattern HAS_LIMIT = Pattern.compile("\\blimit\\s+\\d+", Pattern.CASE_INSENSITIVE);

    private final int maxRows;

    public SqlGuard(@Value("${app.sql.max-rows}") int maxRows) {
        this.maxRows = maxRows;
    }

    /** Returns the cleaned SQL or throws UnsafeSqlException. */
    public String validate(String raw, Set<String> allowedTables) {
        if (raw == null || raw.isBlank()) {
            throw new UnsafeSqlException("The model returned an empty query");
        }

        String sql = raw.trim();
        sql = sql.replaceAll("(?s)^```[a-zA-Z]*\\s*", "").replaceAll("(?s)\\s*```\\s*$", "").trim();
        sql = sql.replaceAll(";+\\s*$", "").trim();

        if (sql.contains(";")) {
            throw new UnsafeSqlException("Only one SQL statement is allowed");
        }
        if (sql.contains("--") || sql.contains("/*") || sql.contains("#")) {
            throw new UnsafeSqlException("SQL comments are not allowed");
        }
        if (!START.matcher(sql).find()) {
            throw new UnsafeSqlException("Only SELECT queries are allowed");
        }

        Matcher forbidden = FORBIDDEN.matcher(sql);
        if (forbidden.find()) {
            throw new UnsafeSqlException("Forbidden keyword in query: " + forbidden.group(1).toUpperCase(Locale.ROOT));
        }
        if (COMMA_JOIN.matcher(sql).find()) {
            throw new UnsafeSqlException("Comma joins are not allowed, use JOIN");
        }

        Set<String> cteNames = new HashSet<>();
        Matcher cte = CTE_NAME.matcher(sql);
        while (cte.find()) {
            cteNames.add(cte.group(1).toLowerCase(Locale.ROOT));
        }

        Matcher tables = TABLE_REF.matcher(sql);
        while (tables.find()) {
            String name = tables.group(1).toLowerCase(Locale.ROOT);
            if (!allowedTables.contains(name) && !cteNames.contains(name)) {
                throw new UnsafeSqlException("Table is not allowed: " + name);
            }
        }

        if (!HAS_LIMIT.matcher(sql).find()) {
            sql = sql + " LIMIT " + maxRows;
        }
        return sql;
    }
}
