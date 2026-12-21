package com.bodyweightplanner.model;

public class Food extends CatalogItem {
    private double hargaEstimasi;
    private double protein;
    private double karbo;
    private double lemak;
    private String satuanPorsi;

    public Food() {
        this.satuanPorsi = "1 porsi";
    }

    public Food(String namaMakanan, double hargaEstimasi, double kalori,
                double protein, double karbo, double lemak, String satuanPorsi) {
        setNamaMakanan(namaMakanan);
        setHargaEstimasi(hargaEstimasi);
        setKalori(kalori);
        setProtein(protein);
        setKarbo(karbo);
        setLemak(lemak);
        setSatuanPorsi(satuanPorsi);
    }

    public Food(int id, String namaMakanan, double hargaEstimasi, double kalori,
                double protein, double karbo, double lemak, String satuanPorsi) {
        this(namaMakanan, hargaEstimasi, kalori, protein, karbo, lemak, satuanPorsi);
        setId(id);
    }

    private void validateNonNegative(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
            throw new IllegalArgumentException(fieldName + " tidak boleh bernilai negatif atau tidak valid.");
        }
    }

    public String getNamaMakanan() {
        return getNama();
    }

    public void setNamaMakanan(String namaMakanan) {
        if (namaMakanan == null || namaMakanan.isBlank()) {
            throw new IllegalArgumentException("Nama makanan tidak boleh kosong.");
        }
        setNama(namaMakanan);
    }

    public double getHargaEstimasi() {
        return hargaEstimasi;
    }

    public void setHargaEstimasi(double hargaEstimasi) {
        validateNonNegative(hargaEstimasi, "Harga estimasi");
        this.hargaEstimasi = hargaEstimasi;
    }

    @Override
    public double getKalori() {
        return super.getKalori();
    }

    @Override
    public void setKalori(double kalori) {
        validateNonNegative(kalori, "Kalori");
        super.setKalori(kalori);
    }

    public double getProtein() {
        return protein;
    }

    public void setProtein(double protein) {
        validateNonNegative(protein, "Protein");
        this.protein = protein;
    }

    public double getKarbo() {
        return karbo;
    }

    public void setKarbo(double karbo) {
        validateNonNegative(karbo, "Karbohidrat");
        this.karbo = karbo;
    }

    public double getLemak() {
        return lemak;
    }

    public void setLemak(double lemak) {
        validateNonNegative(lemak, "Lemak");
        this.lemak = lemak;
    }

    public String getSatuanPorsi() {
        return satuanPorsi;
    }

    public void setSatuanPorsi(String satuanPorsi) {
        if (satuanPorsi == null || satuanPorsi.isBlank()) {
            this.satuanPorsi = "1 porsi";
        } else {
            this.satuanPorsi = satuanPorsi.trim();
        }
    }

    @Override
    public String getTipeKalori() {
        return "Kalori Masuk";
    }

    @Override
    public String getRingkasan() {
        return String.format("%s [%s] - %.0f kkal | Rp %.0f (%s)",
                getNamaMakanan(), getTipeKalori(), getKalori(), hargaEstimasi, satuanPorsi);
    }

    @Override
    public String toString() {
        return String.format("%s (%.0f kkal | Rp %.0f)", getNamaMakanan(), getKalori(), hargaEstimasi);
    }
}