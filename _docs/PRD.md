# Product Requirements Document (PRD) — Bodyweight Planner

## 1. Ringkasan Produk (Overview)

**Bodyweight Planner** adalah aplikasi desktop berbasis **Java GUI** dan **PostgreSQL** untuk manajemen kebugaran dan nutrisi harian bagi masyarakat umum maupun mahasiswa. Aplikasi ini membantu pengguna merencanakan pola makan lokal sesuai **budget makan harian** dan target berat badan (**Bulking**, **Cutting**, atau **Maintain**), sekaligus menyusun jadwal **workout mingguan** (tanpa alat maupun alat sederhana) beserta pencatatan progresnya.

---

## 2. Tujuan & Target Pengguna

- **Target Pengguna:** Mahasiswa dan masyarakat umum yang ingin mengatur berat badan secara terukur dengan budget harian yang realistis.
- **Tujuan Utama:**
  1. Menghitung target kalori harian otomatis berdasarkan data fisik dan tujuan kebugaran (*Bulking*, *Cutting*, *Maintain*).
  2. Menyusun rencana makan harian dari katalog makanan lokal sambil memantau total kalori dan total biaya terhadap `budget_makan_harian`.
  3. Menyusun jadwal workout mingguan (Senin–Minggu) serta melacak status penyelesaian latihan.
  4. Menyajikan ringkasan harian (sisa kuota kalori, sisa budget makan, dan daftar workout hari ini) dalam satu dashboard utama.

---

## 3. Alur Pengguna & Fitur Utama (GUI `MainApp`)

### Step 1 — Profil & Hitung Kalori
- Pengguna mendaftar atau mengisi profil fisik: nama/username, berat badan, tinggi badan, umur, jenis kelamin & tingkat aktivitas (jika diperlukan oleh rumus BMR/TDEE), `budget_makan_harian`, dan `tipe_goal` (`Bulking`, `Cutting`, atau `Maintain`).
- Sistem menghitung kebutuhan kalori harian (`target_kalori_harian`) secara otomatis menggunakan rumus **BMR/TDEE** yang disesuaikan dengan `tipe_goal`.

### Step 2 — Rencana Makan & Cek Budget
- Pengguna memilih makanan lokal dari katalog (misalnya nasi, telur, tempe, dada ayam) untuk dimasukkan ke jadwal makan (**Sarapan**, **Makan Siang**, **Makan Malam**, **Camilan**) beserta jumlah porsinya.
- Sistem menjumlahkan `total_kalori` dan `total_biaya` pada tanggal rencana makan tersebut.
- **Validasi Budget:** Jika `total_biaya` melebihi `budget_makan_harian` milik user, sistem menampilkan peringatan/validasi agar pengguna dapat menyesuaikan pilihan makanan atau porsi.

### Step 3 — Jadwal Workout Mingguan
- Pengguna menyusun jadwal latihan mingguan (**Senin–Minggu**) dari katalog gerakan workout umum (tanpa alat atau dengan alat sederhana).
- Pengguna mengatur jumlah `set`, `repetisi`, dan `durasi`, lalu dapat mencentang/memperbarui `status_selesai` (`true`/`false`) setelah latihan dikerjakan.

### Step 4 — Dashboard Ringkasan Harian
- Halaman utama menampilkan ringkasan progres pengguna pada hari tersebut:
  - Sisa kuota kalori (`target_kalori_harian - total_kalori`).
  - Sisa budget makan (`budget_makan_harian - total_biaya`).
  - Daftar workout yang harus dikerjakan dan yang sudah selesai pada hari tersebut.

---

## 4. Arsitektur & Tech Stack

- **Bahasa Pemrograman:** Java (OpenJDK 21)
- **Antarmuka Pengguna (GUI):** Java Desktop GUI (Swing / JavaFX)
- **Database:** PostgreSQL
- **Konektivitas Database:** JDBC PostgreSQL melalui kelas Singleton `DatabaseConnection`
- **Arsitektur Berlapis (*Layered Architecture*):**
  - `config` — konfigurasi & koneksi database (`DatabaseConnection`).
  - `model` — kelas entitas POJO (`User`, `Food`, `MealPlan`, `MealPlanItem`, `Workout`, `WorkoutSchedule`).
  - `dao` & `dao.impl` — antarmuka dan implementasi CRUD berbasis JDBC.
  - `service` — logika bisnis PBO (`NutritionService`, `WorkoutService`, kalkulator BMR/TDEE).
  - `ui` — antarmuka grafis utama (`MainApp` dan panel/komponen pendukung).
  - `util` — utilitas bantuan (validasi input, formatting angka/tanggal).

