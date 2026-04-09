package com.example.pms.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseConnection {

    private static Connection connection;

    public static Connection getConnection() {
        try {
            // Reconnect if connection is null or has been closed
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/password_manager",
                        "root",
                        "himal64");
            }
        } catch (Exception e) {
            System.err.println("[DatabaseConnection] Failed to connect to database: " + e.getMessage());
            // Return null — callers must null-check before using the connection
            return null;
        }
        return connection;
    }

    // Call this to check if DB is reachable before the app loads
    public static boolean isAvailable() {
        return getConnection() != null;
    }
}
