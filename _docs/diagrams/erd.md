# Entity Relationship Diagram (ERD) — Bodyweight Planner

Dokumen ini mendefinisikan struktur relasi 6 tabel PostgreSQL untuk aplikasi **Bodyweight Planner**.

---

## 1. Diagram ERD (Mermaid)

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

---

## 2. Spesifikasi Kolom PostgreSQL per Tabel

### 2.1 Tabel `users` (PIC: Rafan Asfa)
Menyimpan data profil fisik pengguna, batas budget makan harian, tipe goal, dan target kalori harian hasil perhitungan BMR/TDEE.

| Kolom | Tipe PostgreSQL | Constraint / Default | Keterangan |
| :--- | :--- | :--- | :--- |
| `id` | `SERIAL` | `PRIMARY KEY` | ID unik user |
| `nama` | `VARCHAR(100)` | `NOT NULL` | Nama pengguna |
| `berat_badan` | `DOUBLE PRECISION` | `NOT NULL, CHECK (berat_badan > 0)` | Berat badan (kg) |
| `tinggi_badan` | `DOUBLE PRECISION` | `NOT NULL, CHECK (tinggi_badan > 0)` | Tinggi badan (cm) |
| `umur` | `INTEGER` | `NOT NULL, CHECK (umur > 0)` | Umur (tahun) |
| `jenis_kelamin` | `VARCHAR(10)` | `NOT NULL DEFAULT 'L', CHECK (jenis_kelamin IN ('L', 'P'))` | Untuk rumus BMR (`L` / `P`) |
| `tingkat_aktivitas` | `VARCHAR(30)` | `NOT NULL DEFAULT 'Sedang'` | Faktor pengali TDEE (`Sedentari`, `Ringan`, `Sedang`, `Berat`, `Sangat Berat`) |
| `budget_makan_harian` | `NUMERIC(12, 2)` | `NOT NULL, CHECK (budget_makan_harian >= 0)` | Batas budget harian (Rp) |
| `tipe_goal` | `VARCHAR(20)` | `NOT NULL, CHECK (tipe_goal IN ('Bulking', 'Cutting', 'Maintain'))` | Target kebugaran |
| `target_kalori_harian` | `DOUBLE PRECISION` | `NOT NULL, CHECK (target_kalori_harian > 0)` | Target kalori (kkal/hari) |
| `created_at` | `TIMESTAMP` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | Waktu pendaftaran |

### 2.2 Tabel `foods` (PIC: Deni)
Master data makanan lokal beserta estimasi harga dan makronutrisi per porsi.

| Kolom | Tipe PostgreSQL | Constraint / Default | Keterangan |
| :--- | :--- | :--- | :--- |
| `id` | `SERIAL` | `PRIMARY KEY` | ID unik makanan |
| `nama_makanan` | `VARCHAR(100)` | `NOT NULL` | Nama makanan lokal |
| `harga_estimasi` | `NUMERIC(12, 2)` | `NOT NULL, CHECK (harga_estimasi >= 0)` | Estimasi harga per porsi (Rp) |
| `kalori` | `DOUBLE PRECISION` | `NOT NULL, CHECK (kalori >= 0)` | Energi (kkal) |
| `protein` | `DOUBLE PRECISION` | `NOT NULL, CHECK (protein >= 0)` | Protein (gram) |
| `karbo` | `DOUBLE PRECISION` | `NOT NULL, CHECK (karbo >= 0)` | Karbohidrat (gram) |
| `lemak` | `DOUBLE PRECISION` | `NOT NULL, CHECK (lemak >= 0)` | Lemak (gram) |
| `satuan_porsi` | `VARCHAR(50)` | `NOT NULL DEFAULT '1 porsi'` | Deskripsi ukuran porsi (misal `100 gram`, `1 butir`, `1 piring`) |

### 2.3 Tabel `meal_plans` (PIC: Andrean)
Header rencana makan per user per tanggal untuk menyimpan ringkasan total kalori dan total biaya harian.

