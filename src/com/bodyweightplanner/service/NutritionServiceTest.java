package com.bodyweightplanner.service;

import com.bodyweightplanner.config.DatabaseConnection;
import com.bodyweightplanner.dao.MealPlanDAO;
import com.bodyweightplanner.dao.impl.MealPlanDAOImpl;
import com.bodyweightplanner.model.MealPlan;
import com.bodyweightplanner.model.MealPlanItem;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Kelas pengujian mandiri untuk {@link NutritionService} dan {@link MealPlanDAOImpl}
 * langsung ke PostgreSQL menggunakan data dummy ({@code user_id = 1}, {@code food_id = 1, 2, 3})
 * pada tanggal tes khusus {@code 2099-12-31}.
 */
public class NutritionServiceTest {

    private static final int TEST_USER_ID = 1;
    private static final LocalDate TEST_DATE = LocalDate.of(2099, 12, 31);

    public static void main(String[] args) {
        MealPlanDAO mealPlanDAO = new MealPlanDAOImpl();
        NutritionService nutritionService = new NutritionService(mealPlanDAO);

        Integer createdMealPlanId = null;

        System.out.println("==========================================================");
        System.out.println("  UJI INTEGRASI NUTRITION SERVICE & MEAL PLAN DAO");
        System.out.println("==========================================================");

        try {
            // Bersihkan sisa data tes jika sebelumnya sempat gagal sebelum cleanup
            MealPlan leftover = mealPlanDAO.findByUserAndDate(TEST_USER_ID, TEST_DATE);
            if (leftover != null) {
                mealPlanDAO.deleteMealPlan(leftover.getId());
            }

            // 1. Buat rencana makan harian (getOrCreateMealPlan)
            System.out.println("\n[1] Uji getOrCreateMealPlan (user_id=" + TEST_USER_ID + ", tanggal=" + TEST_DATE + ")");
            MealPlan plan = nutritionService.getOrCreateMealPlan(TEST_USER_ID, TEST_DATE);
            createdMealPlanId = plan.getId();
            System.out.println("    Hasil buat baru : " + plan);

            MealPlan samePlan = nutritionService.getOrCreateMealPlan(TEST_USER_ID, TEST_DATE);
            System.out.println("    Panggil ulang   : id=" + samePlan.getId()
                    + (samePlan.getId() == plan.getId() ? " [PASS - Idempotent]" : " [FAIL - ID berbeda]"));

            // 2. Tambah minimal 2 item makanan (termasuk porsi desimal 1.5)
            //    Seed schema.sql: food_id=1 (Nasi Putih: 175 kkal, Rp 4.000),
            //                     food_id=2 (Telur Ayam Rebus: 78 kkal, Rp 3.000),
            //                     food_id=3 (Tempe Goreng: 118 kkal, Rp 2.500)
            System.out.println("\n[2] Uji addFoodToMealPlan (porsi desimal & sinkronisasi total)");
            plan = nutritionService.addFoodToMealPlan(createdMealPlanId, 1, MealPlanItem.WAKTU_SARAPAN, 1.5);
            System.out.println("    Setelah tambah food_id=1 (Sarapan, 1.5 porsi)     -> " + plan);

            plan = nutritionService.addFoodToMealPlan(createdMealPlanId, 2, MealPlanItem.WAKTU_MAKAN_SIANG, 2.0);
            System.out.println("    Setelah tambah food_id=2 (Makan Siang, 2.0 porsi) -> " + plan);

            plan = nutritionService.addFoodToMealPlan(createdMealPlanId, 3, MealPlanItem.WAKTU_MAKAN_MALAM, 1.0);
            System.out.println("    Setelah tambah food_id=3 (Makan Malam, 1.0 porsi) -> " + plan);

            List<MealPlanItem> items = nutritionService.getItemsByMealPlan(createdMealPlanId);
            System.out.println("    Jumlah item tersimpan: " + items.size());
            for (MealPlanItem item : items) {
                System.out.println("      - " + item);
            }

            double totalKaloriSebelumHapus = plan.getTotalKalori();
            double totalBiayaSebelumHapus = plan.getTotalBiaya();
            System.out.printf("    Total otomatis dari DB -> Kalori: %.2f kkal | Biaya: Rp %.2f%n",
                    totalKaloriSebelumHapus, totalBiayaSebelumHapus);

            // 3. Uji budget ketat (over budget) dan budget longgar (aman)
            double targetKalori = 2780.0;
            double budgetKetat = 10000.0;
            double budgetLonggar = 35000.0;

            System.out.println("\n[3A] Skenario Budget Ketat (budget=Rp 10.000, targetKalori=2780 kkal)");
            boolean overKetat = nutritionService.isOverBudget(createdMealPlanId, budgetKetat);
            String msgKetat = nutritionService.getBudgetWarningMessage(createdMealPlanId, budgetKetat);
            double sisaBudgetKetat = nutritionService.getSisaBudget(createdMealPlanId, budgetKetat);
            double sisaKalori = nutritionService.getSisaKalori(createdMealPlanId, targetKalori);
            System.out.println("    isOverBudget : " + overKetat + (overKetat ? " [PASS]" : " [FAIL]"));
            System.out.println("    Pesan        : " + msgKetat);
            System.out.printf("    Sisa Budget  : Rp %.2f%n", sisaBudgetKetat);
            System.out.printf("    Sisa Kalori  : %.2f kkal%n", sisaKalori);

            System.out.println("\n[3B] Skenario Budget Longgar (budget=Rp 35.000, targetKalori=2780 kkal)");
            boolean overLonggar = nutritionService.isOverBudget(createdMealPlanId, budgetLonggar);
            String msgLonggar = nutritionService.getBudgetWarningMessage(createdMealPlanId, budgetLonggar);
            double sisaBudgetLonggar = nutritionService.getSisaBudget(createdMealPlanId, budgetLonggar);
            System.out.println("    isOverBudget : " + overLonggar + (!overLonggar ? " [PASS]" : " [FAIL]"));
            System.out.println("    Pesan        : " + msgLonggar);
            System.out.printf("    Sisa Budget  : Rp %.2f%n", sisaBudgetLonggar);
            System.out.printf("    Sisa Kalori  : %.2f kkal%n", sisaKalori);

            // 4. Uji hapus 1 item (removeFoodFromMealPlan) dan pastikan total berkurang otomatis
            System.out.println("\n[4] Uji removeFoodFromMealPlan (hapus item pertama)");
            MealPlanItem itemToRemove = items.get(0);
            MealPlan planAfterRemove = nutritionService.removeFoodFromMealPlan(
                    createdMealPlanId, itemToRemove.getId()
            );
            List<MealPlanItem> remainingItems = nutritionService.getItemsByMealPlan(createdMealPlanId);

            boolean kaloriBerkurang = planAfterRemove.getTotalKalori() < totalKaloriSebelumHapus;
            boolean biayaBerkurang = planAfterRemove.getTotalBiaya() < totalBiayaSebelumHapus;

            System.out.println("    Item dihapus         : " + itemToRemove);
            System.out.println("    MealPlan terbaru     : " + planAfterRemove);
            System.out.println("    Sisa item tersimpan  : " + remainingItems.size());
            System.out.println("    Total kalori turun?  : " + kaloriBerkurang
                    + (kaloriBerkurang ? " [PASS]" : " [FAIL]"));
            System.out.println("    Total biaya turun?   : " + biayaBerkurang
                    + (biayaBerkurang ? " [PASS]" : " [FAIL]"));

            System.out.println("\n[SELESAI] Seluruh skenario uji berhasil dijalankan.");
        } catch (SQLException e) {
            System.err.println("\n[ERROR SQL] Gagal menjalankan tes ke PostgreSQL: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("\n[ERROR] Terjadi kesalahan saat pengujian: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // 5. Cleanup: hapus rencana makan tanggal tes agar database tetap bersih
            System.out.println("\n[5] Cleanup data tes (tanggal " + TEST_DATE + ")...");
            if (createdMealPlanId != null) {
                try {
                    boolean deleted = nutritionService.deleteMealPlan(createdMealPlanId);
                    System.out.println("    Hapus meal_plan id=" + createdMealPlanId
                            + " -> " + (deleted ? "Berhasil dibersihkan." : "Data sudah tidak ada."));
                } catch (SQLException e) {
                    System.err.println("    Gagal cleanup meal_plan id=" + createdMealPlanId + ": " + e.getMessage());
                }
            }
            DatabaseConnection.getInstance().closeConnection();
        }
    }
}
