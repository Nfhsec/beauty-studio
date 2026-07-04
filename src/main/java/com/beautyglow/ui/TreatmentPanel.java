package com.beautyglow.ui;

import com.beautyglow.Main;
import com.beautyglow.model.Treatment;
import com.beautyglow.util.IdGenerator;
import com.beautyglow.util.UIStyle;
import com.beautyglow.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

/**
 * Panel for managing treatment (treatment/service) master data.
 * Provides CRUD operations with search functionality.
 */
public class TreatmentPanel extends JPanel {

    private JTable table;
    private JTextField searchField;
    private JButton addButton, editButton, deleteButton, searchButton, clearButton;

    private static final String[] COLUMNS = {"ID", "Nama Treatment", "Kategori", "Harga", "Durasi (menit)"};
    private List<Treatment> currentData;

    public TreatmentPanel() {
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

        JLabel titleLabel = new JLabel("Kelola Data Treatment");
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

        JTableHeader header = table.getTableHeader();
        header.setFont(UIStyle.SUBHEADER_FONT);
        header.setBackground(UIStyle.PRIMARY_COLOR);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);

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
        currentData = Main.treatmentDao.findAll();
        updateTable(currentData);
    }

    private void performSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            currentData = Main.treatmentDao.findAll();
        } else {
            currentData = Main.treatmentDao.search(keyword);
        }
        updateTable(currentData);
    }

    private void updateTable(List<Treatment> treatments) {
        DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Treatment t : treatments) {
            model.addRow(new Object[]{
                    t.getId(),
                    t.getName(),
                    t.getCategory(),
                    "Rp " + String.format("%,.0f", t.getPrice()),
                    t.getDurationMinutes() + " menit"
            });
        }

        table.setModel(model);

        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
    }

    private void updateButtonStates() {
        boolean hasSelection = table.getSelectedRow() >= 0;
        editButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
    }

    private void performAdd() {
        Treatment result = showTreatmentForm(null);
        if (result != null) {
            Main.treatmentDao.add(result);
            loadData();
            ValidationUtil.showSuccess(this, "Treatment berhasil ditambahkan");
        }
    }

    private void performEdit() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            ValidationUtil.showError(this, "Pilih treatment yang akan diubah");
            return;
        }

        Treatment treatment = currentData.get(selectedRow);
        Treatment result = showTreatmentForm(treatment);
        if (result != null) {
            Main.treatmentDao.update(result);
            loadData();
            ValidationUtil.showSuccess(this, "Data treatment berhasil diperbarui");
        }
    }

    private void performDelete() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            ValidationUtil.showError(this, "Pilih treatment yang akan dihapus");
            return;
        }

        Treatment treatment = currentData.get(selectedRow);
        if (!ValidationUtil.confirm(this, "Hapus treatment \"" + treatment.getName() + "\"?")) {
            return;
        }

        Main.treatmentDao.delete(treatment.getId());
        loadData();
        ValidationUtil.showSuccess(this, "Treatment berhasil dihapus");
    }

    private Treatment showTreatmentForm(Treatment treatment) {
        final Treatment[] result = {null};

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                treatment == null ? "Tambah Treatment" : "Ubah Treatment", true);
        dialog.setSize(450, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(UIStyle.BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JTextField nameField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField durationField = new JTextField();

        // Pre-fill if editing
        if (treatment != null) {
            nameField.setText(treatment.getName());
            categoryField.setText(treatment.getCategory());
            priceField.setText(String.valueOf((long) treatment.getPrice()));
            durationField.setText(String.valueOf(treatment.getDurationMinutes()));
        }

        mainPanel.add(createFormLabel("Nama Treatment *"));
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(stylizeField(nameField));

        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(createFormLabel("Kategori *"));
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(stylizeField(categoryField));

        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(createFormLabel("Harga (Rp) *"));
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(stylizeField(priceField));

        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(createFormLabel("Durasi (menit) *"));
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(stylizeField(durationField));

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
            String catError = ValidationUtil.validateRequired(categoryField.getText(), "Kategori");
            String priceError = ValidationUtil.validatePrice(priceField.getText());
            String durError = ValidationUtil.validateDuration(durationField.getText());

            if (nameError != null) {
                ValidationUtil.showError(dialog, nameError);
                return;
            }
            if (catError != null) {
                ValidationUtil.showError(dialog, catError);
                return;
            }
            if (priceError != null) {
                ValidationUtil.showError(dialog, priceError);
                return;
            }
            if (durError != null) {
                ValidationUtil.showError(dialog, durError);
                return;
            }

            Treatment t = treatment != null ? treatment : new Treatment();
            if (treatment == null) {
                t.setId(IdGenerator.generateTreatmentId());
            }
            t.setName(nameField.getText().trim());
            t.setCategory(categoryField.getText().trim());
            t.setPrice(ValidationUtil.parsePrice(priceField.getText()));
            t.setDurationMinutes(Integer.parseInt(durationField.getText().trim()));

            result[0] = t;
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
