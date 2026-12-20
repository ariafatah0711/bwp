package com.bodyweightplanner.dao.impl;

import com.bodyweightplanner.config.DatabaseConnection;
import com.bodyweightplanner.dao.FoodDAO;
import com.bodyweightplanner.model.Food;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FoodDAOImpl implements FoodDAO {

    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public boolean insert(Food food) {
        String sql = "INSERT INTO foods (nama_makanan, harga_estimasi, kalori, protein, karbo, lemak, satuan_porsi) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id";

        try {
            Connection conn = getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, food.getNamaMakanan());
                stmt.setDouble(2, food.getHargaEstimasi());
                stmt.setDouble(3, food.getKalori());
                stmt.setDouble(4, food.getProtein());
                stmt.setDouble(5, food.getKarbo());
                stmt.setDouble(6, food.getLemak());
                stmt.setString(7, food.getSatuanPorsi());

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        food.setId(rs.getInt("id"));
                        return true;
                    }
                }
            }
            return false;
        } catch (SQLException e) {
            System.err.println("Gagal menambah data makanan: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Food getById(int id) {
        String sql = "SELECT id, nama_makanan, harga_estimasi, kalori, protein, karbo, lemak, satuan_porsi " +
                "FROM foods WHERE id = ?";

        try {
            Connection conn = getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapRowToFood(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil data makanan (ID: " + id + "): " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Food> getAll() {
        List<Food> foods = new ArrayList<>();
        String sql = "SELECT id, nama_makanan, harga_estimasi, kalori, protein, karbo, lemak, satuan_porsi " +
                "FROM foods ORDER BY id ASC";

        try {
            Connection conn = getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    foods.add(mapRowToFood(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil seluruh data makanan: " + e.getMessage());
        }
        return foods;
    }

    @Override
    public boolean update(Food food) {
        String sql = "UPDATE foods SET nama_makanan = ?, harga_estimasi = ?, kalori = ?, " +
                "protein = ?, karbo = ?, lemak = ?, satuan_porsi = ? WHERE id = ?";

        try {
            Connection conn = getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, food.getNamaMakanan());
                stmt.setDouble(2, food.getHargaEstimasi());
                stmt.setDouble(3, food.getKalori());
                stmt.setDouble(4, food.getProtein());
                stmt.setDouble(5, food.getKarbo());
                stmt.setDouble(6, food.getLemak());
                stmt.setString(7, food.getSatuanPorsi());
                stmt.setInt(8, food.getId());

                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengubah data makanan (ID: " + food.getId() + "): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM foods WHERE id = ?";

        try {
            Connection conn = getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                System.err.println("Makanan (ID: " + id + ") tidak bisa dihapus karena masih digunakan pada rencana makan (meal_plan_items).");
            } else {
                System.err.println("Gagal menghapus data makanan (ID: " + id + "): " + e.getMessage());
            }
            return false;
        }
    }

    private Food mapRowToFood(ResultSet rs) throws SQLException {
        return new Food(
                rs.getInt("id"),
                rs.getString("nama_makanan"),
                rs.getDouble("harga_estimasi"),
                rs.getDouble("kalori"),
                rs.getDouble("protein"),
                rs.getDouble("karbo"),
                rs.getDouble("lemak"),
                rs.getString("satuan_porsi")
        );
    }
}