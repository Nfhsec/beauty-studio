package com.beautyglow.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Database connection utility that reads credentials from db.properties.
 * Provides a single method to get a database connection.
 */
public class DbConnection {

    private static Properties dbProps;
    private static String url;
    private static String user;
    private static String password;

    static {
        loadProperties();
    }

    /**
     * Loads database properties from db.properties file.
     */
    private static void loadProperties() {
        dbProps = new Properties();
        try (InputStream input = DbConnection.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new RuntimeException("Unable to find db.properties");
            }
            dbProps.load(input);
            url = dbProps.getProperty("db.url");
            user = dbProps.getProperty("db.user");
            password = dbProps.getProperty("db.password");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load database configuration: " + e.getMessage(), e);
        }
    }

    /**
     * Returns a connection to the MySQL database.
     * The caller is responsible for closing the connection when done.
     *
     * @return a Connection object
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Tests the database connection.
     *
     * @return true if connection is successful, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            return false;
        }
    }
}
