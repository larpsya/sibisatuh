package com.mycompany.sibisatuh.model;

import java.io.Serializable;

public class Kalkulator implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String jenisAlgoritma;
    private final double targetMaksimal;

    public Kalkulator(String jenisAlgoritma, double targetMaksimal) {
        this.jenisAlgoritma = jenisAlgoritma;
        this.targetMaksimal = targetMaksimal;
    }

    public String getJenisAlgoritma() { return jenisAlgoritma; }
    public double getTargetMaksimal() { return targetMaksimal; }

    public void aktifkanKalkulator() {
        System.out.println("-> [Kalkulator] Algoritma: " + jenisAlgoritma
                + " | Target Harian: " + targetMaksimal + " kkal");
    }
}