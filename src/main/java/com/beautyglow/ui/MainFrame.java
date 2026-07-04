package com.beautyglow.ui;

import com.beautyglow.Main;
import com.beautyglow.util.UIStyle;
import com.beautyglow.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;

/**
 * Main application frame with sidebar navigation.
 * Contains all feature panels switched via CardLayout.
 */
public class MainFrame extends JFrame {

    private JPanel contentPanel;
    private CardLayout cardLayout;

    // Panel references for navigation
    private CustomerPanel customerPanel;
    private EmployeePanel employeePanel;
    private TreatmentPanel treatmentPanel;
    private TransactionPanel transactionPanel;
    private ReportPanel reportPanel;

    // Navigation buttons
    private JButton[] navButtons;
    private String currentPanel = "customer";

    public MainFrame() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("BeautyGlow - Dashboard");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 600));

        // Main layout: sidebar + content
        setLayout(new BorderLayout());

        // Add sidebar
        add(createSidebar(), BorderLayout.WEST);

        // Add content panel with CardLayout
        contentPanel = new JPanel();
        cardLayout = new CardLayout();
        contentPanel.setLayout(cardLayout);
        contentPanel.setBackground(UIStyle.BACKGROUND_COLOR);

        // Initialize and add all panels
        initializePanels();

        add(contentPanel, BorderLayout.CENTER);

        // Show customer panel by default
        cardLayout.show(contentPanel, "customer");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UIStyle.SIDEBAR_COLOR);
        sidebar.setPreferredSize(new Dimension(220, 700));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        // Logo/Brand area
        JPanel logoPanel = new JPanel();
        logoPanel.setBackground(UIStyle.SIDEBAR_COLOR);
        logoPanel.setMaximumSize(new Dimension(220, 80));
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 15, 20));

        JLabel logoLabel = new JLabel("BeautyGlow");
        logoLabel.setFont(UIStyle.HEADER_FONT);
        logoLabel.setForeground(UIStyle.TEXT_LIGHT);
        logoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel taglineLabel = new JLabel("Beauty Studio");
        taglineLabel.setFont(UIStyle.SMALL_FONT);
        taglineLabel.setForeground(new Color(200, 180, 185));
        taglineLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        logoPanel.add(logoLabel);
        logoPanel.add(taglineLabel);

        // Separator
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(100, 80, 90));
        separator.setMaximumSize(new Dimension(180, 1));

        // Navigation buttons
        JPanel navPanel = new JPanel();
        navPanel.setBackground(UIStyle.SIDEBAR_COLOR);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] navItems = {"Pelanggan", "Pegawai", "Treatment", "Transaksi", "Laporan"};
        String[] navKeys = {"customer", "employee", "treatment", "transaction", "report"};
        navButtons = new JButton[navItems.length];

        for (int i = 0; i < navItems.length; i++) {
            navButtons[i] = createNavButton(navItems[i], navKeys[i]);
            navPanel.add(navButtons[i]);
            if (i < navItems.length - 1) {
                navPanel.add(Box.createVerticalStrut(5));
            }
        }

        // Spacer to push logout to bottom
        navPanel.add(Box.createVerticalGlue());

        // User info and logout
        JPanel userPanel = new JPanel();
        userPanel.setBackground(UIStyle.SIDEBAR_COLOR);
        userPanel.setMaximumSize(new Dimension(220, 100));
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        userPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 20, 15));

        JLabel userLabel = new JLabel("Logged in as: " + Main.getCurrentUser().getUsername());
        userLabel.setFont(UIStyle.SMALL_FONT);
        userLabel.setForeground(new Color(200, 180, 185));
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton logoutButton = createNavButton("Logout", "logout");
        logoutButton.setBackground(new Color(100, 60, 70));
        logoutButton.setMaximumSize(new Dimension(180, 36));

        userPanel.add(userLabel);
        userPanel.add(Box.createVerticalStrut(10));
        userPanel.add(logoutButton);

        // Add separator above user panel
        JSeparator separator2 = new JSeparator();
        separator2.setForeground(new Color(100, 80, 90));
        separator2.setMaximumSize(new Dimension(180, 1));

        sidebar.add(logoPanel);
        sidebar.add(separator);
        sidebar.add(navPanel);
        sidebar.add(separator2);
        sidebar.add(userPanel);

        return sidebar;
    }

    private JButton createNavButton(String text, String action) {
        JButton button = new JButton(text);
        button.setFont(UIStyle.NORMAL_FONT);
        button.setForeground(UIStyle.TEXT_LIGHT);
        button.setBackground(new Color(100, 70, 80));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setIconTextGap(12);
        button.setMaximumSize(new Dimension(180, 40));
        button.setPreferredSize(new Dimension(180, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Set icon based on text
        String iconText = getIconForNav(text);
        button.setText("<html><span>" + iconText + "  " + text + "</span></html>");

        button.addActionListener(e -> handleNavigation(action));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            private Color normalBg = button.getBackground();
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(UIStyle.PRIMARY_COLOR);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (!currentPanel.equals(action)) {
                    button.setBackground(normalBg);
                }
            }
        });

        return button;
    }

    private String getIconForNav(String text) {
        switch (text) {
            case "Pelanggan": return "👥";
            case "Pegawai": return "💆";
            case "Treatment": return "✨";
            case "Transaksi": return "💳";
            case "Laporan": return "📊";
            default: return "●";
        }
    }

    private void handleNavigation(String action) {
        if (action.equals("logout")) {
            performLogout();
            return;
        }

        // Update button states
        currentPanel = action;
        updateNavButtonStates();

        // Show the appropriate panel
        cardLayout.show(contentPanel, action);
    }

    private void updateNavButtonStates() {
        String[] keys = {"customer", "employee", "treatment", "transaction", "report"};
        Color defaultBg = new Color(100, 70, 80);
        Color activeBg = UIStyle.PRIMARY_COLOR;

        for (int i = 0; i < navButtons.length; i++) {
            if (keys[i].equals(currentPanel)) {
                navButtons[i].setBackground(activeBg);
            } else {
                navButtons[i].setBackground(defaultBg);
            }
        }
    }

    private void initializePanels() {
        customerPanel = new CustomerPanel();
        employeePanel = new EmployeePanel();
        treatmentPanel = new TreatmentPanel();
        transactionPanel = new TransactionPanel();
        reportPanel = new ReportPanel();

        contentPanel.add(customerPanel, "customer");
        contentPanel.add(employeePanel, "employee");
        contentPanel.add(treatmentPanel, "treatment");
        contentPanel.add(transactionPanel, "transaction");
        contentPanel.add(reportPanel, "report");
    }

    private void performLogout() {
        if (ValidationUtil.confirm(this, "Yakin ingin logout?")) {
            Main.clearSession();
            this.dispose();
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        }
    }

    /**
     * Refreshes all panels to reflect data changes.
     * Call this after CRUD operations.
     */
    public void refreshAllPanels() {
        customerPanel.refreshData();
        employeePanel.refreshData();
        treatmentPanel.refreshData();
    }
}
