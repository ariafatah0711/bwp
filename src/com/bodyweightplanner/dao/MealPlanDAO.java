package com.bodyweightplanner.dao;

import com.bodyweightplanner.model.MealPlan;
import com.bodyweightplanner.model.MealPlanItem;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Kontrak DAO untuk operasi CRUD tabel {@code meal_plans} dan {@code meal_plan_items}.
 */
public interface MealPlanDAO {

    /**
     * Menyimpan header rencana makan baru ke tabel {@code meal_plans}
     * dan mengisi ID hasil auto-generate ke objek {@link MealPlan}.
     */
    MealPlan createMealPlan(MealPlan mealPlan) throws SQLException;

    /**
     * Mencari rencana makan berdasarkan ID. Mengembalikan {@code null} jika tidak ditemukan.
     */
    MealPlan findById(int id) throws SQLException;

    /**
     * Mengambil rencana makan milik user pada tanggal tertentu.
     * Mengembalikan {@code null} jika belum ada.
     */
    MealPlan findByUserAndDate(int userId, LocalDate tanggal) throws SQLException;

    /**
     * Mengambil seluruh rencana makan milik user, diurutkan dari tanggal terbaru.
     */
    List<MealPlan> findByUserId(int userId) throws SQLException;

    /**
     * Memperbarui {@code total_kalori} dan {@code total_biaya} pada header rencana makan.
     */
    boolean updateTotals(int mealPlanId, double totalKalori, double totalBiaya) throws SQLException;

    /**
     * Menghapus header rencana makan berdasarkan ID (item terkait ikut terhapus via ON DELETE CASCADE).
     */
    boolean deleteMealPlan(int mealPlanId) throws SQLException;

    /**
     * Menambahkan item makanan baru ke tabel {@code meal_plan_items}
     * dan mengisi ID hasil auto-generate ke objek {@link MealPlanItem}.
     */
    MealPlanItem addItem(MealPlanItem item) throws SQLException;

    /**
     * Memperbarui {@code waktu_makan} dan/atau {@code jumlah_porsi} item rencana makan.
     */
    boolean updateItem(MealPlanItem item) throws SQLException;

    /**
     * Menghapus satu item makanan berdasarkan ID item.
     */
    boolean removeItem(int itemId) throws SQLException;

    /**
     * Mengambil seluruh item makanan yang tergabung pada satu rencana makan.
     */
    List<MealPlanItem> findItemsByMealPlanId(int mealPlanId) throws SQLException;

    /**
     * Menghitung total kalori dan total biaya dari database menggunakan SQL JOIN
     * antara {@code meal_plan_items} dan {@code foods}.
     *
     * @return array sepanjang 2: indeks {@code [0]} = total kalori, indeks {@code [1]} = total biaya
     */
    double[] calculateTotalsFromDatabase(int mealPlanId) throws SQLException;
}
