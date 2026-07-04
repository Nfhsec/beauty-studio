package com.beautyglow.dao.impl;

import com.beautyglow.dao.TreatmentDao;
import com.beautyglow.model.Treatment;
import com.beautyglow.util.DbConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MySQL implementation of TreatmentDao.
 * Implements all CRUD operations using JDBC PreparedStatement.
 */
public class MySqlTreatmentDao implements TreatmentDao {

    @Override
    public void add(Treatment treatment) {
        String sql = "INSERT INTO treatment (id_treatment, nama_treatment, kategori, harga, durasi_menit) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, treatment.getId());
            stmt.setString(2, treatment.getName());
            stmt.setString(3, treatment.getCategory());
            stmt.setBigDecimal(4, java.math.BigDecimal.valueOf(treatment.getPrice()));
            stmt.setInt(5, treatment.getDurationMinutes());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to add treatment: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Treatment treatment) {
        String sql = "UPDATE treatment SET nama_treatment = ?, kategori = ?, harga = ?, " +
                     "durasi_menit = ? WHERE id_treatment = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, treatment.getName());
            stmt.setString(2, treatment.getCategory());
            stmt.setBigDecimal(3, java.math.BigDecimal.valueOf(treatment.getPrice()));
            stmt.setInt(4, treatment.getDurationMinutes());
            stmt.setString(5, treatment.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update treatment: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM treatment WHERE id_treatment = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete treatment: " + e.getMessage(), e);
        }
    }

    @Override
    public Treatment findById(String id) {
        String sql = "SELECT * FROM treatment WHERE id_treatment = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTreatment(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find treatment: " + e.getMessage(), e);
        }

        return null;
    }

    @Override
    public List<Treatment> findAll() {
        List<Treatment> treatments = new ArrayList<>();
        String sql = "SELECT * FROM treatment ORDER BY id_treatment";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                treatments.add(mapResultSetToTreatment(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find all treatments: " + e.getMessage(), e);
        }

        return treatments;
    }

    @Override
    public List<Treatment> search(String keyword) {
        List<Treatment> treatments = new ArrayList<>();
        String sql = "SELECT * FROM treatment WHERE nama_treatment LIKE ? OR kategori LIKE ? " +
                     "ORDER BY id_treatment";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    treatments.add(mapResultSetToTreatment(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to search treatments: " + e.getMessage(), e);
        }

        return treatments;
    }

    @Override
    public List<String> findAllCategories() {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT DISTINCT kategori FROM treatment WHERE kategori IS NOT NULL ORDER BY kategori";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                categories.add(rs.getString("kategori"));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find categories: " + e.getMessage(), e);
        }

        return categories;
    }

    @Override
    public List<Treatment> findByCategory(String category) {
        List<Treatment> treatments = new ArrayList<>();
        String sql = "SELECT * FROM treatment WHERE kategori = ? ORDER BY id_treatment";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, category);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    treatments.add(mapResultSetToTreatment(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find treatments by category: " + e.getMessage(), e);
        }

        return treatments;
    }

    /**
     * Maps a ResultSet row to a Treatment object.
     */
    private Treatment mapResultSetToTreatment(ResultSet rs) throws SQLException {
        Treatment treatment = new Treatment();
        treatment.setId(rs.getString("id_treatment"));
        treatment.setName(rs.getString("nama_treatment"));
        treatment.setCategory(rs.getString("kategori"));
        treatment.setPrice(rs.getBigDecimal("harga").doubleValue());
        treatment.setDurationMinutes(rs.getInt("durasi_menit"));
        return treatment;
    }
}
