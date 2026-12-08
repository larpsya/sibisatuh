package com.mycompany.sibisatuh;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class AktivitasKonsumsi {

    public static void prosesPencernaan(Pengguna user, KonsumsiHarian item) {
        prosesPencernaanGUI(user, item, LocalDate.now());
    }

    public static String prosesPencernaanGUI(Pengguna user, KonsumsiHarian item, LocalDate tanggal) {
        StringBuilder struk = new StringBuilder();
        struk.append("Pengguna : ").append(user.getNama()).append(" (").append(user.getIdPengguna()).append(")\n");
        struk.append("Asupan   : ").append(item.getNamaItem()).append("\n");
        struk.append("Kalori   : ").append(item.getKalori()).append(" kkal\n");
        struk.append("Tanggal  : ").append(tanggal).append("\n");
        struk.append("Status   : Berhasil dicatat ke dalam sistem.\n");

        item.caraKonsumsi();
        if (item instanceof DapatDisimpan) {
            ((DapatDisimpan) item).panduanPenyimpanan();
            struk.append("Penyimpanan: Item memiliki panduan penyimpanan khusus.");
        } else {
            struk.append("Penyimpanan: Sebaiknya segera dikonsumsi.");
        }

        try (FileWriter pipaTulis = new FileWriter("log_konsumsi.txt", true)) {
            String log = "[" + tanggal + "] Pengguna: " + user.getNama()
                    + " (" + user.getIdPengguna() + ") | Asupan: " + item.getNamaItem()
                    + " (" + item.getKalori() + " kkal)\n";
            pipaTulis.write(log);
        } catch (IOException e) {
            struk.append("\n[Peringatan Log] Gagal menulis log_konsumsi.txt: ").append(e.getMessage());
        }

        return struk.toString();
    }
}