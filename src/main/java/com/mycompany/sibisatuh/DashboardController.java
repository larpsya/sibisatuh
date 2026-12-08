package com.mycompany.sibisatuh;

import java.time.LocalDate;
import java.util.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.*;

public class DashboardController {

    private Sistem sistemGizi;
    private Runnable onLogoutCallback;

    // Menyimpan daftar indeks asli agar ListView tetap akurat meski sedang difilter Live Search
    private final List<Integer> indeksTampil = new ArrayList<>();

    // --- KOMPONEN TOP & BOTTOM ---
    @FXML private Label lblJudulAplikasi;
    @FXML private Label lblPenggunaAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    // --- TAB 1: ASUPAN ---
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

    // --- TAB 2: PENGGUNA ---
    @FXML private TextField tfIdPengguna;
    @FXML private Label lblErrorId;
    @FXML private TextField tfNamaPengguna;
    @FXML private Label lblErrorNamaPengguna;
    @FXML private TextField tfEmail;
    @FXML private Label lblErrorEmail;
    @FXML private CheckBox chkSetujuAturan;
    @FXML private Label lblErrorSetuju;
    @FXML private ListView<String> lvPengguna;

    // --- TAB 3: PENCERNAAN & LOG ---
    @FXML private TextField tfIdKonsumsi;
    @FXML private ComboBox<String> cbPilihAsupan;
    @FXML private DatePicker dpTanggalMakan;
    @FXML private TextArea taLogKonsumsi;

    // Dipanggil otomatis oleh FXMLLoader setelah injeksi @FXML selesai
    @FXML
    public void initialize() {
        cbKategori.getItems().addAll("Sarapan", "Makan Siang", "Makan Malam", "Pre-Workout", "Post-Workout", "Harian");
        dpTanggalKonsumsi.setValue(LocalDate.now());
        dpTanggalMakan.setValue(LocalDate.now());
    }

    // Disuntikkan dari SIBISATUH.java setelah FXMLLoader.load() selesai
    public void initData(Sistem sistem, String namaAkun, Runnable onLogout) {
        this.sistemGizi = sistem;
        this.onLogoutCallback = onLogout;

        lblJudulAplikasi.setText(sistemGizi.getNamaAplikasi().toUpperCase());
        lblPenggunaAktif.setText("Akun: " + namaAkun);
        refreshSemuaTampilan();
    }

    // TAB 1: EVENT HANDLING, VALIDASI, ERROR HANDLING & DIALOG ASUPAN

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

    // 1. Pemanfaatan Parameter ActionEvent (getSource) untuk 2 tombol berbeda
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

