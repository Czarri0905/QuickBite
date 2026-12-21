package com.quickbite.repository;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

    private static final String CONFIG_FILE = "db.properties";
    public static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/quickbite";
    public static final String DEFAULT_USERNAME = "root";

    private static final Properties properties = new Properties();
    private static boolean configured = false;

    static {
        reload();
    }

    private DatabaseConnection() {
    }

    /** Reloads db.properties from disk (safe to call after saving new credentials). */
    public static synchronized void reload() {
        properties.clear();
        try (FileInputStream stream = new FileInputStream(CONFIG_FILE)) {
            properties.load(stream);
            configured = properties.getProperty("db.url") != null
                    && !properties.getProperty("db.url").isBlank()
                    && properties.getProperty("db.username") != null
                    && !properties.getProperty("db.username").isBlank();
        } catch (IOException ignored) {
            configured = false;
        }
    }

    /** Saves MySQL settings to db.properties and reloads them immediately. */
    public static synchronized void saveConfig(String url, String username, String password) throws IOException {
        Properties next = new Properties();
        next.setProperty("db.url", url.trim());
        next.setProperty("db.username", username.trim());
        next.setProperty("db.password", password == null ? "" : password);
        try (FileOutputStream out = new FileOutputStream(CONFIG_FILE)) {
            next.store(out, "QuickBite local MySQL configuration (ignored by Git)");
        }
        reload();
    }

    /** Tests whether the current db.properties values can open a live MySQL connection. */
    public static void testConnection() throws SQLException {
        try (Connection conn = getConnection()) {
            // Connection opened and closed cleanly
        }
    }

    /** Tests arbitrary credentials without saving them yet. */
    public static void testConnection(String url, String username, String password) throws SQLException {
        try (Connection conn = DriverManager.getConnection(url, username, password == null ? "" : password)) {
            // Connection opened and closed cleanly
        }
    }

    public static String getUrl() {
        return properties.getProperty("db.url", DEFAULT_URL);
    }

    public static String getUsername() {
        return properties.getProperty("db.username", DEFAULT_USERNAME);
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
