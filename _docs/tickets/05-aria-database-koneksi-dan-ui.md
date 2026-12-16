# [05] Setup Database, Koneksi Singleton & Integrasi UI Utama (`MainApp`)

- **PIC / Assignee:** Aria Fatah (Anggota 5)
- **Status:** In Progress
- **Tabel Pegangan:** Seluruh 6 Tabel (`users`, `foods`, `meal_plans`, `meal_plan_items`, `workouts`, `workout_schedules`)

## Deskripsi
Menyiapkan fondasi proyek dan database PostgreSQL (ERD, `schema.sql`, `DatabaseConnection` Singleton) agar seluruh anggota tim dapat bekerja dengan koneksi dan skema yang identik, lalu mengintegrasikan seluruh modul DAO & Service ke dalam GUI `MainApp` (Step 1–4).

## Checklist Tugas (Fase 1–5)

### Fase 1 — ERD & Setup Repo
- [x] Buat struktur folder repositori (`_docs/`, `database/`, `lib/`, `src/com/bodyweightplanner/`)
- [x] Susun dokumen PRD (`_docs/PRD.md`) dan tiket masing-masing anggota
- [x] Finalisasi diagram ERD (6 tabel PostgreSQL) dan simpan di `_docs/diagrams/` (`_docs/diagrams/erd.md`)
- [x] Inisialisasi Git & push struktur awal ke GitHub

### Fase 2 — `schema.sql` & `DatabaseConnection`
- [x] Buat `database/schema.sql` (6 `CREATE TABLE` + `INSERT` data dummy `foods`, `workouts`, dan sample data)
- [ ] Uji eksekusi `schema.sql` di PostgreSQL lokal
- [x] Buat `DatabaseConnection.java` (Singleton JDBC PostgreSQL) di `src/com/bodyweightplanner/config/DatabaseConnection.java`

### Fase 4 — Integrasi UI Utama (`MainApp`) & Uji End-to-End
- [x] Bangun prototipe awal `MainApp.java` di `src/com/bodyweightplanner/ui/MainApp.java` mencakup alur Step 1–4
- [ ] Hubungkan `MainApp.java` dengan kelas Model, DAO, & Service milik Rafan, Deni, Andrean, dan Haidar
- [ ] Lakukan uji coba End-to-End bersama seluruh tim dan perbaiki bug (FK, tipe data, validasi UI)

### Fase 5 — Dokumentasi Akhir
- [ ] Tambahkan Class Diagram (UML) di `_docs/diagrams/` dan lengkapi `README.md` (anggota, ERD, Class Diagram, cara menjalankan)
- [ ] Pindahkan file tiket ini ke `_docs/done/` setelah semua checklist selesai

## File Terkait
- `_docs/PRD.md`
- `_docs/diagrams/`
- `database/schema.sql`
- `src/com/bodyweightplanner/config/DatabaseConnection.java`
- `src/com/bodyweightplanner/ui/MainApp.java`
- `README.md`
