package com.beautyglow.ui;

import com.beautyglow.Main;
import com.beautyglow.model.AdminUser;
import com.beautyglow.service.AuthService;
import com.beautyglow.util.UIStyle;
import com.beautyglow.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Login screen for admin authentication.
 * Validates credentials and opens MainFrame on success.
 */
public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel errorLabel;

    public LoginFrame() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("BeautyGlow - Login");
        setSize(420, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel with background
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIStyle.BACKGROUND_COLOR);

        // Header panel with logo/title
        JPanel headerPanel = createHeaderPanel();

        // Form panel
        JPanel formPanel = createFormPanel();

        // Footer panel
        JPanel footerPanel = createFooterPanel();

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(UIStyle.PRIMARY_COLOR);
        panel.setPreferredSize(new Dimension(400, 120));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 0, 25, 0));

        JLabel logoLabel = new JLabel("BeautyGlow");
        logoLabel.setFont(UIStyle.TITLE_FONT);
        logoLabel.setForeground(Color.WHITE);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Beauty Studio Management");
        subtitleLabel.setFont(UIStyle.NORMAL_FONT);
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(logoLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(subtitleLabel);

        return panel;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(UIStyle.BACKGROUND_COLOR);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 20, 50));

        // Username field
        JPanel usernamePanel = new JPanel();
        usernamePanel.setBackground(UIStyle.BACKGROUND_COLOR);
        usernamePanel.setLayout(new BoxLayout(usernamePanel, BoxLayout.Y_AXIS));
        usernamePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(UIStyle.SUBHEADER_FONT);
        usernameLabel.setForeground(UIStyle.TEXT_PRIMARY);

        usernameField = new JTextField(20);
        usernameField.setFont(UIStyle.NORMAL_FONT);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        usernameField.setPreferredSize(new Dimension(300, 40));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER_COLOR),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        usernameField.setBackground(UIStyle.INPUT_BACKGROUND);

        usernamePanel.add(usernameLabel);
        usernamePanel.add(Box.createVerticalStrut(8));
        usernamePanel.add(usernameField);

        // Password field
        JPanel passwordPanel = new JPanel();
        passwordPanel.setBackground(UIStyle.BACKGROUND_COLOR);
        passwordPanel.setLayout(new BoxLayout(passwordPanel, BoxLayout.Y_AXIS));
        passwordPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(UIStyle.SUBHEADER_FONT);
        passwordLabel.setForeground(UIStyle.TEXT_PRIMARY);

        passwordField = new JPasswordField(20);
        passwordField.setFont(UIStyle.NORMAL_FONT);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setPreferredSize(new Dimension(300, 40));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER_COLOR),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        passwordField.setBackground(UIStyle.INPUT_BACKGROUND);

        // Enter key triggers login
        passwordField.addActionListener(e -> attemptLogin());

        passwordPanel.add(passwordLabel);
        passwordPanel.add(Box.createVerticalStrut(8));
        passwordPanel.add(passwordField);

        // Error label
        errorLabel = new JLabel(" ");
        errorLabel.setFont(UIStyle.SMALL_FONT);
        errorLabel.setForeground(UIStyle.ERROR_COLOR);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Login button
        loginButton = createStyledButton("Masuk", UIStyle.PRIMARY_COLOR);
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        loginButton.addActionListener(e -> attemptLogin());

        panel.add(usernamePanel);
        panel.add(Box.createVerticalStrut(20));
        panel.add(passwordPanel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(errorLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(loginButton);

        return panel;
    }

    private JPanel createFooterPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(UIStyle.BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));

        JLabel footerLabel = new JLabel("© 2024 BeautyGlow Studio");
        footerLabel.setFont(UIStyle.SMALL_FONT);
        footerLabel.setForeground(UIStyle.TEXT_SECONDARY);
        panel.add(footerLabel);

        return panel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(UIStyle.BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            private Color originalColor = bgColor;
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(originalColor);
            }
        });

        return button;
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Validate empty fields
        String usernameError = ValidationUtil.validateRequired(username, "Username");
        String passwordError = ValidationUtil.validateRequired(password, "Password");

        if (usernameError != null) {
            showError(usernameError);
            usernameField.requestFocus();
            return;
        }

        if (passwordError != null) {
            showError(passwordError);
            passwordField.requestFocus();
            return;
        }

        // Attempt authentication
        AdminUser user = authService.authenticate(username, password);
        if (user != null) {
            Main.setCurrentUser(user);
            openMainFrame();
        } else {
            showError("Username atau password salah");
            passwordField.setText("");
            passwordField.requestFocus();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }

    private void openMainFrame() {
        MainFrame mainFrame = new MainFrame();
        mainFrame.setVisible(true);
        this.dispose();
    }
}
