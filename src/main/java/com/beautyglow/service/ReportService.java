package com.beautyglow.service;

import com.beautyglow.Main;
import com.beautyglow.model.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service layer for report generation.
 * Handles data aggregation for all four report types.
 */
public class ReportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Generates a customer report.
     */
    public List<Customer> getCustomerReport() {
        return Main.customerDao.findAll();
    }

    /**
     * Generates a treatment report with usage counts.
     */
    public List<TreatmentReportItem> getTreatmentReport() {
        List<Treatment> treatments = Main.treatmentDao.findAll();
        List<Transaction> transactions = Main.transactionDao.findAll();

        // Count usage of each treatment
        Map<String, Integer> usageCount = transactions.stream()
                .flatMap(t -> t.getItems().stream())
                .collect(Collectors.toMap(
                        item -> item.getTreatment().getId(),
                        item -> item.getQuantity(),
                        Integer::sum
                ));

        return treatments.stream()
                .map(t -> new TreatmentReportItem(
                        t,
                        usageCount.getOrDefault(t.getId(), 0)
                ))
                .collect(Collectors.toList());
    }

    /**
     * Generates a transaction report within a date range.
     */
    public List<Transaction> getTransactionReport(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);
        return Main.transactionDao.findByDateRange(start, end);
    }

    /**
     * Generates a revenue report within a date range.
     */
    public RevenueReport getRevenueReport(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);

        List<Transaction> transactions = Main.transactionDao.findByDateRange(start, end);
        double totalRevenue = transactions.stream().mapToDouble(Transaction::getTotal).sum();
        int transactionCount = transactions.size();

        // Group by day
        Map<LocalDate, Double> dailyRevenue = transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getDateTime().toLocalDate(),
                        Collectors.summingDouble(Transaction::getTotal)
                ));

        return new RevenueReport(totalRevenue, transactionCount, startDate, endDate, dailyRevenue);
    }

    /**
     * Formats the customer report as printable text.
     */
    public String formatCustomerReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("     LAPORAN DATA PELANGGAN\n");
        sb.append("========================================\n");
        sb.append("BeautyGlow Studio\n");
        sb.append(String.format("Dicetak: %s\n", LocalDate.now().format(DATE_FORMATTER)));
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-8s %-20s %-15s %s\n", "ID", "Nama", "No. HP", "Alamat"));
        sb.append("----------------------------------------\n");

        for (Customer c : getCustomerReport()) {
            sb.append(String.format("%-8s %-20s %-15s %s\n",
                    c.getId(),
                    truncate(c.getName(), 20),
                    c.getPhone(),
                    truncate(c.getAddress(), 30)));
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("Total Pelanggan: %d\n", Main.customerDao.findAll().size()));
        sb.append("========================================\n");

        return sb.toString();
    }

    /**
     * Formats the treatment report as printable text.
     */
    public String formatTreatmentReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("     LAPORAN DATA TREATMENT\n");
        sb.append("========================================\n");
        sb.append("BeautyGlow Studio\n");
        sb.append(String.format("Dicetak: %s\n", LocalDate.now().format(DATE_FORMATTER)));
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-8s %-18s %-10s %12s %6s\n",
                "ID", "Nama", "Kategori", "Harga", "Jml Tx"));
        sb.append("----------------------------------------\n");

        for (TreatmentReportItem item : getTreatmentReport()) {
            sb.append(String.format("%-8s %-18s %-10s Rp %8,.0f %6d\n",
                    item.treatment.getId(),
                    truncate(item.treatment.getName(), 18),
                    item.treatment.getCategory(),
                    item.treatment.getPrice(),
                    item.usageCount));
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("Total Treatment: %d\n", Main.treatmentDao.findAll().size()));
        sb.append("========================================\n");

        return sb.toString();
    }

    /**
     * Formats the transaction report as printable text.
     */
    public String formatTransactionReport(LocalDate startDate, LocalDate endDate) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("     LAPORAN TRANSAKSI\n");
        sb.append("========================================\n");
        sb.append("BeautyGlow Studio\n");
        sb.append(String.format("Periode: %s s/d %s\n",
                startDate.format(DATE_FORMATTER), endDate.format(DATE_FORMATTER)));
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-10s %-12s %-15s %-12s\n",
                "ID Transaksi", "Tanggal", "Pelanggan", "Total"));
        sb.append("----------------------------------------\n");

        List<Transaction> transactions = getTransactionReport(startDate, endDate);
        for (Transaction t : transactions) {
            sb.append(String.format("%-10s %-12s %-15s Rp %8,.0f\n",
                    t.getId(),
                    t.getDateTime().toLocalDate().format(DATE_FORMATTER),
                    truncate(t.getCustomer() != null ? t.getCustomer().getName() : "-", 15),
                    t.getTotal()));
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("Total Transaksi: %d\n", transactions.size()));
        sb.append("========================================\n");

        return sb.toString();
    }

    /**
     * Formats the revenue report as printable text.
     */
    public String formatRevenueReport(LocalDate startDate, LocalDate endDate) {
        RevenueReport report = getRevenueReport(startDate, endDate);

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("     LAPORAN PENDAPATAN\n");
        sb.append("========================================\n");
        sb.append("BeautyGlow Studio\n");
        sb.append(String.format("Periode: %s s/d %s\n",
                startDate.format(DATE_FORMATTER), endDate.format(DATE_FORMATTER)));
        sb.append("----------------------------------------\n");
        sb.append("REKAPITULASI\n");
        sb.append(String.format("Total Pendapatan : Rp %12,.0f\n", report.totalRevenue));
        sb.append(String.format("Jumlah Transaksi: %d\n", report.transactionCount));
        if (report.transactionCount > 0) {
            sb.append(String.format("Rata-rata/Transaksi: Rp %9,.0f\n",
                    report.totalRevenue / report.transactionCount));
        }
        sb.append("----------------------------------------\n");

        if (!report.dailyRevenue.isEmpty()) {
            sb.append("PER HARI\n");
            sb.append(String.format("%-12s %15s\n", "Tanggal", "Total"));
            sb.append("----------------------------------------\n");
            report.dailyRevenue.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(e -> sb.append(String.format("%-12s Rp %12,.0f\n",
                            e.getKey().format(DATE_FORMATTER), e.getValue())));
            sb.append("========================================\n");
        }

        return sb.toString();
    }

    private String truncate(String s, int maxLength) {
        if (s == null) return "";
        if (s.length() <= maxLength) return s;
        return s.substring(0, maxLength - 3) + "...";
    }

    /**
     * Helper class for treatment report items with usage count.
     */
    public static class TreatmentReportItem {
        public final Treatment treatment;
        public final int usageCount;

        public TreatmentReportItem(Treatment treatment, int usageCount) {
            this.treatment = treatment;
            this.usageCount = usageCount;
        }
    }

    /**
     * Helper class for revenue report data.
     */
    public static class RevenueReport {
        public final double totalRevenue;
        public final int transactionCount;
        public final LocalDate startDate;
        public final LocalDate endDate;
        public final Map<LocalDate, Double> dailyRevenue;

        public RevenueReport(double totalRevenue, int transactionCount,
                           LocalDate startDate, LocalDate endDate,
                           Map<LocalDate, Double> dailyRevenue) {
            this.totalRevenue = totalRevenue;
            this.transactionCount = transactionCount;
            this.startDate = startDate;
            this.endDate = endDate;
            this.dailyRevenue = dailyRevenue;
        }
    }
}
