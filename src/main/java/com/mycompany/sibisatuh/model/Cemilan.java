package com.mycompany.sibisatuh.model;

public class Cemilan extends KonsumsiHarian implements DapatDisimpan {
    private static final long serialVersionUID = 1L;
    private final double kadarGulaGram;

    public Cemilan(String namaItem, double kalori, double kadarGulaGram) {
        super(namaItem, kalori);
        if (kadarGulaGram < 0) {
            throw new IllegalArgumentException("Kadar gula cemilan (gram) tidak boleh negatif.");
        }
        this.kadarGulaGram = kadarGulaGram;
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Cemilan] %s | %.1f kkal | Gula: %.1f g", namaItem, kalori, kadarGulaGram);
    }

    @Override
    public void caraKonsumsi() {
        System.out.println("-> Dikonsumsi dalam porsi terkontrol sebagai selingan.");
    }

    @Override
    public void panduanPenyimpanan() {
        System.out.println("-> Simpan di toples kedap udara agar tetap renyah.");
    }
}