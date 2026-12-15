package com.mycompany.sibisatuh.controller;

import com.mycompany.sibisatuh.model.*;
import com.mycompany.sibisatuh.view.DialogHelper;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.*;

/**
 * Mengendalikan interaksi antarmuka Dashboard SIBISATUH, memvalidasi input form,
 * dan menyinkronkan tampilan dengan lapisan {@link Sistem} (Model).
 *
 * @author Muhammad Rasya Fadilah (2517051047)
 * @version 2.0
 */
public class DashboardController {
    private static final String STYLE_ERROR_BORDER = "-fx-border-color: #dc2626;";
    private static final int PANJANG_MINIMAL_TEKS = 3;
    private static final List<String> DAFTAR_KATEGORI =
            List.of("Sarapan", "Makan Siang", "Makan Malam", "Pre-Workout", "Post-Workout", "Harian");

    private Sistem sistemGizi;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    @FXML private Label lblJudulAplikasi;
    @FXML private Label lblPenggunaAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    @FXML private ToggleGroup tgJenisAsupan;
    @FXML private RadioButton rbMakanan;
    @FXML private RadioButton rbMinuman;
    @FXML private RadioButton rbCemilan;

    @FXML private TextField tfNamaItem;
    @FXML private Label lblErrorNama;
    @FXML private TextField tfKalori;
    @FXML private Label lblErrorKalori;
    @FXML private ComboBox<String> cbKategori;
    @FXML private Label lblErrorKategori;
    @FXML private DatePicker dpTanggalKonsumsi;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private Label lblErrorKhusus;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkSesuaiTarget;

    @FXML private TextField tfCariAsupan;
    @FXML private ListView<String> lvAsupan;

    @FXML private TextField tfIdPengguna;
    @FXML private Label lblErrorId;
    @FXML private TextField tfNamaPengguna;
    @FXML private Label lblErrorNamaPengguna;
    @FXML private TextField tfEmail;
    @FXML private Label lblErrorEmail;
    @FXML private CheckBox chkSetujuAturan;
    @FXML private Label lblErrorSetuju;
    @FXML private ListView<String> lvPengguna;

    @FXML private TextField tfIdKonsumsi;
    @FXML private ComboBox<String> cbPilihAsupan;
    @FXML private DatePicker dpTanggalMakan;
    @FXML private TextArea taLogKonsumsi;

    @FXML
    public void initialize() {
        cbKategori.getItems().addAll(DAFTAR_KATEGORI);
        dpTanggalKonsumsi.setValue(LocalDate.now());
        dpTanggalMakan.setValue(LocalDate.now());
    }

