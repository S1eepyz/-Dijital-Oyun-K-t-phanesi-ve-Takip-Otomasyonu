package src.util;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogYoneticisi {
    private static final String DOSYA_ADI = "islem_loglari.txt";

    public static void logYaz(String mesaj) {
        new Thread(() -> {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(DOSYA_ADI, true))) {
                String zaman = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                writer.write("[" + zaman + "] " + mesaj);
                writer.newLine();
            } catch (IOException e) {
                System.err.println("Log dosyasina yazilirken hata oluştu: " + e.getMessage());
            }
        }).start();
    }
}