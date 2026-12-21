package com.bodyweightplanner.service;

import com.bodyweightplanner.dao.MealPlanDAO;
import com.bodyweightplanner.dao.impl.MealPlanDAOImpl;
import com.bodyweightplanner.model.MealPlan;
import com.bodyweightplanner.model.MealPlanItem;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Layer layanan bisnis untuk pengelolaan rencana makan harian, perhitungan
 * total kalori & biaya, serta validasi budget makan harian.
 */
public class NutritionService {

    private final MealPlanDAO mealPlanDAO;

    public NutritionService() {
        this(new MealPlanDAOImpl());
    }

    public NutritionService(MealPlanDAO mealPlanDAO) {
        if (mealPlanDAO == null) {
            throw new IllegalArgumentException("MealPlanDAO tidak boleh null.");
        }
        this.mealPlanDAO = mealPlanDAO;
    }

    /**
     * Mengambil rencana makan user pada tanggal tertentu; jika belum ada,
     * membuat header rencana makan baru di database dan mengembalikannya.
     */
    public MealPlan getOrCreateMealPlan(int userId, LocalDate tanggal) throws SQLException {
        if (userId <= 0) {
            throw new IllegalArgumentException("User ID harus lebih dari 0.");
        }
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal rencana makan tidak boleh null.");
        }

        MealPlan existing = mealPlanDAO.findByUserAndDate(userId, tanggal);
        if (existing != null) {
            return existing;
        }

