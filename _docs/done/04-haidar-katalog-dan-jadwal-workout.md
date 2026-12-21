# [04] Modul Katalog & Jadwal Workout

- **PIC / Assignee:** Haidar (Anggota 4)
- **Status:** Todo
- **Tabel Pegangan:** `workouts`, `workout_schedules`

## Deskripsi
Mengelola master katalog gerakan workout umum (tanpa alat atau alat sederhana) dan penyusunan jadwal latihan mingguan per user (Senin–Minggu), lengkap dengan pengaturan `jumlah_set`, `repetisi`, `durasi_menit`, serta pembaruan `status_selesai`.

## Checklist Tugas (Fase 2–5)

### Fase 2 — Model
- [x] Buat `Workout.java` di `../../src/com/bodyweightplanner/model/Workout.java`
- [x] Buat `WorkoutSchedule.java` di `../../src/com/bodyweightplanner/model/WorkoutSchedule.java`
- [x] Lengkapi atribut `private`, constructor, getter/setter, dan validasi dasar (`hari` Senin–Minggu, set/repetisi/durasi > 0)

### Fase 3 — DAO & Service (`WorkoutService`)
- [x] Buat interface & implementasi `WorkoutDAO.java` & `WorkoutDAOImpl.java` (`insert`, `getById`, `getAll`, `update`, `delete`)
- [x] Buat interface & implementasi `WorkoutScheduleDAO.java` & `WorkoutScheduleDAOImpl.java`
- [x] Buat `WorkoutService.java` di `../../src/com/bodyweightplanner/service/WorkoutService.java` untuk penyusunan jadwal latihan mingguan dan pembaruan `status_selesai`

### Fase 4 — Integrasi & Uji Coba
- [x] Integrasikan katalog workout & jadwal mingguan ke `MainApp` (Step 3 & Step 4 Dashboard)
- [x] Uji skenario buat jadwal Senin–Minggu dan centang/update `status_selesai`, serta tangani FK error saat hapus master workout

### Fase 5 — Dokumentasi & Presentasi
- [x] Siapkan penjelasan alur kode `WorkoutDAO`, `WorkoutScheduleDAO`, & `WorkoutService` untuk demo/presentasi
- [x] Pindahkan file tiket ini ke `` setelah semua checklist selesai

## File Terkait
- `../../src/com/bodyweightplanner/model/Workout.java`
- `../../src/com/bodyweightplanner/model/WorkoutSchedule.java`
- `../../src/com/bodyweightplanner/dao/WorkoutDAO.java`
- `../../src/com/bodyweightplanner/dao/impl/WorkoutDAOImpl.java`
- `../../src/com/bodyweightplanner/dao/WorkoutScheduleDAO.java`
- `../../src/com/bodyweightplanner/dao/impl/WorkoutScheduleDAOImpl.java`
- `../../src/com/bodyweightplanner/service/WorkoutService.java`
