package com.beautyglow.dao.impl;

import com.beautyglow.dao.TransactionDao;
import com.beautyglow.model.*;
import com.beautyglow.util.DbConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * MySQL implementation of TransactionDao.
 * Implements all CRUD operations using JDBC PreparedStatement.
 * Uses JDBC transactions for atomicity when saving transactions with line items.
 */
public class MySqlTransactionDao implements TransactionDao {

    @Override
    public void save(Transaction transaction) {
        String insertTransaksi = "INSERT INTO transaksi (id_transaksi, tanggal, id_pelanggan, " +
                                "id_pegawai, total, bayar, kembalian) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String insertItem = "INSERT INTO transaksi_item (id_transaksi, id_treatment, qty, " +
                           "harga_satuan, subtotal) VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DbConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // Insert transaction header
            try (PreparedStatement stmt = conn.prepareStatement(insertTransaksi)) {
                stmt.setString(1, transaction.getId());
                stmt.setTimestamp(2, Timestamp.valueOf(transaction.getDateTime()));
                stmt.setString(3, transaction.getCustomer().getId());
                stmt.setString(4, transaction.getEmployee() != null ?
                               transaction.getEmployee().getId() : null);
                stmt.setBigDecimal(5, java.math.BigDecimal.valueOf(transaction.getTotal()));
                stmt.setBigDecimal(6, java.math.BigDecimal.valueOf(transaction.getPaymentAmount()));
                stmt.setBigDecimal(7, java.math.BigDecimal.valueOf(transaction.getChange()));
                stmt.executeUpdate();
            }

            // Insert line items
            try (PreparedStatement stmt = conn.prepareStatement(insertItem)) {
                for (TransactionItem item : transaction.getItems()) {
                    stmt.setString(1, transaction.getId());
                    stmt.setString(2, item.getTreatment().getId());
                    stmt.setInt(3, item.getQuantity());
                    stmt.setBigDecimal(4, java.math.BigDecimal.valueOf(item.getTreatment().getPrice()));
                    stmt.setBigDecimal(5, java.math.BigDecimal.valueOf(item.getSubtotal()));
                    stmt.executeUpdate();
                }
            }

            conn.commit(); // Commit transaction

        } catch (SQLException e) {
            // Rollback on error
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Rollback failed: " + ex.getMessage());
                }
            }
            throw new RuntimeException("Failed to save transaction: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Failed to close connection: " + e.getMessage());
                }
            }
        }
    }

    @Override
    public Transaction findById(String id) {
        String sql = "SELECT * FROM transaksi WHERE id_transaksi = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Transaction transaction = mapResultSetToTransaction(rs);

                    // Load line items
                    transaction.setItems(findItemsByTransactionId(id));

                    // Load related entities
                    transaction.setCustomer(findCustomerById(transaction.getCustomer().getId()));
                    if (transaction.getEmployee() != null) {
                        transaction.setEmployee(findEmployeeById(transaction.getEmployee().getId()));
                    }

                    return transaction;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find transaction: " + e.getMessage(), e);
        }

        return null;
    }

    @Override
    public List<Transaction> findAll() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transaksi ORDER BY tanggal DESC";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Transaction transaction = mapResultSetToTransaction(rs);

                // Load line items and related entities
                transaction.setItems(findItemsByTransactionId(transaction.getId()));
                transaction.setCustomer(findCustomerById(transaction.getCustomer().getId()));
                if (transaction.getEmployee() != null) {
                    transaction.setEmployee(findEmployeeById(transaction.getEmployee().getId()));
                }

                transactions.add(transaction);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find all transactions: " + e.getMessage(), e);
        }

        return transactions;
    }

    @Override
    public List<Transaction> findByDateRange(LocalDateTime start, LocalDateTime end) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transaksi WHERE tanggal BETWEEN ? AND ? ORDER BY tanggal DESC";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(start));
            stmt.setTimestamp(2, Timestamp.valueOf(end));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Transaction transaction = mapResultSetToTransaction(rs);

                    // Load line items and related entities
                    transaction.setItems(findItemsByTransactionId(transaction.getId()));
                    transaction.setCustomer(findCustomerById(transaction.getCustomer().getId()));
                    if (transaction.getEmployee() != null) {
                        transaction.setEmployee(findEmployeeById(transaction.getEmployee().getId()));
                    }

                    transactions.add(transaction);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find transactions by date range: " + e.getMessage(), e);
        }

        return transactions;
    }

    @Override
    public List<Transaction> findByCustomer(String customerId) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transaksi WHERE id_pelanggan = ? ORDER BY tanggal DESC";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, customerId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Transaction transaction = mapResultSetToTransaction(rs);

                    // Load line items and related entities
                    transaction.setItems(findItemsByTransactionId(transaction.getId()));
                    transaction.setCustomer(findCustomerById(transaction.getCustomer().getId()));
                    if (transaction.getEmployee() != null) {
                        transaction.setEmployee(findEmployeeById(transaction.getEmployee().getId()));
                    }

                    transactions.add(transaction);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find transactions by customer: " + e.getMessage(), e);
        }

        return transactions;
    }

    @Override
    public double getTotalRevenue(LocalDateTime start, LocalDateTime end) {
        String sql = "SELECT COALESCE(SUM(total), 0) as revenue FROM transaksi " +
                    "WHERE tanggal BETWEEN ? AND ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(start));
            stmt.setTimestamp(2, Timestamp.valueOf(end));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("revenue").doubleValue();
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to calculate total revenue: " + e.getMessage(), e);
        }

        return 0;
    }

    @Override
    public int getTransactionCount(LocalDateTime start, LocalDateTime end) {
        String sql = "SELECT COUNT(*) as count FROM transaksi " +
                    "WHERE tanggal BETWEEN ? AND ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(start));
            stmt.setTimestamp(2, Timestamp.valueOf(end));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to count transactions: " + e.getMessage(), e);
        }

        return 0;
    }

    /**
     * Finds line items for a transaction.
     */
    private List<TransactionItem> findItemsByTransactionId(String transactionId) {
        List<TransactionItem> items = new ArrayList<>();
        String sql = "SELECT ti.*, t.nama_treatment, t.kategori, t.durasi_menit " +
                    "FROM transaksi_item ti " +
                    "JOIN treatment t ON ti.id_treatment = t.id_treatment " +
                    "WHERE ti.id_transaksi = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, transactionId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Treatment treatment = new Treatment();
                    treatment.setId(rs.getString("id_treatment"));
                    treatment.setName(rs.getString("nama_treatment"));
                    treatment.setCategory(rs.getString("kategori"));
                    treatment.setPrice(rs.getBigDecimal("harga_satuan").doubleValue());
                    treatment.setDurationMinutes(rs.getInt("durasi_menit"));

                    TransactionItem item = new TransactionItem();
                    item.setId(String.valueOf(rs.getInt("id_item")));
                    item.setTreatment(treatment);
                    item.setQuantity(rs.getInt("qty"));
                    item.setSubtotal(rs.getBigDecimal("subtotal").doubleValue());

                    items.add(item);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find transaction items: " + e.getMessage(), e);
        }

        return items;
    }

    /**
     * Finds a customer by ID.
     */
    private Customer findCustomerById(String customerId) {
        String sql = "SELECT * FROM pelanggan WHERE id_pelanggan = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, customerId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Customer customer = new Customer();
                    customer.setId(rs.getString("id_pelanggan"));
                    customer.setName(rs.getString("nama"));
                    customer.setPhone(rs.getString("no_hp"));
                    customer.setAddress(rs.getString("alamat"));
                    customer.setGender(rs.getString("jk"));
                    Date tanggalDaftar = rs.getDate("tanggal_daftar");
                    if (tanggalDaftar != null) {
                        customer.setRegistrationDate(tanggalDaftar.toLocalDate().toString());
                    }
                    return customer;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find customer: " + e.getMessage(), e);
        }

        return null;
    }

    /**
     * Finds an employee by ID.
     */
    private Employee findEmployeeById(String employeeId) {
        String sql = "SELECT * FROM pegawai WHERE id_pegawai = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, employeeId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Employee employee = new Employee();
                    employee.setId(rs.getString("id_pegawai"));
                    employee.setName(rs.getString("nama"));
                    employee.setPosition(rs.getString("posisi"));
                    employee.setPhone(rs.getString("no_hp"));
                    employee.setActive(rs.getInt("status_aktif") == 1);
                    return employee;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find employee: " + e.getMessage(), e);
        }

        return null;
    }

    /**
     * Maps a ResultSet row to a Transaction object.
     */
    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setId(rs.getString("id_transaksi"));
        transaction.setDateTime(rs.getTimestamp("tanggal").toLocalDateTime());

        // Create a minimal customer object (ID only - will be populated later)
        Customer customer = new Customer();
        customer.setId(rs.getString("id_pelanggan"));
        transaction.setCustomer(customer);

        // Create a minimal employee object if present
        String employeeId = rs.getString("id_pegawai");
        if (employeeId != null) {
            Employee employee = new Employee();
            employee.setId(employeeId);
            transaction.setEmployee(employee);
        }

        transaction.setTotal(rs.getBigDecimal("total").doubleValue());
        transaction.setPaymentAmount(rs.getBigDecimal("bayar").doubleValue());
        transaction.setChange(rs.getBigDecimal("kembalian").doubleValue());

        return transaction;
    }
}
