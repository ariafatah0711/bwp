-- =============================================================================
-- Bodyweight Planner - Database Schema & Seed Data (PostgreSQL)
-- =============================================================================

-- =============================================================================
-- 1. CLEANUP (Drop tables in safe dependency order for repeatable testing)
-- =============================================================================
DROP TABLE IF EXISTS workout_schedules CASCADE;
DROP TABLE IF EXISTS meal_plan_items CASCADE;
DROP TABLE IF EXISTS meal_plans CASCADE;
DROP TABLE IF EXISTS workouts CASCADE;
DROP TABLE IF EXISTS foods CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- =============================================================================
-- 2. DDL - TABLE DEFINITIONS
-- =============================================================================

-- Tabel Users: menyimpan profil pengguna, budget makan, dan target kalori
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    jenis_kelamin CHAR(1) NOT NULL CHECK (jenis_kelamin IN ('L', 'P')),
    umur INT NOT NULL CHECK (umur > 0),
    berat_kg DOUBLE PRECISION NOT NULL CHECK (berat_kg > 0),
    tinggi_cm DOUBLE PRECISION NOT NULL CHECK (tinggi_cm > 0),
    budget_makan_harian DOUBLE PRECISION NOT NULL CHECK (budget_makan_harian >= 0),
    tipe_goal VARCHAR(20) NOT NULL CHECK (tipe_goal IN ('BULKING', 'CUTTING', 'MAINTAIN')),
    target_kalori_harian DOUBLE PRECISION NOT NULL CHECK (target_kalori_harian > 0),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabel Foods: katalog makanan lokal dengan estimasi harga dan makronutrisi
CREATE TABLE foods (
    id SERIAL PRIMARY KEY,
    nama_makanan VARCHAR(100) NOT NULL,
    kategori VARCHAR(30) NOT NULL CHECK (kategori IN ('KARBO', 'PROTEIN', 'SAYUR_BUAH', 'SNACK')),
    satuan_porsi VARCHAR(50) NOT NULL,
    harga_estimasi DOUBLE PRECISION NOT NULL CHECK (harga_estimasi >= 0),
    kalori DOUBLE PRECISION NOT NULL CHECK (kalori >= 0),
    protein_g DOUBLE PRECISION NOT NULL CHECK (protein_g >= 0),
    karbo_g DOUBLE PRECISION NOT NULL CHECK (karbo_g >= 0),
    lemak_g DOUBLE PRECISION NOT NULL CHECK (lemak_g >= 0)
);

-- Tabel Meal Plans: header rencana makan harian per user
CREATE TABLE meal_plans (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    tanggal DATE NOT NULL,
    total_kalori DOUBLE PRECISION DEFAULT 0 CHECK (total_kalori >= 0),
    total_biaya DOUBLE PRECISION DEFAULT 0 CHECK (total_biaya >= 0),
    CONSTRAINT uq_meal_plans_user_tanggal UNIQUE (user_id, tanggal)
);

-- Tabel Meal Plan Items: detail item makanan dalam rencana makan harian
CREATE TABLE meal_plan_items (
    id SERIAL PRIMARY KEY,
    meal_plan_id INT NOT NULL REFERENCES meal_plans(id) ON DELETE CASCADE,
    food_id INT NOT NULL REFERENCES foods(id) ON DELETE RESTRICT,
    waktu_makan VARCHAR(20) NOT NULL CHECK (waktu_makan IN ('SARAPAN', 'MAKAN_SIANG', 'MAKAN_MALAM', 'SNACK')),
    jumlah_porsi INT NOT NULL CHECK (jumlah_porsi > 0)
);

-- Tabel Workouts: katalog gerakan latihan bodyweight
CREATE TABLE workouts (
    id SERIAL PRIMARY KEY,
    nama_workout VARCHAR(100) NOT NULL,
    kategori VARCHAR(30) NOT NULL CHECK (kategori IN ('STRENGTH', 'CARDIO', 'CORE', 'FLEXIBILITY')),
    tingkat_kesulitan VARCHAR(20) NOT NULL CHECK (tingkat_kesulitan IN ('PEMULA', 'MENENGAH', 'LANJUTAN')),
    alat_dibutuhkan VARCHAR(100) DEFAULT 'Tanpa Alat',
    kalori_per_sesi DOUBLE PRECISION NOT NULL CHECK (kalori_per_sesi >= 0),
    deskripsi_gerakan TEXT
);

-- Tabel Workout Schedules: jadwal latihan mingguan per user
CREATE TABLE workout_schedules (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    workout_id INT NOT NULL REFERENCES workouts(id) ON DELETE RESTRICT,
    hari_latihan VARCHAR(10) NOT NULL CHECK (hari_latihan IN ('SENIN', 'SELASA', 'RABU', 'KAMIS', 'JUMAT', 'SABTU', 'MINGGU')),
    jumlah_set INT NOT NULL CHECK (jumlah_set > 0),
    repetisi INT NOT NULL CHECK (repetisi > 0),
    durasi_menit INT NOT NULL CHECK (durasi_menit > 0),
    status_selesai BOOLEAN NOT NULL DEFAULT FALSE
);

