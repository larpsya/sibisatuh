package com.mycompany.sibisatuh;

import com.mycompany.sibisatuh.controller.DashboardController;
import com.mycompany.sibisatuh.controller.LoginController;
import com.mycompany.sibisatuh.model.Sistem;
import com.mycompany.sibisatuh.view.DialogHelper;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

public class SIBISATUH extends Application {
    private static final String PATH_LOGIN_FXML = "/fxml/LoginView.fxml";
    private static final String PATH_DASHBOARD_FXML = "/fxml/DashboardView.fxml";

    private Sistem sistemGizi;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.sistemGizi = new Sistem("SIBISATUH - Sistem Bijak Santapan Tubuh");
        sistemGizi.bukaAplikasi();

        try {
            sistemGizi.muatDataDariFile();
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan Muat Data",
                    "Gagal memuat data awal dari berkas: " + e.getMessage());
        }

        // WindowEvent dengan event.consume() saat tombol [X] diklik
        primaryStage.setOnCloseRequest(event -> {
            boolean keluar = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar", "Tutup Aplikasi SIBISATUH",
                    "Seluruh data akan disimpan otomatis ke data_sibisatuh.dat. Yakin ingin keluar?");
            if (keluar) {
                try {
                    sistemGizi.simpanDataKeFile();
                } catch (IOException e) {
                    DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                            "Data gagal disimpan saat menutup aplikasi: " + e.getMessage());
                }
            } else {
                event.consume();
            }
        });

        tampilkanLogin();
        primaryStage.show();
    }

    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_LOGIN_FXML));
            Parent root = loader.load();

            LoginController controller = loader.getController();
            controller.setOnLoginSuccess(this::tampilkanDashboard);

            Scene sceneLogin = new Scene(root, 420, 300);
            sceneLogin.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });

            primaryStage.setTitle("SIBISATUH - Login Pengguna");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat LoginView.fxml: " + e.getMessage());
        }
    }

    private void tampilkanDashboard(String namaAkun) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_DASHBOARD_FXML));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(sistemGizi, namaAkun, this::tampilkanLogin);

            Scene sceneDashboard = new Scene(root, 980, 660);
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData
            );

            primaryStage.setTitle("SIBISATUH - Dashboard Gizi (MVC)");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(900);
            primaryStage.setMinHeight(600);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat DashboardView.fxml: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}