package com.bodyweightplanner.model;

/**
 * Abstract class turunan {@link BaseEntity} untuk item katalog yang memiliki
 * nama dan nilai kalori (baik kalori masuk seperti {@link Food} maupun kalori
 * terbakar seperti {@link Workout}).
 */
public abstract class CatalogItem extends BaseEntity {

    private String nama;
    private double kalori;

    protected CatalogItem() {
        super();
    }

    protected CatalogItem(int id, String nama, double kalori) {
        super(id);
        setNama(nama);
        setKalori(kalori);
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama item katalog tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public double getKalori() {
        return kalori;
    }

    public void setKalori(double kalori) {
        if (Double.isNaN(kalori) || Double.isInfinite(kalori) || kalori < 0) {
            throw new IllegalArgumentException("Nilai kalori tidak boleh negatif atau tidak valid.");
        }
        this.kalori = kalori;
    }

    /**
     * Menentukan jenis kontribusi kalori item katalog (contoh: "Kalori Masuk" / "Kalori Terbakar").
     */
    public abstract String getTipeKalori();
}
