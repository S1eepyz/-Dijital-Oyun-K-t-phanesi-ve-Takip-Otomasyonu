package service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * RAWG API anahtarinin yerel yapilandirma dosyasindan veya ortam degiskeninden yonetilmesini saglar.
 */
public final class RawgAyarlari {

    public static final String VARSAYILAN_API_KEY = "";
    private static final String OZELLIK_ANAHTARI = "rawg.api.key";
    private static final String DOSYA_ADI = "rawg.properties";

    private RawgAyarlari() {
    }

    public static Path getAyarDosyasiYolu() {
        Path altProjeSrc = Paths.get("Java_Proje", "src");
        if (Files.isDirectory(altProjeSrc)) {
            return Paths.get("Java_Proje", DOSYA_ADI);
        }
        return Paths.get(DOSYA_ADI);
    }

    public static String getApiKey() {
        // 1. Yerel rawg.properties dosyasi
        Path dosya = getAyarDosyasiYolu();
        if (Files.isRegularFile(dosya)) {
            Properties props = new Properties();
            try (InputStream in = Files.newInputStream(dosya)) {
                props.load(in);
                String kayitli = props.getProperty(OZELLIK_ANAHTARI);
                if (kayitli != null && !kayitli.trim().isEmpty()) {
                    return kayitli.trim();
                }
            } catch (IOException ignored) {
                // Diger kaynaklara gecilir.
            }
        }

        // 2. Ortam degiskeni
        String envKey = System.getenv("RAWG_API_KEY");
        if (envKey != null && !envKey.trim().isEmpty()) {
            return envKey.trim();
        }

        // 3. Varsayilan sabit
        return VARSAYILAN_API_KEY == null ? "" : VARSAYILAN_API_KEY.trim();
    }

    public static boolean apiKeyVarMi() {
        return !getApiKey().isEmpty();
    }

    public static void kaydetApiKey(String key) throws IOException {
        String temiz = key == null ? "" : key.trim();
        Path dosya = getAyarDosyasiYolu();
        Path ebeveyn = dosya.getParent();
        if (ebeveyn != null && !Files.exists(ebeveyn)) {
            Files.createDirectories(ebeveyn);
        }

        Properties props = new Properties();
        if (Files.isRegularFile(dosya)) {
            try (InputStream in = Files.newInputStream(dosya)) {
                props.load(in);
            } catch (IOException ignored) {
                // Yeni dosya olarak yazilir.
            }
        }

        if (temiz.isEmpty()) {
            props.remove(OZELLIK_ANAHTARI);
        } else {
            props.setProperty(OZELLIK_ANAHTARI, temiz);
        }

        try (OutputStream out = Files.newOutputStream(dosya)) {
            props.store(out, "RAWG API Yapilandirmasi");
        }
    }
}
