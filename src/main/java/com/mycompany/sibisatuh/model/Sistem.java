// Sistem.java
package com.mycompany.sibisatuh.model;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Mengelola koleksi {@link KonsumsiHarian}, data {@link Pengguna}, aturan validasi bisnis,
 * pencatatan aktivitas konsumsi, serta penyimpanan data persisten berbasis File I/O.
 *
 * @author Muhammad Rasya Fadilah (2517051047)
 * @version 2.0
 */
public class Sistem {
    private static final String DEFAULT_FILE_DATABASE = "data_sibisatuh.dat";
    private static final String DEFAULT_FILE_LOG = AktivitasKonsumsi.DEFAULT_FILE_LOG;
    private static final int RATING_MINIMAL = 1;
    private static final int RATING_MAKSIMAL = 5;
    private static final int PANJANG_MINIMAL_NAMA_SISTEM = 3;

    private String namaAplikasi;
    private final String fileDatabase;
    private final String fileLog;
    private final Kalkulator kalkulatorHarian;
    private ArrayList<KonsumsiHarian> daftarKonsumsi;
    private HashMap<String, Pengguna> dataPengguna;

    public Sistem(String namaAplikasi) {
        this(namaAplikasi, DEFAULT_FILE_DATABASE, DEFAULT_FILE_LOG);
    }

    public Sistem(String namaAplikasi, String fileDatabase, String fileLog) {
        this.namaAplikasi = namaAplikasi;
        this.fileDatabase = fileDatabase;
        this.fileLog = fileLog;
        this.kalkulatorHarian = new Kalkulator("TDEE & Makro Harian", 2200.0);
        this.daftarKonsumsi = new ArrayList<>();
        this.dataPengguna = new HashMap<>();
    }

    public void bukaAplikasi() {
        System.out.println("=== MEMBUKA " + namaAplikasi.toUpperCase() + " ===");
        kalkulatorHarian.aktifkanKalkulator();
    }

    public String getNamaAplikasi() { return this.namaAplikasi; }

    public void setNamaAplikasi(String namaAplikasi) {
        if (namaAplikasi == null || namaAplikasi.trim().length() < PANJANG_MINIMAL_NAMA_SISTEM) {
            throw new IllegalArgumentException(
                    "Nama sistem minimal " + PANJANG_MINIMAL_NAMA_SISTEM + " karakter.");
        }
        this.namaAplikasi = namaAplikasi.trim();
    }

    public int getJumlahKonsumsi() { return this.daftarKonsumsi.size(); }
    public int getJumlahPengguna() { return this.dataPengguna.size(); }
    public double getTargetKaloriHarian() { return kalkulatorHarian.getTargetMaksimal(); }
    public double hitungTotalKalori() {
        File berkasLog = new File(fileLog);
        if (!berkasLog.exists()) {
            return 0;
        }
        double total = 0;
        try (Scanner mesinBaca = new Scanner(berkasLog)) {
            while (mesinBaca.hasNextLine()) {
                String baris = mesinBaca.nextLine();
                int buka = baris.lastIndexOf("(");
                int tutup = baris.lastIndexOf(" kkal)");
                if (buka != -1 && tutup > buka) {
                    total += Double.parseDouble(baris.substring(buka + 1, tutup));
                }
            }
        } catch (Exception e) {
            return 0;
        }
        return total;
    }
    public boolean isIdPenggunaTerdaftar(String id) { return dataPengguna.containsKey(id); }
    public Pengguna getPengguna(String id) { return dataPengguna.get(id); }

    public KonsumsiHarian getKonsumsiInt(int index) {
        if (index < 0 || index >= daftarKonsumsi.size()) {
            throw new IndexOutOfBoundsException("Indeks asupan tidak valid.");
        }
        return daftarKonsumsi.get(index);
    }

    public List<KonsumsiHarian> getDaftarKonsumsi() {
        return Collections.unmodifiableList(this.daftarKonsumsi);
    }

    public List<Pengguna> getDaftarPengguna() {
        return Collections.unmodifiableList(new ArrayList<>(this.dataPengguna.values()));
    }

    public void tambahKonsumsi(KonsumsiHarian itemBaru) {
        if (itemBaru == null) {
            throw new IllegalArgumentException("Objek asupan tidak boleh null.");
        }
        daftarKonsumsi.add(itemBaru);
    }

