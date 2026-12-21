package com.bodyweightplanner.dao.impl;

import com.bodyweightplanner.config.DatabaseConnection;
import com.bodyweightplanner.dao.UserDAO;
import com.bodyweightplanner.model.GoalType;
import com.bodyweightplanner.model.User;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class UserDAOImpl implements UserDAO {

    private static final String SELECT_COLUMNS =
            "id, nama, berat_badan, tinggi_badan, umur, jenis_kelamin, " +
                    "tingkat_aktivitas, budget_makan_harian, tipe_goal, target_kalori_harian, created_at";

    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void insert(User user) throws SQLException {
        if (user == null || user.getTipeGoal() == null) {
            throw new IllegalArgumentException("Data user dan tipe goal tidak boleh null.");
        }
        if (user.getTargetKaloriHarian() <= 0) {
            throw new IllegalArgumentException("Target kalori harian harus lebih dari 0 sebelum disimpan.");
        }

        String sql = "INSERT INTO users (nama, berat_badan, tinggi_badan, umur, jenis_kelamin, " +
                "tingkat_aktivitas, budget_makan_harian, tipe_goal, target_kalori_harian) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id, created_at";

        Connection conn = getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            setUserParameters(stmt, user);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    user.setId(rs.getInt("id"));
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    user.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);
                }
            }
        }
    }

    @Override
    public User getById(int id) throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM users WHERE id = ?";

        Connection conn = getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<User> getAll() throws SQLException {
        List<User> userList = new ArrayList<>();
        String sql = "SELECT " + SELECT_COLUMNS + " FROM users ORDER BY id";

        Connection conn = getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                userList.add(mapResultSetToUser(rs));
            }
        }
        return userList;
    }

    @Override
    public boolean update(User user) throws SQLException {
        if (user == null || user.getId() <= 0 || user.getTipeGoal() == null) {
            throw new IllegalArgumentException("Data user, ID, dan tipe goal tidak valid.");
        }
        if (user.getTargetKaloriHarian() <= 0) {
            throw new IllegalArgumentException("Target kalori harian harus lebih dari 0 sebelum diperbarui.");
        }

        String sql = "UPDATE users SET nama = ?, berat_badan = ?, tinggi_badan = ?, umur = ?, " +
                "jenis_kelamin = ?, tingkat_aktivitas = ?, budget_makan_harian = ?, " +
                "tipe_goal = ?, target_kalori_harian = ? WHERE id = ?";

        Connection conn = getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            setUserParameters(stmt, user);
            stmt.setInt(10, user.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";

        Connection conn = getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private void setUserParameters(PreparedStatement stmt, User user) throws SQLException {
        stmt.setString(1, user.getNama());
        stmt.setDouble(2, user.getBeratBadan());
        stmt.setDouble(3, user.getTinggiBadan());
        stmt.setInt(4, user.getUmur());
        stmt.setString(5, user.getJenisKelamin());
        stmt.setString(6, user.getTingkatAktivitas());
        stmt.setBigDecimal(7, BigDecimal.valueOf(user.getBudgetMakanHarian()));
        stmt.setString(8, user.getTipeGoal().getDbValue());
        stmt.setDouble(9, user.getTargetKaloriHarian());
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        BigDecimal budget = rs.getBigDecimal("budget_makan_harian");
        Timestamp createdAt = rs.getTimestamp("created_at");

        return new User(
                rs.getInt("id"),
                rs.getString("nama"),
                rs.getDouble("berat_badan"),
                rs.getDouble("tinggi_badan"),
                rs.getInt("umur"),
                rs.getString("jenis_kelamin"),
                rs.getString("tingkat_aktivitas"),
                budget != null ? budget.doubleValue() : 0.0,
                GoalType.fromString(rs.getString("tipe_goal")),
                rs.getDouble("target_kalori_harian"),
                createdAt != null ? createdAt.toLocalDateTime() : null
        );
    }
}