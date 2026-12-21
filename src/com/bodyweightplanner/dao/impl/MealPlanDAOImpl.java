package com.bodyweightplanner.dao.impl;

import com.bodyweightplanner.config.DatabaseConnection;
import com.bodyweightplanner.dao.MealPlanDAO;
import com.bodyweightplanner.model.MealPlan;
import com.bodyweightplanner.model.MealPlanItem;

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
 * Implementasi JDBC PostgreSQL untuk {@link MealPlanDAO}.
 */
public class MealPlanDAOImpl implements MealPlanDAO {

    private static final String MEAL_PLAN_COLUMNS =
            "id, user_id, tanggal, total_kalori, total_biaya";

    private static final String MEAL_PLAN_ITEM_COLUMNS =
            "id, meal_plan_id, food_id, waktu_makan, jumlah_porsi";

    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public MealPlan createMealPlan(MealPlan mealPlan) throws SQLException {
        if (mealPlan == null) {
            throw new IllegalArgumentException("Data meal plan tidak boleh null.");
        }
        if (mealPlan.getUserId() <= 0) {
            throw new IllegalArgumentException("User ID pada meal plan harus lebih dari 0.");
        }
        if (mealPlan.getTanggal() == null) {
            throw new IllegalArgumentException("Tanggal meal plan tidak boleh null.");
        }
        validateNonNegative(mealPlan.getTotalKalori(), "Total kalori");
        validateNonNegative(mealPlan.getTotalBiaya(), "Total biaya");

        String sql = "INSERT INTO meal_plans (user_id, tanggal, total_kalori, total_biaya) "
                + "VALUES (?, ?, ?, ?) RETURNING id";

        Connection conn = getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, mealPlan.getUserId());
            stmt.setDate(2, Date.valueOf(mealPlan.getTanggal()));
            stmt.setDouble(3, mealPlan.getTotalKalori());
            stmt.setBigDecimal(4, BigDecimal.valueOf(mealPlan.getTotalBiaya()));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    mealPlan.setId(rs.getInt("id"));
                }
            }
        }
        return mealPlan;
    }

    @Override
    public MealPlan findById(int id) throws SQLException {
        String sql = "SELECT " + MEAL_PLAN_COLUMNS + " FROM meal_plans WHERE id = ?";

        Connection conn = getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMealPlan(rs);
                }
            }
        }
        return null;
    }

    @Override
    public MealPlan findByUserAndDate(int userId, LocalDate tanggal) throws SQLException {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal tidak boleh null.");
        }

        String sql = "SELECT " + MEAL_PLAN_COLUMNS
                + " FROM meal_plans WHERE user_id = ? AND tanggal = ?";

        Connection conn = getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setDate(2, Date.valueOf(tanggal));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMealPlan(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<MealPlan> findByUserId(int userId) throws SQLException {
        List<MealPlan> mealPlans = new ArrayList<>();
        String sql = "SELECT " + MEAL_PLAN_COLUMNS
                + " FROM meal_plans WHERE user_id = ? ORDER BY tanggal DESC, id DESC";

        Connection conn = getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    mealPlans.add(mapResultSetToMealPlan(rs));
                }
            }
        }
        return mealPlans;
    }

    @Override
    public boolean updateTotals(int mealPlanId, double totalKalori, double totalBiaya) throws SQLException {
        if (mealPlanId <= 0) {
            throw new IllegalArgumentException("Meal Plan ID harus lebih dari 0.");
        }
        validateNonNegative(totalKalori, "Total kalori");
        validateNonNegative(totalBiaya, "Total biaya");

        String sql = "UPDATE meal_plans SET total_kalori = ?, total_biaya = ? WHERE id = ?";

        Connection conn = getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, totalKalori);
            stmt.setBigDecimal(2, BigDecimal.valueOf(totalBiaya));
            stmt.setInt(3, mealPlanId);

            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteMealPlan(int mealPlanId) throws SQLException {
        String sql = "DELETE FROM meal_plans WHERE id = ?";

        Connection conn = getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, mealPlanId);
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public MealPlanItem addItem(MealPlanItem item) throws SQLException {
        if (item == null) {
            throw new IllegalArgumentException("Item rencana makan tidak boleh null.");
        }
        if (item.getMealPlanId() <= 0) {
            throw new IllegalArgumentException("Meal Plan ID pada item harus lebih dari 0.");
        }
        if (item.getFoodId() <= 0) {
            throw new IllegalArgumentException("Food ID pada item harus lebih dari 0.");
        }
        if (!MealPlanItem.isValidWaktuMakan(item.getWaktuMakan())) {
            throw new IllegalArgumentException("Waktu makan pada item tidak valid: " + item.getWaktuMakan());
        }
        if (Double.isNaN(item.getJumlahPorsi()) || Double.isInfinite(item.getJumlahPorsi())
                || item.getJumlahPorsi() <= 0.0) {
            throw new IllegalArgumentException("Jumlah porsi pada item harus lebih dari 0.");
        }

        String sql = "INSERT INTO meal_plan_items (meal_plan_id, food_id, waktu_makan, jumlah_porsi) "
                + "VALUES (?, ?, ?, ?) RETURNING id";

        Connection conn = getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, item.getMealPlanId());
            stmt.setInt(2, item.getFoodId());
            stmt.setString(3, item.getWaktuMakan().trim());
            stmt.setDouble(4, item.getJumlahPorsi());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    item.setId(rs.getInt("id"));
                }
            }
        }
        return item;
    }

    @Override
    public boolean updateItem(MealPlanItem item) throws SQLException {
        if (item == null) {
            throw new IllegalArgumentException("Item rencana makan tidak boleh null.");
        }
        if (item.getId() <= 0) {
            throw new IllegalArgumentException("ID item rencana makan harus lebih dari 0.");
        }
        if (!MealPlanItem.isValidWaktuMakan(item.getWaktuMakan())) {
            throw new IllegalArgumentException("Waktu makan pada item tidak valid: " + item.getWaktuMakan());
        }
        if (Double.isNaN(item.getJumlahPorsi()) || Double.isInfinite(item.getJumlahPorsi())
                || item.getJumlahPorsi() <= 0.0) {
            throw new IllegalArgumentException("Jumlah porsi pada item harus lebih dari 0.");
        }

        String sql = "UPDATE meal_plan_items SET waktu_makan = ?, jumlah_porsi = ? WHERE id = ?";

        Connection conn = getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, item.getWaktuMakan().trim());
            stmt.setDouble(2, item.getJumlahPorsi());
            stmt.setInt(3, item.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean removeItem(int itemId) throws SQLException {
        String sql = "DELETE FROM meal_plan_items WHERE id = ?";

        Connection conn = getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, itemId);
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public List<MealPlanItem> findItemsByMealPlanId(int mealPlanId) throws SQLException {
        List<MealPlanItem> items = new ArrayList<>();
        String sql = "SELECT " + MEAL_PLAN_ITEM_COLUMNS
                + " FROM meal_plan_items WHERE meal_plan_id = ? ORDER BY id ASC";

        Connection conn = getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, mealPlanId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToMealPlanItem(rs));
                }
            }
        }
        return items;
    }

    @Override
    public double[] calculateTotalsFromDatabase(int mealPlanId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(f.kalori * mpi.jumlah_porsi), 0) AS total_kalori, "
                + "COALESCE(SUM(f.harga_estimasi * mpi.jumlah_porsi), 0) AS total_biaya "
                + "FROM meal_plan_items mpi "
                + "INNER JOIN foods f ON mpi.food_id = f.id "
                + "WHERE mpi.meal_plan_id = ?";

        Connection conn = getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, mealPlanId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    double totalKalori = rs.getDouble("total_kalori");
                    BigDecimal totalBiayaDecimal = rs.getBigDecimal("total_biaya");
                    double totalBiaya = totalBiayaDecimal != null ? totalBiayaDecimal.doubleValue() : 0.0;
                    return new double[]{totalKalori, totalBiaya};
                }
            }
        }
        return new double[]{0.0, 0.0};
    }

    private MealPlan mapResultSetToMealPlan(ResultSet rs) throws SQLException {
        Date tanggalSql = rs.getDate("tanggal");
        LocalDate tanggal = tanggalSql != null ? tanggalSql.toLocalDate() : LocalDate.now();
        BigDecimal totalBiayaDecimal = rs.getBigDecimal("total_biaya");
        double totalBiaya = totalBiayaDecimal != null ? totalBiayaDecimal.doubleValue() : 0.0;

        return new MealPlan(
                rs.getInt("id"),
                rs.getInt("user_id"),
                tanggal,
                rs.getDouble("total_kalori"),
                totalBiaya
        );
    }

    private MealPlanItem mapResultSetToMealPlanItem(ResultSet rs) throws SQLException {
        return new MealPlanItem(
                rs.getInt("id"),
                rs.getInt("meal_plan_id"),
                rs.getInt("food_id"),
                rs.getString("waktu_makan"),
                rs.getDouble("jumlah_porsi")
        );
    }

    private void validateNonNegative(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0.0) {
            throw new IllegalArgumentException(
                    fieldName + " tidak boleh bernilai negatif, NaN, atau Infinite."
            );
        }
    }
}
