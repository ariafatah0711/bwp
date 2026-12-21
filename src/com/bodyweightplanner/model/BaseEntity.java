package com.bodyweightplanner.model;

/**
 * Abstract base class untuk seluruh entitas model pada Bodyweight Planner.
 * Menerapkan konsep Abstraction, Encapsulation, dan Inheritance sesuai ketentuan PBO.
 */
public abstract class BaseEntity {

    private int id;

    protected BaseEntity() {
        this.id = 0;
    }

    protected BaseEntity(int id) {
        setId(id);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID tidak boleh negatif.");
        }
        this.id = id;
    }

    /**
     * Method abstract yang wajib diimplementasikan setiap subclass untuk
     * menampilkan ringkasan objek secara polimorfik.
     */
    public abstract String getRingkasan();
}
