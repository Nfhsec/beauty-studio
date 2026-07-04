package com.beautyglow.ui;

import com.beautyglow.Main;
import com.beautyglow.model.*;
import com.beautyglow.service.TransactionService;
import com.beautyglow.util.IdGenerator;
import com.beautyglow.util.PrintUtil;
import com.beautyglow.util.UIStyle;
import com.beautyglow.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel for recording beauty service transactions (booking & payment).
 * Includes receipt printing functionality.
 */
public class TransactionPanel extends JPanel {

    private final TransactionService transactionService = new TransactionService();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // Left panel - customer/treatment selection
    private JComboBox<Customer> customerCombo;
    private JComboBox<Employee> employeeCombo;
    private DefaultListModel<Treatment> treatmentListModel;
    private JList<Treatment> treatmentList;
    private JSpinner quantitySpinner;
    private JButton addTreatmentButton, removeTreatmentButton;

    // Right panel - cart and payment
    private JTable cartTable;
    private DefaultTableModel cartModel;
    private JLabel totalLabel;
    private JTextField paymentField;
    private JLabel changeLabel;
    private JButton processButton, clearButton;

    // Current transaction state
    private Transaction currentTransaction;
    private List<TransactionItem> cartItems = new ArrayList<>();

    public TransactionPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
        add(createFooterPanel(), BorderLayout.SOUTH);

        initializeTransaction();
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(UIStyle.BACKGROUND_COLOR);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Transaksi Baru");
        titleLabel.setFont(UIStyle.HEADER_FONT);
        titleLabel.setForeground(UIStyle.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel dateLabel = new JLabel("Tanggal: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));
        dateLabel.setFont(UIStyle.NORMAL_FONT);
        dateLabel.setForeground(UIStyle.TEXT_SECONDARY);
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(dateLabel);

        return panel;
    }

    private JComponent createMainPanel() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);
        splitPane.setDividerSize(8);
        splitPane.setBackground(UIStyle.BACKGROUND_COLOR);

        splitPane.setLeftComponent(createSelectionPanel());
        splitPane.setRightComponent(createCartPanel());

