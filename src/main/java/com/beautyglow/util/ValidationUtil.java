package com.beautyglow.util;

import javax.swing.*;
import java.awt.*;

/**
 * Shared validation utility methods for form field validation.
 */
public class ValidationUtil {

    /**
     * Validates that a required field is not empty.
     * @param value the field value
     * @param fieldName the display name of the field for error messages
     * @return error message or null if valid
     */
    public static String validateRequired(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            return fieldName + " tidak boleh kosong";
        }
        return null;
    }

    /**
     * Validates that a phone number contains only digits.
     * @param phone the phone number to validate
     * @return error message or null if valid
     */
    public static String validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return "Nomor HP tidak boleh kosong";
        }
        if (!phone.matches("\\d+")) {
            return "Nomor HP harus berupa angka";
        }
        if (phone.length() < 10 || phone.length() > 15) {
            return "Nomor HP harus 10-15 digit";
        }
        return null;
    }

    /**
     * Validates that a price value is positive.
     * @param priceStr the price as string
     * @return error message or null if valid
     */
    public static String validatePrice(String priceStr) {
        if (priceStr == null || priceStr.trim().isEmpty()) {
            return "Harga tidak boleh kosong";
        }
        try {
            double price = Double.parseDouble(priceStr.replace(",", "").replace(".", ""));
            if (price <= 0) {
                return "Harga harus lebih dari 0";
            }
        } catch (NumberFormatException e) {
            return "Harga harus berupa angka";
        }
        return null;
    }

    /**
     * Validates that a duration value is positive.
     * @param durationStr the duration as string
     * @return error message or null if valid
     */
    public static String validateDuration(String durationStr) {
        if (durationStr == null || durationStr.trim().isEmpty()) {
            return "Durasi tidak boleh kosong";
        }
        try {
            int duration = Integer.parseInt(durationStr);
            if (duration <= 0) {
                return "Durasi harus lebih dari 0 menit";
            }
        } catch (NumberFormatException e) {
            return "Durasi harus berupa angka";
        }
        return null;
    }

    /**
     * Validates that payment amount is sufficient.
     * @param payment the payment amount
     * @param total the total amount due
     * @return error message or null if valid
     */
    public static String validatePayment(double payment, double total) {
        if (payment < total) {
            return "Jumlah pembayaran kurang dari total (" +
                   String.format("Rp %, .0f", total) + ")";
        }
        return null;
    }

    /**
     * Parses a price string to double.
     * @param priceStr the price string (may contain formatting)
     * @return the parsed double value
     */
    public static double parsePrice(String priceStr) {
        if (priceStr == null) return 0;
        String cleaned = priceStr.replace("Rp", "").replace(".", "").replace(",", "").trim();
        try {
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Formats a double as Indonesian Rupiah currency string.
     * @param amount the amount to format
     * @return formatted string like "Rp 150.000"
     */
    public static String formatCurrency(double amount) {
        return String.format("Rp %,.0f", amount);
    }

    /**
     * Shows an error dialog with the given message.
     * @param parent the parent component
     * @param message the error message
     */
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Kesalahan",
                JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Shows a success info dialog.
     * @param parent the parent component
     * @param message the success message
     */
    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Berhasil",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Shows a confirmation dialog and returns the result.
     * @param parent the parent component
     * @param message the confirmation message
     * @return true if user confirmed
     */
    public static boolean confirm(Component parent, String message) {
        int result = JOptionPane.showConfirmDialog(parent, message, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }
}
