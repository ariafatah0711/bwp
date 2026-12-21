package com.bodyweightplanner.model;

import java.time.LocalDateTime;

public class User extends BaseEntity {
    public static final String DEFAULT_JENIS_KELAMIN = "L";
    public static final String DEFAULT_TINGKAT_AKTIVITAS = "Sedang";

    private String nama;
    private double beratBadan;
    private double tinggiBadan;
    private int umur;
    private String jenisKelamin;
    private String tingkatAktivitas;
    private double budgetMakanHarian;
    private GoalType tipeGoal;
    private double targetKaloriHarian;
    private LocalDateTime createdAt;

    public User() {
        this.jenisKelamin = DEFAULT_JENIS_KELAMIN;
        this.tingkatAktivitas = DEFAULT_TINGKAT_AKTIVITAS;
    }

    public User(String nama, double beratBadan, double tinggiBadan, int umur,
                String jenisKelamin, String tingkatAktivitas,
                double budgetMakanHarian, GoalType tipeGoal) {
        setNama(nama);
        setBeratBadan(beratBadan);
        setTinggiBadan(tinggiBadan);
        setUmur(umur);
        setJenisKelamin(jenisKelamin);
        setTingkatAktivitas(tingkatAktivitas);
        setBudgetMakanHarian(budgetMakanHarian);
        setTipeGoal(tipeGoal);
    }

    public User(String nama, double beratBadan, double tinggiBadan, int umur,
                double budgetMakanHarian, GoalType tipeGoal) {
        this(nama, beratBadan, tinggiBadan, umur,
                DEFAULT_JENIS_KELAMIN, DEFAULT_TINGKAT_AKTIVITAS,
                budgetMakanHarian, tipeGoal);
    }

    public User(int id, String nama, double beratBadan, double tinggiBadan, int umur,
                String jenisKelamin, String tingkatAktivitas, double budgetMakanHarian,
                GoalType tipeGoal, double targetKaloriHarian, LocalDateTime createdAt) {
        setId(id);
        setNama(nama);
        setBeratBadan(beratBadan);
        setTinggiBadan(tinggiBadan);
        setUmur(umur);
        setJenisKelamin(jenisKelamin);
        setTingkatAktivitas(tingkatAktivitas);
        setBudgetMakanHarian(budgetMakanHarian);
        setTipeGoal(tipeGoal);
        setTargetKaloriHarian(targetKaloriHarian);
        this.createdAt = createdAt;
    }

    @Override
    public int getId() {
        return super.getId();
    }

    @Override
    public void setId(int id) {
        super.setId(id);
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
        String trimmed = nama.trim();
        if (trimmed.length() > 100) {
            throw new IllegalArgumentException("Nama maksimal 100 karakter.");
        }
        this.nama = trimmed;
    }

    public double getBeratBadan() {
        return beratBadan;
    }

    public void setBeratBadan(double beratBadan) {
        if (beratBadan <= 0) {
            throw new IllegalArgumentException("Berat badan harus lebih dari 0 kg.");
        }
        this.beratBadan = beratBadan;
    }

    public double getTinggiBadan() {
        return tinggiBadan;
    }

    public void setTinggiBadan(double tinggiBadan) {
        if (tinggiBadan <= 0) {
            throw new IllegalArgumentException("Tinggi badan harus lebih dari 0 cm.");
        }
        this.tinggiBadan = tinggiBadan;
    }

    public int getUmur() {
        return umur;
    }

    public void setUmur(int umur) {
        if (umur <= 0) {
            throw new IllegalArgumentException("Umur harus lebih dari 0.");
        }
        this.umur = umur;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public void setJenisKelamin(String jenisKelamin) {
        if (jenisKelamin == null || jenisKelamin.trim().isEmpty()) {
            throw new IllegalArgumentException("Jenis kelamin tidak boleh kosong.");
        }
        String normalized = jenisKelamin.trim().toUpperCase();
        if (!normalized.equals("L") && !normalized.equals("P")) {
            throw new IllegalArgumentException("Jenis kelamin tidak valid: " + jenisKelamin + " (gunakan 'L' atau 'P').");
        }
        this.jenisKelamin = normalized;
    }

    public String getTingkatAktivitas() {
        return tingkatAktivitas;
    }

    public void setTingkatAktivitas(String tingkatAktivitas) {
        this.tingkatAktivitas = normalizeTingkatAktivitas(tingkatAktivitas);
    }

    public static String normalizeTingkatAktivitas(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Tingkat aktivitas tidak boleh kosong.");
        }
        String trimmed = value.trim();
        String[] allowed = {"Sedentari", "Ringan", "Sedang", "Berat", "Sangat Berat"};
        for (String item : allowed) {
            if (item.equalsIgnoreCase(trimmed)) {
                return item;
            }
        }
        throw new IllegalArgumentException(
                "Tingkat aktivitas tidak valid: " + value +
                        " (pilih: Sedentari, Ringan, Sedang, Berat, Sangat Berat)."
        );
    }

    public double getBudgetMakanHarian() {
        return budgetMakanHarian;
    }

    public void setBudgetMakanHarian(double budgetMakanHarian) {
        if (budgetMakanHarian < 0) {
            throw new IllegalArgumentException("Budget makan harian tidak boleh negatif.");
        }
        this.budgetMakanHarian = budgetMakanHarian;
    }

    public GoalType getTipeGoal() {
        return tipeGoal;
    }

    public void setTipeGoal(GoalType tipeGoal) {
        if (tipeGoal == null) {
            throw new IllegalArgumentException("Tipe goal tidak boleh kosong.");
        }
        this.tipeGoal = tipeGoal;
    }

    public double getTargetKaloriHarian() {
        return targetKaloriHarian;
    }

    public void setTargetKaloriHarian(double targetKaloriHarian) {
        if (targetKaloriHarian <= 0) {
            throw new IllegalArgumentException("Target kalori harian harus lebih dari 0.");
        }
        this.targetKaloriHarian = targetKaloriHarian;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String getRingkasan() {
        return String.format("%s (%s, Target %.0f kkal, Budget Rp %.0f)",
                nama, tipeGoal, targetKaloriHarian, budgetMakanHarian);
    }

    @Override
    public String toString() {
        return String.format(
                "User{id=%d, nama='%s', berat=%.1f kg, tinggi=%.1f cm, umur=%d, jk='%s', aktivitas='%s', budget=Rp%.2f, goal=%s, targetKalori=%.1f kkal, createdAt=%s}",
                getId(), nama, beratBadan, tinggiBadan, umur, jenisKelamin, tingkatAktivitas,
                budgetMakanHarian, tipeGoal, targetKaloriHarian, createdAt
        );
    }
}