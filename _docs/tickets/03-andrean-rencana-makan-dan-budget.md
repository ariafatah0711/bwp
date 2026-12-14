# [03] Modul Rencana Makan & Budget

- **PIC / Assignee:** Andrean (Anggota 3)
- **Status:** Todo
- **Tabel Pegangan:** `meal_plans`, `meal_plan_items`

## Deskripsi
Mengelola header rencana makan harian per user per tanggal (`meal_plans`) dan detail makanan per waktu makan (`meal_plan_items`: Sarapan, Makan Siang, Makan Malam + jumlah porsi), serta menghitung total kalori, total biaya, dan memvalidasi apakah pengeluaran melebihi `budget_makan_harian`.

## Checklist Tugas (Fase 2–5)

### Fase 2 — Model
- [ ] Buat `MealPlan.java` di `src/com/bodyweightplanner/model/MealPlan.java`
- [ ] Buat `MealPlanItem.java` di `src/com/bodyweightplanner/model/MealPlanItem.java`
- [ ] Lengkapi atribut `private`, constructor, getter/setter, dan validasi dasar (misal `jumlahPorsi > 0`, `waktuMakan` valid)

### Fase 3 — DAO & Service (`NutritionService`)
- [ ] Buat interface `MealPlanDAO.java` di `src/com/bodyweightplanner/dao/MealPlanDAO.java` (CRUD `meal_plans` & `meal_plan_items`)
- [ ] Buat implementasi `MealPlanDAOImpl.java` di `src/com/bodyweightplanner/dao/impl/MealPlanDAOImpl.java` menggunakan `DatabaseConnection`
- [ ] Buat `NutritionService.java` di `src/com/bodyweightplanner/service/NutritionService.java` untuk:
  - Menjumlahkan `total_kalori` dan `total_biaya` dari item makanan
  - Mengecek apakah `total_biaya` melebihi `budget_makan_harian` user (peringatan/validasi)
  - Menghitung sisa kuota kalori dan sisa budget harian untuk Dashboard

### Fase 4 — Integrasi & Uji Coba
- [ ] Integrasikan layanan rencana makan & validasi budget ke `MainApp` (Step 2 & Step 4 Dashboard)
- [ ] Uji skenario tambah makanan ke Sarapan/Siang/Malam dan cek peringatan saat budget terlampaui

### Fase 5 — Dokumentasi & Presentasi
- [ ] Siapkan penjelasan alur kode `MealPlanDAO` & `NutritionService` untuk demo/presentasi
- [ ] Pindahkan file tiket ini ke `_docs/done/` setelah semua checklist selesai

## File Terkait
- `src/com/bodyweightplanner/model/MealPlan.java`
- `src/com/bodyweightplanner/model/MealPlanItem.java`
- `src/com/bodyweightplanner/dao/MealPlanDAO.java`
- `src/com/bodyweightplanner/dao/impl/MealPlanDAOImpl.java`
- `src/com/bodyweightplanner/service/NutritionService.java`
