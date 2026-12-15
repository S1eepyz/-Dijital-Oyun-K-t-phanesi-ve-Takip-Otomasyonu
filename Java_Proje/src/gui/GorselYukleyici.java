package gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.SwingUtilities;

/**
 * Oyun kapak gorsellerini arka planda asenkron indirir, kirpar, yuvarlar ve onbellekte saklar.
 */
public final class GorselYukleyici {

    private static final HttpClient HTTP = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build();

    private static final ExecutorService HAVUZ = Executors.newFixedThreadPool(4, runnable -> {
        Thread t = new Thread(runnable, "rawg-gorsel-yukleyici");
        t.setDaemon(true);
        return t;
    });

    private static final Map<String, BufferedImage> HAM_ONBELLEK = new ConcurrentHashMap<>();
    private static final Map<String, ImageIcon> IKON_ONBELLEK = new ConcurrentHashMap<>();
    private static final Map<String, List<BekleyenIstek>> BEKLEYENLER = new ConcurrentHashMap<>();
    private static final Map<String, Boolean> BASARISIZ_URLLER = new ConcurrentHashMap<>();

    private static final Color[][] PALETLER = {
        { new Color(49, 46, 129), new Color(30, 41, 59) },
        { new Color(15, 118, 110), new Color(30, 41, 59) },
        { new Color(126, 34, 206), new Color(30, 41, 59) },
        { new Color(3, 105, 161), new Color(30, 41, 59) },
        { new Color(180, 83, 9), new Color(30, 41, 59) },
        { new Color(190, 24, 93), new Color(30, 41, 59) }
    };

    private static final class BekleyenIstek {
        final int w;
        final int h;
        final int yaricap;
        final Consumer<ImageIcon> callback;

        BekleyenIstek(int w, int h, int yaricap, Consumer<ImageIcon> callback) {
            this.w = w;
            this.h = h;
            this.yaricap = yaricap;
            this.callback = callback;
        }
    }

    private GorselYukleyici() {
    }

    public static ImageIcon yukle(
        String url,
        String oyunAdi,
        int w,
        int h,
        int yaricap,
        Consumer<ImageIcon> onYuklendi
    ) {
        String temizUrl = url == null ? "" : url.trim();
        if (temizUrl.isEmpty() || BASARISIZ_URLLER.containsKey(temizUrl)) {
            return varsayilanKapakOlustur(oyunAdi, w, h, yaricap);
        }

        String ikonAnahtari = ikonAnahtari(temizUrl, w, h, yaricap);
        ImageIcon hazir = IKON_ONBELLEK.get(ikonAnahtari);
        if (hazir != null) {
            return hazir;
        }

        BufferedImage ham = HAM_ONBELLEK.get(temizUrl);
        if (ham != null) {
            ImageIcon olcekli = yuvarlakOlcekle(ham, w, h, yaricap);
            IKON_ONBELLEK.put(ikonAnahtari, olcekli);
            return olcekli;
        }

        if (onYuklendi != null) {
            BEKLEYENLER.compute(temizUrl, (k, mevcut) -> {
                boolean yeniBaslat = (mevcut == null);
                List<BekleyenIstek> liste = yeniBaslat ? new CopyOnWriteArrayList<>() : mevcut;
                liste.add(new BekleyenIstek(w, h, yaricap, onYuklendi));
                if (yeniBaslat) {
                    indirmeyiBaslat(temizUrl);
                }
                return liste;
            });
        }

        return varsayilanKapakOlustur(oyunAdi, w, h, yaricap);
    }

