package com.bodyweightplanner.dao.impl;

import com.bodyweightplanner.util.KoneksiDB;
import com.bodyweightplanner.dao.WorkoutDAO;
import com.bodyweightplanner.model.Workout;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class WorkoutDAOImpl implements WorkoutDAO {

    private Connection getConnection() throws SQLException {
        return KoneksiDB.getConnection();
    }

    @Override
    public boolean insert(Workout workout) {
        String sql = """
                INSERT INTO workouts (nama_gerakan, kategori, tingkat_kesulitan, alat_dibutuhkan, kalori_terbakar)
                VALUES (?, ?, ?, ?, ?)
                """;
        try {
            Connection conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, workout.getNamaWorkout());
                ps.setString(2, workout.getKategori());
                ps.setString(3, workout.getTingkatKesulitan());
                ps.setString(4, workout.getAlatDibutuhkan());
                ps.setDouble(5, workout.getKaloriPerSesi());

                int affectedRows = ps.executeUpdate();
                if (affectedRows > 0) {
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            workout.setId(rs.getInt(1));
                        }
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal menambah workout: " + e.getMessage());
        }
        return false;
    }

    @Override
    public Workout getById(int id) {
        String sql = "SELECT * FROM workouts WHERE id = ?";
        try {
            Connection conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapResultSetToWorkout(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil workout berdasarkan ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Workout> getAll() {
        List<Workout> workouts = new ArrayList<>();
        String sql = "SELECT * FROM workouts ORDER BY id ASC";
        try {
            Connection conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    workouts.add(mapResultSetToWorkout(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil semua data workout: " + e.getMessage());
        }
        return workouts;
    }

    @Override
    public List<Workout> getByKategori(String kategori) {
        List<Workout> workouts = new ArrayList<>();
        String sql = "SELECT * FROM workouts WHERE UPPER(kategori) = UPPER(?) ORDER BY nama_gerakan ASC";
        try {
            Connection conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, kategori.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        workouts.add(mapResultSetToWorkout(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal filter workout berdasarkan kategori: " + e.getMessage());
        }
        return workouts;
    }

    @Override
    public List<Workout> getByTingkatKesulitan(String tingkatKesulitan) {
        List<Workout> workouts = new ArrayList<>();
        String sql = "SELECT * FROM workouts WHERE UPPER(tingkat_kesulitan) = UPPER(?) ORDER BY nama_gerakan ASC";
        try {
            Connection conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, tingkatKesulitan.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        workouts.add(mapResultSetToWorkout(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal filter workout berdasarkan tingkat kesulitan: " + e.getMessage());
        }
        return workouts;
    }

    @Override
    public boolean update(Workout workout) {
        String sql = """
                UPDATE workouts
                SET nama_gerakan = ?, kategori = ?, tingkat_kesulitan = ?,
                    alat_dibutuhkan = ?, kalori_terbakar = ?
                WHERE id = ?
                """;
        try {
            Connection conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, workout.getNamaWorkout());
                ps.setString(2, workout.getKategori());
                ps.setString(3, workout.getTingkatKesulitan());
                ps.setString(4, workout.getAlatDibutuhkan());
                ps.setDouble(5, workout.getKaloriPerSesi());
                ps.setInt(6, workout.getId());

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Gagal memperbarui workout: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM workouts WHERE id = ?";
        try {
            Connection conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                System.err.println("Workout tidak dapat dihapus karena masih digunakan dalam jadwal latihan pengguna.");
            } else {
                System.err.println("Gagal menghapus workout: " + e.getMessage());
            }
        }
        return false;
    }

    private Workout mapResultSetToWorkout(ResultSet rs) throws SQLException {
        return new Workout(
                rs.getInt("id"),
                rs.getString("nama_gerakan"),
                rs.getString("kategori"),
                rs.getString("tingkat_kesulitan"),
                rs.getString("alat_dibutuhkan"),
                rs.getDouble("kalori_terbakar"),
                "" // kolom deskripsi_gerakan tidak ada di tabel workouts
        );
    }
}