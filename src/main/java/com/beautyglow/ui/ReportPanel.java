package com.beautyglow.ui;

import com.beautyglow.model.*;
import com.beautyglow.service.ReportService;
import com.beautyglow.util.PrintUtil;
import com.beautyglow.util.UIStyle;
import com.beautyglow.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Reusable panel for all four report types.
 * Parameterized by report type to avoid duplicating nearly-identical screens.
 */
public class ReportPanel extends JPanel {

    private final ReportService reportService = new ReportService();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy");

    private JComboBox<ReportType> reportTypeCombo;
    private JSpinner startDateSpinner;
    private JSpinner endDateSpinner;
    private JButton generateButton, printButton, viewAllButton;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel summaryLabel;

    private ReportType currentReportType = ReportType.CUSTOMER;

    public enum ReportType {
        CUSTOMER("Laporan Pelanggan"),
        TREATMENT("Laporan Treatment"),
        TRANSACTION("Laporan Transaksi"),
        REVENUE("Laporan Pendapatan");

        private final String displayName;

        ReportType(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    public ReportPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
        add(createFooterPanel(), BorderLayout.SOUTH);

        // Generate initial report
        generateReport();
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(UIStyle.BACKGROUND_COLOR);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Laporan");
        titleLabel.setFont(UIStyle.HEADER_FONT);
        titleLabel.setForeground(UIStyle.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Report type and date selection
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controlsPanel.setBackground(UIStyle.BACKGROUND_COLOR);

        // Report type
        JLabel typeLabel = new JLabel("Jenis Laporan:");
        typeLabel.setFont(UIStyle.NORMAL_FONT);

        reportTypeCombo = new JComboBox<ReportType>(ReportType.values());
        reportTypeCombo.setFont(UIStyle.NORMAL_FONT);
        reportTypeCombo.setPreferredSize(new Dimension(180, 36));
        reportTypeCombo.addActionListener(e -> onReportTypeChanged());

        // Date range (for transaction/revenue reports)
        JLabel dateLabel = new JLabel("Periode:");
        dateLabel.setFont(UIStyle.NORMAL_FONT);

        startDateSpinner = new JSpinner(new SpinnerDateModel());
        startDateSpinner.setEditor(new JSpinner.DateEditor(startDateSpinner, "yyyy-MM-dd"));
        startDateSpinner.setPreferredSize(new Dimension(120, 36));

        JLabel toLabel = new JLabel("s/d");
        toLabel.setFont(UIStyle.NORMAL_FONT);

        endDateSpinner = new JSpinner(new SpinnerDateModel());
        endDateSpinner.setEditor(new JSpinner.DateEditor(endDateSpinner, "yyyy-MM-dd"));
        endDateSpinner.setPreferredSize(new Dimension(120, 36));

        // Set default dates
        Date today = new Date();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        Date monthAgo = cal.getTime();
        startDateSpinner.setValue(monthAgo);
        endDateSpinner.setValue(today);

        // Generate button
        generateButton = createPrimaryButton("Tampilkan");
        generateButton.addActionListener(e -> generateReport());

        // View All button
        viewAllButton = createActionButton("Lihat Semua");
        viewAllButton.addActionListener(e -> viewAllData());

        controlsPanel.add(typeLabel);
        controlsPanel.add(reportTypeCombo);
        controlsPanel.add(Box.createHorizontalStrut(20));
        controlsPanel.add(dateLabel);
        controlsPanel.add(startDateSpinner);
        controlsPanel.add(toLabel);
        controlsPanel.add(endDateSpinner);
        controlsPanel.add(Box.createHorizontalStrut(10));
        controlsPanel.add(generateButton);
        controlsPanel.add(viewAllButton);

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(controlsPanel);

        return panel;
    }

    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        table = createStyledTable();
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_COLOR));
        scrollPane.getViewport().setBackground(UIStyle.PANEL_BACKGROUND);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFooterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIStyle.BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // Summary
        summaryLabel = new JLabel(" ");
        summaryLabel.setFont(UIStyle.NORMAL_FONT);
        summaryLabel.setForeground(UIStyle.TEXT_SECONDARY);

        // Print button
        printButton = createPrimaryButton("Cetak Laporan");
        printButton.addActionListener(e -> printReport());

        panel.add(summaryLabel, BorderLayout.CENTER);
        panel.add(printButton, BorderLayout.EAST);

