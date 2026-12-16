# Bodyweight Planner

Aplikasi desktop **Java GUI + PostgreSQL** untuk manajemen kebugaran dan nutrisi harian bagi masyarakat umum maupun mahasiswa. Pengguna dapat menetapkan tujuan (**Bulking**, **Cutting**, atau **Maintain**), mengatur batas **budget makan harian**, menyusun rencana makan dari katalog makanan lokal, serta mengatur jadwal **workout mingguan** beserta pencatatan progresnya.

---

## Anggota Kelompok & Pembagian Modul

| Anggota | Peran / Modul | Tanggung Jawab Utama |
| :--- | :--- | :--- |
| **Rafan Asfa** | Modul User & Kalkulator Kalori | `User`, `UserDAO`, `UserDAOImpl`, rumus BMR/TDEE |
| **Deni** | Modul Katalog Makanan Lokal | `Food`, `FoodDAO`, `FoodDAOImpl` |
| **Andrean** | Modul Rencana Makan & Budget | `MealPlan`, `MealPlanItem`, `MealPlanDAO`, `NutritionService` |
| **Haidar** | Modul Katalog & Jadwal Workout | `Workout`, `WorkoutSchedule`, `WorkoutDAO`, `WorkoutScheduleDAO`, `WorkoutService` |
| **Aria Fatah** | Database, Koneksi & UI Utama | ERD, `schema.sql`, `DatabaseConnection` (Singleton), `MainApp` |

---

## Struktur Folder

```text
pbo_project_uas/
├── _docs/
│   ├── PRD.md              # Product Requirements Document & rancangan database
│   ├── diagrams/           # Diagram ERD & Class Diagram UML
│   ├── tickets/            # Tiket tugas aktif (Fase 1–5)
│   └── done/               # Arsip tiket yang telah selesai
├── database/               # Skrip schema.sql & seed data PostgreSQL
├── lib/                    # Driver JDBC PostgreSQL (.jar)
├── src/
│   └── com/bodyweightplanner/
│       ├── config/         # DatabaseConnection (Singleton JDBC)
│       ├── model/          # Kelas entitas/model (POJO)
│       ├── dao/            # Interface DAO
│       │   └── impl/       # Implementasi DAO (PostgreSQL JDBC)
│       ├── service/        # Logika bisnis PBO (NutritionService, WorkoutService, dll.)
│       ├── ui/             # GUI Utama (MainApp & panel pendukung)
│       └── util/           # Helper validasi & formatting
├── .gitignore
└── README.md
```

---

## Dokumentasi & Pelacakan Tugas

- **PRD Lengkap & Spesifikasi Database:** [_docs/PRD.md](_docs/PRD.md)
- **Daftar Tiket Aktif:** [_docs/tickets/](_docs/tickets/)
- **Arsip Tiket Selesai:** [_docs/done/](_docs/done/)

---

## Diagram Sistem

- **ERD (PostgreSQL - 6 Tabel):** [_docs/diagrams/erd.md](_docs/diagrams/erd.md)
- **Class Diagram (UML):** *(akan ditambahkan di `_docs/diagrams/` pada Fase 5)*

---

## Cara Menjalankan Aplikasi

1. Pastikan **Java (JDK 21)** dan **PostgreSQL** sudah terpasang dan layanan PostgreSQL sedang berjalan.
2. Letakkan driver **PostgreSQL JDBC (`.jar`)** di folder `lib/` (lihat [lib/README.md](lib/README.md)).
3. Buat database dan jalankan skrip skema + data awal:
   ```powershell
   createdb -U postgres bodyweight_planner
   psql -U postgres -d bodyweight_planner -f database/schema.sql
   ```
4. Salin `db.properties.example` menjadi `db.properties` lalu sesuaikan `db.url`, `db.user`, dan `db.password` lokal Anda.
5. Compile dan uji koneksi atau jalankan prototipe GUI `MainApp`:
   ```powershell
   javac -d bin src\com\bodyweightplanner\config\DatabaseConnection.java src\com\bodyweightplanner\ui\MainApp.java
   java -cp "bin;lib\*" com.bodyweightplanner.config.DatabaseConnection
   java -cp "bin;lib\*" com.bodyweightplanner.ui.MainApp
   ```
