-- ============================================================================
-- Bodyweight Planner - PostgreSQL Database Schema & Seed Data
-- ============================================================================
-- Jalankan pada database target, misalnya:
--   createdb bodyweight_planner
--   psql -U postgres -d bodyweight_planner -f database/schema.sql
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
    kategori          VARCHAR(50) NOT NULL,
    tingkat_kesulitan VARCHAR(30) NOT NULL
                      CHECK (tingkat_kesulitan IN ('Pemula', 'Menengah', 'Lanjutan')),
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
-- Seed Data Dummy: Makanan Lokal (12 item)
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
('Telur Dadar Warung', 5000.00, 135, 6.0, 0.6, 5.3, 1 Butir);
-- ============================================================================
-- Seed Data Dummy: Katalog Workout Umum (10 gerakan)
-- ============================================================================
INSERT INTO workouts (nama_gerakan, kategori, tingkat_kesulitan, alat_dibutuhkan, kalori_terbakar) VALUES
('Push-up',            'Upper Body', 'Pemula',   'Tanpa Alat',     75.0),
('Bodyweight Squat',   'Lower Body', 'Pemula',   'Tanpa Alat',     90.0),
('Plank',              'Core',       'Pemula',   'Matras / Tanpa Alat', 45.0),
('Walking Lunges',     'Lower Body', 'Pemula',   'Tanpa Alat',     85.0),
('Jumping Jacks',      'Cardio',     'Pemula',   'Tanpa Alat',    110.0),
('Burpees',            'Full Body',  'Menengah', 'Tanpa Alat',    140.0),
('Mountain Climbers',  'Core',       'Menengah', 'Tanpa Alat',    100.0),
('Crunch / Sit-up',    'Core',       'Pemula',   'Matras / Tanpa Alat', 60.0),
('Pull-up',            'Upper Body', 'Lanjutan', 'Pull-up Bar',   120.0),
('Dumbbell Bicep Curl','Upper Body', 'Pemula',   'Dumbbell Ringan', 65.0);

-- ============================================================================
-- Seed Data Contoh User & Rencana Awal (Untuk Uji Cepat DAO/UI)
-- ============================================================================
INSERT INTO users (nama, berat_badan, tinggi_badan, umur, jenis_kelamin, tingkat_aktivitas, budget_makan_harian, tipe_goal, target_kalori_harian) VALUES
('Mahasiswa Contoh', 65.0, 170.0, 21, 'L', 'Sedang', 35000.00, 'Bulking', 2780.0);

INSERT INTO meal_plans (user_id, tanggal, total_kalori, total_biaya) VALUES
(1, CURRENT_DATE, 829.0, 33500.00);

INSERT INTO meal_plan_items (meal_plan_id, food_id, waktu_makan, jumlah_porsi) VALUES
(1, 9,  'Sarapan',     1.0),
(1, 2,  'Sarapan',     2.0),
(1, 1,  'Makan Siang', 1.0),
(1, 5,  'Makan Siang', 1.0),
(1, 3,  'Makan Malam', 1.0),
(1, 7,  'Makan Malam', 1.0);


INSERT INTO workout_schedules (user_id, workout_id, hari, jumlah_set, repetisi, durasi_menit, status_selesai) VALUES
(1, 1, 'Senin', 3, 12, 15, TRUE),
(1, 2, 'Senin', 3, 15, 15, FALSE),
(1, 3, 'Senin', 3,  0, 10, FALSE),
(1, 5, 'Rabu',  4, 30, 20, FALSE);
