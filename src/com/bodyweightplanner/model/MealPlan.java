package com.bodyweightplanner.model;

import java.time.LocalDate;

/**
 * Merepresentasikan header rencana makan harian pada tabel {@code meal_plans}.
 */
public class MealPlan extends BaseEntity {

    private int userId;
    private LocalDate tanggal;
    private double totalKalori;
    private double totalBiaya;

    public MealPlan() {
        this.tanggal = LocalDate.now();
        this.totalKalori = 0.0;
        this.totalBiaya = 0.0;
    }

    public MealPlan(int userId, LocalDate tanggal) {
        this(userId, tanggal, 0.0, 0.0);
    }

    public MealPlan(int userId, LocalDate tanggal, double totalKalori, double totalBiaya) {
        setUserId(userId);
        setTanggal(tanggal);
        setTotalKalori(totalKalori);
        setTotalBiaya(totalBiaya);
    }

    public MealPlan(int id, int userId, LocalDate tanggal, double totalKalori, double totalBiaya) {
        setId(id);
        setUserId(userId);
        setTanggal(tanggal);
        setTotalKalori(totalKalori);
        setTotalBiaya(totalBiaya);
    }

    private void validateNonNegative(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0.0) {
            throw new IllegalArgumentException(
                fieldName + " tidak boleh bernilai negatif, NaN, atau Infinite."
            );
        }
    }

    @Override
    public int getId() {
        return super.getId();
    }

    @Override
    public void setId(int id) {
        super.setId(id);
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("User ID harus lebih dari 0.");
        }
        this.userId = userId;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal rencana makan tidak boleh null.");
        }
        this.tanggal = tanggal;
    }

    public double getTotalKalori() {
        return totalKalori;
    }

    public void setTotalKalori(double totalKalori) {
        validateNonNegative(totalKalori, "Total kalori");
        this.totalKalori = totalKalori;
    }

    public double getTotalBiaya() {
        return totalBiaya;
    }

    public void setTotalBiaya(double totalBiaya) {
        validateNonNegative(totalBiaya, "Total biaya");
        this.totalBiaya = totalBiaya;
    }

    @Override
    public String getRingkasan() {
        return String.format("MealPlan %s (User #%d) - %.0f kkal | Rp %.0f",
                tanggal, userId, totalKalori, totalBiaya);
    }

    @Override
    public String toString() {
        return String.format(
            "MealPlan{id=%d, userId=%d, tanggal=%s, totalKalori=%.1f kkal, totalBiaya=Rp%.2f}",
            getId(), userId, tanggal, totalKalori, totalBiaya
        );
    }
}