---

## 5. Rancangan Database (6 Tabel PostgreSQL)

### Diagram Relasi (ERD)

```mermaid
erDiagram
    users ||--o{ meal_plans : "memiliki"
    users ||--o{ workout_schedules : "memiliki"
    meal_plans ||--o{ meal_plan_items : "berisi"
    foods ||--o{ meal_plan_items : "dipilih_di"
    workouts ||--o{ workout_schedules : "dijadwalkan_di"

    users {
        SERIAL id PK
        VARCHAR nama
        DOUBLE berat_badan
        DOUBLE tinggi_badan
        INT umur
        VARCHAR jenis_kelamin
        VARCHAR tingkat_aktivitas
        NUMERIC budget_makan_harian
        VARCHAR tipe_goal
        DOUBLE target_kalori_harian
        TIMESTAMP created_at
    }

    foods {
        SERIAL id PK
        VARCHAR nama_makanan
        NUMERIC harga_estimasi
        DOUBLE kalori
        DOUBLE protein
        DOUBLE karbo
        DOUBLE lemak
        VARCHAR satuan_porsi
    }

    meal_plans {
        SERIAL id PK
        INT user_id FK
        DATE tanggal
        DOUBLE total_kalori
        NUMERIC total_biaya
    }

    meal_plan_items {
        SERIAL id PK
        INT meal_plan_id FK
        INT food_id FK
        VARCHAR waktu_makan
        DOUBLE jumlah_porsi
    }

    workouts {
        SERIAL id PK
        VARCHAR nama_gerakan
        VARCHAR kategori
        VARCHAR tingkat_kesulitan
        VARCHAR alat_dibutuhkan
        DOUBLE kalori_terbakar
    }

    workout_schedules {
        SERIAL id PK
        INT user_id FK
        INT workout_id FK
        VARCHAR hari
        INT jumlah_set
        INT repetisi
        INT durasi_menit
        BOOLEAN status_selesai
    }
```

### Detail Tabel & Tipe Data PostgreSQL

1. **`users`**
   - `id` (`SERIAL`, Primary Key)
   - `nama` (`VARCHAR(100)`, NOT NULL)
   - `berat_badan` (`DOUBLE PRECISION`, NOT NULL) — dalam kg
   - `tinggi_badan` (`DOUBLE PRECISION`, NOT NULL) — dalam cm
   - `umur` (`INTEGER`, NOT NULL)
   - `jenis_kelamin` (`VARCHAR(10)`, NOT NULL, DEFAULT `'L'`) — `'L'` atau `'P'` untuk rumus BMR
   - `tingkat_aktivitas` (`VARCHAR(30)`, NOT NULL, DEFAULT `'Sedang'`) — `'Sedentari'`, `'Ringan'`, `'Sedang'`, `'Berat'`, `'Sangat Berat'`
   - `budget_makan_harian` (`NUMERIC(12,2)`, NOT NULL) — dalam Rupiah
   - `tipe_goal` (`VARCHAR(20)`, NOT NULL) — `'Bulking'`, `'Cutting'`, `'Maintain'`
   - `target_kalori_harian` (`DOUBLE PRECISION`, NOT NULL)
   - `created_at` (`TIMESTAMP`, DEFAULT `CURRENT_TIMESTAMP`)

2. **`foods`** (Master Data Makanan Lokal)
   - `id` (`SERIAL`, Primary Key)
   - `nama_makanan` (`VARCHAR(100)`, NOT NULL)
   - `harga_estimasi` (`NUMERIC(12,2)`, NOT NULL)
   - `kalori` (`DOUBLE PRECISION`, NOT NULL)
   - `protein` (`DOUBLE PRECISION`, NOT NULL)
   - `karbo` (`DOUBLE PRECISION`, NOT NULL)
   - `lemak` (`DOUBLE PRECISION`, NOT NULL)
   - `satuan_porsi` (`VARCHAR(50)`, DEFAULT `'1 porsi'`)

