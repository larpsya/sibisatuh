package com.mycompany.sibisatuh;

import java.io.Serializable;

public class Pengguna implements Serializable {
    private static final long serialVersionUID = 1L;

    private String idPengguna;
    private String nama;
    private String email;

    public Pengguna(String idPengguna, String nama) {
        this(idPengguna, nama, "-");
    }

    public Pengguna(String idPengguna, String nama, String email) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.email = email;
    }

    public String getIdPengguna() { return idPengguna; }
    public String getNama() { return nama; }
    public String getEmail() { return (email == null || email.isBlank()) ? "-" : email; }
}