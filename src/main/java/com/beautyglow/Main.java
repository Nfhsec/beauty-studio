package com.beautyglow;

import com.beautyglow.dao.CustomerDao;
import com.beautyglow.dao.EmployeeDao;
import com.beautyglow.dao.TreatmentDao;
import com.beautyglow.dao.TransactionDao;
import com.beautyglow.dao.impl.*;
import com.beautyglow.model.*;
import com.beautyglow.ui.LoginFrame;
import com.beautyglow.util.UIStyle;

import javax.swing.*;

/**
 * Main entry point for the BeautyGlow Beauty Studio Management System.
 * Initializes the application with Nimbus look-and-feel and launches the login screen.
 */
public class Main {

    // Singleton references to DAOs for application-wide access
    public static CustomerDao customerDao;
    public static EmployeeDao employeeDao;
    public static TreatmentDao treatmentDao;
    public static TransactionDao transactionDao;

    // Current session state
    public static AdminUser currentUser;

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Set up Nimbus look-and-feel for modern UI
        setupLookAndFeel();

        // Initialize data access layer
        initializeDaos();

        // Load seed data
        loadSeedData();

        // Launch login screen
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }

    /**
     * Configures Nimbus look-and-feel with custom styling.
     */
    private static void setupLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }

            // Override specific colors for beauty studio theme
            UIManager.put("control", UIStyle.PANEL_BACKGROUND);
            UIManager.put("nimbusLightBackground", UIStyle.PANEL_BACKGROUND);
            UIManager.put("nimbbySelectionBackground", UIStyle.PRIMARY_COLOR);

        } catch (Exception e) {
            // Fall back to system default if Nimbus fails
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                // Ignore - use default
            }
        }
    }

    /**
     * Initializes all DAO implementations.
     * Using in-memory storage for now; database implementations can be swapped in later.
     */
    private static void initializeDaos() {
        customerDao = new InMemoryCustomerDao();
        employeeDao = new InMemoryEmployeeDao();
        treatmentDao = new InMemoryTreatmentDao();
        transactionDao = new InMemoryTransactionDao();
    }

    /**
     * Loads sample seed data so the app is demoable immediately.
     */
    private static void loadSeedData() {
        // Sample customers
        customerDao.add(new Customer("C001", "Sari Wulandari", "081234567890",
                "Jl. Sudirman No. 123, Jakarta", "P", "2024-01-15"));
        customerDao.add(new Customer("C002", "Ayu Lestari", "081234567891",
                "Jl. Gatot Subroto No. 45, Jakarta", "P", "2024-02-20"));
        customerDao.add(new Customer("C003", "Dewi Kartika", "081234567892",
                "Jl. Thamrin No. 78, Jakarta", "P", "2024-03-10"));
        customerDao.add(new Customer("C004", "Rina Susilowati", "085678901234",
                "Jl. Merdeka No. 56, Bandung", "P", "2024-04-05"));
        customerDao.add(new Customer("C005", "Maya Putri", "087654321098",
                "Jl. Ahmad Yani No. 89, Surabaya", "P", "2024-05-12"));

        // Sample employees
        employeeDao.add(new Employee("E001", "Anisa Rahman", "Terapis Senior", "089123456789"));
        employeeDao.add(new Employee("E002", "Budi Santoso", "Terapis", "089123456790"));
        employeeDao.add(new Employee("E003", "Citra Dewi", "Kasir", "089123456791"));
        employeeDao.add(new Employee("E004", "Dian Pratama", "Terapis", "089123456792"));
        employeeDao.add(new Employee("E005", "Eko Wijaya", "Terapis Senior", "089123456793"));

        // Sample treatments
        treatmentDao.add(new Treatment("T001", "Facial Gold", "Facial", 150000, 60));
        treatmentDao.add(new Treatment("T002", "Facial Basic", "Facial", 75000, 45));
        treatmentDao.add(new Treatment("T003", "Facial Acne", "Facial", 100000, 50));
        treatmentDao.add(new Treatment("T004", "Full Body Massage", "Massage", 200000, 90));
        treatmentDao.add(new Treatment("T005", "Back Massage", "Massage", 120000, 45));
        treatmentDao.add(new Treatment("T006", "Hair Treatment", "Hair", 85000, 40));
        treatmentDao.add(new Treatment("T007", "Hair Coloring", "Hair", 350000, 120));
        treatmentDao.add(new Treatment("T008", "Manicure", "Nail", 50000, 30));
        treatmentDao.add(new Treatment("T009", "Pedicure", "Nail", 55000, 35));
        treatmentDao.add(new Treatment("T010", "Makeup", "Makeup", 250000, 60));
    }

    /**
     * Returns the current logged-in user.
     */
    public static AdminUser getCurrentUser() {
        return currentUser;
    }

    /**
     * Sets the current logged-in user.
     */
    public static void setCurrentUser(AdminUser user) {
        currentUser = user;
    }

    /**
     * Clears the current session (logout).
     */
    public static void clearSession() {
        currentUser = null;
    }
}
