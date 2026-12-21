package com.bodyweightplanner.model;

/**
 * Merepresentasikan detail item makanan pada tabel {@code meal_plan_items}.
 */
public class MealPlanItem extends BaseEntity {

    public static final String WAKTU_SARAPAN = "Sarapan";
    public static final String WAKTU_MAKAN_SIANG = "Makan Siang";
    public static final String WAKTU_MAKAN_MALAM = "Makan Malam";
    public static final String WAKTU_CAMILAN = "Camilan";

    private int mealPlanId;
    private int foodId;
    private String waktuMakan;
    private double jumlahPorsi;

    public MealPlanItem() {
        this.jumlahPorsi = 1.0;
    }

    public MealPlanItem(int mealPlanId, int foodId, String waktuMakan, double jumlahPorsi) {
        setMealPlanId(mealPlanId);
        setFoodId(foodId);
        setWaktuMakan(waktuMakan);
        setJumlahPorsi(jumlahPorsi);
    }

    public MealPlanItem(int id, int mealPlanId, int foodId, String waktuMakan, double jumlahPorsi) {
        setId(id);
        setMealPlanId(mealPlanId);
        setFoodId(foodId);
        setWaktuMakan(waktuMakan);
        setJumlahPorsi(jumlahPorsi);
    }

    public static boolean isValidWaktuMakan(String waktuMakan) {
        if (waktuMakan == null) {
            return false;
        }
        String trimmed = waktuMakan.trim();
        return WAKTU_SARAPAN.equals(trimmed)
            || WAKTU_MAKAN_SIANG.equals(trimmed)
            || WAKTU_MAKAN_MALAM.equals(trimmed)
            || WAKTU_CAMILAN.equals(trimmed);
    }

    @Override
    public int getId() {
        return super.getId();
    }

    @Override
    public void setId(int id) {
        super.setId(id);
    }

    public int getMealPlanId() {
        return mealPlanId;
    }

    public void setMealPlanId(int mealPlanId) {
        if (mealPlanId <= 0) {
            throw new IllegalArgumentException("Meal Plan ID harus lebih dari 0.");
        }
        this.mealPlanId = mealPlanId;
    }

    public int getFoodId() {
        return foodId;
    }

    public void setFoodId(int foodId) {
        if (foodId <= 0) {
            throw new IllegalArgumentException("Food ID harus lebih dari 0.");
        }
        this.foodId = foodId;
    }

    public String getWaktuMakan() {
        return waktuMakan;
    }

    public void setWaktuMakan(String waktuMakan) {
        if (!isValidWaktuMakan(waktuMakan)) {
            throw new IllegalArgumentException(
                "Waktu makan tidak valid: '" + waktuMakan
                    + "'. Gunakan salah satu: Sarapan, Makan Siang, Makan Malam, atau Camilan."
            );
        }
        this.waktuMakan = waktuMakan.trim();
    }

    public double getJumlahPorsi() {
        return jumlahPorsi;
    }

    public void setJumlahPorsi(double jumlahPorsi) {
        if (Double.isNaN(jumlahPorsi) || Double.isInfinite(jumlahPorsi) || jumlahPorsi <= 0.0) {
            throw new IllegalArgumentException(
                "Jumlah porsi harus lebih dari 0 dan bukan NaN atau Infinite."
            );
        }
        this.jumlahPorsi = jumlahPorsi;
    }

    @Override
    public String getRingkasan() {
        return String.format("%s - Food #%d (%.2f porsi)", waktuMakan, foodId, jumlahPorsi);
    }

    @Override
    public String toString() {
        return String.format(
            "MealPlanItem{id=%d, mealPlanId=%d, foodId=%d, waktuMakan='%s', jumlahPorsi=%.2f}",
            getId(), mealPlanId, foodId, waktuMakan, jumlahPorsi
        );
    }
}
