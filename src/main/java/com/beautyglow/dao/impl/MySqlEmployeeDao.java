package com.beautyglow.dao.impl;

import com.beautyglow.dao.EmployeeDao;
import com.beautyglow.model.Employee;
import com.beautyglow.util.DbConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MySQL implementation of EmployeeDao.
 * Implements all CRUD operations using JDBC PreparedStatement.
 */
public class MySqlEmployeeDao implements EmployeeDao {

    @Override
    public void add(Employee employee) {
        String sql = "INSERT INTO pegawai (id_pegawai, nama, posisi, no_hp, status_aktif) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, employee.getId());
            stmt.setString(2, employee.getName());
            stmt.setString(3, employee.getPosition());
            stmt.setString(4, employee.getPhone());
            stmt.setInt(5, employee.isActive() ? 1 : 0);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to add employee: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Employee employee) {
        String sql = "UPDATE pegawai SET nama = ?, posisi = ?, no_hp = ?, status_aktif = ? " +
                     "WHERE id_pegawai = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, employee.getName());
            stmt.setString(2, employee.getPosition());
            stmt.setString(3, employee.getPhone());
            stmt.setInt(4, employee.isActive() ? 1 : 0);
            stmt.setString(5, employee.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update employee: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String id) {
        // Soft delete - set status_aktif to 0
        String sql = "UPDATE pegawai SET status_aktif = 0 WHERE id_pegawai = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete employee: " + e.getMessage(), e);
        }
    }

    @Override
    public Employee findById(String id) {
        String sql = "SELECT * FROM pegawai WHERE id_pegawai = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEmployee(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find employee: " + e.getMessage(), e);
        }

        return null;
    }

    @Override
    public List<Employee> findAll() {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM pegawai ORDER BY id_pegawai";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                employees.add(mapResultSetToEmployee(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find all employees: " + e.getMessage(), e);
        }

        return employees;
    }

    @Override
    public List<Employee> findActive() {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM pegawai WHERE status_aktif = 1 ORDER BY id_pegawai";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                employees.add(mapResultSetToEmployee(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find active employees: " + e.getMessage(), e);
        }

        return employees;
    }

    @Override
    public List<Employee> search(String keyword) {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM pegawai WHERE nama LIKE ? OR posisi LIKE ? OR no_hp LIKE ? " +
                     "ORDER BY id_pegawai";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    employees.add(mapResultSetToEmployee(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to search employees: " + e.getMessage(), e);
        }

        return employees;
    }

    @Override
    public void toggleActive(String id) {
        String sql = "UPDATE pegawai SET status_aktif = NOT status_aktif WHERE id_pegawai = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to toggle employee status: " + e.getMessage(), e);
        }
    }

    /**
     * Maps a ResultSet row to an Employee object.
     */
    private Employee mapResultSetToEmployee(ResultSet rs) throws SQLException {
        Employee employee = new Employee();
        employee.setId(rs.getString("id_pegawai"));
        employee.setName(rs.getString("nama"));
        employee.setPosition(rs.getString("posisi"));
        employee.setPhone(rs.getString("no_hp"));
        employee.setActive(rs.getInt("status_aktif") == 1);
        return employee;
    }
}