        MealPlan newPlan = new MealPlan(userId, tanggal);
        return mealPlanDAO.createMealPlan(newPlan);
    }

    /**
     * Menambahkan item makanan ke {@code meal_plan_items}, lalu otomatis
     * menghitung ulang dan menyinkronkan {@code total_kalori} dan {@code total_biaya}.
     */
    public MealPlan addFoodToMealPlan(int mealPlanId, int foodId, String waktuMakan, double jumlahPorsi)
            throws SQLException {
        requireMealPlan(mealPlanId);

        MealPlanItem item = new MealPlanItem(mealPlanId, foodId, waktuMakan, jumlahPorsi);
        mealPlanDAO.addItem(item);

        return recalculateAndSyncTotals(mealPlanId);
    }

    /**
     * Memperbarui item makanan (waktu makan dan/atau jumlah porsi), lalu otomatis
     * menghitung ulang dan menyinkronkan total ke tabel {@code meal_plans}.
     */
    public MealPlan updateFoodItem(MealPlanItem item) throws SQLException {
        if (item == null) {
            throw new IllegalArgumentException("Item rencana makan tidak boleh null.");
        }
        if (item.getId() <= 0) {
            throw new IllegalArgumentException("ID item rencana makan harus lebih dari 0.");
        }
        if (item.getMealPlanId() <= 0) {
            throw new IllegalArgumentException("Meal Plan ID pada item harus lebih dari 0.");
        }

        requireMealPlan(item.getMealPlanId());

        boolean updated = mealPlanDAO.updateItem(item);
        if (!updated) {
            throw new IllegalArgumentException("Item rencana makan tidak ditemukan dengan ID: " + item.getId());
        }

        return recalculateAndSyncTotals(item.getMealPlanId());
    }

    /**
     * Menghapus item makanan dari rencana makan, lalu otomatis menghitung ulang
     * dan menyinkronkan total ke tabel {@code meal_plans}.
     */
    public MealPlan removeFoodFromMealPlan(int mealPlanId, int itemId) throws SQLException {
        if (itemId <= 0) {
            throw new IllegalArgumentException("ID item rencana makan harus lebih dari 0.");
        }

        requireMealPlan(mealPlanId);

        boolean removed = mealPlanDAO.removeItem(itemId);
        if (!removed) {
            throw new IllegalArgumentException("Item rencana makan tidak ditemukan dengan ID: " + itemId);
        }

        return recalculateAndSyncTotals(mealPlanId);
    }

    /**
     * Menghitung ulang total kalori dan total biaya dari database (SQL JOIN dengan tabel {@code foods}),
     * menyimpan hasilnya ke {@code meal_plans}, dan mengembalikan objek {@link MealPlan} terbaru.
     */
    public MealPlan recalculateAndSyncTotals(int mealPlanId) throws SQLException {
        if (mealPlanId <= 0) {
            throw new IllegalArgumentException("Meal Plan ID harus lebih dari 0.");
        }

        double[] totals = mealPlanDAO.calculateTotalsFromDatabase(mealPlanId);
        double totalKalori = roundTwoDecimals(totals[0]);
        double totalBiaya = roundTwoDecimals(totals[1]);

        boolean updated = mealPlanDAO.updateTotals(mealPlanId, totalKalori, totalBiaya);
        if (!updated) {
            throw new IllegalArgumentException("Meal plan tidak ditemukan dengan ID: " + mealPlanId);
        }

        return mealPlanDAO.findById(mealPlanId);
    }

    /**
     * Mengambil seluruh daftar item makanan pada rencana makan tertentu.
     */
    public List<MealPlanItem> getItemsByMealPlan(int mealPlanId) throws SQLException {
        if (mealPlanId <= 0) {
            throw new IllegalArgumentException("Meal Plan ID harus lebih dari 0.");
        }
        return mealPlanDAO.findItemsByMealPlanId(mealPlanId);
    }

    /**
     * Mengecek apakah total biaya rencana makan melebihi {@code budgetMakanHarian}.
     */
    public boolean isOverBudget(int mealPlanId, double budgetMakanHarian) throws SQLException {
        validateBudget(budgetMakanHarian);
        MealPlan plan = requireMealPlan(mealPlanId);
        return plan.getTotalBiaya() > budgetMakanHarian;
    }

    /**
     * Mengembalikan pesan peringatan bila pengeluaran melebihi budget harian beserta
     * nominal selisihnya dalam Rupiah, atau pesan konfirmasi jika budget masih aman.
     */
    public String getBudgetWarningMessage(int mealPlanId, double budgetMakanHarian) throws SQLException {
        validateBudget(budgetMakanHarian);
        MealPlan plan = requireMealPlan(mealPlanId);

        double totalBiaya = plan.getTotalBiaya();
        double selisih = totalBiaya - budgetMakanHarian;

        if (selisih > 0.0) {
            return String.format(
                    "PERINGATAN OVER BUDGET: Total biaya makan (%s) melebihi budget harian (%s) sebesar %s!",
                    formatRupiah(totalBiaya),
                    formatRupiah(budgetMakanHarian),
                    formatRupiah(selisih)
            );
        }

        double sisa = budgetMakanHarian - totalBiaya;
        return String.format(
                "Budget aman: Total biaya makan (%s) masih dalam batas budget harian (%s), sisa %s.",
                formatRupiah(totalBiaya),
                formatRupiah(budgetMakanHarian),
                formatRupiah(sisa)
        );
    }

    /**
     * Menghitung sisa budget makan harian ({@code budgetMakanHarian - totalBiaya}).
     * Nilai negatif menandakan pengeluaran melebihi budget.
     */
    public double getSisaBudget(int mealPlanId, double budgetMakanHarian) throws SQLException {
        validateBudget(budgetMakanHarian);
        MealPlan plan = requireMealPlan(mealPlanId);
        return roundTwoDecimals(budgetMakanHarian - plan.getTotalBiaya());
    }

    /**
     * Menghitung sisa kuota kalori harian ({@code targetKaloriHarian - totalKalori}).
     * Nilai negatif menandakan asupan kalori melebihi target.
     */
    public double getSisaKalori(int mealPlanId, double targetKaloriHarian) throws SQLException {
        if (Double.isNaN(targetKaloriHarian) || Double.isInfinite(targetKaloriHarian) || targetKaloriHarian <= 0.0) {
            throw new IllegalArgumentException("Target kalori harian harus lebih dari 0.");
        }
        MealPlan plan = requireMealPlan(mealPlanId);
        return roundTwoDecimals(targetKaloriHarian - plan.getTotalKalori());
    }

    /**
     * Menghapus header rencana makan beserta seluruh item-nya (ON DELETE CASCADE).
     */
    public boolean deleteMealPlan(int mealPlanId) throws SQLException {
        if (mealPlanId <= 0) {
            throw new IllegalArgumentException("Meal Plan ID harus lebih dari 0.");
        }
        return mealPlanDAO.deleteMealPlan(mealPlanId);
    }

    private MealPlan requireMealPlan(int mealPlanId) throws SQLException {
        if (mealPlanId <= 0) {
            throw new IllegalArgumentException("Meal Plan ID harus lebih dari 0.");
        }
        MealPlan plan = mealPlanDAO.findById(mealPlanId);
        if (plan == null) {
            throw new IllegalArgumentException("Meal plan tidak ditemukan dengan ID: " + mealPlanId);
        }
        return plan;
    }

    private void validateBudget(double budgetMakanHarian) {
        if (Double.isNaN(budgetMakanHarian) || Double.isInfinite(budgetMakanHarian) || budgetMakanHarian < 0.0) {
            throw new IllegalArgumentException("Budget makan harian tidak boleh negatif, NaN, atau Infinite.");
        }
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private String formatRupiah(double amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
        nf.setMaximumFractionDigits(0);
        return "Rp " + nf.format(Math.round(amount));
    }
}
