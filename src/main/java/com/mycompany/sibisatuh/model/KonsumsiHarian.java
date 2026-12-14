package com.mycompany.sibisatuh.model;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class KonsumsiHarian implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final double KALORI_MINIMAL = 1.0;
    public static final double KALORI_MAKSIMAL = 10000.0;

    protected String namaItem;
    protected double kalori;
    protected String kategori = "Harian";
    protected LocalDate tanggalKonsumsi;
    protected String catatan = "-";
    protected boolean sesuaiTarget = true;
    public static int totalAsupanDibuat = 0;

    public KonsumsiHarian(String namaItem, double kalori) {
        if (namaItem == null || namaItem.isBlank()) {
            throw new IllegalArgumentException("Nama item asupan tidak boleh kosong.");
        }
        if (kalori < KALORI_MINIMAL || kalori > KALORI_MAKSIMAL) {
            throw new IllegalArgumentException(
                    "Nilai kalori harus antara " + KALORI_MINIMAL + " hingga " + KALORI_MAKSIMAL + " kkal!");
        }
        this.namaItem = namaItem.trim();
        this.kalori = kalori;
        totalAsupanDibuat++;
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