        return panel;
    }

    private JTable createStyledTable() {
        JTable table = new JTable();

        table.setFont(UIStyle.NORMAL_FONT);
        table.setRowHeight(UIStyle.TABLE_ROW_HEIGHT);
        table.setGridColor(UIStyle.BORDER_COLOR);
        table.setSelectionBackground(UIStyle.PRIMARY_COLOR);
        table.setSelectionForeground(Color.WHITE);
        table.setShowGrid(true);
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

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UIStyle.BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(UIStyle.PRIMARY_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(150, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addButtonEffect(button, UIStyle.PRIMARY_COLOR);
        return button;
    }

    private JButton createActionButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UIStyle.NORMAL_FONT);
        button.setForeground(UIStyle.TEXT_PRIMARY);
        button.setBackground(UIStyle.PANEL_BACKGROUND);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_COLOR));
        button.setPreferredSize(new Dimension(120, 36));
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

    private void onReportTypeChanged() {
        currentReportType = (ReportType) reportTypeCombo.getSelectedItem();
        // For customer and treatment, no date filter needed
        // For transaction and revenue, date filter is relevant
        boolean hasDateFilter = currentReportType == ReportType.TRANSACTION ||
                               currentReportType == ReportType.REVENUE;

        // Update UI to reflect date filter availability
        generateReport();
    }

    private void generateReport() {
        currentReportType = (ReportType) reportTypeCombo.getSelectedItem();

        switch (currentReportType) {
            case CUSTOMER:
                showCustomerReport();
                break;
            case TREATMENT:
                showTreatmentReport();
                break;
            case TRANSACTION:
                showTransactionReport();
                break;
            case REVENUE:
                showRevenueReport();
                break;
        }
    }

    private void viewAllData() {
        // Reset date to all time
        Calendar cal = Calendar.getInstance();
        cal.set(2020, Calendar.JANUARY, 1);
        Date allTime = cal.getTime();
        Date today = new Date();
        startDateSpinner.setValue(allTime);
        endDateSpinner.setValue(today);
        generateReport();
    }

    private void showCustomerReport() {
        String[] columns = {"ID", "Nama", "No. HP", "Alamat", "JK", "Tanggal Daftar"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<Customer> customers = reportService.getCustomerReport();
        for (Customer c : customers) {
            tableModel.addRow(new Object[]{
                    c.getId(),
                    c.getName(),
                    c.getPhone(),
                    c.getAddress(),
                    c.getGender() != null ? c.getGender() : "-",
                    c.getRegistrationDate() != null ? c.getRegistrationDate() : "-"
            });
        }

        table.setModel(tableModel);
        summaryLabel.setText("Total Pelanggan: " + customers.size() + " orang");

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(200);
        table.getColumnModel().getColumn(4).setPreferredWidth(40);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
    }

    private void showTreatmentReport() {
        String[] columns = {"ID", "Nama Treatment", "Kategori", "Harga", "Durasi (menit)", "Jumlah Transaksi"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<ReportService.TreatmentReportItem> treatments = reportService.getTreatmentReport();
        for (ReportService.TreatmentReportItem item : treatments) {
            tableModel.addRow(new Object[]{
                    item.treatment.getId(),
                    item.treatment.getName(),
                    item.treatment.getCategory(),
                    "Rp " + String.format("%,.0f", item.treatment.getPrice()),
                    item.treatment.getDurationMinutes() + " menit",
                    item.usageCount + "x"
            });
        }

        table.setModel(tableModel);
        summaryLabel.setText("Total Treatment: " + treatments.size() + " jenis");

        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
    }

    private void showTransactionReport() {
        Date startDateObj = (Date) startDateSpinner.getValue();
        Date endDateObj = (Date) endDateSpinner.getValue();
        LocalDate startDate = startDateObj.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        LocalDate endDate = endDateObj.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();

        String[] columns = {"ID Transaksi", "Tanggal", "Pelanggan", "Terapis", "Total"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<Transaction> transactions = reportService.getTransactionReport(startDate, endDate);
        for (Transaction t : transactions) {
            tableModel.addRow(new Object[]{
                    t.getId(),
                    t.getDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                    t.getCustomer() != null ? t.getCustomer().getName() : "-",
                    t.getEmployee() != null ? t.getEmployee().getName() : "-",
                    "Rp " + String.format("%,.0f", t.getTotal())
            });
        }

        table.setModel(tableModel);
        summaryLabel.setText("Periode: " + startDate + " s/d " + endDate +
                " | Total Transaksi: " + transactions.size());

        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
    }

    private void showRevenueReport() {
        Date startDateObj = (Date) startDateSpinner.getValue();
        Date endDateObj = (Date) endDateSpinner.getValue();
        LocalDate startDate = startDateObj.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        LocalDate endDate = endDateObj.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();

        ReportService.RevenueReport report = reportService.getRevenueReport(startDate, endDate);

        String[] columns = {"Tanggal", "Total Pendapatan", "Jumlah Transaksi"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Add summary row at top
        tableModel.addRow(new Object[]{
                "TOTAL KESELURUHAN",
                "Rp " + String.format("%,.0f", report.totalRevenue),
                report.transactionCount + " transaksi"
        });

        // Add daily breakdown
        report.dailyRevenue.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> {
                    int txCount = report.transactionCount; // Simplified - would need per-day count
                    tableModel.addRow(new Object[]{
                            e.getKey().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                            "Rp " + String.format("%,.0f", e.getValue()),
                            "-"
                    });
                });

        table.setModel(tableModel);

        double avgPerTx = report.transactionCount > 0 ?
                report.totalRevenue / report.transactionCount : 0;
        summaryLabel.setText("Periode: " + startDate + " s/d " + endDate +
                " | Total Pendapatan: Rp " + String.format("%,.0f", report.totalRevenue) +
                " | Rata-rata/Transaksi: Rp " + String.format("%,.0f", avgPerTx));

        table.getColumnModel().getColumn(0).setPreferredWidth(150);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
    }

    private void printReport() {
        String reportText;

        switch (currentReportType) {
            case CUSTOMER:
                reportText = reportService.formatCustomerReport();
                break;
            case TREATMENT:
                reportText = reportService.formatTreatmentReport();
                break;
            case TRANSACTION:
                Date startDateObj = (Date) startDateSpinner.getValue();
                Date endDateObj = (Date) endDateSpinner.getValue();
                LocalDate startDate = startDateObj.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                LocalDate endDate = endDateObj.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                reportText = reportService.formatTransactionReport(startDate, endDate);
                break;
            case REVENUE:
                Date startObj = (Date) startDateSpinner.getValue();
                Date endObj = (Date) endDateSpinner.getValue();
                LocalDate start = startObj.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                LocalDate end = endObj.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                reportText = reportService.formatRevenueReport(start, end);
                break;
            default:
                reportText = "Report";
        }

        PrintUtil.showPreview(this, reportText, currentReportType.toString());
    }
}
