package com.beautyglow.dao.impl;

import com.beautyglow.dao.CustomerDao;
import com.beautyglow.model.Customer;
import com.beautyglow.util.DbConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MySQL implementation of CustomerDao.
 * Implements all CRUD operations using JDBC PreparedStatement.
 */
public class MySqlCustomerDao implements CustomerDao {

    @Override
    public void add(Customer customer) {
        String sql = "INSERT INTO pelanggan (id_pelanggan, nama, no_hp, alamat, jk, tanggal_daftar) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, customer.getId());
            stmt.setString(2, customer.getName());
            stmt.setString(3, customer.getPhone());
            stmt.setString(4, customer.getAddress());
            stmt.setString(5, customer.getGender());
            stmt.setDate(6, Date.valueOf(customer.getRegistrationDate()));
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to add customer: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Customer customer) {
        String sql = "UPDATE pelanggan SET nama = ?, no_hp = ?, alamat = ?, jk = ?, " +
                     "tanggal_daftar = ? WHERE id_pelanggan = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getPhone());
            stmt.setString(3, customer.getAddress());
            stmt.setString(4, customer.getGender());
            stmt.setDate(5, Date.valueOf(customer.getRegistrationDate()));
            stmt.setString(6, customer.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update customer: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete customer: " + e.getMessage(), e);
        }
    }

    @Override
    public Customer findById(String id) {
        String sql = "SELECT * FROM pelanggan WHERE id_pelanggan = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCustomer(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find customer: " + e.getMessage(), e);
        }

        return null;
    }

    @Override
    public List<Customer> findAll() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan ORDER BY id_pelanggan";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find all customers: " + e.getMessage(), e);
        }

        return customers;
    }

    @Override
    public List<Customer> search(String keyword) {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan WHERE nama LIKE ? OR no_hp LIKE ? OR alamat LIKE ? " +
                     "ORDER BY id_pelanggan";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    customers.add(mapResultSetToCustomer(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to search customers: " + e.getMessage(), e);
        }

        return customers;
    }

    /**
     * Maps a ResultSet row to a Customer object.
     */
    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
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
