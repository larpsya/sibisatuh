package com.mycompany.sibisatuh;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class KonsumsiHarian implements Serializable {
    private static final long serialVersionUID = 1L;

    private String namaItem;
    private double kalori;

    // Atribut tambahan untuk menampung variasi Form Input
    protected String kategori = "Harian";
    protected LocalDate tanggalKonsumsi;
    protected String catatan = "-";
    protected boolean sesuaiTarget = true;

    public KonsumsiHarian(String namaItem, double kalori) throws Exception {
        if (kalori <= 0 || kalori > 10000) {
            throw new IllegalArgumentException("Nilai kalori harus berada di antara 1 hingga 10.000 kkal!");
        }
        this.namaItem = namaItem;
        this.kalori = kalori;
    }

    public String getNamaItem() { return this.namaItem; }
    public double getKalori() { return this.kalori; }

    public String getKategori() { return (kategori == null) ? "Harian" : kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public LocalDate getTanggalKonsumsi() { return tanggalKonsumsi; }
    public void setTanggalKonsumsi(LocalDate tanggalKonsumsi) { this.tanggalKonsumsi = tanggalKonsumsi; }

    public String getCatatan() { return (catatan == null || catatan.isBlank()) ? "-" : catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public boolean isSesuaiTarget() { return sesuaiTarget; }
    public void setSesuaiTarget(boolean sesuaiTarget) { this.sesuaiTarget = sesuaiTarget; }

    public void tampilkanInfo() {
        System.out.printf("Item: %-20s | Kalori: %,.1f kcal%n", this.namaItem, this.kalori);
    }

    public String getInfoTeks() {
        return String.format("Item: %s | Kalori: %.1f kkal", this.namaItem, this.kalori);
    }

    public String getDetailLengkap() {
        String tgl = (tanggalKonsumsi != null) ? tanggalKonsumsi.toString() : "-";
        String status = sesuaiTarget ? "Sesuai target diet/makro harian" : "Cheat meal / Di luar target";
        return getInfoTeks()
                + "\nKategori Waktu   : " + getKategori()
                + "\nTanggal Konsumsi : " + tgl
                + "\nStatus Target    : " + status
                + "\nCatatan Gizi     : " + getCatatan();
    }

    public abstract void caraKonsumsi();
}