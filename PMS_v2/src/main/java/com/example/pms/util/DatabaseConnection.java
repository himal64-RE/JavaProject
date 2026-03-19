package com.example.pms.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseConnection {

    private static Connection connection;

    public static Connection getConnection() {

        if (connection == null) {

            try {

                connection = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/password_manager",
                        "root",
                        "himal64");

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return connection;
    }
}
