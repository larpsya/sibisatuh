package com.mycompany.sibisatuh.model;

public class Minuman extends KonsumsiHarian implements DapatDisimpan, DapatDinilai {
    private static final long serialVersionUID = 1L;
    private final double volumeMl;

    public Minuman(String namaItem, double kalori, double volumeMl) {
        super(namaItem, kalori);
        if (volumeMl <= 0) {
            throw new IllegalArgumentException("Volume minuman (ml) harus lebih dari 0.");
        }
        this.volumeMl = volumeMl;
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Minuman] %s | %.1f kkal | Volume: %.0f ml", namaItem, kalori, volumeMl);
    }

    @Override
    public void caraKonsumsi() {
        System.out.println("-> Diminum bertahap untuk menjaga hidrasi tubuh.");
    }

    @Override
    public void panduanPenyimpanan() {
        System.out.println("-> Tutup botol rapat dan hindari paparan sinar matahari langsung.");
    }

    @Override
    public void beriRating(int bintang) {
        System.out.println("-> [ULASAN MINUMAN] " + namaItem + " mendapat rating " + bintang + "/5 Bintang.");
    }
}