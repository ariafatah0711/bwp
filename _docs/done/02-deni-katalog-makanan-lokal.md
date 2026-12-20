# [02] Modul Katalog Makanan Lokal

- **PIC / Assignee:** Deni (Anggota 2)
- **Status:** Todo
- **Tabel Pegangan:** `foods`

## Deskripsi
Mengelola master data katalog makanan lokal (seperti nasi, telur, tempe, dada ayam) beserta informasi `harga_estimasi`, `kalori`, `protein`, `karbo`, `lemak`, dan `satuan_porsi` untuk dipilih pada menu rencana makan harian.

## Checklist Tugas (Fase 2–5)

### Fase 2 — Model
- [✓] Buat `Food.java` di `src/com/bodyweightplanner/model/Food.java`
- [✓] Lengkapi atribut `private`, constructor, getter/setter, dan validasi dasar (harga dan nilai nutrisi tidak bernilai negatif)

### Fase 3 — DAO
- [✓] Buat interface `FoodDAO.java` di `src/com/bodyweightplanner/dao/FoodDAO.java` (`insert`, `getById`, `getAll`, `update`, `delete`)
- [✓] Buat implementasi `FoodDAOImpl.java` di `src/com/bodyweightplanner/dao/impl/FoodDAOImpl.java` menggunakan `DatabaseConnection`

### Fase 4 — Integrasi & Uji Coba
- [✓] Pastikan katalog makanan tampil dan bisa dipilih di `MainApp` (Step 2 GUI)
- [✓] Tangani error Foreign Key dengan aman jika makanan yang masih dipakai di `meal_plan_items` dicoba untuk dihapus

### Fase 5 — Dokumentasi & Presentasi
- [✓] Siapkan penjelasan alur kode modul Katalog Makanan Lokal untuk demo/presentasi
- [✓] Pindahkan file tiket ini ke `_docs/done/` setelah semua checklist selesai

## File Terkait
- `src/com/bodyweightplanner/model/Food.java`
- `src/com/bodyweightplanner/dao/FoodDAO.java`
- `src/com/bodyweightplanner/dao/impl/FoodDAOImpl.java`
