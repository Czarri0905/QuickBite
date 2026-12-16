package com.quickbite.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class DatabaseConnection {

    private static final Properties properties = new Properties();

    static {
        try (FileInputStream stream = new FileInputStream("db.properties")) {
            properties.load(stream);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(
                    new IllegalStateException(
                            "Could not load db.properties. Copy db.properties.example to db.properties, " +
                                    "configure your local credentials, and follow the README setup instructions.",
                            e));
        }
    }

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                properties.getProperty("db.url"),
                properties.getProperty("db.username"),
                properties.getProperty("db.password"));
    }
}
