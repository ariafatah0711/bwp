package com.bodyweightplanner.model;

public enum GoalType {
    BULKING("Bulking"),
    CUTTING("Cutting"),
    MAINTAIN("Maintain");

    private final String dbValue;

    GoalType(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static GoalType fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Tipe goal tidak boleh kosong.");
        }
        String normalized = value.trim();
        for (GoalType goal : values()) {
            if (goal.dbValue.equalsIgnoreCase(normalized) || goal.name().equalsIgnoreCase(normalized)) {
                return goal;
            }
        }
        throw new IllegalArgumentException(
                "Tipe goal tidak valid: " + value + " (gunakan Bulking, Cutting, atau Maintain)."
        );
    }

    @Override
    public String toString() {
        return dbValue;
    }
}