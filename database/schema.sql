-- ============================================================================
-- Bodyweight Planner - PostgreSQL Database Schema & Seed Data
-- ============================================================================
-- Jalankan pada database target, misalnya:
--   createdb bodyweight_planner
--   psql -U postgres -d bodyweight_planner -f database/schema.sql
--
-- Atau otomatis lewat Docker Compose:
--   docker compose up -d
-- ============================================================================

DROP TABLE IF EXISTS workout_schedules, meal_plan_items, meal_plans, workouts, foods, users CASCADE;

-- 1. Tabel users (PIC: Rafan Asfa)
CREATE TABLE users (
    id                   SERIAL PRIMARY KEY,
    nama                 VARCHAR(100) NOT NULL,
    berat_badan          DOUBLE PRECISION NOT NULL CHECK (berat_badan > 0),
    tinggi_badan         DOUBLE PRECISION NOT NULL CHECK (tinggi_badan > 0),
    umur                 INTEGER NOT NULL CHECK (umur > 0),
    jenis_kelamin        VARCHAR(10) NOT NULL DEFAULT 'L'
                         CHECK (jenis_kelamin IN ('L', 'P')),
    tingkat_aktivitas    VARCHAR(30) NOT NULL DEFAULT 'Sedang'
                         CHECK (tingkat_aktivitas IN ('Sedentari', 'Ringan', 'Sedang', 'Berat', 'Sangat Berat')),
    budget_makan_harian  NUMERIC(12, 2) NOT NULL CHECK (budget_makan_harian >= 0),
    tipe_goal            VARCHAR(20) NOT NULL
                         CHECK (tipe_goal IN ('Bulking', 'Cutting', 'Maintain')),
    target_kalori_harian DOUBLE PRECISION NOT NULL CHECK (target_kalori_harian > 0),
    created_at           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Tabel foods (PIC: Deni)
CREATE TABLE foods (
    id             SERIAL PRIMARY KEY,
    nama_makanan   VARCHAR(100) NOT NULL,
    harga_estimasi NUMERIC(12, 2) NOT NULL CHECK (harga_estimasi >= 0),
    kalori         DOUBLE PRECISION NOT NULL CHECK (kalori >= 0),
    protein        DOUBLE PRECISION NOT NULL CHECK (protein >= 0),
    karbo          DOUBLE PRECISION NOT NULL CHECK (karbo >= 0),
    lemak          DOUBLE PRECISION NOT NULL CHECK (lemak >= 0),
    satuan_porsi   VARCHAR(50) NOT NULL DEFAULT '1 porsi'
);

-- 3. Tabel meal_plans (PIC: Andrean)
CREATE TABLE meal_plans (
    id           SERIAL PRIMARY KEY,
    user_id      INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    tanggal      DATE NOT NULL DEFAULT CURRENT_DATE,
    total_kalori DOUBLE PRECISION NOT NULL DEFAULT 0 CHECK (total_kalori >= 0),
    total_biaya  NUMERIC(12, 2) NOT NULL DEFAULT 0 CHECK (total_biaya >= 0),
    CONSTRAINT uq_meal_plans_user_tanggal UNIQUE (user_id, tanggal)
);

-- 4. Tabel meal_plan_items (PIC: Andrean)
CREATE TABLE meal_plan_items (
    id           SERIAL PRIMARY KEY,
    meal_plan_id INTEGER NOT NULL REFERENCES meal_plans(id) ON DELETE CASCADE,
    food_id      INTEGER NOT NULL REFERENCES foods(id) ON DELETE RESTRICT,
    waktu_makan  VARCHAR(30) NOT NULL
                 CHECK (waktu_makan IN ('Sarapan', 'Makan Siang', 'Makan Malam', 'Camilan')),
    jumlah_porsi DOUBLE PRECISION NOT NULL DEFAULT 1 CHECK (jumlah_porsi > 0)
);

-- 5. Tabel workouts (PIC: Haidar)
CREATE TABLE workouts (
    id                SERIAL PRIMARY KEY,
    nama_gerakan      VARCHAR(100) NOT NULL,
    kategori          VARCHAR(50) NOT NULL
                      CHECK (UPPER(kategori) IN ('STRENGTH', 'CARDIO', 'CORE', 'FLEXIBILITY')),
    tingkat_kesulitan VARCHAR(30) NOT NULL
                      CHECK (UPPER(tingkat_kesulitan) IN ('PEMULA', 'MENENGAH', 'LANJUTAN')),
    alat_dibutuhkan   VARCHAR(100) NOT NULL DEFAULT 'Tanpa Alat',
    kalori_terbakar   DOUBLE PRECISION NOT NULL CHECK (kalori_terbakar >= 0)
);

-- 6. Tabel workout_schedules (PIC: Haidar)
CREATE TABLE workout_schedules (
    id             SERIAL PRIMARY KEY,
    user_id        INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    workout_id     INTEGER NOT NULL REFERENCES workouts(id) ON DELETE RESTRICT,
    hari           VARCHAR(20) NOT NULL
                   CHECK (hari IN ('Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat', 'Sabtu', 'Minggu')),
    jumlah_set     INTEGER NOT NULL DEFAULT 3 CHECK (jumlah_set > 0),
    repetisi       INTEGER NOT NULL DEFAULT 10 CHECK (repetisi >= 0),
    durasi_menit   INTEGER NOT NULL DEFAULT 15 CHECK (durasi_menit > 0),
    status_selesai BOOLEAN NOT NULL DEFAULT FALSE
);

-- Index untuk mempercepat query relasi & pencarian harian
CREATE INDEX idx_meal_plans_user_tanggal ON meal_plans(user_id, tanggal);
CREATE INDEX idx_meal_plan_items_meal_plan_id ON meal_plan_items(meal_plan_id);
CREATE INDEX idx_meal_plan_items_food_id ON meal_plan_items(food_id);
CREATE INDEX idx_workout_schedules_user_hari ON workout_schedules(user_id, hari);

-- ============================================================================
-- Seed Data Dummy: Makanan Lokal (13 item)
-- ============================================================================
INSERT INTO foods (nama_makanan, harga_estimasi, kalori, protein, karbo, lemak, satuan_porsi) VALUES
('Nasi Putih',          4000.00, 175.0,  4.0, 38.0,  0.5, '1 centong (150g)'),
('Telur Ayam Rebus',    3000.00,  78.0,  6.3,  0.6,  5.3, '1 butir'),
('Tempe Goreng',        2500.00, 118.0,  9.5,  7.0,  6.5, '2 potong (60g)'),
('Tahu Putih Kukus',    2000.00,  76.0,  8.0,  1.9,  4.8, '2 potong (100g)'),
('Dada Ayam Panggang', 12000.00, 165.0, 31.0,  0.0,  3.6, '1 potong (100g)'),
('Ikan Tongkol Balado', 9000.00, 145.0, 22.0,  3.5,  4.8, '1 potong (100g)'),
('Tumis Kangkung',      4000.00,  65.0,  2.6,  5.5,  3.8, '1 porsi (100g)'),
('Pisang Cavendish',    3500.00, 105.0,  1.3, 27.0,  0.4, '1 buah sedang'),
('Oatmeal',             5000.00, 150.0,  5.0, 27.0,  3.0, '1 mangkuk (40g kering)'),
('Susu UHT Low Fat',    7500.00, 130.0,  8.0, 12.0,  5.0, '1 kotak (250ml)'),
('Roti Gandum',         4500.00, 138.0,  5.6, 24.0,  2.2, '2 lembar'),
('Kacang Tanah Rebus',  4000.00, 160.0,  7.0,  6.0, 13.0, '1 genggam (50g)'),
('Telur Dadar Warung',  5000.00, 135.0,  6.0,  0.6,  5.3, '1 butir');

-- ============================================================================
-- Seed Data Dummy: Katalog Workout Umum (10 gerakan - selaras Workout.java)
-- ============================================================================
INSERT INTO workouts (nama_gerakan, kategori, tingkat_kesulitan, alat_dibutuhkan, kalori_terbakar) VALUES
('Push-up',             'STRENGTH',    'PEMULA',   'Tanpa Alat',          75.0),
('Bodyweight Squat',    'STRENGTH',    'PEMULA',   'Tanpa Alat',          90.0),
('Plank',               'CORE',        'PEMULA',   'Matras / Tanpa Alat', 45.0),
('Walking Lunges',      'STRENGTH',    'PEMULA',   'Tanpa Alat',          85.0),
('Jumping Jacks',       'CARDIO',      'PEMULA',   'Tanpa Alat',         110.0),
('Burpees',             'CARDIO',      'MENENGAH', 'Tanpa Alat',         140.0),
('Mountain Climbers',   'CORE',        'MENENGAH', 'Tanpa Alat',         100.0),
('Crunch / Sit-up',     'CORE',        'PEMULA',   'Matras / Tanpa Alat', 60.0),
('Pull-up',             'STRENGTH',    'LANJUTAN', 'Pull-up Bar',        120.0),
('Cat-Cow Stretching',  'FLEXIBILITY', 'PEMULA',   'Matras',              35.0);

-- ============================================================================
-- Seed Data Dummy: Pengguna (5 baris)
-- ============================================================================
INSERT INTO users (nama, berat_badan, tinggi_badan, umur, jenis_kelamin, tingkat_aktivitas, budget_makan_harian, tipe_goal, target_kalori_harian) VALUES
('Aria Fatah',   65.0, 170.0, 21, 'L', 'Sedang',   35000.00, 'Bulking',  2900.0),
('Rafan Asfa',   74.0, 172.0, 21, 'L', 'Ringan',   30000.00, 'Cutting',  1900.0),
('Deni Maulana', 68.0, 173.0, 20, 'L', 'Sedang',   28000.00, 'Maintain', 2550.0),
('Andrean',      60.0, 168.0, 21, 'L', 'Berat',    40000.00, 'Bulking',  3100.0),
('Haidar',       70.0, 175.0, 22, 'L', 'Sedang',   32000.00, 'Maintain', 2600.0);

-- ============================================================================
-- Seed Data Dummy: Header Rencana Makan (5 baris)
-- ============================================================================
INSERT INTO meal_plans (user_id, tanggal, total_kalori, total_biaya) VALUES
(1, CURRENT_DATE, 0, 0),
(2, CURRENT_DATE, 0, 0),
(3, CURRENT_DATE, 0, 0),
(4, CURRENT_DATE, 0, 0),
(5, CURRENT_DATE, 0, 0);

-- ============================================================================
-- Seed Data Dummy: Detail Item Rencana Makan (14 baris)
-- ============================================================================
INSERT INTO meal_plan_items (meal_plan_id, food_id, waktu_makan, jumlah_porsi) VALUES
-- Aria (plan 1)
(1, 9,  'Sarapan',     1.0),
(1, 2,  'Sarapan',     2.0),
(1, 1,  'Makan Siang', 1.0),
(1, 5,  'Makan Siang', 1.0),
(1, 3,  'Makan Malam', 1.0),
(1, 7,  'Makan Malam', 1.0),
-- Rafan (plan 2)
(2, 11, 'Sarapan',     1.0),
(2, 1,  'Makan Siang', 1.0),
(2, 6,  'Makan Siang', 1.0),
(2, 4,  'Makan Malam', 1.0),
-- Deni (plan 3)
(3, 13, 'Sarapan',     1.0),
(3, 1,  'Makan Siang', 2.0),
(3, 5,  'Makan Malam', 1.0),
-- Andrean (plan 4 - sengaja contoh melebihi budget untuk uji peringatan bila ditambah)
(4, 9,  'Sarapan',     1.0),
(4, 10, 'Sarapan',     1.0),
(4, 5,  'Makan Siang', 2.0),
(4, 1,  'Makan Siang', 2.0),
-- Haidar (plan 5)
(5, 8,  'Sarapan',     1.0),
(5, 1,  'Makan Siang', 1.0),
(5, 6,  'Makan Malam', 1.0),
(5, 12, 'Camilan',     1.0);

-- Sinkronisasi total_kalori & total_biaya agar 100% akurat sesuai SUM(foods * porsi)
UPDATE meal_plans mp
SET total_kalori = agg.total_kalori,
    total_biaya  = agg.total_biaya
FROM (
    SELECT mpi.meal_plan_id,
           COALESCE(SUM(f.kalori * mpi.jumlah_porsi), 0) AS total_kalori,
           COALESCE(SUM(f.harga_estimasi * mpi.jumlah_porsi), 0) AS total_biaya
    FROM meal_plan_items mpi
    JOIN foods f ON f.id = mpi.food_id
    GROUP BY mpi.meal_plan_id
) agg
WHERE mp.id = agg.meal_plan_id;

-- ============================================================================
-- Seed Data Dummy: Jadwal Workout Mingguan (10 baris)
-- ============================================================================
INSERT INTO workout_schedules (user_id, workout_id, hari, jumlah_set, repetisi, durasi_menit, status_selesai) VALUES
(1, 1,  'Senin',  3, 12, 15, TRUE),
(1, 2,  'Senin',  3, 15, 15, FALSE),
(1, 3,  'Senin',  3,  0, 10, FALSE),
(1, 5,  'Rabu',   4, 30, 20, FALSE),
(2, 5,  'Selasa', 4, 25, 20, TRUE),
(2, 7,  'Kamis',  3, 20, 15, FALSE),
(3, 1,  'Senin',  3, 10, 15, TRUE),
(3, 8,  'Rabu',   3, 15, 12, FALSE),
(4, 9,  'Jumat',  4,  8, 25, FALSE),
(5, 10, 'Sabtu',  3, 10, 15, TRUE);
