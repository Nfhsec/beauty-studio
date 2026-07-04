package com.beautyglow.ui;

import com.beautyglow.Main;
import com.beautyglow.model.Customer;
import com.beautyglow.util.IdGenerator;
import com.beautyglow.util.UIStyle;
import com.beautyglow.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Panel for managing customer (pelanggan) master data.
 * Provides CRUD operations with search functionality.
 */
public class CustomerPanel extends JPanel {

    private JTable table;
    private JTextField searchField;
    private JButton addButton, editButton, deleteButton, searchButton, clearButton;

    private static final String[] COLUMNS = {"ID", "Nama", "No. HP", "Alamat", "JK", "Tanggal Daftar"};
    private List<Customer> currentData;

    public CustomerPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        loadData();
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(UIStyle.BACKGROUND_COLOR);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Kelola Data Pelanggan");
        titleLabel.setFont(UIStyle.HEADER_FONT);
        titleLabel.setForeground(UIStyle.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 10));
        searchPanel.setBackground(UIStyle.BACKGROUND_COLOR);

        searchField = new JTextField(25);
        searchField.setFont(UIStyle.NORMAL_FONT);
        searchField.setPreferredSize(new Dimension(250, 36));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER_COLOR),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        searchField.addActionListener(e -> performSearch());

        searchButton = createActionButton("🔍", "Cari");
        searchButton.addActionListener(e -> performSearch());

        clearButton = createActionButton("✕", "Reset");
        clearButton.addActionListener(e -> {
            searchField.setText("");
            performSearch();
        });

        searchPanel.add(new JLabel("Cari:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);

        panel.add(titleLabel);
        panel.add(searchPanel);

        return panel;
    }

    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        table = createStyledTable();
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_COLOR));
        scrollPane.getViewport().setBackground(UIStyle.PANEL_BACKGROUND);

        panel.add(scrollPane, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateButtonStates();
            }
        });

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(UIStyle.BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        addButton = createPrimaryButton("Tambah");
        addButton.addActionListener(e -> performAdd());

        editButton = createPrimaryButton("Ubah");
        editButton.addActionListener(e -> performEdit());
        editButton.setEnabled(false);

        deleteButton = createDangerButton("Hapus");
        deleteButton.addActionListener(e -> performDelete());
        deleteButton.setEnabled(false);

        panel.add(addButton);
        panel.add(editButton);
        panel.add(deleteButton);

        return panel;
    }

    private JTable createStyledTable() {
        JTable table = new JTable() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
            }
        };

        table.setFont(UIStyle.NORMAL_FONT);
        table.setRowHeight(UIStyle.TABLE_ROW_HEIGHT);
        table.setGridColor(UIStyle.BORDER_COLOR);
        table.setSelectionBackground(UIStyle.PRIMARY_COLOR);
        table.setSelectionForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setFillsViewportHeight(true);

        // Style header
        JTableHeader header = table.getTableHeader();
        header.setFont(UIStyle.SUBHEADER_FONT);
        header.setBackground(UIStyle.PRIMARY_COLOR);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);

        // Alternating row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? UIStyle.PANEL_BACKGROUND : UIStyle.TABLE_ALT_ROW);
                }
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });

        return table;
    }

    private JButton createActionButton(String icon, String text) {
        JButton button = new JButton("<html><span>" + icon + " " + text + "</span></html>");
        button.setFont(UIStyle.NORMAL_FONT);
        button.setForeground(UIStyle.TEXT_PRIMARY);
        button.setBackground(UIStyle.PANEL_BACKGROUND);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_COLOR));
        button.setPreferredSize(new Dimension(80, 36));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UIStyle.BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(UIStyle.PRIMARY_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(100, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addButtonEffect(button, UIStyle.PRIMARY_COLOR);
        return button;
    }

    private JButton createDangerButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UIStyle.BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(UIStyle.ERROR_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(100, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addButtonEffect(button, UIStyle.ERROR_COLOR);
        return button;
    }

    private void addButtonEffect(JButton button, Color baseColor) {
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(baseColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(baseColor);
            }
        });
    }

    private void loadData() {
        currentData = Main.customerDao.findAll();
        updateTable(currentData);
    }

    private void performSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            currentData = Main.customerDao.findAll();
        } else {
            currentData = Main.customerDao.search(keyword);
        }
        updateTable(currentData);
    }

    private void updateTable(List<Customer> customers) {
        DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Customer c : customers) {
            model.addRow(new Object[]{
                    c.getId(),
                    c.getName(),
                    c.getPhone(),
                    c.getAddress(),
                    c.getGender() != null ? c.getGender() : "-",
                    c.getRegistrationDate() != null ? c.getRegistrationDate() : LocalDate.now().toString()
            });
        }

        table.setModel(model);

        // Set column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(200);
        table.getColumnModel().getColumn(4).setPreferredWidth(40);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
    }

    private void updateButtonStates() {
        boolean hasSelection = table.getSelectedRow() >= 0;
        editButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
    }

    private void performAdd() {
        Customer result = showCustomerForm(null);
        if (result != null) {
            Main.customerDao.add(result);
            loadData();
            ValidationUtil.showSuccess(this, "Pelanggan berhasil ditambahkan");
        }
    }

    private void performEdit() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            ValidationUtil.showError(this, "Pilih pelanggan yang akan diubah");
            return;
        }

        Customer customer = currentData.get(selectedRow);
        Customer result = showCustomerForm(customer);
        if (result != null) {
            Main.customerDao.update(result);
            loadData();
            ValidationUtil.showSuccess(this, "Data pelanggan berhasil diperbarui");
        }
    }

    private void performDelete() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            ValidationUtil.showError(this, "Pilih pelanggan yang akan dihapus");
            return;
        }

        Customer customer = currentData.get(selectedRow);
        if (!ValidationUtil.confirm(this, "Hapus pelanggan \"" + customer.getName() + "\"?")) {
            return;
        }

        Main.customerDao.delete(customer.getId());
        loadData();
        ValidationUtil.showSuccess(this, "Pelanggan berhasil dihapus");
    }

    private Customer showCustomerForm(Customer customer) {
        final Customer[] result = {null};

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                customer == null ? "Tambah Pelanggan" : "Ubah Pelanggan", true);
        dialog.setSize(450, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(UIStyle.BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField addressField = new JTextField();
        JComboBox<String> genderCombo = new JComboBox<>(new String[]{"P", "L"});

        // Pre-fill if editing
        if (customer != null) {
            nameField.setText(customer.getName());
            phoneField.setText(customer.getPhone());
            addressField.setText(customer.getAddress());
            if (customer.getGender() != null) {
                genderCombo.setSelectedItem(customer.getGender());
            }
        }

        // Add components with labels
        mainPanel.add(createFormLabel("Nama Lengkap *"));
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(stylizeField(nameField));

        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(createFormLabel("Nomor HP *"));
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(stylizeField(phoneField));

        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(createFormLabel("Alamat"));
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(stylizeField(addressField));

        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(createFormLabel("Jenis Kelamin"));
        mainPanel.add(Box.createVerticalStrut(5));
        genderCombo.setMaximumSize(new Dimension(100, 36));
        mainPanel.add(genderCombo);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(UIStyle.BACKGROUND_COLOR);

        JButton cancelButton = new JButton("Batal");
        cancelButton.setPreferredSize(new Dimension(100, 36));
        cancelButton.addActionListener(e -> dialog.dispose());

        JButton saveButton = new JButton("Simpan");
        saveButton.setPreferredSize(new Dimension(100, 36));
        saveButton.setBackground(UIStyle.PRIMARY_COLOR);
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        saveButton.setBorderPainted(false);
        saveButton.addActionListener(e -> {
            String nameError = ValidationUtil.validateRequired(nameField.getText(), "Nama");
            String phoneError = ValidationUtil.validatePhone(phoneField.getText());

            if (nameError != null) {
                ValidationUtil.showError(dialog, nameError);
                return;
            }
            if (phoneError != null) {
                ValidationUtil.showError(dialog, phoneError);
                return;
            }

            Customer c = customer != null ? customer : new Customer();
            if (customer == null) {
                c.setId(IdGenerator.generateCustomerId());
                c.setRegistrationDate(LocalDate.now().toString());
            }
            c.setName(nameField.getText().trim());
            c.setPhone(phoneField.getText().trim());
            c.setAddress(addressField.getText().trim());
            c.setGender((String) genderCombo.getSelectedItem());

            result[0] = c;
            dialog.dispose();
        });

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(buttonPanel);

        dialog.add(mainPanel);
        dialog.setVisible(true);

        return result[0];
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIStyle.SUBHEADER_FONT);
        label.setForeground(UIStyle.TEXT_PRIMARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextField stylizeField(JTextField field) {
        field.setFont(UIStyle.NORMAL_FONT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER_COLOR),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }

    public void refreshData() {
        loadData();
    }
}
