package com.mycompany.sibisatuh;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SIBISATUH extends Application {

    private Sistem sistemGizi;
    private Stage primaryStage;
    private Scene sceneLogin;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        sistemGizi = new Sistem("SIBISATUH - Sistem Bijak Santapan Tubuh");
        sistemGizi.bukaAplikasi();
        sistemGizi.muatDataDariFile();

        sceneLogin = buatSceneLogin();

        primaryStage.setTitle("SIBISATUH - Login Pengguna");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        // Pemanfaatan Parameter WindowEvent (event.consume()) saat tombol [X] diklik
        primaryStage.setOnCloseRequest(event -> {
            boolean keluar = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar", "Tutup Aplikasi SIBISATUH",
                    "Seluruh data akan disimpan otomatis ke data_sibisatuh.dat. Yakin ingin keluar?");
            if (keluar) {
                sistemGizi.simpanDataKeFile();
                System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
            } else {
                event.consume(); // Membatalkan penutupan jendela
            }
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("SIBISATUH TRACKER");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun (Rasya / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(new Label("Username:"), 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(new Label("Password:"), 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 320);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.isEmpty() || pass.isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Login",
                        "Username dan password tidak boleh kosong!");
                return;
            }

            if (user.equalsIgnoreCase("Rasya") && pass.equals("1234")) {
                bukaDashboardFXML(user);
                tfUsername.clear();
                pfPassword.clear();
            } else {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Login Gagal",
                        "Username atau password salah! Gunakan 'Rasya' dan '1234'.");
            }
        };

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
        });

        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"));

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
            }
        });

        return scene;
    }

    // Memuat DashboardView.fxml menggunakan FXMLLoader + Error Handling
    private void bukaDashboardFXML(String namaAkun) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/sibisatuh/DashboardView.fxml"));
            Parent rootDashboard = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(sistemGizi, namaAkun, this::kembaliKeLogin);

            Scene sceneDashboard = new Scene(rootDashboard, 980, 660);

            // Shortcut Keyboard Ctrl+S untuk menyimpan data kapan saja
            sceneDashboard.setOnKeyPressed(event -> {
                if (event.isControlDown() && event.getCode() == KeyCode.S) {
                    controller.handleSimpanData();
                }
            });

            primaryStage.setTitle("SIBISATUH - Dashboard Gizi (FXML)");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(900);
            primaryStage.setMinHeight(600);
            primaryStage.centerOnScreen();

        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Memuat FXML",
                    "LoadException / File Tidak Ditemukan",
                    "Pastikan file DashboardView.fxml berada di src/main/resources/com/mycompany/sibisatuh/\nDetail: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void kembaliKeLogin() {
        primaryStage.setTitle("SIBISATUH - Login Pengguna");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.setWidth(420);
        primaryStage.setHeight(330);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}