| Kolom | Tipe PostgreSQL | Constraint / Default | Keterangan |
| :--- | :--- | :--- | :--- |
| `id` | `SERIAL` | `PRIMARY KEY` | ID unik rencana makan |
| `user_id` | `INTEGER` | `NOT NULL, REFERENCES users(id) ON DELETE CASCADE` | Pemilik rencana makan |
| `tanggal` | `DATE` | `NOT NULL DEFAULT CURRENT_DATE` | Tanggal rencana makan |
| `total_kalori` | `DOUBLE PRECISION` | `NOT NULL DEFAULT 0, CHECK (total_kalori >= 0)` | Akumulasi kalori hari itu |
| `total_biaya` | `NUMERIC(12, 2)` | `NOT NULL DEFAULT 0, CHECK (total_biaya >= 0)` | Akumulasi biaya hari itu (Rp) |
| *(Constraint tabel)* | `UNIQUE (user_id, tanggal)` | — | Satu user maksimal punya 1 header per tanggal |

### 2.4 Tabel `meal_plan_items` (PIC: Andrean)
Detail item makanan yang dipilih di dalam sebuah `meal_plans` beserta waktu makan dan jumlah porsinya.

| Kolom | Tipe PostgreSQL | Constraint / Default | Keterangan |
| :--- | :--- | :--- | :--- |
| `id` | `SERIAL` | `PRIMARY KEY` | ID unik item |
| `meal_plan_id` | `INTEGER` | `NOT NULL, REFERENCES meal_plans(id) ON DELETE CASCADE` | Header rencana makan |
| `food_id` | `INTEGER` | `NOT NULL, REFERENCES foods(id) ON DELETE RESTRICT` | Makanan dari katalog |
| `waktu_makan` | `VARCHAR(30)` | `NOT NULL, CHECK (waktu_makan IN ('Sarapan', 'Makan Siang', 'Makan Malam', 'Camilan'))` | Slot makan harian |
| `jumlah_porsi` | `DOUBLE PRECISION` | `NOT NULL DEFAULT 1, CHECK (jumlah_porsi > 0)` | Pengali porsi (bisa desimal, misal `1.5`) |

### 2.5 Tabel `workouts` (PIC: Haidar)
Master data gerakan workout umum (tanpa alat maupun alat sederhana).

| Kolom | Tipe PostgreSQL | Constraint / Default | Keterangan |
| :--- | :--- | :--- | :--- |
| `id` | `SERIAL` | `PRIMARY KEY` | ID unik workout |
| `nama_gerakan` | `VARCHAR(100)` | `NOT NULL` | Nama latihan/gerakan |
| `kategori` | `VARCHAR(50)` | `NOT NULL, CHECK (UPPER(kategori) IN ('STRENGTH', 'CARDIO', 'CORE', 'FLEXIBILITY'))` | Kategori latihan (selaras `Workout.java`) |
| `tingkat_kesulitan` | `VARCHAR(30)` | `NOT NULL, CHECK (UPPER(tingkat_kesulitan) IN ('PEMULA', 'MENENGAH', 'LANJUTAN'))` | Level kesulitan |
| `alat_dibutuhkan` | `VARCHAR(100)` | `NOT NULL DEFAULT 'Tanpa Alat'` | Alat sederhana atau tanpa alat |
| `kalori_terbakar` | `DOUBLE PRECISION` | `NOT NULL, CHECK (kalori_terbakar >= 0)` | Estimasi kalori terbakar per sesi |

### 2.6 Tabel `workout_schedules` (PIC: Haidar)
Jadwal latihan mingguan per user lengkap dengan target set, repetisi, durasi, dan status penyelesaian.

