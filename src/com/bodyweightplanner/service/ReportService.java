package com.bodyweightplanner.service;

import com.bodyweightplanner.util.KoneksiDB;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Layanan query laporan berbasis SQL JOIN antar tabel untuk halaman Laporan
 * dan detail rencana makan pada GUI {@code MainApp}.
 */
public class ReportService {

    public static class NutritionReportRow {
        public final String namaUser;
        public final String tipeGoal;
        public final LocalDate tanggal;
        public final int jumlahItem;
        public final double totalKalori;
        public final double targetKalori;
        public final double totalBiaya;
        public final double budgetHarian;
        public final String statusBudget;

        public NutritionReportRow(String namaUser, String tipeGoal, LocalDate tanggal,
                                  int jumlahItem, double totalKalori, double targetKalori,
                                  double totalBiaya, double budgetHarian, String statusBudget) {
            this.namaUser = namaUser;
            this.tipeGoal = tipeGoal;
            this.tanggal = tanggal;
            this.jumlahItem = jumlahItem;
            this.totalKalori = totalKalori;
            this.targetKalori = targetKalori;
            this.totalBiaya = totalBiaya;
            this.budgetHarian = budgetHarian;
            this.statusBudget = statusBudget;
        }
    }

    public static class WorkoutReportRow {
        public final String namaUser;
        public final String hari;
        public final String namaGerakan;
        public final String kategori;
        public final String level;
        public final int jumlahSet;
        public final int repetisi;
        public final int durasiMenit;
        public final double kaloriTerbakar;
        public final boolean selesai;

        public WorkoutReportRow(String namaUser, String hari, String namaGerakan,
                                String kategori, String level, int jumlahSet, int repetisi,
                                int durasiMenit, double kaloriTerbakar, boolean selesai) {
            this.namaUser = namaUser;
            this.hari = hari;
            this.namaGerakan = namaGerakan;
            this.kategori = kategori;
            this.level = level;
            this.jumlahSet = jumlahSet;
            this.repetisi = repetisi;
            this.durasiMenit = durasiMenit;
            this.kaloriTerbakar = kaloriTerbakar;
            this.selesai = selesai;
        }
    }

    public static class MealDetailRow {
        public final int itemId;
        public final int foodId;
        public final String waktuMakan;
        public final String namaMakanan;
        public final String satuanPorsi;
        public final double jumlahPorsi;
        public final double subtotalKalori;
        public final double subtotalHarga;

        public MealDetailRow(int itemId, int foodId, String waktuMakan, String namaMakanan,
                             String satuanPorsi, double jumlahPorsi, double subtotalKalori,
                             double subtotalHarga) {
            this.itemId = itemId;
            this.foodId = foodId;
            this.waktuMakan = waktuMakan;
            this.namaMakanan = namaMakanan;
            this.satuanPorsi = satuanPorsi;
            this.jumlahPorsi = jumlahPorsi;
            this.subtotalKalori = subtotalKalori;
            this.subtotalHarga = subtotalHarga;
        }
    }

