package com.quickbite.repository;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

    private static final String CONFIG_FILE = "db.properties";

    private static final Properties properties = new Properties();
    private static boolean configured = false;
    private static String configError = null;

    static {
        reload();
    }

    private DatabaseConnection() {
    }

    /** Reloads db.properties from disk (safe to call after saving new credentials). */
    public static synchronized void reload() {
        properties.clear();
        File file = new File(CONFIG_FILE);
        if (!file.isFile()) {
            configured = false;
            configError = "Missing required configuration file '" + CONFIG_FILE
                    + "'. Copy db.properties.example to db.properties and set your MySQL credentials.";
            return;
        }
        try (InputStreamReader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            properties.load(reader);
            String url = properties.getProperty("db.url");
            String username = properties.getProperty("db.username");
            if (url == null || url.isBlank() || username == null || username.isBlank()) {
                configured = false;
                configError = "Invalid '" + CONFIG_FILE + "': 'db.url' and 'db.username' must be configured.";
            } else {
                configured = true;
                configError = null;
            }
        } catch (IOException ex) {
            configured = false;
            configError = "Could not read '" + CONFIG_FILE + "': " + ex.getMessage();
        }
    }

    /** Saves MySQL settings to db.properties (preserving other settings) and reloads them immediately. */
    public static synchronized void saveConfig(String url, String username, String password) throws IOException {
        Properties next = new Properties();
        next.putAll(properties);
        next.setProperty("db.url", url.trim());
        next.setProperty("db.username", username.trim());
        next.setProperty("db.password", password == null ? "" : password);
        try (OutputStreamWriter writer = new OutputStreamWriter(
                new FileOutputStream(CONFIG_FILE), StandardCharsets.UTF_8)) {
            next.store(writer, "QuickBite local configuration (ignored by Git)");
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

    public static synchronized String getUrl() {
        if (!configured) {
            throw new IllegalStateException(getConfigError());
        }
        return properties.getProperty("db.url").trim();
    }

    public static synchronized String getUsername() {
        if (!configured) {
            throw new IllegalStateException(getConfigError());
        }
        return properties.getProperty("db.username").trim();
    }

    public static synchronized String getProperty(String key) {
        String value = properties.getProperty(key);
        return value != null ? value.trim() : null;
    }

    public static synchronized String getConfigError() {
        return configError != null
                ? configError
                : "Database is not configured. Copy db.properties.example to db.properties.";
    }

    public static synchronized boolean isConfigured() {
        return configured;
    }

    public static Connection getConnection() throws SQLException {
        String url;
        String username;
        String password;
        synchronized (DatabaseConnection.class) {
            if (!configured) {
                throw new SQLException(getConfigError());
            }
            url = properties.getProperty("db.url").trim();
            username = properties.getProperty("db.username").trim();
            password = properties.getProperty("db.password", "");
        }
        return DriverManager.getConnection(url, username, password);
    }
}
