package com.bodyweightplanner.service;

import com.bodyweightplanner.dao.UserDAO;
import com.bodyweightplanner.dao.impl.UserDAOImpl;
import com.bodyweightplanner.model.GoalType;
import com.bodyweightplanner.model.User;

import java.sql.SQLException;
import java.util.List;

public class UserService {
    private final UserDAO userDAO;

    private static final double GOAL_CALORIE_OFFSET = 400.0;

    public UserService() {
        this(new UserDAOImpl());
    }

    public UserService(UserDAO userDAO) {
        if (userDAO == null) {
            throw new IllegalArgumentException("UserDAO tidak boleh null.");
        }
        this.userDAO = userDAO;
    }

    public double hitungBMR(double beratBadan, double tinggiBadan, int umur, String jenisKelamin) {
        if (beratBadan <= 0 || tinggiBadan <= 0 || umur <= 0) {
            throw new IllegalArgumentException("Berat badan, tinggi badan, dan umur harus lebih dari 0.");
        }
        if (jenisKelamin == null || jenisKelamin.trim().isEmpty()) {
            throw new IllegalArgumentException("Jenis kelamin tidak boleh kosong.");
        }

        String jk = jenisKelamin.trim().toUpperCase();
        double konstanta;
        if (jk.equals("L")) {
            konstanta = 5.0;
        } else if (jk.equals("P")) {
            konstanta = -161.0;
        } else {
            throw new IllegalArgumentException("Jenis kelamin tidak valid: " + jenisKelamin + " (gunakan 'L' atau 'P').");
        }

        return (10.0 * beratBadan) + (6.25 * tinggiBadan) - (5.0 * umur) + konstanta;
    }

    public double getFaktorAktivitas(String tingkatAktivitas) {
        String normalized = User.normalizeTingkatAktivitas(tingkatAktivitas);
        switch (normalized) {
            case "Sedentari":
                return 1.2;
            case "Ringan":
                return 1.375;
            case "Sedang":
                return 1.55;
            case "Berat":
                return 1.725;
            case "Sangat Berat":
                return 1.9;
            default:
                throw new IllegalArgumentException("Tingkat aktivitas tidak valid: " + tingkatAktivitas);
        }
    }

    public double hitungTDEE(double beratBadan, double tinggiBadan, int umur,
                             String jenisKelamin, String tingkatAktivitas) {
        return hitungBMR(beratBadan, tinggiBadan, umur, jenisKelamin)
                * getFaktorAktivitas(tingkatAktivitas);
    }

    public double hitungTargetKalori(double beratBadan, double tinggiBadan, int umur,
                                     String jenisKelamin, String tingkatAktivitas, GoalType goal) {
        if (goal == null) {
            throw new IllegalArgumentException("Tipe goal tidak boleh kosong.");
        }

        double tdee = hitungTDEE(beratBadan, tinggiBadan, umur, jenisKelamin, tingkatAktivitas);
        double targetKalori;

        switch (goal) {
            case BULKING:
                targetKalori = tdee + GOAL_CALORIE_OFFSET;
                break;
            case CUTTING:
                targetKalori = tdee - GOAL_CALORIE_OFFSET;
                break;
            case MAINTAIN:
            default:
                targetKalori = tdee;
                break;
        }

        double hasil = Math.round(targetKalori * 10.0) / 10.0;
        if (hasil <= 0) {
            throw new IllegalArgumentException("Target kalori harian hasil perhitungan harus lebih dari 0.");
        }
        return hasil;
    }

    public User registerUser(User user) throws SQLException {
        if (user == null) {
            throw new IllegalArgumentException("Data user tidak boleh null.");
        }
        if (user.getTipeGoal() == null) {
            throw new IllegalArgumentException("Tipe goal tidak boleh kosong.");
        }

        double kaloriOtomatis = hitungTargetKalori(
                user.getBeratBadan(),
                user.getTinggiBadan(),
                user.getUmur(),
                user.getJenisKelamin(),
                user.getTingkatAktivitas(),
                user.getTipeGoal()
        );
        user.setTargetKaloriHarian(kaloriOtomatis);

        userDAO.insert(user);
        return user;
    }

    public User updateUserProfile(User user) throws SQLException {
        if (user == null || user.getId() <= 0) {
            throw new IllegalArgumentException("Data user atau ID tidak valid.");
        }
        if (user.getTipeGoal() == null) {
            throw new IllegalArgumentException("Tipe goal tidak boleh kosong.");
        }

        double kaloriBaru = hitungTargetKalori(
                user.getBeratBadan(),
                user.getTinggiBadan(),
                user.getUmur(),
                user.getJenisKelamin(),
                user.getTingkatAktivitas(),
                user.getTipeGoal()
        );
        user.setTargetKaloriHarian(kaloriBaru);

        boolean updated = userDAO.update(user);
        if (!updated) {
            throw new IllegalArgumentException("User tidak ditemukan dengan ID: " + user.getId());
        }
        return user;
    }

    public User getUserById(int id) throws SQLException {
        return userDAO.getById(id);
    }

    public List<User> getAllUsers() throws SQLException {
        return userDAO.getAll();
    }

    public boolean deleteUser(int id) throws SQLException {
        return userDAO.delete(id);
    }
}