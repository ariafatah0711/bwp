package com.bodyweightplanner.model;

import java.util.Set;

public class Workout extends CatalogItem {
    private static final Set<String> VALID_KATEGORI = Set.of(
            "STRENGTH", "CARDIO", "CORE", "FLEXIBILITY"
    );
    private static final Set<String> VALID_TINGKAT_KESULITAN = Set.of(
            "PEMULA", "MENENGAH", "LANJUTAN"
    );

    private String kategori;
    private String tingkatKesulitan;
    private String alatDibutuhkan;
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
        setId(id);
    }

    public String getNamaWorkout() {
        return getNama();
    }

    public void setNamaWorkout(String namaWorkout) {
        if (namaWorkout == null || namaWorkout.isBlank()) {
            throw new IllegalArgumentException("Nama workout tidak boleh kosong.");
        }
        setNama(namaWorkout);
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
        return getKalori();
    }

    public void setKaloriPerSesi(double kaloriPerSesi) {
        if (kaloriPerSesi < 0) {
            throw new IllegalArgumentException("Kalori per sesi tidak boleh negatif.");
        }
        setKalori(kaloriPerSesi);
    }

    public String getDeskripsiGerakan() {
        return deskripsiGerakan;
    }

    public void setDeskripsiGerakan(String deskripsiGerakan) {
        this.deskripsiGerakan = (deskripsiGerakan == null) ? "" : deskripsiGerakan.trim();
    }

    @Override
    public String getTipeKalori() {
        return "Kalori Terbakar";
    }

    @Override
    public String getRingkasan() {
        return String.format("%s [%s - %s] %.0f kkal (%s)",
                getNamaWorkout(), kategori, tingkatKesulitan, getKaloriPerSesi(), getTipeKalori());
    }

    @Override
    public String toString() {
        return String.format("%s [%s - %s]", getNamaWorkout(), kategori, alatDibutuhkan);
    }
}