    private static void indirmeyiBaslat(String url) {
        HAVUZ.submit(() -> {
            BufferedImage indirilen = indir(url);
            List<BekleyenIstek> bekleyenler = BEKLEYENLER.remove(url);
            if (indirilen == null) {
                BASARISIZ_URLLER.put(url, Boolean.TRUE);
                return;
            }
            HAM_ONBELLEK.put(url, indirilen);
            if (bekleyenler == null) {
                return;
            }
            for (BekleyenIstek istek : bekleyenler) {
                String anahtar = ikonAnahtari(url, istek.w, istek.h, istek.yaricap);
                ImageIcon icon = IKON_ONBELLEK.computeIfAbsent(
                    anahtar,
                    k -> yuvarlakOlcekle(indirilen, istek.w, istek.h, istek.yaricap)
                );
                SwingUtilities.invokeLater(() -> istek.callback.accept(icon));
            }
        });
    }

    private static BufferedImage indir(String url) {
        try {
            HttpRequest istek = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("User-Agent", "OyunKutuphanesi/1.0")
                .GET()
                .build();
            HttpResponse<byte[]> yanit = HTTP.send(istek, HttpResponse.BodyHandlers.ofByteArray());
            if (yanit.statusCode() >= 200 && yanit.statusCode() < 300 && yanit.body() != null) {
                return ImageIO.read(new ByteArrayInputStream(yanit.body()));
            }
        } catch (Exception ignored) {
            // Cevrimdisi veya gecersiz gorsel durumunda yer tutucu gosterilir.
        }
        return null;
    }

    public static ImageIcon varsayilanKapakOlustur(String oyunAdi, int w, int h, int yaricap) {
        String ad = (oyunAdi == null || oyunAdi.trim().isEmpty()) ? "Oyun" : oyunAdi.trim();
        int secim = Math.abs(ad.hashCode()) % PALETLER.length;
        Color c1 = PALETLER[secim][0];
        Color c2 = PALETLER[secim][1];

        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        RoundRectangle2D klip = new RoundRectangle2D.Double(0, 0, w, h, yaricap, yaricap);
        g2.setClip(klip);

        g2.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
        g2.fillRect(0, 0, w, h);

        // Dekoratif hafif daireler
        g2.setColor(new Color(255, 255, 255, 20));
        g2.fillOval(-w / 4, -h / 3, w / 2, w / 2);
        g2.setColor(new Color(255, 255, 255, 14));
        g2.fillOval(w - w / 3, h - h / 2, w / 2, w / 2);

        // Bas harfler
        String basHarfler = basHarfleriCikar(ad);
        int fontBoyutu = Math.max(12, Math.min(w, h) / 3);
        g2.setFont(new Font(ModernTema.FONT_BASLIK.getFamily(), Font.BOLD, fontBoyutu));
        g2.setColor(new Color(241, 245, 249, 210));
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(basHarfler)) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(basHarfler, tx, ty);

        g2.dispose();
        return new ImageIcon(img);
    }

    private static ImageIcon yuvarlakOlcekle(BufferedImage kaynak, int w, int h, int yaricap) {
        BufferedImage hedef = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = hedef.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        g2.setClip(new RoundRectangle2D.Double(0, 0, w, h, yaricap, yaricap));

        int kw = kaynak.getWidth();
        int kh = kaynak.getHeight();
        double olcek = Math.max((double) w / kw, (double) h / kh);
        int yeniW = (int) Math.ceil(kw * olcek);
        int yeniH = (int) Math.ceil(kh * olcek);
        int x = (w - yeniW) / 2;
        int y = (h - yeniH) / 2;

        g2.drawImage(kaynak, x, y, yeniW, yeniH, null);
        g2.dispose();
        return new ImageIcon(hedef);
    }

    private static String basHarfleriCikar(String ad) {
        String[] parcalar = ad.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : parcalar) {
            for (int i = 0; i < p.length(); i++) {
                char c = p.charAt(i);
                if (Character.isLetterOrDigit(c)) {
                    sb.append(Character.toUpperCase(c));
                    break;
                }
            }
            if (sb.length() >= 2) {
                break;
            }
        }
        return sb.length() == 0 ? "GM" : sb.toString();
    }

    private static String ikonAnahtari(String url, int w, int h, int yaricap) {
        return url + "|" + w + "x" + h + "@" + yaricap;
    }
}
