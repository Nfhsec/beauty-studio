package com.beautyglow.service;

import com.beautyglow.model.AdminUser;

/**
 * Authentication service for admin login validation.
 * Currently uses in-memory admin credentials.
 * TODO: replace with DB-backed authentication for production use.
 */
public class AuthService {

    // Seeded admin credentials for demo purposes
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    /**
     * Validates the provided credentials against stored admin credentials.
     * @param username the entered username
     * @param password the entered password
     * @return true if credentials are valid
     */
    public boolean validate(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        return ADMIN_USERNAME.equals(username.trim()) && ADMIN_PASSWORD.equals(password);
    }

    /**
     * Returns the admin user object if credentials are valid.
     * @param username the entered username
     * @param password the entered password
     * @return AdminUser object if valid, null otherwise
     */
    public AdminUser authenticate(String username, String password) {
        if (validate(username, password)) {
            return new AdminUser(username.trim(), "***");
        }
        return null;
    }
}
