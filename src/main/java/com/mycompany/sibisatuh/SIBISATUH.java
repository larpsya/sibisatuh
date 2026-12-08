package com.mycompany.sibisatuh;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SIBISATUH extends Application {

    private Sistem sistemGizi;

    // Referensi Stage & 2 Scene untuk perpindahan halaman
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    // Komponen Dashboard
    private Label lblPenggunaAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarKonsumsi;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Inisialisasi sistem
        sistemGizi = new Sistem("Sistem Bijak Santapan Tubuh");
        sistemGizi.bukaAplikasi();
        sistemGizi.muatDataDariFile();

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        // PENGATURAN STAGE (WINDOW)
        primaryStage.setTitle("SIBISATUH - Login Pengguna");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        // Auto-save (Serialization) saat jendela ditutup
        primaryStage.setOnCloseRequest(event -> {
            sistemGizi.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan ke data_sibisatuh.dat.");
        });

        primaryStage.show();
    }
    
    // HALAMAN LOGIN
    private Scene buatSceneLogin() {
        // LAYOUT 1: VBox sebagai wadah vertikal utama halaman Login
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        // CONTROL 1: Label
        Label lblJudul = new Label("SIBISATUH TRACKER");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun (Rasya / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        // LAYOUT 2: GridPane untuk tabel
        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        // CONTROL 2: TextField
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        // CONTROL 3: PasswordField
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        // CONTROL 4: Button
        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        // LAYOUT 3: HBox untuk menyusun tombol
        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 320);

        // VARIASI EVENT DASAR DI SCENE LOGIN
        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("Rasya") && pass.equals("1234")) {
                lblPenggunaAktif.setText("Akun Aktif: " + user);
                perbaruiTampilanKonsumsi();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                // BERPINDAH SCENE pada Stage yang sama
                primaryStage.setTitle("SIBISATUH - Dashboard Asupan Harian");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(860);
                primaryStage.setMinHeight(560);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'Rasya' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        // 1. ActionEvent
        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        });

        // 2. MouseEvent
        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"));

        // 3. KeyEvent
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }
    
    // SCENE 2: DASHBOARD UTAMA
    private Scene buatSceneDashboard() {
        // LAYOUT 4: BorderPane
        BorderPane rootDashboard = new BorderPane();

        // Header / Navbar
        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblAppTitle = new Label("SIBISATUH - DASHBOARD GIZI");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPenggunaAktif = new Label("Akun Aktif: -");
        lblPenggunaAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPenggunaAktif, btnLogout);
        rootDashboard.setTop(navbar);

        // Sidebar Ringkasan & Aksi Cepat
        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #e9eef5; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar asupan untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        // Konten Utama
        VBox kontenUtama = new VBox(15);
        kontenUtama.setPadding(new Insets(18));

        // Bagian A: Form Tambah Asupan (GridPane)
        Label lblFormHeader = new Label("Tambah Data Asupan Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        GridPane gridAsupan = new GridPane();
        gridAsupan.setHgap(10);
        gridAsupan.setVgap(8);

        // CONTROL 5: ComboBox untuk memilih kategori asupan
        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Makanan", "Minuman", "Cemilan");
        cbJenis.setValue("Makanan");
        cbJenis.setPrefWidth(230);

        TextField tfNamaItem = new TextField();
        tfNamaItem.setPromptText("Contoh: Dada Ayam Rebus");
        tfNamaItem.setPrefWidth(230);

        TextField tfKalori = new TextField();
        tfKalori.setPromptText("Contoh: 330");

        Label lblKhusus = new Label("Porsi (gram):");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("Contoh: 200");

        Button btnTambah = new Button("Tambah Asupan");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridAsupan.add(new Label("Kategori Asupan:"), 0, 0);
        gridAsupan.add(cbJenis, 1, 0);
        gridAsupan.add(new Label("Nama Item:"), 0, 1);
        gridAsupan.add(tfNamaItem, 1, 1);
        gridAsupan.add(new Label("Kalori (kkal):"), 0, 2);
        gridAsupan.add(tfKalori, 1, 2);
        gridAsupan.add(lblKhusus, 0, 3);
        gridAsupan.add(tfKhusus, 1, 3);
        gridAsupan.add(btnTambah, 1, 4);

        // Bar Pencarian (HBox) + Daftar Asupan (TextArea)
        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik nama makanan/minuman untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Asupan:"), tfCari);

        // CONTROL 6: TextArea untuk menampilkan daftar asupan
        taDaftarKonsumsi = new TextArea();
        taDaftarKonsumsi.setEditable(false);
        taDaftarKonsumsi.setPrefRowCount(8);
        taDaftarKonsumsi.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarKonsumsi, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridAsupan, barCari, taDaftarKonsumsi);
        rootDashboard.setCenter(kontenUtama);

        // Status Bar 
        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        // VARIASI EVENT DASAR DI SCENE DASHBOARD

        // 1. ActionEvent: Mengubah label atribut khusus saat kategori dipilih
        cbJenis.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            if ("Makanan".equals(jenis)) {
                lblKhusus.setText("Porsi (gram):");
                tfKhusus.setPromptText("Contoh: 200");
            } else if ("Minuman".equals(jenis)) {
                lblKhusus.setText("Volume (ml):");
                tfKhusus.setPromptText("Contoh: 250");
            } else {
                lblKhusus.setText("Kadar Gula (gram):");
                tfKhusus.setPromptText("Contoh: 12");
            }
        });

        // 2. ActionEvent: Menambahkan objek KonsumsiHarian ke Sistem
        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String nama = tfNamaItem.getText().trim();
                String teksKalori = tfKalori.getText().trim();
                String teksKhusus = tfKhusus.getText().trim();

                if (nama.isEmpty() || teksKalori.isEmpty() || teksKhusus.isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                double kalori = Double.parseDouble(teksKalori);
                double nilaiKhusus = Double.parseDouble(teksKhusus);

                if ("Makanan".equals(jenis)) {
                    sistemGizi.tambahKonsumsi(new Makanan(nama, kalori, nilaiKhusus));
                } else if ("Minuman".equals(jenis)) {
                    sistemGizi.tambahKonsumsi(new Minuman(nama, kalori, nilaiKhusus));
                } else {
                    sistemGizi.tambahKonsumsi(new Cemilan(nama, kalori, nilaiKhusus));
                }

                tfNamaItem.clear();
                tfKalori.clear();
                tfKhusus.clear();
                perbaruiTampilanKonsumsi();
                lblStatusBar.setText("Sukses: Asupan \"" + nama + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Kalori dan porsi/volume/gula harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        // 3. ActionEvent: Simpan data ke file .dat & Refresh
        btnSimpanFile.setOnAction(event -> {
            sistemGizi.simpanDataKeFile();
            lblStatusBar.setText("Data asupan & pengguna berhasil disimpan ke data_sibisatuh.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanKonsumsi();
            lblStatusBar.setText("Daftar asupan berhasil dimuat ulang.");
        });

        // 4. ActionEvent: Logout -> Kembali ke Scene 1 (Login)
        btnLogout.setOnAction(event -> {
            sistemGizi.simpanDataKeFile();
            primaryStage.setTitle("SIBISATUH - Login Pengguna");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        });

        // 5. KeyEvent: Live Search setiap kali pengguna mengetik di kolom pencarian
        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarKonsumsi.setText(sistemGizi.cariKonsumsiLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        // 6. MouseEvent: Efek Hover pada tombol & Double-Click pada daftar asupan
        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan data asupan baru ke sistem.");
        });
        btnTambah.setOnMouseExited(event ->
                btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarKonsumsi.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanKonsumsi();
                lblStatusBar.setText("Double-click terdeteksi: Daftar asupan disegarkan.");
            }
        });

        return new Scene(rootDashboard, 880, 560);
    }

    private void perbaruiTampilanKonsumsi() {
        taDaftarKonsumsi.setText(sistemGizi.getSemuaKonsumsiTeks());
        lblStatistik.setText(
                "Aplikasi : SIBISATUH\n"
                + "Total Asupan   : " + sistemGizi.getJumlahKonsumsi() + "\n"
                + "Total Pengguna : " + sistemGizi.getJumlahPengguna()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}