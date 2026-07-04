package com.beautyglow.service;

import com.beautyglow.config.AppConfig;
import com.beautyglow.model.AdminUser;
import com.beautyglow.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Authentication service for admin login validation.
 * Supports both in-memory and DB-backed authentication based on AppConfig.
 */
public class AuthService {

    // In-memory fallback credentials for demo when DB is not available
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    /**
     * Validates the provided credentials.
     * Uses DB if AppConfig.USE_DATABASE is true, otherwise uses in-memory.
     *
     * @param username the entered username
     * @param password the entered password
     * @return true if credentials are valid
     */
    public boolean validate(String username, String password) {
        if (username == null || password == null) {
            return false;
        }

        if (AppConfig.USE_DATABASE) {
            return validateWithDatabase(username, password);
        } else {
            return ADMIN_USERNAME.equals(username.trim()) && ADMIN_PASSWORD.equals(password);
        }
    }

    /**
     * Returns the admin user object if credentials are valid.
     *
     * @param username the entered username
     * @param password the entered password
     * @return AdminUser object if valid, null otherwise
     */
    public AdminUser authenticate(String username, String password) {
        if (validate(username, password)) {
            if (AppConfig.USE_DATABASE) {
                return getAdminFromDatabase(username);
            } else {
                return new AdminUser(username.trim(), "***");
            }
        }
        return null;
    }

    /**
     * Validates credentials against the database.
     * Uses MySQL SHA2() function for password comparison.
     */
    private boolean validateWithDatabase(String username, String password) {
        String sql = "SELECT COUNT(*) as count FROM admin_users " +
                    "WHERE username = ? AND password = SHA2(?, 256)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username.trim());
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            }

        } catch (SQLException e) {
            System.err.println("Database authentication failed: " + e.getMessage());
            // Fall back to in-memory on DB error
            return ADMIN_USERNAME.equals(username.trim()) && ADMIN_PASSWORD.equals(password);
        }

        return false;
    }

    /**
     * Retrieves admin user info from database.
     */
    private AdminUser getAdminFromDatabase(String username) {
        String sql = "SELECT username, nama_lengkap FROM admin_users WHERE username = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username.trim());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    AdminUser user = new AdminUser();
                    user.setUsername(rs.getString("username"));
                    user.setPassword("***"); // Don't expose password
                    return user;
                }
            }

        } catch (SQLException e) {
            System.err.println("Failed to retrieve admin info: " + e.getMessage());
        }

        return new AdminUser(username.trim(), "***");
    }
}
