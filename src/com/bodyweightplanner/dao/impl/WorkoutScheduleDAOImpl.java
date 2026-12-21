package com.bodyweightplanner.dao.impl;

import com.bodyweightplanner.util.KoneksiDB;
import com.bodyweightplanner.dao.WorkoutScheduleDAO;
import com.bodyweightplanner.model.WorkoutSchedule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class WorkoutScheduleDAOImpl implements WorkoutScheduleDAO {

    private Connection getConnection() throws SQLException {
        return KoneksiDB.getConnection();
    }

    @Override
    public boolean insert(WorkoutSchedule schedule) {
        String sql = """
                INSERT INTO workout_schedules (user_id, workout_id, hari, jumlah_set, repetisi, durasi_menit, status_selesai)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try {
            Connection conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, schedule.getUserId());
                ps.setInt(2, schedule.getWorkoutId());
                ps.setString(3, toTitleCase(schedule.getHariLatihan()));
                ps.setInt(4, schedule.getJumlahSet());
                ps.setInt(5, schedule.getRepetisi());
                ps.setInt(6, schedule.getDurasiMenit());
                ps.setBoolean(7, schedule.isStatusSelesai());

                int affectedRows = ps.executeUpdate();
                if (affectedRows > 0) {
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            schedule.setId(rs.getInt(1));
                        }
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal menambah jadwal workout: " + e.getMessage());
        }
        return false;
    }

    @Override
    public WorkoutSchedule getById(int id) {
        String sql = """
                SELECT ws.*, w.nama_gerakan, w.kalori_terbakar
                FROM workout_schedules ws
                JOIN workouts w ON ws.workout_id = w.id
                WHERE ws.id = ?
                """;
        try {
            Connection conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapResultSetToSchedule(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil jadwal workout berdasarkan ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<WorkoutSchedule> getAllByUser(int userId) {
        List<WorkoutSchedule> schedules = new ArrayList<>();
        String sql = """
                SELECT ws.*, w.nama_gerakan, w.kalori_terbakar
                FROM workout_schedules ws
                JOIN workouts w ON ws.workout_id = w.id
                WHERE ws.user_id = ?
                ORDER BY ws.id ASC
                """;
        try {
            Connection conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        schedules.add(mapResultSetToSchedule(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil semua jadwal user: " + e.getMessage());
        }
        return schedules;
    }

    @Override
    public List<WorkoutSchedule> getSchedulesByUserAndDay(int userId, String hari) {
        List<WorkoutSchedule> schedules = new ArrayList<>();
        String sql = """
                SELECT ws.*, w.nama_gerakan, w.kalori_terbakar
                FROM workout_schedules ws
                JOIN workouts w ON ws.workout_id = w.id
                WHERE ws.user_id = ? AND UPPER(ws.hari) = UPPER(?)
                ORDER BY ws.id ASC
                """;
        try {
            Connection conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, userId);
                ps.setString(2, hari.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        schedules.add(mapResultSetToSchedule(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil jadwal user per hari: " + e.getMessage());
        }
        return schedules;
    }

    @Override
    public boolean update(WorkoutSchedule schedule) {
        String sql = """
                UPDATE workout_schedules
                SET workout_id = ?, hari = ?, jumlah_set = ?, repetisi = ?, durasi_menit = ?, status_selesai = ?
                WHERE id = ?
                """;
        try {
            Connection conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, schedule.getWorkoutId());
                ps.setString(2, toTitleCase(schedule.getHariLatihan()));
                ps.setInt(3, schedule.getJumlahSet());
                ps.setInt(4, schedule.getRepetisi());
                ps.setInt(5, schedule.getDurasiMenit());
                ps.setBoolean(6, schedule.isStatusSelesai());
                ps.setInt(7, schedule.getId());

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Gagal memperbarui jadwal workout: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean updateStatusSelesai(int scheduleId, boolean status) {
        String sql = "UPDATE workout_schedules SET status_selesai = ? WHERE id = ?";
        try {
            Connection conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setBoolean(1, status);
                ps.setInt(2, scheduleId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Gagal memperbarui status selesai jadwal: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM workout_schedules WHERE id = ?";
        try {
            Connection conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Gagal menghapus jadwal workout: " + e.getMessage());
        }
        return false;
    }

    private String toTitleCase(String hari) {
        if (hari == null || hari.isBlank()) {
            return hari;
        }
        String trimmed = hari.trim().toLowerCase();
        return Character.toUpperCase(trimmed.charAt(0)) + trimmed.substring(1);
    }

    private WorkoutSchedule mapResultSetToSchedule(ResultSet rs) throws SQLException {
        WorkoutSchedule schedule = new WorkoutSchedule(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getInt("workout_id"),
                rs.getString("hari"),
                rs.getInt("jumlah_set"),
                rs.getInt("repetisi"),
                rs.getInt("durasi_menit"),
                rs.getBoolean("status_selesai")
        );
        schedule.setNamaWorkout(rs.getString("nama_gerakan"));
        schedule.setKaloriPerSesi(rs.getDouble("kalori_terbakar"));
        return schedule;
    }
}