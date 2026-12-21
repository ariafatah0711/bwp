# [05] Setup Database, Koneksi Singleton, Hierarki OOP & Integrasi UI Utama (`MainApp`)

- **PIC / Assignee:** Aria Fatah (Anggota 5)
- **Status:** Done *(kode & integrasi selesai; tersisa dokumentasi laporan akhir/PPT/UML)*
- **Tabel Pegangan:** Seluruh 6 Tabel (`users`, `foods`, `meal_plans`, `meal_plan_items`, `workouts`, `workout_schedules`)

## Checklist Tugas (Fase 1–5)

### Fase 1 — ERD & Setup Repo
- [x] Buat struktur folder repositori (`_docs/`, `database/`, `lib/`, `src/com/bodyweightplanner/`)
- [x] Susun dokumen PRD (`_docs/PRD.md`) dan tiket masing-masing anggota
- [x] Finalisasi diagram ERD (6 tabel PostgreSQL) di `_docs/diagrams/erd.md`
- [x] Inisialisasi Git & push struktur awal ke GitHub

### Fase 2 — `schema.sql`, Docker & Koneksi DB
- [x] Buat & perbaiki `database/schema.sql` (6 tabel, CHECK selaras model, >=5 baris data contoh per tabel)
- [x] Tambahkan opsi Docker Compose (`docker-compose.yml`) untuk PostgreSQL 16 + auto-init `schema.sql`
- [x] Buat `DatabaseConnection.java` (Singleton JDBC PostgreSQL) & `KoneksiDB.java` di package `util`
- [x] Uji eksekusi `schema.sql` dan koneksi PostgreSQL via Docker di VM `s3`

### Fase 3 & 4 — Merge Tim, OOP Hierarchy, Integrasi `MainApp` & Uji End-to-End
- [x] Merge seluruh branch anggota: `feat/deni-food`, `feat/user-kalori`, `feat/andrean-mealplan`, `feat/haidar-workout`
- [x] Perbaiki ketidaksesuaian `schema.sql` (quote `'1 butir'`, kategori/level `workouts`, `repetisi >= 0`, default password `DatabaseConnection`)
- [x] Tambahkan abstract class & inheritance (`BaseEntity`, `CatalogItem`) pada seluruh 6 kelas model
- [x] Integrasikan seluruh DAO & Service ke `MainApp.java` (7 halaman: Dashboard, CRUD Users, CRUD Foods, Rencana Makan & Budget, CRUD Workouts, CRUD Jadwal Workout, dan Laporan SQL JOIN 3–4 tabel)
- [x] Tambahkan `ReportService.java` untuk query SQL JOIN multi-tabel & filter/pencarian
- [x] Compile seluruh source Java tanpa error/warning & verifikasi end-to-end ke PostgreSQL

### Fase 5 — Luaran Akhir Kuliah (`final_project_PBO.pdf`)
- [ ] Tambahkan Class Diagram (UML) di `_docs/diagrams/`
- [ ] Susun Laporan Akhir (`Laporan_PBO_[NamaKelompok]_[Rombel].pdf/.docx` — cover STT-NF, screenshot tiap halaman, ERD, kode kunci, daftar pustaka min 5)
- [ ] Susun Slide Presentasi (maks. 10 slide) & kemas source `.zip` tanpa folder `bin`/`out`
- [ ] Kirim email ke dosen (`nasrul@nurulfikri.ac.id`) & asdos sebelum **5 Januari 2027 23.59 WIB**
