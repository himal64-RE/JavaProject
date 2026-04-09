package com.example.pms.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;


public class DatabaseConnection {

    private static Connection connection;

    // Load DB config from resources/config.properties
    private static String dbUrl;
    private static String dbUser;
    private static String dbPassword;

    static {
        try (InputStream input = DatabaseConnection.class
                .getClassLoader()
                .getResourceAsStream("config.properties")) {

            if (input != null) {
                Properties props = new Properties();
                props.load(input);
                dbUrl      = props.getProperty("db.url");
                dbUser     = props.getProperty("db.user");
                dbPassword = props.getProperty("db.password");
            } else {
                System.err.println("[DatabaseConnection] config.properties not found.");
            }
        } catch (Exception e) {
            System.err.println("[DatabaseConnection] Failed to load config: " + e.getMessage());
        }
    }

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                if (dbUrl == null || dbUser == null) {
                    System.err.println("[DatabaseConnection] Missing DB config.");
                    return null;
                }
                connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            }
        } catch (Exception e) {
            System.err.println("[DatabaseConnection] Connection failed: " + e.getMessage());
            return null;
        }
        return connection;
    }

    public static boolean isAvailable() {
        return getConnection() != null;
    }
}
