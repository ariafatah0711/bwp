package com.bodyweightplanner.model;

import java.util.Set;

public class WorkoutSchedule extends BaseEntity {
    private static final Set<String> VALID_HARI = Set.of(
            "SENIN", "SELASA", "RABU", "KAMIS", "JUMAT", "SABTU", "MINGGU"
    );

    private int userId;
    private int workoutId;
    private String hariLatihan;
    private int jumlahSet;
    private int repetisi;
    private int durasiMenit;
    private boolean statusSelesai;

    // Atribut tambahan opsional (diisi saat query JOIN dengan tabel workouts untuk tampilan GUI/Service)
    private String namaWorkout;
    private double kaloriPerSesi;

    // Constructor kosong
    public WorkoutSchedule() {
        this.statusSelesai = false;
    }

    // Constructor tanpa id (untuk insert jadwal baru)
    public WorkoutSchedule(int userId, int workoutId, String hariLatihan,
                           int jumlahSet, int repetisi, int durasiMenit) {
        this.userId = userId;
        this.workoutId = workoutId;
        setHariLatihan(hariLatihan);
        setJumlahSet(jumlahSet);
        setRepetisi(repetisi);
        setDurasiMenit(durasiMenit);
        this.statusSelesai = false;
    }

    // Constructor lengkap dengan id (untuk membaca data dari database)
    public WorkoutSchedule(int id, int userId, int workoutId, String hariLatihan,
                           int jumlahSet, int repetisi, int durasiMenit, boolean statusSelesai) {
        this(userId, workoutId, hariLatihan, jumlahSet, repetisi, durasiMenit);
        setId(id);
        this.statusSelesai = statusSelesai;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getWorkoutId() {
        return workoutId;
    }

    public void setWorkoutId(int workoutId) {
        this.workoutId = workoutId;
    }

    public String getHariLatihan() {
        return hariLatihan;
    }

    public void setHariLatihan(String hariLatihan) {
        if (hariLatihan == null || !VALID_HARI.contains(hariLatihan.trim().toUpperCase())) {
            throw new IllegalArgumentException(
                    "Hari latihan harus salah satu dari: SENIN, SELASA, RABU, KAMIS, JUMAT, SABTU, MINGGU."
            );
        }
        this.hariLatihan = hariLatihan.trim().toUpperCase();
    }

    public int getJumlahSet() {
        return jumlahSet;
    }

    public void setJumlahSet(int jumlahSet) {
        if (jumlahSet <= 0) {
            throw new IllegalArgumentException("Jumlah set harus lebih dari 0.");
        }
        this.jumlahSet = jumlahSet;
    }

    public int getRepetisi() {
        return repetisi;
    }

    public void setRepetisi(int repetisi) {
        if (repetisi < 0) {
            throw new IllegalArgumentException("Repetisi tidak boleh negatif (isi 0 untuk latihan durasi seperti Plank).");
        }
        this.repetisi = repetisi;
    }

    public int getDurasiMenit() {
        return durasiMenit;
    }

    public void setDurasiMenit(int durasiMenit) {
        if (durasiMenit <= 0) {
            throw new IllegalArgumentException("Durasi menit harus lebih dari 0.");
        }
        this.durasiMenit = durasiMenit;
    }

    public boolean isStatusSelesai() {
        return statusSelesai;
    }

    public void setStatusSelesai(boolean statusSelesai) {
        this.statusSelesai = statusSelesai;
    }

    public String getNamaWorkout() {
        return namaWorkout;
    }

    public void setNamaWorkout(String namaWorkout) {
        this.namaWorkout = namaWorkout;
    }

    public double getKaloriPerSesi() {
        return kaloriPerSesi;
    }

    public void setKaloriPerSesi(double kaloriPerSesi) {
        this.kaloriPerSesi = kaloriPerSesi;
    }

    @Override
    public String getRingkasan() {
        String labelGerakan = (namaWorkout != null && !namaWorkout.isBlank()) ? namaWorkout : "Workout #" + workoutId;
        return String.format("%s - %s (%dx%d, %d mnt) [%s]",
                hariLatihan, labelGerakan, jumlahSet, repetisi, durasiMenit, statusSelesai ? "Selesai" : "Belum");
    }

    @Override
    public String toString() {
        return "WorkoutSchedule{" +
                "id=" + getId() +
                ", userId=" + userId +
                ", workoutId=" + workoutId +
                ", hariLatihan='" + hariLatihan + '\'' +
                ", jumlahSet=" + jumlahSet +
                ", repetisi=" + repetisi +
                ", durasiMenit=" + durasiMenit +
                ", statusSelesai=" + statusSelesai +
                '}';
    }
}
