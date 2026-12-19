package com.example.nl2sql.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;

/**
 * Reads the real database structure with JDBC metadata and turns it into text
 * that is injected into the prompt (schema injection). Only allowed tables are exposed.
 */
@Service
public class SchemaService {

    private final DataSource dataSource;
    private final List<String> tables;
    private final String businessNotes;
    private volatile String cached;

    public SchemaService(DataSource dataSource,
                         @Value("${app.sql.allowed-tables}") String allowedTables,
                         @Value("${app.sql.business-notes}") String businessNotes) {
        this.dataSource = dataSource;
        this.tables = Arrays.stream(allowedTables.split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).map(String::toLowerCase).toList();
        this.businessNotes = businessNotes;
    }

    public Set<String> allowedTables() {
        return new LinkedHashSet<>(tables);
    }

    public String businessNotes() {
        return businessNotes;
    }

    public String schemaText() {
        String text = cached;
        if (text == null) {
            text = build();
            cached = text;
        }
        return text;
    }

    public void refresh() {
        cached = null;
    }

    private String build() {
        StringBuilder sb = new StringBuilder();
        try (Connection con = dataSource.getConnection()) {
            DatabaseMetaData md = con.getMetaData();
            String catalog = con.getCatalog();

            for (String table : tables) {
                Set<String> primaryKeys = new HashSet<>();
                try (ResultSet rs = md.getPrimaryKeys(catalog, null, table)) {
                    while (rs.next()) {
                        primaryKeys.add(rs.getString("COLUMN_NAME"));
                    }
                }

                sb.append("TABLE ").append(table).append(" (\n");
                try (ResultSet rs = md.getColumns(catalog, null, table, "%")) {
                    while (rs.next()) {
                        String column = rs.getString("COLUMN_NAME");
                        String type = rs.getString("TYPE_NAME");
                        int size = rs.getInt("COLUMN_SIZE");
                        sb.append("  ").append(column).append(' ').append(type);
                        if (primaryKeys.contains(column)) {
                            sb.append(" PRIMARY KEY");
                        }
                        // value hints for short text columns help the model use real values (e.g. status)
                        if (type.toUpperCase().contains("CHAR") && size <= 30) {
                            String values = distinctValues(con, table, column);
                            if (!values.isEmpty()) {
                                sb.append("  -- values: ").append(values);
                            }
                        }
                        sb.append('\n');
                    }
                }
                try (ResultSet rs = md.getImportedKeys(catalog, null, table)) {
                    while (rs.next()) {
                        sb.append("  FOREIGN KEY ").append(rs.getString("FKCOLUMN_NAME"))
                          .append(" -> ").append(rs.getString("PKTABLE_NAME"))
                          .append('.').append(rs.getString("PKCOLUMN_NAME")).append('\n');
                    }
                }
                sb.append(")\n\n");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read the database schema: " + e.getMessage(), e);
        }
        return sb.toString();
    }

    private String distinctValues(Connection con, String table, String column) {
        String sql = "SELECT DISTINCT `" + column + "` FROM `" + table + "` WHERE `" + column + "` IS NOT NULL LIMIT 8";
        List<String> values = new ArrayList<>();
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                values.add(rs.getString(1));
            }
        } catch (SQLException e) {
            return "";
        }
        // only show hints for real categories, not names or e-mail addresses
        return values.size() < 8 ? String.join(", ", values) : "";
    }
}