-- =============================================================================
-- 3. SEED DATA - MAKANAN LOKAL INDONESIA (15 ITEM, RAMAH BUDGET MAHASISWA)
-- =============================================================================
INSERT INTO foods (nama_makanan, kategori, satuan_porsi, harga_estimasi, kalori, protein_g, karbo_g, lemak_g) VALUES
    ('Nasi Putih', 'KARBO', '1 piring (150g)', 4000, 195, 4.0, 42.0, 0.4),
    ('Kentang Rebus', 'KARBO', '1 porsi (150g)', 5000, 130, 3.0, 30.0, 0.2),
    ('Oatmeal Instan', 'KARBO', '1 mangkuk (50g)', 4500, 190, 6.5, 34.0, 3.5),
    ('Roti Gandum', 'KARBO', '2 lembar (60g)', 5000, 150, 6.0, 28.0, 2.0),
    ('Telur Rebus', 'PROTEIN', '1 butir (55g)', 2500, 78, 6.3, 0.6, 5.3),
    ('Dada Ayam Rebus', 'PROTEIN', '1 potong (100g)', 10000, 165, 31.0, 0.0, 3.6),
    ('Tempe Goreng', 'PROTEIN', '2 potong (80g)', 3000, 160, 11.0, 10.0, 9.0),
    ('Tahu Rebus', 'PROTEIN', '2 potong (100g)', 2500, 80, 8.5, 2.0, 4.5),
    ('Ikan Lele Goreng', 'PROTEIN', '1 ekor (100g)', 8000, 210, 18.0, 2.0, 14.0),
    ('Telur Dadar', 'PROTEIN', '1 porsi (70g)', 4000, 130, 7.0, 1.5, 10.5),
    ('Sayur Bayam Bening', 'SAYUR_BUAH', '1 mangkuk (150g)', 3500, 45, 3.0, 7.0, 0.5),
    ('Tumis Kangkung', 'SAYUR_BUAH', '1 porsi (120g)', 4000, 75, 3.0, 6.0, 4.5),
    ('Pisang Ambon', 'SAYUR_BUAH', '1 buah (120g)', 3000, 105, 1.3, 27.0, 0.4),
    ('Susu UHT Full Cream', 'SNACK', '1 kotak (250ml)', 6500, 150, 7.5, 12.0, 8.0),
    ('Kacang Tanah Rebus', 'SNACK', '1 genggam (40g)', 3000, 130, 5.5, 6.0, 9.5);

-- =============================================================================
-- 4. SEED DATA - GERAKAN WORKOUT BODYWEIGHT (10 ITEM)
-- =============================================================================
INSERT INTO workouts (nama_workout, kategori, tingkat_kesulitan, alat_dibutuhkan, kalori_per_sesi, deskripsi_gerakan) VALUES
    ('Push-Up', 'STRENGTH', 'PEMULA', 'Tanpa Alat', 45, 'Mulai dari posisi plank dengan tangan selebar bahu, turunkan dada mendekati lantai, lalu dorong kembali ke atas.'),
    ('Squat', 'STRENGTH', 'PEMULA', 'Tanpa Alat', 55, 'Berdiri dengan kaki selebar bahu, turunkan pinggul ke belakang seperti duduk hingga paha sejajar lantai, lalu berdiri kembali.'),
    ('Plank', 'CORE', 'PEMULA', 'Matras / Tanpa Alat', 35, 'Tahan posisi tubuh lurus bertumpu pada lengan bawah dan ujung jari kaki, kencangkan otot perut dan hindari pinggul turun.'),
    ('Jumping Jack', 'CARDIO', 'PEMULA', 'Tanpa Alat', 75, 'Lompat sambil membuka kaki lebar dan mengangkat kedua tangan ke atas kepala, lalu kembali ke posisi berdiri rapat secara ritmis.'),
    ('Lunges', 'STRENGTH', 'MENENGAH', 'Tanpa Alat', 60, 'Langkahkan satu kaki ke depan dan tekuk kedua lutut hingga membentuk sudut 90 derajat, lalu dorong kembali ke posisi awal secara bergantian.'),
    ('Mountain Climber', 'CARDIO', 'MENENGAH', 'Tanpa Alat', 85, 'Dari posisi high plank, tarik lutut kanan dan kiri ke arah dada secara bergantian dengan tempo cepat sambil menjaga punggung tetap rata.'),
    ('Sit-Up', 'CORE', 'PEMULA', 'Matras / Tanpa Alat', 40, 'Berbaring telentang dengan lutut ditekuk, angkat tubuh bagian atas ke arah lutut menggunakan otot perut, lalu turunkan perlahan.'),
    ('Burpees', 'CARDIO', 'LANJUTAN', 'Tanpa Alat', 110, 'Dari posisi berdiri, turun ke squat, letakkan tangan di lantai, lompatkan kaki ke belakang menjadi plank, kembali ke squat, lalu lompat ke atas.'),
    ('Wall Sit', 'STRENGTH', 'MENENGAH', 'Dinding', 45, 'Sandarkan punggung rata ke dinding dan turunkan tubuh hingga posisi duduk dengan lutut menekuk 90 derajat, lalu tahan posisi tersebut.'),
    ('Stretching Pagi', 'FLEXIBILITY', 'PEMULA', 'Matras / Tanpa Alat', 25, 'Rangkaian peregangan ringan leher, bahu, punggung, dan hamstring untuk meningkatkan fleksibilitas dan melancarkan aliran darah.');
