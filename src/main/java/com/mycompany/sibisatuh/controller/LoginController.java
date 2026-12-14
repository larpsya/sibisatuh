package com.mycompany.sibisatuh.controller;

import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LoginController {
    private static final String USERNAME_AKUN = "admin";
    private static final String PASSWORD_AKUN = "1234";
    private static final String STYLE_BTN_NORMAL =
            "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_BTN_HOVER =
            "-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_INFO_DEFAULT = "-fx-font-size: 11px; -fx-text-fill: #666666;";
    private static final String STYLE_INFO_ERROR = "-fx-font-size: 11px; -fx-text-fill: #dc2626;";
    private static final String STYLE_INFO_SHORTCUT = "-fx-font-size: 11px; -fx-text-fill: #0284c7;";

    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private Button btnLogin;
    @FXML private Label lblInfoLogin;

    private Consumer<String> onLoginSuccess;

    @FXML
    public void initialize() {
        btnLogin.setOnMouseEntered(e -> btnLogin.setStyle(STYLE_BTN_HOVER));
        btnLogin.setOnMouseExited(e -> btnLogin.setStyle(STYLE_BTN_NORMAL));
    }

    public void setOnLoginSuccess(Consumer<String> onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
    }

    @FXML
    private void handleLogin() {
        String user = tfUsername.getText().trim();
        String pass = pfPassword.getText();
        if (user.equalsIgnoreCase(USERNAME_AKUN) && pass.equals(PASSWORD_AKUN)) {
            bersihkanField("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.", STYLE_INFO_DEFAULT);
            if (onLoginSuccess != null) {
                onLoginSuccess.accept(user);
            }
        } else {
            lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
            lblInfoLogin.setStyle(STYLE_INFO_ERROR);
        }
    }

    @FXML
    private void handleReset() {
        bersihkanField("Form login telah dibersihkan.", STYLE_INFO_DEFAULT);
    }

    public void handleShortcutReset() {
        bersihkanField("Shortcut [ESC] ditekan: Form direset.", STYLE_INFO_SHORTCUT);
    }

    private void bersihkanField(String pesanInfo, String styleInfo) {
        tfUsername.clear();
        pfPassword.clear();
        lblInfoLogin.setText(pesanInfo);
        lblInfoLogin.setStyle(styleInfo);
    }
}