| Kolom | Tipe PostgreSQL | Constraint / Default | Keterangan |
| :--- | :--- | :--- | :--- |
| `id` | `SERIAL` | `PRIMARY KEY` | ID unik jadwal |
| `user_id` | `INTEGER` | `NOT NULL, REFERENCES users(id) ON DELETE CASCADE` | Pemilik jadwal |
| `workout_id` | `INTEGER` | `NOT NULL, REFERENCES workouts(id) ON DELETE RESTRICT` | Gerakan dari katalog |
| `hari` | `VARCHAR(20)` | `NOT NULL, CHECK (hari IN ('Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat', 'Sabtu', 'Minggu'))` | Hari latihan mingguan |
| `jumlah_set` | `INTEGER` | `NOT NULL DEFAULT 3, CHECK (jumlah_set > 0)` | Jumlah set |
| `repetisi` | `INTEGER` | `NOT NULL DEFAULT 10, CHECK (repetisi >= 0)` | Jumlah repetisi (`0` jika latihan berbasis durasi seperti Plank) |
| `durasi_menit` | `INTEGER` | `NOT NULL DEFAULT 15, CHECK (durasi_menit > 0)` | Estimasi durasi latihan (menit) |
| `status_selesai` | `BOOLEAN` | `NOT NULL DEFAULT FALSE` | Status selesai dikerjakan |

---

## 3. Ringkasan Relasi & Aturan Foreign Key

1. `users (1) ──< (N) meal_plans` (`ON DELETE CASCADE`) — menghapus user otomatis membersihkan riwayat meal plan miliknya.
2. `users (1) ──< (N) workout_schedules` (`ON DELETE CASCADE`) — menghapus user otomatis membersihkan jadwal workout miliknya.
3. `meal_plans (1) ──< (N) meal_plan_items` (`ON DELETE CASCADE`) — menghapus header rencana makan otomatis menghapus item detail di dalamnya.
4. `foods (1) ──< (N) meal_plan_items` (`ON DELETE RESTRICT`) — mencegah penghapusan master makanan jika masih dipakai di rencana makan user (DAO harus menangkap `SQLException` FK dan memberi pesan ke UI).
5. `workouts (1) ──< (N) workout_schedules` (`ON DELETE RESTRICT`) — mencegah penghapusan master workout jika masih ada di jadwal user.

---

## 4. Catatan Penyesuaian Kolom untuk Tim

Hal-hal berikut ditambahkan/disesuaikan di `database/schema.sql` agar semua modul bisa langsung jalan tanpa revisi skema mendadak:

- **Untuk Rafan (`users`):** Ditambahkan `jenis_kelamin` (`'L'` / `'P'`) dan `tingkat_aktivitas` (`'Sedentari'`, `'Ringan'`, `'Sedang'`, `'Berat'`, `'Sangat Berat'`) supaya rumus BMR (Mifflin-St Jeor) & TDEE lengkap saat registrasi.
- **Untuk Deni (`foods`):** Ditambahkan `satuan_porsi` (misal `'100 gram'`, `'1 butir'`) agar nilai kalori dan harga di katalog jelas ukurannya bagi user.
- **Untuk Andrean (`meal_plans` & `meal_plan_items`):** Ditambahkan `UNIQUE (user_id, tanggal)` di `meal_plans` agar 1 user hanya memiliki 1 header per tanggal, serta opsi `'Camilan'` di `waktu_makan` selain `'Sarapan'`, `'Makan Siang'`, `'Makan Malam'`.
- **Untuk Haidar (`workouts` & `workout_schedules`):** `kategori` diselaraskan ke `'STRENGTH'`, `'CARDIO'`, `'CORE'`, `'FLEXIBILITY'`; `tingkat_kesulitan` memakai CHECK case-insensitive (`UPPER(...)`); dan `repetisi` di `workout_schedules` & `WorkoutSchedule.java` dibuat `>= 0` agar gerakan berbasis waktu seperti *Plank* bisa diisi `repetisi = 0` dengan `durasi_menit > 0`.
- **Jumlah seed data:** Seluruh 6 tabel kini memiliki **minimal 5 baris data contoh** (`users`: 5, `foods`: 13, `meal_plans`: 5, `meal_plan_items`: 21, `workouts`: 10, `workout_schedules`: 10) sesuai ketentuan `final_project_PBO.pdf`.
