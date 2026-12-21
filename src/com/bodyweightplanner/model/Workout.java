package com.bodyweightplanner.model;

import java.util.Set;

public class Workout {
    private static final Set<String> VALID_KATEGORI = Set.of(
            "STRENGTH", "CARDIO", "CORE", "FLEXIBILITY"
    );
    private static final Set<String> VALID_TINGKAT_KESULITAN = Set.of(
            "PEMULA", "MENENGAH", "LANJUTAN"
    );

    private int id;
    private String namaWorkout;
    private String kategori;
    private String tingkatKesulitan;
    private String alatDibutuhkan;
    private double kaloriPerSesi;
    private String deskripsiGerakan;

    // Constructor kosong
    public Workout() {
    }

    // Constructor tanpa id (untuk insert data baru ke database)
    public Workout(String namaWorkout, String kategori, String tingkatKesulitan,
                   String alatDibutuhkan, double kaloriPerSesi, String deskripsiGerakan) {
        setNamaWorkout(namaWorkout);
        setKategori(kategori);
        setTingkatKesulitan(tingkatKesulitan);
        setAlatDibutuhkan(alatDibutuhkan);
        setKaloriPerSesi(kaloriPerSesi);
        setDeskripsiGerakan(deskripsiGerakan);
    }

    // Constructor lengkap dengan id (untuk membaca data dari database)
    public Workout(int id, String namaWorkout, String kategori, String tingkatKesulitan,
                   String alatDibutuhkan, double kaloriPerSesi, String deskripsiGerakan) {
        this(namaWorkout, kategori, tingkatKesulitan, alatDibutuhkan, kaloriPerSesi, deskripsiGerakan);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaWorkout() {
        return namaWorkout;
    }

    public void setNamaWorkout(String namaWorkout) {
        if (namaWorkout == null || namaWorkout.isBlank()) {
            throw new IllegalArgumentException("Nama workout tidak boleh kosong.");
        }
        this.namaWorkout = namaWorkout.trim();
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        if (kategori == null || !VALID_KATEGORI.contains(kategori.trim().toUpperCase())) {
            throw new IllegalArgumentException(
                    "Kategori harus salah satu dari: STRENGTH, CARDIO, CORE, FLEXIBILITY."
            );
        }
        this.kategori = kategori.trim().toUpperCase();
    }

    public String getTingkatKesulitan() {
        return tingkatKesulitan;
    }

    public void setTingkatKesulitan(String tingkatKesulitan) {
        if (tingkatKesulitan == null || !VALID_TINGKAT_KESULITAN.contains(tingkatKesulitan.trim().toUpperCase())) {
            throw new IllegalArgumentException(
                    "Tingkat kesulitan harus salah satu dari: PEMULA, MENENGAH, LANJUTAN."
            );
        }
        this.tingkatKesulitan = tingkatKesulitan.trim().toUpperCase();
    }

    public String getAlatDibutuhkan() {
        return alatDibutuhkan;
    }

    public void setAlatDibutuhkan(String alatDibutuhkan) {
        this.alatDibutuhkan = (alatDibutuhkan == null || alatDibutuhkan.isBlank())
                ? "Tanpa Alat"
                : alatDibutuhkan.trim();
    }

    public double getKaloriPerSesi() {
        return kaloriPerSesi;
    }

    public void setKaloriPerSesi(double kaloriPerSesi) {
        if (kaloriPerSesi < 0) {
            throw new IllegalArgumentException("Kalori per sesi tidak boleh negatif.");
        }
        this.kaloriPerSesi = kaloriPerSesi;
    }

    public String getDeskripsiGerakan() {
        return deskripsiGerakan;
    }

    public void setDeskripsiGerakan(String deskripsiGerakan) {
        this.deskripsiGerakan = (deskripsiGerakan == null) ? "" : deskripsiGerakan.trim();
    }

    @Override
    public String toString() {
        return "Workout{" +
                "id=" + id +
                ", namaWorkout='" + namaWorkout + '\'' +
                ", kategori='" + kategori + '\'' +
                ", tingkatKesulitan='" + tingkatKesulitan + '\'' +
                ", alatDibutuhkan='" + alatDibutuhkan + '\'' +
                ", kaloriPerSesi=" + kaloriPerSesi +
                '}';
    }
}
