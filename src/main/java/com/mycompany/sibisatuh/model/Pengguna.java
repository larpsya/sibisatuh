package com.mycompany.sibisatuh.model;

import java.io.Serializable;

public class Pengguna implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String POLA_ID = "[A-Za-z0-9]{4,10}";
    public static final String POLA_EMAIL = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    private static final int PANJANG_MINIMAL_NAMA = 3;

    private final String idPengguna;
    private final String nama;
    private final String email;

    public Pengguna(String idPengguna, String nama) {
        validasiIdDanNama(idPengguna, nama);
        this.idPengguna = idPengguna.trim();
        this.nama = nama.trim();
        this.email = "-";
    }

    public Pengguna(String idPengguna, String nama, String email) {
        validasiIdDanNama(idPengguna, nama);
        if (email == null || !email.trim().matches(POLA_EMAIL)) {
            throw new IllegalArgumentException("Format email tidak valid (contoh: rasya@gmail.com).");
        }
        this.idPengguna = idPengguna.trim();
        this.nama = nama.trim();
        this.email = email.trim();
    }

    private void validasiIdDanNama(String id, String nama) {
        if (id == null || !id.trim().matches(POLA_ID)) {
            throw new IllegalArgumentException("ID Pengguna harus 4-10 karakter huruf/angka tanpa spasi.");
        }
        if (nama == null || nama.trim().length() < PANJANG_MINIMAL_NAMA) {
            throw new IllegalArgumentException("Nama lengkap minimal " + PANJANG_MINIMAL_NAMA + " karakter.");
        }
    }

    public String getIdPengguna() { return idPengguna; }
    public String getNama() { return nama; }
    public String getEmail() { return (email == null || email.isBlank()) ? "-" : email; }
}