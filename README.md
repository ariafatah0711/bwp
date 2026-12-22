# Bodyweight Planner

Aplikasi desktop **Java Swing + PostgreSQL (JDBC)** untuk manajemen kebugaran dan nutrisi harian bagi masyarakat umum maupun mahasiswa. Pengguna dapat menetapkan tujuan (**Bulking**, **Cutting**, atau **Maintain**), mengatur batas **budget makan harian**, menyusun rencana makan dari katalog makanan lokal, mengatur jadwal **workout mingguan**, serta memantau laporan terpadu berbasis **SQL JOIN**.

---

## Anggota Kelompok & Pembagian Modul

| Anggota | Peran / Modul | Tanggung Jawab Utama |
| :--- | :--- | :--- |
| **Rafan Asfa** | Modul User & Kalkulator Kalori | `User`, `GoalType`, `UserDAO`, `UserDAOImpl`, `UserService` (BMR/TDEE) |
| **Deni** | Modul Katalog Makanan Lokal | `Food`, `FoodDAO`, `FoodDAOImpl` |
| **Andrean** | Modul Rencana Makan & Budget | `MealPlan`, `MealPlanItem`, `MealPlanDAO`, `MealPlanDAOImpl`, `NutritionService` |
| **Haidar** | Modul Katalog & Jadwal Workout | `Workout`, `WorkoutSchedule`, `WorkoutDAO`, `WorkoutDAOImpl`, `WorkoutScheduleDAO`, `WorkoutScheduleDAOImpl`, `WorkoutService` |
| **Aria Fatah** | Database, Koneksi, OOP Hierarchy & UI Utama | ERD, `schema.sql`, `docker-compose.yml`, `DatabaseConnection`, `KoneksiDB`, `BaseEntity`/`CatalogItem`, `ReportService`, `MainApp` |

---

## Arsitektur OOP & Pemenuhan Ketentuan PBO

- **Encapsulation:** Seluruh atribut model bersifat `private` dengan getter/setter dan validasi.
- **Abstract Class & Inheritance:**
  - `BaseEntity` *(abstract)* → `User`, `MealPlan`, `MealPlanItem`, `WorkoutSchedule`, `CatalogItem`.
  - `CatalogItem` *(abstract, turunan `BaseEntity`)* → `Food` (`"Kalori Masuk"`), `Workout` (`"Kalori Terbakar"`).
- **Interface & Polymorphism:** Seluruh DAO berbasis interface (`UserDAO`, `FoodDAO`, `MealPlanDAO`, `WorkoutDAO`, `WorkoutScheduleDAO`) dan dipanggil polimorfik di `MainApp` & Service, serta override `getRingkasan()` / `getTipeKalori()`.
- **JDBC & PreparedStatement:** `KoneksiDB` (`com.bodyweightplanner.util`) dan `DatabaseConnection` (`com.bodyweightplanner.config`), seluruh query memakai `PreparedStatement` dan `try-with-resources`.
- **Java Swing Desktop:** 7 halaman terintegrasi (`Dashboard`, CRUD `Users`, CRUD `Foods`, `Rencana Makan & Budget`, CRUD `Workouts`, CRUD `Jadwal Workout`, dan `Laporan SQL JOIN` 3–4 tabel dengan pencarian/filter).

---

## Struktur Folder

