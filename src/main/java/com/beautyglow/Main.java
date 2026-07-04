package com.beautyglow;

import com.beautyglow.config.AppConfig;
import com.beautyglow.dao.CustomerDao;
import com.beautyglow.dao.EmployeeDao;
import com.beautyglow.dao.TreatmentDao;
import com.beautyglow.dao.TransactionDao;
import com.beautyglow.dao.impl.*;
import com.beautyglow.model.*;
import com.beautyglow.ui.LoginFrame;
import com.beautyglow.util.IdGenerator;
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

        // Initialize data access layer (in-memory or database based on AppConfig)
        initializeDaos();

        // Load seed data only in in-memory mode
        if (!AppConfig.USE_DATABASE) {
            loadSeedData();
        } else {
            // Sync ID generator with database to avoid conflicts
            IdGenerator.syncWithDatabase();
        }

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
     * Uses MySQL DAOs if AppConfig.USE_DATABASE is true, otherwise uses in-memory DAOs.
     */
    public static void initializeDaos() {
        if (AppConfig.USE_DATABASE) {
            customerDao = new MySqlCustomerDao();
            employeeDao = new MySqlEmployeeDao();
            treatmentDao = new MySqlTreatmentDao();
            transactionDao = new MySqlTransactionDao();
            System.out.println("Using MySQL database");
        } else {
            customerDao = new InMemoryCustomerDao();
            employeeDao = new InMemoryEmployeeDao();
            treatmentDao = new InMemoryTreatmentDao();
            transactionDao = new InMemoryTransactionDao();
            System.out.println("Using in-memory storage");
        }
    }

    /**
     * Loads sample seed data so the app is demoable immediately.
     * Only called when USE_DATABASE is false.
     */
    public static void loadSeedData() {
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
        employeeDao.add(new Employee("P001", "Nina Kurniawati", "Terapis", "081211112222"));
        employeeDao.add(new Employee("P002", "Siti Aminah", "Terapis", "081233334444"));
        employeeDao.add(new Employee("P003", "Rudi Hartono", "Kasir", "081255556666"));

        // Sample treatments
        treatmentDao.add(new Treatment("T001", "Facial Basic", "Facial", 150000, 60));
        treatmentDao.add(new Treatment("T002", "Facial Premium", "Facial", 250000, 90));
        treatmentDao.add(new Treatment("T003", "Body Massage", "Massage", 200000, 60));
        treatmentDao.add(new Treatment("T004", "Hair Spa", "Hair", 175000, 75));
        treatmentDao.add(new Treatment("T005", "Manicure & Pedicure", "Nail", 120000, 45));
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