    public void initData(Sistem sistem, String namaAkun, Runnable onLogout) {
        this.sistemGizi = sistem;
        this.onLogoutCallback = onLogout;
        lblJudulAplikasi.setText(sistemGizi.getNamaAplikasi().toUpperCase());
        lblPenggunaAktif.setText("Akun: " + namaAkun);
        refreshSemuaTampilan();
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbMakanan.isSelected()) {
            lblKhusus.setText("Porsi (gram):");
            tfKhusus.setPromptText("Contoh: 200");
        } else if (rbMinuman.isSelected()) {
            lblKhusus.setText("Volume (ml):");
            tfKhusus.setPromptText("Contoh: 250");
        } else {
            lblKhusus.setText("Kadar Gula (gram):");
            tfKhusus.setPromptText("Contoh: 12");
        }
        lblErrorKhusus.setText("");
        tfKhusus.setStyle("");
    }

    @FXML
    private void handleAksiAsupan(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahAsupan".equals(sumber.getId())) {
            prosesTambahAsupan();
        } else if ("btnResetAsupan".equals(sumber.getId())) {
            resetFormAsupan();
            lblStatusBar.setText("Form asupan dibersihkan.");
        }
    }

    @FXML
    private void handleKeyFormAsupan(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahAsupan();
        }
    }

    private void prosesTambahAsupan() {
        if (!validasiInputAsupan()) {
            return;
        }
        try {
            KonsumsiHarian asupanBaru = buatAsupanDariForm();
            String namaTersimpan = asupanBaru.getNamaItem();
            sistemGizi.tambahKonsumsi(asupanBaru);

            resetFormAsupan();
            refreshSemuaTampilan();
            lblStatusBar.setText("Asupan \"" + namaTersimpan + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Data asupan berhasil ditambahkan ke " + sistemGizi.getNamaAplikasi() + ".");
        } catch (NumberFormatException e) {
            setErrorField(tfKalori, lblErrorKalori, "Pastikan kalori dan ukuran berupa angka valid.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi",
                    "Kolom Kalori dan Porsi/Volume/Gula hanya boleh diisi angka.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfKalori, lblErrorKalori, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar",
                    "Nilai Di Luar Rentang", e.getMessage());
        }
    }

    private boolean validasiInputAsupan() {
        bersihkanErrorAsupan();
        boolean isValid = true;

        String nama = tfNamaItem.getText().trim();
        if (nama.isEmpty()) {
            setErrorField(tfNamaItem, lblErrorNama, "Nama item wajib diisi.");
            isValid = false;
        } else if (nama.length() < PANJANG_MINIMAL_TEKS) {
            setErrorField(tfNamaItem, lblErrorNama,
                    "Nama item minimal " + PANJANG_MINIMAL_TEKS + " karakter.");
            isValid = false;
        }

        if (tfKalori.getText().trim().isEmpty()) {
            setErrorField(tfKalori, lblErrorKalori, "Kalori wajib diisi.");
            isValid = false;
        }

        if (cbKategori.getValue() == null) {
            cbKategori.setStyle(STYLE_ERROR_BORDER);
            lblErrorKategori.setText("Silakan pilih waktu makan.");
            isValid = false;
        }

        LocalDate tanggal = dpTanggalKonsumsi.getValue();
        if (tanggal == null) {
            dpTanggalKonsumsi.setStyle(STYLE_ERROR_BORDER);
            lblErrorTanggal.setText("Tanggal konsumsi wajib dipilih.");
            isValid = false;
        } else if (tanggal.isAfter(LocalDate.now())) {
            dpTanggalKonsumsi.setStyle(STYLE_ERROR_BORDER);
            lblErrorTanggal.setText("Tanggal tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (tfKhusus.getText().trim().isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Kolom ukuran porsi/volume/gula wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Asupan Belum Lengkap",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan.");
        }
        return isValid;
    }

    private KonsumsiHarian buatAsupanDariForm() {
        String nama = tfNamaItem.getText().trim();
        double kalori = Double.parseDouble(tfKalori.getText().trim());
        double nilaiKhusus = Double.parseDouble(tfKhusus.getText().trim());

        KonsumsiHarian asupanBaru;
        if (rbMakanan.isSelected()) {
            asupanBaru = new Makanan(nama, kalori, nilaiKhusus);
        } else if (rbMinuman.isSelected()) {
            asupanBaru = new Minuman(nama, kalori, nilaiKhusus);
        } else {
            asupanBaru = new Cemilan(nama, kalori, nilaiKhusus);
        }

        asupanBaru.setKategori(cbKategori.getValue());
        asupanBaru.setTanggalKonsumsi(dpTanggalKonsumsi.getValue());
        asupanBaru.setCatatan(taCatatan.getText().trim());
        asupanBaru.setSesuaiTarget(chkSesuaiTarget.isSelected());
        return asupanBaru;
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListAsupan(tfCariAsupan.getText());
        lblStatusBar.setText("Filter aktif: \"" + tfCariAsupan.getText() + "\"");
    }

    @FXML
    private void handleKlikDaftarAsupan(MouseEvent event) {
        int idxList = lvAsupan.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) return;

        KonsumsiHarian terpilih = sistemGizi.getKonsumsiInt(indeksTampil.get(idxList));
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Asupan",
                    terpilih.getNamaItem(), terpilih.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f) — Gunakan tombol di bawah untuk Rating/Hapus.",
                    terpilih.getNamaItem(), event.getX(), event.getY()));
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Asupan (Exact)", "Pencarian Nama Asupan Tepat",
                "Masukkan nama lengkap asupan:", "");

        hasil.ifPresent(namaCari -> {
            if (namaCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong", "Nama pencarian tidak boleh kosong.");
                return;
            }
            try {
                KonsumsiHarian ditemukan = sistemGizi.cariKonsumsiObjek(namaCari);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Asupan Ditemukan",
                        ditemukan.getNamaItem(), ditemukan.getDetailLengkap());
            } catch (KonsumsiException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan",
                        "Custom Exception Tertangkap", e.getMessage());
            }
        });
    }

    @FXML
    private void handleBeriRating(ActionEvent event) {
        int idxList = lvAsupan.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan",
                    "Pilih terlebih dahulu satu asupan pada daftar sebelum memberi rating.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        KonsumsiHarian terpilih = sistemGizi.getKonsumsiInt(idxAsli);
        if (!sistemGizi.apakahDapatDinilai(idxAsli)) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Didukung",
                    "Asupan \"" + terpilih.getNamaItem() + "\" tidak menerapkan kontrak DapatDinilai.");
            return;
        }

        Optional<Integer> hasilRating = DialogHelper.tampilkanPilihan(
                "Beri Rating Asupan", "Ulasan Rasa & Gizi: " + terpilih.getNamaItem(),
                "Pilih jumlah bintang (1 - 5):", 5, List.of(1, 2, 3, 4, 5));

        hasilRating.ifPresent(bintang -> {
            try {
                sistemGizi.beriRatingKonsumsi(idxAsli, bintang);
                lblStatusBar.setText("Rating " + bintang + "/5 diberikan untuk \"" + terpilih.getNamaItem() + "\".");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Rating Tersimpan",
                        "Terima kasih! Anda memberi " + bintang + "/5 bintang untuk \"" + terpilih.getNamaItem() + "\".");
            } catch (IllegalArgumentException | IllegalStateException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Memberi Rating", e.getMessage());
            }
        });
    }

    @FXML
    private void handleHapusAsupan(ActionEvent event) {
        int idxList = lvAsupan.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih asupan yang ingin dihapus dari daftar terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        KonsumsiHarian target = sistemGizi.getKonsumsiInt(idxAsli);
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Asupan: " + target.getNamaItem(),
                "Apakah Anda yakin ingin menghapus data asupan ini secara permanen?");

        if (setuju) {
            sistemGizi.hapusKonsumsi(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Asupan \"" + target.getNamaItem() + "\" telah dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data asupan berhasil dihapus.");
        }
    }

    @FXML
    private void handleAksiPengguna(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetPengguna".equals(sumber.getId())) {
            resetFormPengguna();
            return;
        }
        prosesDaftarPengguna();
    }

    private void prosesDaftarPengguna() {
        if (!validasiFormPengguna()) {
            return;
        }
        String id = tfIdPengguna.getText().trim();
        String nama = tfNamaPengguna.getText().trim();
        String email = tfEmail.getText().trim();

        try {
            sistemGizi.tambahPengguna(new Pengguna(id, nama, email));
            resetFormPengguna();
            refreshSemuaTampilan();
            lblStatusBar.setText("Pengguna baru terdaftar: " + nama + " (" + id + ")");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                    "Pengguna " + nama + " berhasil didaftarkan ke HashMap sistem.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfIdPengguna, lblErrorId, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Pendaftaran Ditolak", e.getMessage());
        }
    }

    private boolean validasiFormPengguna() {
        bersihkanErrorPengguna();
        boolean isValid = true;

        String id = tfIdPengguna.getText().trim();
        String nama = tfNamaPengguna.getText().trim();
        String email = tfEmail.getText().trim();

        if (id.isEmpty()) {
            setErrorField(tfIdPengguna, lblErrorId, "ID Pengguna wajib diisi.");
            isValid = false;
        } else if (!id.matches(Pengguna.POLA_ID)) {
            setErrorField(tfIdPengguna, lblErrorId, "ID harus 4-10 karakter huruf/angka tanpa spasi.");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaPengguna, lblErrorNamaPengguna, "Nama lengkap wajib diisi.");
            isValid = false;
        } else if (nama.length() < PANJANG_MINIMAL_TEKS) {
            setErrorField(tfNamaPengguna, lblErrorNamaPengguna,
                    "Nama minimal " + PANJANG_MINIMAL_TEKS + " karakter.");
            isValid = false;
        }

        if (!email.matches(Pengguna.POLA_EMAIL)) {
            setErrorField(tfEmail, lblErrorEmail, "Format email tidak valid (cth: rasya@unila.ac.id).");
            isValid = false;
        }

        if (!chkSetujuAturan.isSelected()) {
            lblErrorSetuju.setText("Wajib menyetujui ketentuan pelacakan gizi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Pengguna Gagal",
                    "Periksa kembali kolom ID, Nama, Email, dan persetujuan ketentuan.");
        }
        return isValid;
    }

    @FXML
    private void handleProsesPencernaan(ActionEvent event) {
        String id = tfIdKonsumsi.getText().trim();
        int idxAsupan = cbPilihAsupan.getSelectionModel().getSelectedIndex();
        LocalDate tglMakan = dpTanggalMakan.getValue();

        if (id.isEmpty() || idxAsupan < 0 || tglMakan == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Belum Lengkap",
                    "Lengkapi ID pengguna, pilihan asupan, dan tanggal makan.");
            return;
        }

        try {
            String struk = sistemGizi.prosesPencernaan(id, idxAsupan, tglMakan);
            taLogKonsumsi.setText(sistemGizi.bacaLogAktivitasTeks());
            lblStatusBar.setText("Aktivitas pencernaan dicatat untuk ID " + id + ".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Pencernaan",
                    "Pencernaan Berhasil Dicatat", struk);
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Pencatatan Ditolak", e.getMessage());
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Mencatat Log",
                    "Gagal menulis log konsumsi: " + e.getMessage());
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogKonsumsi.setText(sistemGizi.bacaLogAktivitasTeks());
        lblStatusBar.setText("File log_konsumsi.txt berhasil dimuat ulang.");
    }

    @FXML
    private void handleUbahNamaAplikasi(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Sistem", "Pembaruan Identitas Aplikasi",
                "Masukkan nama sistem baru:", sistemGizi.getNamaAplikasi());

        hasil.ifPresent(namaBaru -> {
            try {
                sistemGizi.setNamaAplikasi(namaBaru);
                lblJudulAplikasi.setText(sistemGizi.getNamaAplikasi().toUpperCase());
                lblStatusBar.setText("Nama sistem diubah menjadi: " + sistemGizi.getNamaAplikasi());
            } catch (IllegalArgumentException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Tidak Valid", e.getMessage());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        try {
            sistemGizi.simpanDataKeFile();
            lblStatusBar.setText("Data asupan & pengguna berhasil disimpan ke data_sibisatuh.dat.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                    "Seluruh data asupan dan pengguna telah diserialisasi ke data_sibisatuh.dat.");
        } catch (IOException e) {
            lblStatusBar.setText("Gagal menyimpan data: " + e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                    "Terjadi kesalahan saat menulis data_sibisatuh.dat: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            try {
                sistemGizi.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Peringatan Simpan Data",
                        "Gagal menyimpan otomatis saat logout: " + e.getMessage());
            }
            onLogoutCallback.run();
        }
    }

    private void refreshSemuaTampilan() {
        muatListAsupan(tfCariAsupan.getText());

        lvPengguna.getItems().clear();
        for (Pengguna p : sistemGizi.getDaftarPengguna()) {
            lvPengguna.getItems().add(p.getIdPengguna() + " — " + p.getNama() + " (" + p.getEmail() + ")");
        }

        cbPilihAsupan.getItems().clear();
        for (KonsumsiHarian k : sistemGizi.getDaftarKonsumsi()) {
            cbPilihAsupan.getItems().add(k.getNamaItem() + " (" + k.getKalori() + " kkal - " + k.getKategori() + ")");
        }

        taLogKonsumsi.setText(sistemGizi.bacaLogAktivitasTeks());
        lblStatistik.setText(String.format("Asupan: %d (%.0f / %.0f kkal) | Pengguna: %d",
                sistemGizi.getJumlahKonsumsi(),
                sistemGizi.hitungTotalKalori(),
                sistemGizi.getTargetKaloriHarian(),
                sistemGizi.getJumlahPengguna()));
    }

    private void muatListAsupan(String filter) {
        lvAsupan.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        List<KonsumsiHarian> semua = sistemGizi.getDaftarKonsumsi();
        for (int i = 0; i < semua.size(); i++) {
            KonsumsiHarian k = semua.get(i);
            if (kunci.isEmpty() || k.getNamaItem().toLowerCase().contains(kunci)) {
                lvAsupan.getItems().add((indeksTampil.size() + 1) + ". " + k.getInfoTeks()
                        + " [" + k.getKategori() + "]");
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle(STYLE_ERROR_BORDER);
        labelError.setText(pesan);
    }

    private void bersihkanErrorAsupan() {
        tfNamaItem.setStyle("");        lblErrorNama.setText("");
        tfKalori.setStyle("");          lblErrorKalori.setText("");
        cbKategori.setStyle("");        lblErrorKategori.setText("");
        dpTanggalKonsumsi.setStyle(""); lblErrorTanggal.setText("");
        tfKhusus.setStyle("");          lblErrorKhusus.setText("");
    }

    private void resetFormAsupan() {
        bersihkanErrorAsupan();
        tfNamaItem.clear();
        tfKalori.clear();
        cbKategori.setValue(null);
        dpTanggalKonsumsi.setValue(LocalDate.now());
        tfKhusus.clear();
        taCatatan.clear();
        chkSesuaiTarget.setSelected(true);
        rbMakanan.setSelected(true);
        handlePilihJenis(null);
    }

    private void bersihkanErrorPengguna() {
        tfIdPengguna.setStyle("");      lblErrorId.setText("");
        tfNamaPengguna.setStyle("");    lblErrorNamaPengguna.setText("");
        tfEmail.setStyle("");           lblErrorEmail.setText("");
        lblErrorSetuju.setText("");
    }

    private void resetFormPengguna() {
        bersihkanErrorPengguna();
        tfIdPengguna.clear();
        tfNamaPengguna.clear();
        tfEmail.clear();
        chkSetujuAturan.setSelected(false);
    }
}