3. **`meal_plans`** (Header Rencana Makan Harian)
   - `id` (`SERIAL`, Primary Key)
   - `user_id` (`INTEGER`, FK -> `users(id)`)
   - `tanggal` (`DATE`, NOT NULL, DEFAULT `CURRENT_DATE`)
   - `total_kalori` (`DOUBLE PRECISION`, DEFAULT `0`)
   - `total_biaya` (`NUMERIC(12,2)`, DEFAULT `0`)
   - Constraint: `UNIQUE (user_id, tanggal)`

4. **`meal_plan_items`** (Detail Item Makanan per Waktu Makan)
   - `id` (`SERIAL`, Primary Key)
   - `meal_plan_id` (`INTEGER`, FK -> `meal_plans(id)`)
   - `food_id` (`INTEGER`, FK -> `foods(id)`)
   - `waktu_makan` (`VARCHAR(30)`, NOT NULL) — `'Sarapan'`, `'Makan Siang'`, `'Makan Malam'`, `'Camilan'`
   - `jumlah_porsi` (`DOUBLE PRECISION`, NOT NULL, DEFAULT `1`)

5. **`workouts`** (Master Data Gerakan Workout)
   - `id` (`SERIAL`, Primary Key)
   - `nama_gerakan` (`VARCHAR(100)`, NOT NULL)
   - `kategori` (`VARCHAR(50)`, NOT NULL)
   - `tingkat_kesulitan` (`VARCHAR(30)`, NOT NULL) — `'Pemula'`, `'Menengah'`, `'Lanjutan'`
   - `alat_dibutuhkan` (`VARCHAR(100)`, DEFAULT `'Tanpa Alat'`)
   - `kalori_terbakar` (`DOUBLE PRECISION`, NOT NULL)

6. **`workout_schedules`** (Jadwal Latihan Mingguan per User)
   - `id` (`SERIAL`, Primary Key)
   - `user_id` (`INTEGER`, FK -> `users(id)`)
   - `workout_id` (`INTEGER`, FK -> `workouts(id)`)
   - `hari` (`VARCHAR(20)`, NOT NULL) — `'Senin'` s.d. `'Minggu'`
   - `jumlah_set` (`INTEGER`, NOT NULL, DEFAULT `3`)
   - `repetisi` (`INTEGER`, NOT NULL, DEFAULT `10`, `CHECK (repetisi >= 0)`) — boleh `0` untuk gerakan berbasis durasi seperti Plank
   - `durasi_menit` (`INTEGER`, NOT NULL, DEFAULT `15`)
   - `status_selesai` (`BOOLEAN`, NOT NULL, DEFAULT `FALSE`)

### Catatan Validasi & Integritas Foreign Key
- **Relasi anak milik user/header** (`meal_plans.user_id`, `meal_plan_items.meal_plan_id`, `workout_schedules.user_id`): gunakan `ON DELETE CASCADE` agar saat user atau header meal plan dihapus, data turunannya ikut bersih tanpa error FK.
- **Relasi ke master data** (`meal_plan_items.food_id`, `workout_schedules.workout_id`): gunakan `ON DELETE RESTRICT` agar makanan atau workout yang masih dipakai di rencana/jadwal tidak terhapus sembarangan (dan ditangani dengan pesan validasi di aplikasi).
- Pastikan semua nilai numerik positif (kalori, harga, berat, tinggi, porsi, set, repetisi, durasi) divalidasi dengan `CHECK` constraint dan di level Model/Service.

---

## 6. Pembagian Tim & Kepemilikan Modul

| Anggota | Peran / Modul | Kelas / Artefak Tanggung Jawab |
| :--- | :--- | :--- |
| **Rafan Asfa** (Anggota 1) | Modul User & Kalkulator Kalori | `User`, `UserDAO`, `UserDAOImpl`, rumus BMR/TDEE |
| **Deni** (Anggota 2) | Modul Katalog Makanan Lokal | `Food`, `FoodDAO`, `FoodDAOImpl` |
| **Andrean** (Anggota 3) | Modul Rencana Makan & Budget | `MealPlan`, `MealPlanItem`, `MealPlanDAO`, `NutritionService` |
| **Haidar** (Anggota 4) | Modul Katalog & Jadwal Workout | `Workout`, `WorkoutSchedule`, `WorkoutDAO`, `WorkoutScheduleDAO`, `WorkoutService` |
| **Aria Fatah** (Anggota 5) | Database, Koneksi & Integrasi UI Utama | ERD, `schema.sql`, `DatabaseConnection` (Singleton), `MainApp` |

