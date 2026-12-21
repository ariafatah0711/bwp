# [01] Modul User & Kalkulator Kalori

- **PIC / Assignee:** Rafan Asfa (Anggota 1)
- **Status:** Todo
- **Tabel Pegangan:** `users`

## Deskripsi
Mengelola data profil pengguna (berat badan, tinggi badan, umur, jenis kelamin, `budget_makan_harian`, `tipe_goal`: Bulking/Cutting/Maintain) serta menghitung `target_kalori_harian` secara otomatis menggunakan rumus BMR/TDEE saat pengguna mendaftar atau memperbarui profil.

## Checklist Tugas (Fase 2–5)

### Fase 2 — Model
- [ ] Buat `User.java` di `src/com/bodyweightplanner/model/User.java`
- [ ] Lengkapi atribut `private`, constructor, getter/setter, dan validasi dasar (misal berat, tinggi, umur, budget > 0, `tipeGoal` valid)

### Fase 3 — DAO & Service (Logika BMR/TDEE)
- [ ] Buat interface `UserDAO.java` di `src/com/bodyweightplanner/dao/UserDAO.java` (`insert`, `getById`, `getAll`, `update`, `delete`)
- [ ] Buat implementasi `UserDAOImpl.java` di `src/com/bodyweightplanner/dao/impl/UserDAOImpl.java` menggunakan `DatabaseConnection`
- [ ] Tulis logika perhitungan **BMR/TDEE** untuk menentukan `target_kalori_harian` otomatis sesuai `tipe_goal` (`Bulking`, `Cutting`, `Maintain`)

### Fase 4 — Integrasi & Uji Coba
- [ ] Pastikan metode pendaftaran & ambil profil user siap dipanggil oleh `MainApp` (Step 1 GUI)
- [ ] Uji skenario daftar user baru & cek hasil kalkulasi kalori sesuai target goal

### Fase 5 — Dokumentasi & Presentasi
- [ ] Siapkan penjelasan alur kode modul User & BMR/TDEE untuk demo/presentasi
- [ ] Pindahkan file tiket ini ke `_docs/done/` setelah semua checklist selesai

## File Terkait
- `src/com/bodyweightplanner/model/User.java`
- `src/com/bodyweightplanner/dao/UserDAO.java`
- `src/com/bodyweightplanner/dao/impl/UserDAOImpl.java`
- `src/com/bodyweightplanner/service/` *(jika kalkulator BMR/TDEE dipisah ke Service)*
