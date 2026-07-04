package com.beautyglow.config;

/**
 * Application configuration.
 * Contains flags to switch between in-memory and database modes.
 */
public class AppConfig {

    /**
     * Set to true to use MySQL database.
     * Set to false to use in-memory storage (no database required).
     */
    public static final boolean USE_DATABASE = true;

    /**
     * Database connection test on startup.
     * If true and USE_DATABASE is true, tests connection before starting app.
     */
    public static final boolean TEST_DB_CONNECTION = true;
}