```text
pbo_project_uas/
├── _docs/
│   ├── PRD.md                  # Product Requirements Document & rancangan database
│   ├── diagrams/               # Diagram ERD (& Class Diagram UML)
│   ├── tickets/                # Tiket tugas aktif
│   └── done/                   # Arsip tiket yang telah selesai
├── database/
│   └── schema.sql              # DDL 6 tabel + seed data (>=5 baris per tabel)
├── lib/
│   ├── flatlaf-3.8.jar         # Look & Feel modern open-source (FlatLaf)
│   ├── postgresql-42.7.14.jar  # Driver JDBC PostgreSQL
│   └── README.md
├── src/com/bodyweightplanner/
│   ├── config/                 # DatabaseConnection (Singleton JDBC)
│   ├── dao/                    # Interface DAO
│   │   └── impl/               # Implementasi DAO (PostgreSQL JDBC)
│   ├── model/                  # BaseEntity, CatalogItem, User, Food, MealPlan, MealPlanItem, Workout, WorkoutSchedule
│   ├── service/                # business logic dan aturan aplikasi: UserService, NutritionService, WorkoutService, ReportService
│   ├── ui/                     # MainApp (GUI Java Swing 7 halaman)
│   │   ├── theme/              # AppTheme (FlatLaf setup, token warna & tipografi)
│   │   └── components/         # Komponen reusable (KpiCard, RoundedPanel, SidebarNavButton, StatusBadgeRenderer, AlertBanner, UIHelper)
│   └── util/                   # KoneksiDB (facade util JDBC)
├── docker-compose.yml          # Opsi menjalankan PostgreSQL via Docker
├── .env.example                # Template konfigurasi koneksi (.env / Docker)
├── db.properties.example       # Alternatif template konfigurasi Java Properties
├── .gitignore
└── README.md
```

---

## Cara Menjalankan Aplikasi

### Opsi A — Database PostgreSQL via Docker *(Disarankan)*
```powershell
docker compose up -d
```
Container `bwp-postgres` otomatis membuat database `bodyweight_planner` dan menjalankan `database/schema.sql` pada inisialisasi pertama.

*(Untuk reset ulang schema dari awal: `docker compose down -v; docker compose up -d`.)*

### Opsi B — PostgreSQL Lokal / Remote Server (mis. VM)
```powershell
createdb -U postgres bodyweight_planner
psql -U postgres -d bodyweight_planner -f database/schema.sql
```

### Konfigurasi Koneksi (`.env` atau `db.properties`)
Salin `.env.example` menjadi `.env` (otomatis di-ignore Git dan dipakai bersama oleh `docker-compose.yml` serta `DatabaseConnection.java`):
```properties
POSTGRES_HOST=localhost
POSTGRES_PORT=5432
POSTGRES_DB=bodyweight_planner
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres
```
*(Alternatif: tetap mendukung `db.properties` dari `db.properties.example`.)*

### Compile & Run dari Terminal (PowerShell)
```powershell
# 1. Compile semua file .java di src/ ke folder bin/ (wajib diulang jika ada perubahan kode)
javac -cp "lib/*" -d bin (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })

# 2. (Opsional) Tes koneksi PostgreSQL lewat terminal tanpa membuka GUI
java -cp "bin;lib\*" com.bodyweightplanner.util.KoneksiDB

# 3. Jalankan aplikasi desktop GUI utama (Bodyweight Planner)
java -cp "bin;lib\*" com.bodyweightplanner.ui.MainApp
```

### Menjalankan dari IntelliJ IDEA
1. Buka folder `pbo_project_uas` sebagai project di IntelliJ IDEA (SDK **JDK 21**).
2. Tandai folder `src` sebagai **Sources Root**.
3. Tambahkan seluruh `.jar` di folder `lib/` (`postgresql-42.7.14.jar` dan `flatlaf-3.8.jar`) ke **Project Structure → Modules → Dependencies**.
4. Pastikan `db.properties` sudah ada di root project dan PostgreSQL berjalan.
5. Jalankan `MainApp.main()` di `src/com/bodyweightplanner/ui/MainApp.java`.

---

## Dokumentasi & Pelacakan Tugas

- **PRD Lengkap:** [_docs/PRD.md](_docs/PRD.md)
- **ERD PostgreSQL (6 Tabel):** [_docs/diagrams/erd.md](_docs/diagrams/erd.md)
- **Tiket Aktif:** [_docs/tickets/](_docs/tickets/)
- **Tiket Selesai:** [_docs/done/](_docs/done/)
