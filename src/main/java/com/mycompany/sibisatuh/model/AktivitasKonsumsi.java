package com.mycompany.sibisatuh.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class AktivitasKonsumsi {
    public static final String DEFAULT_FILE_LOG = "log_konsumsi.txt";

    public static void prosesPencernaan(Pengguna user, KonsumsiHarian item) throws IOException {
        catatKonsumsi(user, item, LocalDate.now(), DEFAULT_FILE_LOG);
    }

    public static String catatKonsumsi(Pengguna user, KonsumsiHarian item,
            LocalDate tanggal, String pathLog) throws IOException {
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

        try (FileWriter pipaTulis = new FileWriter(pathLog, true)) {
            String log = "[" + tanggal + "] Pengguna: " + user.getNama()
                    + " (" + user.getIdPengguna() + ") | Asupan: " + item.getNamaItem()
                    + " (" + item.getKalori() + " kkal)\n";
            pipaTulis.write(log);
        }
        return struk.toString();
    }
}