package com.beautyglow.util;

import com.beautyglow.config.AppConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * ID generator for entities with prefixed string IDs.
 * Supports both in-memory counters and database-based generation.
 */
public class IdGenerator {

    // In-memory counters (used when database is not available)
    private static int customerCounter = 0;
    private static int employeeCounter = 0;
    private static int treatmentCounter = 0;
    private static int transactionCounter = 0;

    /**
     * Generates a new customer ID.
     * Uses DB if USE_DATABASE is true, otherwise uses in-memory counter.
     */
    public static synchronized String generateCustomerId() {
        if (AppConfig.USE_DATABASE) {
            return generateIdFromDatabase("pelanggan", "id_pelanggan", "C", 3);
        }
        customerCounter++;
        return String.format("C%03d", customerCounter);
    }

    /**
     * Generates a new employee ID.
     * Uses DB if USE_DATABASE is true, otherwise uses in-memory counter.
     */
    public static synchronized String generateEmployeeId() {
        if (AppConfig.USE_DATABASE) {
            return generateIdFromDatabase("pegawai", "id_pegawai", "P", 3);
        }
        employeeCounter++;
        return String.format("P%03d", employeeCounter);
    }

    /**
     * Generates a new treatment ID.
     * Uses DB if USE_DATABASE is true, otherwise uses in-memory counter.
     */
    public static synchronized String generateTreatmentId() {
        if (AppConfig.USE_DATABASE) {
            return generateIdFromDatabase("treatment", "id_treatment", "T", 3);
        }
        treatmentCounter++;
        return String.format("T%03d", treatmentCounter);
    }

    /**
     * Generates a new transaction ID.
     * Uses DB if USE_DATABASE is true, otherwise uses in-memory counter.
     */
    public static synchronized String generateTransactionId() {
        if (AppConfig.USE_DATABASE) {
            return generateIdFromDatabase("transaksi", "id_transaksi", "TRX", 4);
        }
        transactionCounter++;
        return String.format("TRX%04d", transactionCounter);
    }

    /**
     * Generates a unique item ID for transaction line items.
     * Uses timestamp-based ID (DB auto-increment handles this for real records).
     */
    public static synchronized String generateItemId() {
        return "ITEM" + System.currentTimeMillis();
    }

    /**
     * Generates an ID by querying the database for the current max ID
     * and incrementing it.
     */
    private static String generateIdFromDatabase(String tableName, String columnName,
                                                  String prefix, int numberWidth) {
        String sql = "SELECT " + columnName + " FROM " + tableName +
                    " ORDER BY " + columnName + " DESC LIMIT 1";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                String lastId = rs.getString(1);
                int lastNumber = extractNumber(lastId, prefix);
                return prefix + String.format("%0" + numberWidth + "d", lastNumber + 1);
            } else {
                // First record
                return prefix + String.format("%0" + numberWidth + "d", 1);
            }

        } catch (SQLException e) {
            System.err.println("Failed to generate ID from database: " + e.getMessage());
            // Fall back to in-memory generation
            return fallbackGenerate(prefix, numberWidth);
        }
    }

    /**
     * Extracts the numeric part from an ID string.
     */
    private static int extractNumber(String id, String prefix) {
        try {
            String numberPart = id.substring(prefix.length());
            return Integer.parseInt(numberPart);
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Fallback ID generation when database is unavailable.
     */
    private static String fallbackGenerate(String prefix, int width) {
        switch (prefix) {
            case "C":
                customerCounter++;
                return String.format("C%0" + width + "d", customerCounter);
            case "P":
                employeeCounter++;
                return String.format("P%0" + width + "d", employeeCounter);
            case "T":
                treatmentCounter++;
                return String.format("T%0" + width + "d", treatmentCounter);
            case "TRX":
                transactionCounter++;
                return String.format("TRX%0" + width + "d", transactionCounter);
            default:
                return prefix + System.currentTimeMillis();
        }
    }

    /**
     * Resets all counters. Used for testing purposes.
     */
    public static synchronized void reset() {
        customerCounter = 0;
        employeeCounter = 0;
        treatmentCounter = 0;
        transactionCounter = 0;
    }

    /**
     * Syncs counters with database. Call this after connecting to DB
     * to ensure counters don't conflict with existing records.
     */
    public static synchronized void syncWithDatabase() {
        if (!AppConfig.USE_DATABASE) return;

        try (Connection conn = DbConnection.getConnection()) {
            // Get max customer ID
            customerCounter = getMaxNumber(conn, "pelanggan", "id_pelanggan", "C");

            // Get max employee ID
            employeeCounter = getMaxNumber(conn, "pegawai", "id_pegawai", "P");

            // Get max treatment ID
            treatmentCounter = getMaxNumber(conn, "treatment", "id_treatment", "T");

            // Get max transaction ID
            transactionCounter = getMaxNumber(conn, "transaksi", "id_transaksi", "TRX");

        } catch (SQLException e) {
            System.err.println("Failed to sync counters with database: " + e.getMessage());
        }
    }

    private static int getMaxNumber(Connection conn, String table, String column, String prefix) {
        String sql = "SELECT " + column + " FROM " + table +
                    " ORDER BY " + column + " DESC LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return extractNumber(rs.getString(1), prefix);
            }
        } catch (SQLException e) {
            // Ignore - table might be empty
        }
        return 0;
    }
}
