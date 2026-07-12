package com.foodapp.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides JDBC connections to the MySQL database.
 * Requires the MySQL Connector/J jar to be on the classpath at runtime
 * (see /lib and README.md for setup instructions).
 */
public class DBConnection {

    private static Connection connection;

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver not found on classpath. " +
                        "Download mysql-connector-j-*.jar and place it in the lib/ folder. " +
                        "See README.md for instructions.", e);
            }
            connection = DriverManager.getConnection(
                    DBConfig.getUrl(), DBConfig.getUser(), DBConfig.getPassword());
        }
        return connection;
    }

    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing DB connection: " + e.getMessage());
        }
    }

    /** Quick connectivity test used by the login screen / startup checks. */
    public static boolean testConnection() {
        try {
            Connection c = getConnection();
            return c != null && !c.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
