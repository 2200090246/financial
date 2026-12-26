package com.finwell.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL_ENV = "DB_URL";
    private static final String USER_ENV = "DB_USERNAME";
    private static final String PASSWORD_ENV = "DB_PASSWORD";

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL JDBC Driver not found: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        String url = getRequiredEnv(URL_ENV);
        String user = getRequiredEnv(USER_ENV);
        String password = getRequiredEnv(PASSWORD_ENV);
        return DriverManager.getConnection(url, user, password);
    }

    private static String getRequiredEnv(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new SQLException(
                    "Missing required environment variable: " + name
                            + ". Configure DB_URL, DB_USERNAME, and DB_PASSWORD in Eclipse Run Configurations -> Environment.");
        }
        return value;
    }

    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("Failed to close database connection: " + e.getMessage());
            }
        }
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
