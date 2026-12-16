package com.quickbite.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class DatabaseConnection {

    private static final Properties properties = new Properties();
    private static final boolean configured;

    static {
        boolean loaded = false;
        try (FileInputStream stream = new FileInputStream("db.properties")) {
            properties.load(stream);
            loaded = properties.getProperty("db.url") != null
                    && properties.getProperty("db.username") != null;
        } catch (IOException ignored) {
            // Offline / in-memory mode when db.properties is not present
        }
        configured = loaded;
    }

    private DatabaseConnection() {
    }

    public static boolean isConfigured() {
        return configured;
    }

    public static Connection getConnection() throws SQLException {
        if (!configured) {
            throw new SQLException(
                    "Database is not configured. Copy db.properties.example to db.properties to enable MySQL.");
        }
        return DriverManager.getConnection(
                properties.getProperty("db.url"),
                properties.getProperty("db.username"),
                properties.getProperty("db.password", ""));
    }
}