    public void tambahPengguna(Pengguna userBaru) {
        if (userBaru == null) {
            throw new IllegalArgumentException("Objek pengguna tidak boleh null.");
        }
        if (dataPengguna.containsKey(userBaru.getIdPengguna())) {
            throw new IllegalArgumentException(
                    "ID " + userBaru.getIdPengguna() + " sudah terdaftar (duplikasi ditolak).");
        }
        dataPengguna.put(userBaru.getIdPengguna(), userBaru);
    }

    public void hapusKonsumsi(int index) {
        if (index < 0 || index >= daftarKonsumsi.size()) {
            throw new IndexOutOfBoundsException("Indeks asupan tidak valid.");
        }
        daftarKonsumsi.remove(index);
        KonsumsiHarian.totalAsupanDibuat = daftarKonsumsi.size();
    }

    public KonsumsiHarian cariKonsumsiObjek(String nama) throws KonsumsiException {
        if (nama == null || nama.isBlank()) {
            throw new KonsumsiException("Nama pencarian tidak boleh kosong.");
        }
        for (KonsumsiHarian k : daftarKonsumsi) {
            if (k.getNamaItem().equalsIgnoreCase(nama.trim())) {
                return k;
            }
        }
        throw new KonsumsiException("Asupan dengan nama '" + nama + "' tidak terdaftar di sistem.");
    }

    public boolean apakahDapatDinilai(int index) {
        return getKonsumsiInt(index) instanceof DapatDinilai;
    }

    public void beriRatingKonsumsi(int index, int bintang) {
        if (bintang < RATING_MINIMAL || bintang > RATING_MAKSIMAL) {
            throw new IllegalArgumentException(
                    "Rating harus bernilai antara " + RATING_MINIMAL + " hingga " + RATING_MAKSIMAL + ".");
        }
        KonsumsiHarian target = getKonsumsiInt(index);
        if (!(target instanceof DapatDinilai)) {
            throw new IllegalStateException(
                    "Asupan \"" + target.getNamaItem() + "\" tidak menerapkan kontrak DapatDinilai.");
        }
        ((DapatDinilai) target).beriRating(bintang);
    }

    /**
     * Memvalidasi aturan bisnis pencatatan konsumsi dan menulis log ke berkas teks.
     *
     * @param idPengguna    ID pengguna terdaftar
     * @param indexKonsumsi indeks asupan yang dikonsumsi
     * @param tanggal       tanggal konsumsi
     * @return ringkasan struk pencernaan untuk ditampilkan pada antarmuka
     * @throws IOException              jika gagal menulis log ke berkas teks
     * @throws IllegalArgumentException jika pengguna tidak ditemukan atau parameter kosong
     */
    public String prosesPencernaan(String idPengguna, int indexKonsumsi, LocalDate tanggal) throws IOException {
        if (idPengguna == null || idPengguna.isBlank() || tanggal == null) {
            throw new IllegalArgumentException("ID pengguna dan tanggal konsumsi wajib diisi.");
        }
        Pengguna user = dataPengguna.get(idPengguna.trim());
        if (user == null) {
            throw new IllegalArgumentException(
                    "ID \"" + idPengguna + "\" belum terdaftar. Daftarkan di tab Manajemen Pengguna terlebih dahulu.");
        }
        KonsumsiHarian item = getKonsumsiInt(indexKonsumsi);
        return AktivitasKonsumsi.catatKonsumsi(user, item, tanggal, fileLog);
    }

    /**
     * Menyimpan koleksi asupan dan data pengguna ke berkas biner (.dat) menggunakan try-with-resources.
     *
     * @throws IOException jika terjadi kegagalan penulisan berkas
     */
    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileDatabase))) {
            oos.writeObject(this.daftarKonsumsi);
            oos.writeObject(this.dataPengguna);
        }
    }

    /**
     * Memuat koleksi asupan dan data pengguna dari berkas biner (.dat).
     *
     * @throws IOException            jika terjadi kegagalan pembacaan berkas
     * @throws ClassNotFoundException jika definisi kelas serialisasi tidak ditemukan
     */
    @SuppressWarnings("unchecked")
    public void muatDataDariFile() throws IOException, ClassNotFoundException {
        File fileDb = new File(fileDatabase);
        if (!fileDb.exists()) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileDb))) {
            this.daftarKonsumsi = (ArrayList<KonsumsiHarian>) ois.readObject();
            this.dataPengguna = (HashMap<String, Pengguna>) ois.readObject();
            KonsumsiHarian.totalAsupanDibuat = this.daftarKonsumsi.size();
        }
    }

    public String bacaLogAktivitasTeks() {
        File berkasLog = new File(fileLog);
        if (!berkasLog.exists()) {
            return "Belum ada catatan pencernaan pada " + fileLog + ".";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(berkasLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }
}