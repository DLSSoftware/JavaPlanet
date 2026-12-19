package com.example.jdbc.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

// Proves the DataSource is connected: asks the database about itself
@RestController
@RequestMapping("/db")
public class DbInfoController {

    private final DataSource dataSource;   // the connection pool Spring Boot created

    public DbInfoController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/info")
    public Map<String, String> info() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {   // borrowed from the pool
            DatabaseMetaData meta = connection.getMetaData();
            Map<String, String> result = new LinkedHashMap<>();
            result.put("dataSourceType", dataSource.getClass().getSimpleName());
            result.put("url", meta.getURL());
            result.put("user", meta.getUserName());
            result.put("database", meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());
            result.put("driver", meta.getDriverName());
            return result;
        }
    }
}
