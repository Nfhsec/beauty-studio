package com.beautyglow.util;

/**
 * Simple incremental ID generator for entities.
 * Generates IDs in format: PREFIX + sequential number (e.g., C001, E001, T001, TRX001).
 */
public class IdGenerator {

    private static int customerCounter = 0;
    private static int employeeCounter = 0;
    private static int treatmentCounter = 0;
    private static int transactionCounter = 0;

    public static synchronized String generateCustomerId() {
        customerCounter++;
        return String.format("C%03d", customerCounter);
    }

    public static synchronized String generateEmployeeId() {
        employeeCounter++;
        return String.format("E%03d", employeeCounter);
    }

    public static synchronized String generateTreatmentId() {
        treatmentCounter++;
        return String.format("T%03d", treatmentCounter);
    }

    public static synchronized String generateTransactionId() {
        transactionCounter++;
        return String.format("TRX%04d", transactionCounter);
    }

    public static synchronized String generateItemId() {
        return "ITEM" + System.currentTimeMillis();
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
}