        return splitPane;
    }

    private JPanel createSelectionPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(UIStyle.PANEL_BACKGROUND);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER_COLOR),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Customer selection
        JLabel customerLabel = new JLabel("Pelanggan *");
        customerLabel.setFont(UIStyle.SUBHEADER_FONT);
        customerLabel.setForeground(UIStyle.TEXT_PRIMARY);
        customerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        customerCombo = new JComboBox<>();
        customerCombo.setFont(UIStyle.NORMAL_FONT);
        customerCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        customerCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Customer) {
                    setText(((Customer) value).getName() + " (" + ((Customer) value).getPhone() + ")");
                }
                return this;
            }
        });
        loadCustomers();

        // Employee selection
        JLabel employeeLabel = new JLabel("Terapis (opsional)");
        employeeLabel.setFont(UIStyle.SUBHEADER_FONT);
        employeeLabel.setForeground(UIStyle.TEXT_PRIMARY);
        employeeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        employeeCombo = new JComboBox<>();
        employeeCombo.setFont(UIStyle.NORMAL_FONT);
        employeeCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        employeeCombo.insertItemAt(null, 0);
        employeeCombo.setSelectedIndex(0);
        loadEmployees();

        // Treatment selection
        JLabel treatmentLabel = new JLabel("Pilih Treatment *");
        treatmentLabel.setFont(UIStyle.SUBHEADER_FONT);
        treatmentLabel.setForeground(UIStyle.TEXT_PRIMARY);
        treatmentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        treatmentListModel = new DefaultListModel<>();
        treatmentList = new JList<>(treatmentListModel);
        treatmentList.setFont(UIStyle.NORMAL_FONT);
        treatmentList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        treatmentList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Treatment) {
                    Treatment t = (Treatment) value;
                    setText(t.getName() + " - Rp " + String.format("%,.0f", t.getPrice()) +
                            " (" + t.getDurationMinutes() + " menit)");
                }
                return this;
            }
        });
        loadTreatments();

        JScrollPane treatmentScroll = new JScrollPane(treatmentList);
        treatmentScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        treatmentScroll.setPreferredSize(new Dimension(350, 180));

        // Quantity
        JLabel qtyLabel = new JLabel("Jumlah");
        qtyLabel.setFont(UIStyle.NORMAL_FONT);
        qtyLabel.setForeground(UIStyle.TEXT_PRIMARY);

        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        quantitySpinner.setFont(UIStyle.NORMAL_FONT);
        quantitySpinner.setMaximumSize(new Dimension(80, 30));

        // Buttons
        addTreatmentButton = createPrimaryButton("Tambah");
        addTreatmentButton.setText("Tambah ke Keranjang");
        addTreatmentButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        addTreatmentButton.addActionListener(e -> addTreatmentToCart());

        removeTreatmentButton = createDangerButton("Hapus");
        removeTreatmentButton.setText("Hapus dari Keranjang");
        removeTreatmentButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        removeTreatmentButton.addActionListener(e -> removeSelectedCartItem());

        // Add components
        panel.add(customerLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(customerCombo);
        panel.add(Box.createVerticalStrut(15));
        panel.add(employeeLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(employeeCombo);
        panel.add(Box.createVerticalStrut(15));
        panel.add(treatmentLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(treatmentScroll);
        panel.add(Box.createVerticalStrut(10));
        panel.add(createQtyPanel());
        panel.add(Box.createVerticalStrut(15));
        panel.add(addTreatmentButton);
        panel.add(Box.createVerticalStrut(10));
        panel.add(removeTreatmentButton);

        return panel;
    }

    private JPanel createQtyPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(UIStyle.PANEL_BACKGROUND);

        JLabel label = new JLabel("Jumlah:");
        label.setFont(UIStyle.NORMAL_FONT);

        panel.add(label);
        panel.add(quantitySpinner);

        return panel;
    }

    private JPanel createCartPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(UIStyle.PANEL_BACKGROUND);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER_COLOR),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Cart table
        JLabel cartLabel = new JLabel("Keranjang Treatment");
        cartLabel.setFont(UIStyle.SUBHEADER_FONT);
        cartLabel.setForeground(UIStyle.TEXT_PRIMARY);
        cartLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[] columns = {"Treatment", "Qty", "Harga", "Subtotal"};
        cartModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        cartTable = new JTable(cartModel);
        cartTable.setFont(UIStyle.NORMAL_FONT);
        cartTable.setRowHeight(30);
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(180);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(40);
        cartTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        cartTable.getColumnModel().getColumn(3).setPreferredWidth(90);

        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        cartScroll.setPreferredSize(new Dimension(350, 200));

        // Total
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.setBackground(UIStyle.PANEL_BACKGROUND);
        totalPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        totalLabel = new JLabel("Total: Rp 0");
        totalLabel.setFont(new Font(UIStyle.FONT_FAMILY, Font.BOLD, 18));
        totalLabel.setForeground(UIStyle.PRIMARY_DARK);
        totalPanel.add(totalLabel);

        // Payment
        JLabel paymentLabel = new JLabel("Jumlah Bayar (Rp) *");
        paymentLabel.setFont(UIStyle.SUBHEADER_FONT);
        paymentLabel.setForeground(UIStyle.TEXT_PRIMARY);
        paymentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        paymentField = new JTextField();
        paymentField.setFont(new Font(UIStyle.FONT_FAMILY, Font.BOLD, 16));
        paymentField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        paymentField.setHorizontalAlignment(JTextField.RIGHT);
        paymentField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER_COLOR),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        paymentField.addActionListener(e -> calculateChange());
        paymentField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent e) {
                calculateChange();
            }
        });

        // Change
        JPanel changePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        changePanel.setBackground(UIStyle.PANEL_BACKGROUND);
        changePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        changeLabel = new JLabel("Kembalian: Rp 0");
        changeLabel.setFont(new Font(UIStyle.FONT_FAMILY, Font.BOLD, 16));
        changeLabel.setForeground(UIStyle.SUCCESS_COLOR);
        changePanel.add(changeLabel);

        // Buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(UIStyle.PANEL_BACKGROUND);
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));

        processButton = createPrimaryButton("Proses Transaksi");
        processButton.setText("Proses & Simpan Transaksi");
        processButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        processButton.addActionListener(e -> processTransaction());

        clearButton = createActionButton("Batal", "Batal");
        clearButton.setText("Batal / Reset");
        clearButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        clearButton.addActionListener(e -> resetTransaction());

        buttonPanel.add(processButton);
        buttonPanel.add(Box.createVerticalStrut(10));
        buttonPanel.add(clearButton);

        // Add components
        panel.add(cartLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(cartScroll);
        panel.add(Box.createVerticalStrut(15));
        panel.add(totalPanel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(paymentLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(paymentField);
        panel.add(Box.createVerticalStrut(10));
        panel.add(changePanel);
        panel.add(Box.createVerticalStrut(20));
        panel.add(buttonPanel);

        return panel;
    }

    private JPanel createFooterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(UIStyle.BACKGROUND_COLOR);
        return panel;
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UIStyle.BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(UIStyle.PRIMARY_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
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
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addButtonEffect(button, UIStyle.ERROR_COLOR);
        return button;
    }

    private JButton createActionButton(String icon, String text) {
        JButton button = new JButton("<html><span>" + icon + " " + text + "</span></html>");
        button.setFont(UIStyle.NORMAL_FONT);
        button.setForeground(UIStyle.TEXT_PRIMARY);
        button.setBackground(UIStyle.PANEL_BACKGROUND);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_COLOR));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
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

    private void loadCustomers() {
        customerCombo.removeAllItems();
        List<Customer> customers = transactionService.getAllCustomers();
        for (Customer c : customers) {
            customerCombo.addItem(c);
        }
    }

    private void loadEmployees() {
        employeeCombo.removeAllItems();
        employeeCombo.addItem(null); // No employee selected
        List<Employee> employees = transactionService.getActiveEmployees();
        for (Employee e : employees) {
            employeeCombo.addItem(e);
        }
    }

    private void loadTreatments() {
        treatmentListModel.clear();
        List<Treatment> treatments = transactionService.getAllTreatments();
        for (Treatment t : treatments) {
            treatmentListModel.addElement(t);
        }
    }

    private void addTreatmentToCart() {
        Treatment selected = treatmentList.getSelectedValue();
        if (selected == null) {
            ValidationUtil.showError(this, "Pilih treatment terlebih dahulu");
            return;
        }

        int quantity = (Integer) quantitySpinner.getValue();
        TransactionItem item = new TransactionItem(
                IdGenerator.generateItemId(),
                selected,
                quantity
        );

        cartItems.add(item);
        updateCartTable();
    }

    private void removeSelectedCartItem() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < cartItems.size()) {
            cartItems.remove(selectedRow);
            updateCartTable();
        }
    }

    private void updateCartTable() {
        cartModel.setRowCount(0);
        for (TransactionItem item : cartItems) {
            cartModel.addRow(new Object[]{
                    item.getTreatment().getName(),
                    item.getQuantity(),
                    "Rp " + String.format("%,.0f", item.getTreatment().getPrice()),
                    "Rp " + String.format("%,.0f", item.getSubtotal())
            });
        }
        updateTotal();
    }

    private void updateTotal() {
        double total = cartItems.stream()
                .mapToDouble(TransactionItem::getSubtotal)
                .sum();
        totalLabel.setText("Total: " + ValidationUtil.formatCurrency(total));
    }

    private void calculateChange() {
        double total = cartItems.stream()
                .mapToDouble(TransactionItem::getSubtotal)
                .sum();

        String paymentStr = paymentField.getText().trim().replace(",", "").replace(".", "");
        double payment = 0;
        try {
            payment = Double.parseDouble(paymentStr);
        } catch (NumberFormatException e) {
            // Ignore - will be validated on submit
        }

        double change = payment - total;
        if (payment > 0) {
            changeLabel.setText("Kembalian: " + ValidationUtil.formatCurrency(Math.max(0, change)));
            if (change < 0) {
                changeLabel.setForeground(UIStyle.ERROR_COLOR);
            } else {
                changeLabel.setForeground(UIStyle.SUCCESS_COLOR);
            }
        } else {
            changeLabel.setText("Kembalian: Rp 0");
            changeLabel.setForeground(UIStyle.SUCCESS_COLOR);
        }
    }

    private void processTransaction() {
        // Validate
        Customer customer = (Customer) customerCombo.getSelectedItem();
        if (customer == null) {
            ValidationUtil.showError(this, "Pilih pelanggan terlebih dahulu");
            return;
        }

        if (cartItems.isEmpty()) {
            ValidationUtil.showError(this, "Tambahkan minimal 1 treatment");
            return;
        }

        double total = cartItems.stream()
                .mapToDouble(TransactionItem::getSubtotal)
                .sum();

        String paymentStr = paymentField.getText().trim().replace(",", "").replace(".", "");
        double payment = 0;
        try {
            payment = Double.parseDouble(paymentStr);
        } catch (NumberFormatException e) {
            ValidationUtil.showError(this, "Masukkan jumlah pembayaran yang valid");
            return;
        }

        if (payment < total) {
            ValidationUtil.showError(this, "Jumlah pembayaran kurang dari total (" +
                    ValidationUtil.formatCurrency(total) + ")");
            return;
        }

        // Create transaction
        Employee employee = (Employee) employeeCombo.getSelectedItem();
        Transaction transaction = transactionService.createTransaction(customer, employee);
        for (TransactionItem item : cartItems) {
            transaction.addItem(item);
        }
        transaction.setPaymentAmount(payment);
        transaction.calculateChange();

        // Save
        transactionService.saveTransaction(transaction);

        // Print receipt
        String receipt = transactionService.formatReceipt(transaction);
        PrintUtil.showPreview(this, receipt, "Nota Transaksi - " + transaction.getId());

        // Show success and reset
        ValidationUtil.showSuccess(this, "Transaksi berhasil disimpan!\n" +
                "No. Transaksi: " + transaction.getId());

        resetTransaction();
    }

    private void resetTransaction() {
        initializeTransaction();
        cartModel.setRowCount(0);
        cartItems.clear();
        paymentField.setText("");
        totalLabel.setText("Total: Rp 0");
        changeLabel.setText("Kembalian: Rp 0");
        changeLabel.setForeground(UIStyle.SUCCESS_COLOR);
        customerCombo.setSelectedIndex(0);
        employeeCombo.setSelectedIndex(0);
        quantitySpinner.setValue(1);
        treatmentList.clearSelection();
    }

    private void initializeTransaction() {
        currentTransaction = new Transaction();
        currentTransaction.setId(IdGenerator.generateTransactionId());
        currentTransaction.setDateTime(LocalDateTime.now());
    }
}