    // 2. Pemanfaatan Parameter KeyEvent (KeyCode.ENTER pada TextField)
    @FXML
    private void handleKeyFormAsupan(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahAsupan();
        }
    }

    private void prosesTambahAsupan() {
        bersihkanErrorAsupan();
        boolean isValid = true;

        String nama = tfNamaItem.getText().trim();
        String teksKalori = tfKalori.getText().trim();
        String kategori = cbKategori.getValue();
        LocalDate tanggal = dpTanggalKonsumsi.getValue();
        String teksKhusus = tfKhusus.getText().trim();

        // VALIDASI 1: Presence & Length Check
        if (nama.isEmpty()) {
            setErrorField(tfNamaItem, lblErrorNama, "Nama item wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaItem, lblErrorNama, "Nama item minimal 3 karakter.");
            isValid = false;
        }

        if (teksKalori.isEmpty()) {
            setErrorField(tfKalori, lblErrorKalori, "Kalori wajib diisi.");
            isValid = false;
        }

        // VALIDASI 2: Null Check pada ComboBox & DatePicker
        if (kategori == null) {
            cbKategori.setStyle("-fx-border-color: #dc2626;");
            lblErrorKategori.setText("Silakan pilih waktu makan.");
            isValid = false;
        }

        if (tanggal == null) {
            dpTanggalKonsumsi.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal konsumsi wajib dipilih.");
            isValid = false;
        } else if (tanggal.isAfter(LocalDate.now())) {
            // VALIDASI 3: Range / Boundary Check pada Tanggal
            dpTanggalKonsumsi.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (teksKhusus.isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Kolom ukuran porsi/volume/gula wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Asupan Belum Lengkap",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan.");
            return;
        }

        // ERROR HANDLING BERLAPIS: NumberFormatException, IllegalArgumentException, Exception
        try {
            double kalori = Double.parseDouble(teksKalori);
            double nilaiKhusus = Double.parseDouble(teksKhusus);

            if (nilaiKhusus <= 0) {
                throw new IllegalArgumentException("Nilai porsi / volume / kadar gula harus lebih dari 0.");
            }

            KonsumsiHarian asupanBaru;
            if (rbMakanan.isSelected()) {
                asupanBaru = new Makanan(nama, kalori, nilaiKhusus);
            } else if (rbMinuman.isSelected()) {
                asupanBaru = new Minuman(nama, kalori, nilaiKhusus);
            } else {
                asupanBaru = new Cemilan(nama, kalori, nilaiKhusus);
            }

            // Mengisi metadata tambahan dari ComboBox, DatePicker, TextArea, CheckBox
            asupanBaru.setKategori(kategori);
            asupanBaru.setTanggalKonsumsi(tanggal);
            asupanBaru.setCatatan(taCatatan.getText().trim());
            asupanBaru.setSesuaiTarget(chkSesuaiTarget.isSelected());

            sistemGizi.tambahKonsumsi(asupanBaru);
            resetFormAsupan();
            refreshSemuaTampilan();

            lblStatusBar.setText("Asupan \"" + nama + "\" berhasil ditambahkan.");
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
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Gagal Menambahkan Asupan", e.getMessage());
            e.printStackTrace();
        }
    }

    // 3. KeyEvent Live Search
    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListAsupan(tfCariAsupan.getText());
        lblStatusBar.setText("Filter aktif: \"" + tfCariAsupan.getText() + "\"");
    }

    // 4. MouseEvent: Klik Ganda (getClickCount) & Klik Kanan (MouseButton.SECONDARY + getX/getY)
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

    // 5. TextInputDialog + Custom Business Exception (KonsumsiException)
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

    // 6. ChoiceDialog<Integer> + Pengecekan Interface DapatDinilai
    @FXML
    private void handleBeriRating(ActionEvent event) {
        try {
            int idxList = lvAsupan.getSelectionModel().getSelectedIndex();
            if (idxList < 0) {
                throw new NullPointerException("Pilih terlebih dahulu satu asupan pada daftar sebelum memberi rating.");
            }
            KonsumsiHarian terpilih = sistemGizi.getKonsumsiInt(indeksTampil.get(idxList));

            if (!(terpilih instanceof DapatDinilai)) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Didukung",
                        "Asupan \"" + terpilih.getNamaItem() + "\" tidak menerapkan kontrak DapatDinilai.");
                return;
            }

            List<Integer> pilihanBintang = List.of(1, 2, 3, 4, 5);
            Optional<Integer> hasilRating = DialogHelper.tampilkanPilihan(
                    "Beri Rating Asupan", "Ulasan Rasa & Gizi: " + terpilih.getNamaItem(),
                    "Pilih jumlah bintang (1 - 5):", 5, pilihanBintang);

            hasilRating.ifPresent(bintang -> {
                ((DapatDinilai) terpilih).beriRating(bintang);
                lblStatusBar.setText("Rating " + bintang + "/5 diberikan untuk \"" + terpilih.getNamaItem() + "\".");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Rating Tersimpan",
                        "Terima kasih! Anda memberi " + bintang + "/5 bintang untuk \"" + terpilih.getNamaItem() + "\".");
            });
        } catch (NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    // 7. AlertType.CONFIRMATION untuk Hapus Data
    @FXML
    private void handleHapusAsupan(ActionEvent event) {
        int idxList = lvAsupan.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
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

    // TAB 2: REGISTRASI PENGGUNA

    @FXML
    private void handleAksiPengguna(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetPengguna".equals(sumber.getId())) {
            resetFormPengguna();
            return;
        }

        bersihkanErrorPengguna();
        boolean isValid = true;

        String id = tfIdPengguna.getText().trim();
        String nama = tfNamaPengguna.getText().trim();
        String email = tfEmail.getText().trim();

        // Validasi Presence + Regex Alfanumerik 4-10 karakter + Business Rule Uniqueness
        if (id.isEmpty()) {
            setErrorField(tfIdPengguna, lblErrorId, "ID Pengguna wajib diisi.");
            isValid = false;
        } else if (!id.matches("[A-Za-z0-9]{4,10}")) {
            setErrorField(tfIdPengguna, lblErrorId, "ID harus 4-10 karakter huruf/angka tanpa spasi.");
            isValid = false;
        } else if (sistemGizi.isIdPenggunaTerdaftar(id)) {
            setErrorField(tfIdPengguna, lblErrorId, "ID " + id + " sudah terdaftar (duplikasi ditolak).");
            isValid = false;
        }

        // Validasi Presence + Length Check
        if (nama.isEmpty()) {
            setErrorField(tfNamaPengguna, lblErrorNamaPengguna, "Nama lengkap wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaPengguna, lblErrorNamaPengguna, "Nama minimal 3 karakter.");
            isValid = false;
        }

        // Validasi Format Email menggunakan Regex
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            setErrorField(tfEmail, lblErrorEmail, "Format email tidak valid (cth: rasya@unila.ac.id).");
            isValid = false;
        }

        // Validasi CheckBox persetujuan
        if (!chkSetujuAturan.isSelected()) {
            lblErrorSetuju.setText("Wajib menyetujui ketentuan pelacakan gizi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Pengguna Gagal",
                    "Periksa kembali kolom ID, Nama, Email, dan persetujuan ketentuan.");
            return;
        }

        sistemGizi.tambahPengguna(new Pengguna(id, nama, email));
        resetFormPengguna();
        refreshSemuaTampilan();
        lblStatusBar.setText("Pengguna baru terdaftar: " + nama + " (" + id + ")");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                "Pengguna " + nama + " berhasil didaftarkan ke HashMap sistem.");
    }

    // TAB 3: CATAT PENCERNAAN
    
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

        Pengguna userAktif = sistemGizi.getPengguna(id);
        if (userAktif == null) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Pengguna Tidak Ditemukan",
                    "ID \"" + id + "\" belum terdaftar. Daftarkan di tab Manajemen Pengguna terlebih dahulu.");
            return;
        }

        KonsumsiHarian item = sistemGizi.getKonsumsiInt(idxAsupan);
        String struk = AktivitasKonsumsi.prosesPencernaanGUI(userAktif, item, tglMakan);
        taLogKonsumsi.setText(sistemGizi.bacaLogAktivitasTeks());
        lblStatusBar.setText("Aktivitas pencernaan dicatat untuk " + userAktif.getNama() + ".");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Pencernaan",
                "Pencernaan Berhasil Dicatat", struk);
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogKonsumsi.setText(sistemGizi.bacaLogAktivitasTeks());
        lblStatusBar.setText("File log_konsumsi.txt berhasil dimuat ulang.");
    }

    // TOOLBAR TOP

    @FXML
    private void handleUbahNamaAplikasi(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Sistem", "Pembaruan Identitas Aplikasi",
                "Masukkan nama sistem baru:", sistemGizi.getNamaAplikasi());

        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Terlalu Pendek",
                        "Nama sistem minimal 3 karakter.");
            } else {
                sistemGizi.setNamaAplikasi(namaBaru.trim());
                lblJudulAplikasi.setText(sistemGizi.getNamaAplikasi().toUpperCase());
                lblStatusBar.setText("Nama sistem diubah menjadi: " + namaBaru.trim());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        sistemGizi.simpanDataKeFile();
        lblStatusBar.setText("Data asupan & pengguna berhasil disimpan ke data_sibisatuh.dat.");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                "Seluruh data asupan dan pengguna telah diserialisasi ke data_sibisatuh.dat.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            sistemGizi.simpanDataKeFile();
            onLogoutCallback.run();
        }
    }

    // HELPER INTERNAL PEMBARUAN UI & RESET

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
        lblStatistik.setText("Asupan: " + sistemGizi.getJumlahKonsumsi()
                + " | Pengguna: " + sistemGizi.getDaftarPengguna().size());
    }

    private void muatListAsupan(String filter) {
        lvAsupan.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        ArrayList<KonsumsiHarian> semua = sistemGizi.getDaftarKonsumsi();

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
        field.setStyle("-fx-border-color: #dc2626;");
        labelError.setText(pesan);
    }

    private void bersihkanErrorAsupan() {
        tfNamaItem.setStyle("");    lblErrorNama.setText("");
        tfKalori.setStyle("");      lblErrorKalori.setText("");
        cbKategori.setStyle("");    lblErrorKategori.setText("");
        dpTanggalKonsumsi.setStyle(""); lblErrorTanggal.setText("");
        tfKhusus.setStyle("");      lblErrorKhusus.setText("");
    }

    private void resetFormAsupan() {
        bersihkanErrorAsupan();
        rbMakanan.setSelected(true);
        lblKhusus.setText("Porsi (gram):");
        tfKhusus.setPromptText("Contoh: 200");
        tfNamaItem.clear();
        tfKalori.clear();
        cbKategori.setValue(null);
        dpTanggalKonsumsi.setValue(LocalDate.now());
        tfKhusus.clear();
        taCatatan.clear();
        chkSesuaiTarget.setSelected(true);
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