---

## 7. Roadmap Pengembangan (Fase 1–5)

1. **Fase 1 — Inisiasi & Perancangan:**
   - Penentuan stack (Java, PostgreSQL, Desktop GUI).
   - Pembuatan ERD 6 tabel oleh Aria.
   - Pembuatan repositori GitHub dan struktur folder bersama.
2. **Fase 2 — Fondasi Database & Model:**
   - Aria merilis `database/schema.sql` (DDL + data dummy `foods` & `workouts`) dan `DatabaseConnection.java` (Singleton JDBC).
   - Rafan, Deni, Andrean, dan Haidar membuat kelas Model masing-masing (atribut `private`, constructor, getter/setter, validasi dasar).
3. **Fase 3 — DAO & Service Layer:**
   - Masing-masing anggota mengimplementasikan operasi CRUD (`insert`, `getById`, `getAll`, `update`, `delete`) pada DAO.
   - Implementasi logika bisnis pada Service: BMR/TDEE (Rafan), penjumlahan kalori & cek budget di `NutritionService` (Andrean), dan jadwal mingguan + update `status_selesai` di `WorkoutService` (Haidar).
4. **Fase 4 — Integrasi UI & Pengujian End-to-End:**
   - Aria menyusun alur menu utama di `MainApp` dengan memanggil metode DAO & Service.
   - Uji coba skenario end-to-end: Daftar User -> Pilih Makanan & Cek Budget -> Atur Jadwal Workout & Tandai Selesai -> Cek Dashboard Ringkasan.
   - Perbaikan bug (error Foreign Key, ketidaksesuaian tipe data, validasi UI).
5. **Fase 5 — Dokumentasi & Presentasi:**
   - Pembuatan Class Diagram (UML) untuk Model, DAO, Service, dan `DatabaseConnection`.
   - Pelengkapan `README.md` (daftar anggota, pembagian tugas, gambar ERD, Class Diagram, panduan menjalankan aplikasi).
   - Simulasi presentasi dan demo per modul.

---

## 8. Struktur Folder & Alur Tiket (`_docs/tickets` -> `_docs/done`)

Agar root repositori tetap rapi untuk IDE Java (IntelliJ IDEA, NetBeans, VS Code), seluruh dokumen dan pelacakan tugas diletakkan di dalam folder `_docs/`:

```text
pbo_project_uas/
├── _docs/
│   ├── PRD.md              # Dokumen spesifikasi produk ini
│   ├── diagrams/           # File gambar/sumber ERD & Class Diagram UML
│   ├── tickets/            # Tiket tugas yang masih aktif (Todo / In Progress)
│   └── done/               # Arsip tiket yang sudah selesai dikerjakan
├── database/               # Skrip schema.sql & seed data PostgreSQL
├── lib/                    # Driver JDBC PostgreSQL (.jar) jika belum memakai Maven/Gradle
├── src/
│   └── com/bodyweightplanner/
│       ├── config/         # DatabaseConnection (Singleton)
│       ├── model/          # Kelas entitas/model
│       ├── dao/            # Interface DAO
│       │   └── impl/       # Implementasi DAO (JDBC)
│       ├── service/        # Logika bisnis (BMR/TDEE, NutritionService, WorkoutService)
│       ├── ui/             # GUI utama (MainApp & panel)
│       └── util/           # Helper & validasi umum
├── .gitignore
└── README.md
```

### Cara Kerja Alur Tiket
1. Buat atau buka file tiket di `_docs/tickets/` dengan format `<nomor>-<nama>-<modul>.md` (mengacu ke `_docs/tickets/TEMPLATE.md`, contoh: `01-rafan-user-dan-kalkulator-kalori.md`).
2. Saat mengerjakan tiket, ubah status di dalam file menjadi `In Progress`.
3. Setelah semua kriteria selesai dan kode sudah di-push/verifikasi, ubah status menjadi `Done` lalu pindahkan file tiket tersebut dari `_docs/tickets/` ke `_docs/done/`.
