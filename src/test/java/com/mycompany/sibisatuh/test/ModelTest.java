package com.mycompany.sibisatuh.test;

import com.mycompany.sibisatuh.model.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

public class ModelTest {
    public static void main(String[] args) {
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST SIBISATUH ===");

        // TC-01 (Positive): Pembuatan objek Makanan valid
        try {
            Makanan makanan = new Makanan("Dada Ayam Panggang", 330, 200);
            assert "Dada Ayam Panggang".equals(makanan.getNamaItem()) : "Nama item tidak sesuai";
            System.out.println("[PASS] TC-01: Pembuatan objek Makanan valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-01: " + e.getMessage());
        }

        // TC-02 (Negative): Menolak kalori di luar rentang 1 - 10000 kkal
        try {
            new Makanan("Makanan Ekstrem", 15000, 500);
            System.out.println("[FAIL] TC-02: Seharusnya melempar IllegalArgumentException.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-02: Kalori di luar batas ditolak -> " + e.getMessage());
        }

        // TC-03 (Negative): Menolak kadar gula Cemilan negatif
        try {
            new Cemilan("Biskuit Oat", 120, -5);
            System.out.println("[FAIL] TC-03: Seharusnya menolak kadar gula negatif.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-03: Validasi kadar gula Cemilan tepat -> " + e.getMessage());
        }

        // TC-04 (Encapsulation): Daftar konsumsi read-only & getJumlahKonsumsi akurat
        try {
            Sistem model = new Sistem("Uji Enkapsulasi", "test_db.dat", "test_log.txt");
            model.tambahKonsumsi(new Minuman("Whey Isolate", 130, 300));
            assert model.getJumlahKonsumsi() == 1 : "Jumlah konsumsi seharusnya 1";
            List<KonsumsiHarian> readOnly = model.getDaftarKonsumsi();
            readOnly.clear();
            System.out.println("[FAIL] TC-04: Seharusnya melempar UnsupportedOperationException.");
        } catch (UnsupportedOperationException e) {
            System.out.println("[PASS] TC-04: Enkapsulasi unmodifiableList & getJumlahKonsumsi valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-04: " + e.getMessage());
        }

        // TC-05 (Negative): Penolakan duplikasi ID Pengguna di Model
        try {
            Sistem model = new Sistem("Uji Pengguna", "test_db.dat", "test_log.txt");
            model.tambahPengguna(new Pengguna("USR01", "Rasya Fadilah", "rasya@unila.ac.id"));
            model.tambahPengguna(new Pengguna("USR01", "Rasya Kedua", "rasya2@unila.ac.id"));
            System.out.println("[FAIL] TC-05: Seharusnya menolak duplikasi ID pengguna.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-05: Duplikasi ID pengguna ditolak di Model.");
        }

        // TC-06 (Integration): Persistensi File I/O (.dat dan log .txt)
        String fileDbUji = "test_sibisatuh.dat";
        String fileLogUji = "test_log_konsumsi.txt";
        try {
            Sistem modelSimpan = new Sistem("Uji I/O", fileDbUji, fileLogUji);
            modelSimpan.tambahKonsumsi(new Makanan("Nasi Putih & Telur", 420, 250));
            modelSimpan.tambahPengguna(new Pengguna("USR99", "Muhammad Rasya", "syra@unila.ac.id"));
            modelSimpan.prosesPencernaan("USR99", 0, LocalDate.now());
            modelSimpan.simpanDataKeFile();

            Sistem modelMuat = new Sistem("Uji I/O", fileDbUji, fileLogUji);
            modelMuat.muatDataDariFile();
            KonsumsiHarian ditemukan = modelMuat.cariKonsumsiObjek("Nasi Putih & Telur");
            assert ditemukan != null && modelMuat.getJumlahKonsumsi() == 1 : "Asupan gagal dimuat";
            assert modelMuat.getJumlahPengguna() == 1 : "Pengguna gagal dimuat";
            assert modelMuat.bacaLogAktivitasTeks().contains("USR99") : "Log konsumsi tidak tercatat";
            System.out.println("[PASS] TC-06: Integrasi File I/O (.dat & .txt) berhasil.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-06: " + e.getMessage());
        } finally {
            new File(fileDbUji).delete();
            new File(fileLogUji).delete();
        }
    }
}