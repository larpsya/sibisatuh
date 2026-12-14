package com.mycompany.sibisatuh.model;

public class Makanan extends KonsumsiHarian implements DapatDisimpan, DapatDinilai {
    private static final long serialVersionUID = 1L;
    private final double beratGram;

    public Makanan(String namaItem, double kalori, double beratGram) {
        super(namaItem, kalori);
        if (beratGram <= 0) {
            throw new IllegalArgumentException("Berat porsi makanan (gram) harus lebih dari 0.");
        }
        this.beratGram = beratGram;
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Makanan] %s | %.1f kkal | Porsi: %.0f g", namaItem, kalori, beratGram);
    }

    @Override
    public void caraKonsumsi() {
        System.out.println("-> Dikonsumsi langsung sebagai hidangan utama.");
    }

    @Override
    public void panduanPenyimpanan() {
        System.out.println("-> Simpan dalam wadah tertutup rapat di suhu ruang/sejuk.");
    }

    @Override
    public void beriRating(int bintang) {
        System.out.println("-> [ULASAN MAKANAN] " + namaItem + " mendapat rating " + bintang + "/5 Bintang.");
    }
}