    /**
     * Query JOIN 4 tabel: users + meal_plans + meal_plan_items + foods.
     */
    public List<NutritionReportRow> getNutritionReport(String keyword, String goalFilter) throws SQLException {
        List<NutritionReportRow> rows = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT u.nama, u.tipe_goal, mp.tanggal, ");
        sql.append("       COUNT(mpi.id) AS jumlah_item, ");
        sql.append("       COALESCE(SUM(f.kalori * mpi.jumlah_porsi), 0) AS total_kalori, ");
        sql.append("       u.target_kalori_harian, ");
        sql.append("       COALESCE(SUM(f.harga_estimasi * mpi.jumlah_porsi), 0) AS total_biaya, ");
        sql.append("       u.budget_makan_harian ");
        sql.append("FROM users u ");
        sql.append("INNER JOIN meal_plans mp ON mp.user_id = u.id ");
        sql.append("LEFT JOIN meal_plan_items mpi ON mpi.meal_plan_id = mp.id ");
        sql.append("LEFT JOIN foods f ON f.id = mpi.food_id ");
        sql.append("WHERE LOWER(u.nama) LIKE ? ");

        boolean filterGoal = goalFilter != null && !goalFilter.isBlank() && !"Semua Goal".equalsIgnoreCase(goalFilter);
        if (filterGoal) {
            sql.append("AND UPPER(u.tipe_goal) = UPPER(?) ");
        }

        sql.append("GROUP BY u.id, u.nama, u.tipe_goal, mp.id, mp.tanggal, u.target_kalori_harian, u.budget_makan_harian ");
        sql.append("ORDER BY mp.tanggal DESC, u.nama ASC");

        Connection conn = KoneksiDB.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            String kw = (keyword == null) ? "" : keyword.trim().toLowerCase();
            ps.setString(1, "%" + kw + "%");
            if (filterGoal) {
                ps.setString(2, goalFilter.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date tgl = rs.getDate("tanggal");
                    BigDecimal biayaDec = rs.getBigDecimal("total_biaya");
                    BigDecimal budgetDec = rs.getBigDecimal("budget_makan_harian");
                    double totalBiaya = biayaDec != null ? biayaDec.doubleValue() : 0.0;
                    double budget = budgetDec != null ? budgetDec.doubleValue() : 0.0;
                    String status = totalBiaya > budget ? "OVER BUDGET" : "AMAN";

                    rows.add(new NutritionReportRow(
                            rs.getString("nama"),
                            rs.getString("tipe_goal"),
                            tgl != null ? tgl.toLocalDate() : LocalDate.now(),
                            rs.getInt("jumlah_item"),
                            rs.getDouble("total_kalori"),
                            rs.getDouble("target_kalori_harian"),
                            totalBiaya,
                            budget,
                            status
                    ));
                }
            }
        }
        return rows;
    }

    /**
     * Query JOIN 3 tabel: users + workout_schedules + workouts.
     */
    public List<WorkoutReportRow> getWorkoutReport(String keyword, String hariFilter, String statusFilter) throws SQLException {
        List<WorkoutReportRow> rows = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT u.nama, ws.hari, w.nama_gerakan, w.kategori, w.tingkat_kesulitan, ");
        sql.append("       ws.jumlah_set, ws.repetisi, ws.durasi_menit, w.kalori_terbakar, ws.status_selesai ");
        sql.append("FROM workout_schedules ws ");
        sql.append("INNER JOIN users u ON u.id = ws.user_id ");
        sql.append("INNER JOIN workouts w ON w.id = ws.workout_id ");
        sql.append("WHERE (LOWER(u.nama) LIKE ? OR LOWER(w.nama_gerakan) LIKE ?) ");

        boolean filterHari = hariFilter != null && !hariFilter.isBlank() && !"Semua Hari".equalsIgnoreCase(hariFilter);
        boolean filterStatus = statusFilter != null && !statusFilter.isBlank() && !"Semua Status".equalsIgnoreCase(statusFilter);
        if (filterHari) {
            sql.append("AND UPPER(ws.hari) = UPPER(?) ");
        }
        if (filterStatus) {
            sql.append("AND ws.status_selesai = ? ");
        }
        sql.append("ORDER BY u.nama ASC, ws.hari ASC, w.nama_gerakan ASC");

        Connection conn = KoneksiDB.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            String kw = (keyword == null) ? "" : keyword.trim().toLowerCase();
            int idx = 1;
            ps.setString(idx++, "%" + kw + "%");
            ps.setString(idx++, "%" + kw + "%");
            if (filterHari) {
                ps.setString(idx++, hariFilter.trim());
            }
            if (filterStatus) {
                ps.setBoolean(idx, "Selesai".equalsIgnoreCase(statusFilter));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new WorkoutReportRow(
                            rs.getString("nama"),
                            rs.getString("hari"),
                            rs.getString("nama_gerakan"),
                            rs.getString("kategori"),
                            rs.getString("tingkat_kesulitan"),
                            rs.getInt("jumlah_set"),
                            rs.getInt("repetisi"),
                            rs.getInt("durasi_menit"),
                            rs.getDouble("kalori_terbakar"),
                            rs.getBoolean("status_selesai")
                    ));
                }
            }
        }
        return rows;
    }

    /**
     * Mengambil detail item makanan dengan JOIN ke tabel foods.
     */
    public List<MealDetailRow> getMealDetails(int mealPlanId) throws SQLException {
        List<MealDetailRow> rows = new ArrayList<>();
        String sql = "SELECT mpi.id, mpi.food_id, mpi.waktu_makan, f.nama_makanan, f.satuan_porsi, "
                + "mpi.jumlah_porsi, (f.kalori * mpi.jumlah_porsi) AS subtotal_kalori, "
                + "(f.harga_estimasi * mpi.jumlah_porsi) AS subtotal_harga "
                + "FROM meal_plan_items mpi "
                + "INNER JOIN foods f ON f.id = mpi.food_id "
                + "WHERE mpi.meal_plan_id = ? "
                + "ORDER BY mpi.id ASC";

        Connection conn = KoneksiDB.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mealPlanId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal hargaDec = rs.getBigDecimal("subtotal_harga");
                    rows.add(new MealDetailRow(
                            rs.getInt("id"),
                            rs.getInt("food_id"),
                            rs.getString("waktu_makan"),
                            rs.getString("nama_makanan"),
                            rs.getString("satuan_porsi"),
                            rs.getDouble("jumlah_porsi"),
                            rs.getDouble("subtotal_kalori"),
                            hargaDec != null ? hargaDec.doubleValue() : 0.0
                    ));
                }
            }
        }
        return rows;
    }
}
