# SIBISATUH — Sistem Bijak Santapan Tubuh (JavaFX MVC)

Aplikasi desktop berbasis JavaFX untuk mencatat asupan harian (`Makanan`, `Minuman`, `Cemilan`), 
manajemen pengguna, serta log pencernaan dengan penerapan **Separation of Concerns (SoC)**, 
arsitektur **Model-View-Controller (MVC)**, dan persistensi data **File I/O** (`.dat` dan `.txt`).

## Arsitektur Paket (MVC)
- `com.mycompany.sibisatuh` — Bootstrapper aplikasi (`Launcher`, `SIBISATUH`) untuk inisialisasi 
Model dan *Dependency Injection* ke Controller.
- `com.mycompany.sibisatuh.model` — Entitas domain (`KonsumsiHarian`, `Makanan`, `Minuman`, 
`Cemilan`, `Pengguna`, `Kalkulator`), antarmuka (`DapatDinilai`, `DapatDisimpan`), 
exception bisnis (`KonsumsiException`), layanan asosiasi (`AktivitasKonsumsi`), dan 
pengelola data/File I/O (`Sistem`).
- `com.mycompany.sibisatuh.view` — Utilitas dialog UI (`DialogHelper`) serta tampilan 
deklaratif FXML pada `src/main/resources/fxml/` (`LoginView.fxml`, `DashboardView.fxml`).
- `com.mycompany.sibisatuh.controller` — Pengendali interaksi pengguna, validasi formulir, 
dan sinkronisasi tampilan (`LoginController`, `DashboardController`).
- `com.mycompany.sibisatuh.test` — Pengujian unit dan integrasi lapisan Model (`ModelTest`).

## Prasyarat Sistem
- Java Development Kit (JDK) 21 atau sesuai `pom.xml`
- JavaFX 21 (dikelola melalui Apache Maven)
- Apache Maven / IDE (NetBeans, IntelliJ IDEA, atau VS Code)

## Cara Menjalankan Aplikasi & Pengujian
1. Jalankan aplikasi JavaFX melalui Maven:
   `mvn clean javafx:run`
2. Jalankan pengujian lapisan Model (`ModelTest.java`) dengan opsi VM `-ea` (*Enable Assertions*) 
untuk memverifikasi seluruh skenario unit & integrasi tanpa GUI.