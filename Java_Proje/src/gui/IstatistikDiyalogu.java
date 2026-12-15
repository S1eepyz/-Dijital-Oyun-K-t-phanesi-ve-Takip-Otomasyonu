package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import gui.ModernBilesenler.IstatistikKarti;
import gui.ModernBilesenler.ModernButon;
import gui.ModernBilesenler.YuvarlakPanel;
import model.Oyun;
import model.SinglePlayerOyun;

/**
 * Kutuphane verilerini Java2D cubuk grafiklerle gorsellestiren gelismis istatistik penceresi.
 */
public class IstatistikDiyalogu extends JDialog {

    private static final Pattern SAYI_DESENI = Pattern.compile("(\\d+(?:[.,]\\d+)?)");

    public IstatistikDiyalogu(Frame sahip, List<Oyun> oyunlar) {
        super(sahip, "Kütüphane İstatistikleri", true);
        pencereyiHazirla(oyunlar == null ? List.of() : oyunlar);
    }

    private void pencereyiHazirla(List<Oyun> oyunlar) {
        setIconImages(ModernBilesenler.uygulamaIkonlariniOlustur());
        setResizable(false);

        JPanel anaPanel = new JPanel(new BorderLayout(0, 14));
        anaPanel.setBackground(ModernTema.ARKA_PLAN);
        anaPanel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        anaPanel.setPreferredSize(new Dimension(780, 560));

        // Hesaplamalar
        int toplam = oyunlar.size();
        int favoriSayisi = 0;
        double puanToplam = 0.0;
        double toplamHikayeSaati = 0.0;

        Map<String, Integer> durumDagilimi = new LinkedHashMap<>();
        durumDagilimi.put(Oyun.DURUM_OYNANIYOR, 0);
        durumDagilimi.put(Oyun.DURUM_TAMAMLANDI, 0);
        durumDagilimi.put(Oyun.DURUM_ISTEK, 0);
        durumDagilimi.put(Oyun.DURUM_BIRAKILDI, 0);

        Map<String, Integer> platformDagilimi = new LinkedHashMap<>();

        Map<String, Integer> puanDagilimi = new LinkedHashMap<>();
        puanDagilimi.put("8.5 - 10 (Harika)", 0);
        puanDagilimi.put("6.5 - 8.4 (İyi)", 0);
        puanDagilimi.put("0.0 - 6.4 (Orta / Düşük)", 0);

        for (Oyun o : oyunlar) {
            if (o.isFavori()) {
                favoriSayisi++;
            }
            puanToplam += o.getPuan();

            if (o instanceof SinglePlayerOyun) {
                toplamHikayeSaati += saatCikar(o.getHamEkstraDeger());
            }

            String durum = o.getDurum();
            durumDagilimi.put(durum, durumDagilimi.getOrDefault(durum, 0) + 1);

            String platformMetni = o.getPlatform() == null ? "Diğer" : o.getPlatform();
            for (String parca : platformMetni.split("[,/]")) {
                String temiz = parca.trim();
                if (!temiz.isEmpty()) {
                    platformDagilimi.put(temiz, platformDagilimi.getOrDefault(temiz, 0) + 1);
                }
            }

            if (o.getPuan() >= 8.5) {
                puanDagilimi.put("8.5 - 10 (Harika)", puanDagilimi.get("8.5 - 10 (Harika)") + 1);
            } else if (o.getPuan() >= 6.5) {
                puanDagilimi.put("6.5 - 8.4 (İyi)", puanDagilimi.get("6.5 - 8.4 (İyi)") + 1);
            } else {
                puanDagilimi.put("0.0 - 6.4 (Orta / Düşük)", puanDagilimi.get("0.0 - 6.4 (Orta / Düşük)") + 1);
            }
        }

        // En cok gecen ilk 6 platformu sirala
        List<Map.Entry<String, Integer>> siraliPlatformlar = new ArrayList<>(platformDagilimi.entrySet());
        siraliPlatformlar.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        Map<String, Integer> ilkPlatformlar = new LinkedHashMap<>();
        for (int i = 0; i < Math.min(6, siraliPlatformlar.size()); i++) {
            Map.Entry<String, Integer> e = siraliPlatformlar.get(i);
            ilkPlatformlar.put(e.getKey(), e.getValue());
        }

        // Ust KPI seridi
        JPanel ustKartlar = new JPanel(new GridLayout(1, 4, 12, 0));
        ustKartlar.setOpaque(false);

        ustKartlar.add(new IstatistikKarti("Toplam Oyun", String.valueOf(toplam), ModernTema.BIRINCIL_HOVER));
        ustKartlar.add(new IstatistikKarti(
            "Ortalama Puan",
            toplam == 0 ? "—" : String.format(Locale.US, "%.1f / 10", puanToplam / toplam),
            ModernTema.UYARI
        ));
        ustKartlar.add(new IstatistikKarti("Favori Oyun", String.valueOf(favoriSayisi), ModernTema.BASARI));
        ustKartlar.add(new IstatistikKarti(
            "Toplam Hikaye Süresi",
            toplamHikayeSaati > 0 ? String.format(Locale.US, "%.0f Saat", toplamHikayeSaati) : "—",
            ModernTema.BILGI_SINGLE
        ));

        // Grafik kartlari
        JPanel grafikAlani = new JPanel(new GridLayout(2, 1, 0, 12));
        grafikAlani.setOpaque(false);

        JPanel ustGrafikSatiri = new JPanel(new GridLayout(1, 2, 12, 0));
        ustGrafikSatiri.setOpaque(false);
        ustGrafikSatiri.add(grafikKartiOlustur(
            "Oynama Durumu Dağılımı",
            durumDagilimi,
            new Color[] { ModernTema.BILGI_SINGLE, ModernTema.BASARI, ModernTema.UYARI, ModernTema.METIN_SOLUK }
        ));
        ustGrafikSatiri.add(grafikKartiOlustur(
            "Puan Dağılımı",
            puanDagilimi,
            new Color[] { ModernTema.BASARI, ModernTema.UYARI, ModernTema.TEHLIKE_HOVER }
        ));

        grafikAlani.add(ustGrafikSatiri);
        grafikAlani.add(grafikKartiOlustur(
            "Platform Dağılımı (İlk 6)",
            ilkPlatformlar,
            new Color[] {
                ModernTema.BIRINCIL_HOVER, ModernTema.BILGI_SINGLE, ModernTema.BILGI_MULTI,
                ModernTema.BASARI, ModernTema.UYARI, ModernTema.TEHLIKE_HOVER
            }
        ));

        // Alt kapat butonu
        JPanel altBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        altBar.setOpaque(false);
        ModernButon kapatBtn = new ModernButon("Kapat", ModernButon.Stil.IKINCIL);
        kapatBtn.addActionListener(e -> dispose());
        altBar.add(kapatBtn);

        anaPanel.add(ustKartlar, BorderLayout.NORTH);
        anaPanel.add(grafikAlani, BorderLayout.CENTER);
        anaPanel.add(altBar, BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(
            e -> dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        setContentPane(anaPanel);
        pack();
        setLocationRelativeTo(getOwner());
    }

    private double saatCikar(String metin) {
        if (metin == null || metin.trim().isEmpty()) {
            return 0.0;
        }
        Matcher m = SAYI_DESENI.matcher(metin);
        if (m.find()) {
            try {
                return Double.parseDouble(m.group(1).replace(',', '.'));
            } catch (NumberFormatException ignored) {
                return 0.0;
            }
        }
        return 0.0;
    }

    private JPanel grafikKartiOlustur(String baslik, Map<String, Integer> veri, Color[] renkler) {
        YuvarlakPanel kart = new YuvarlakPanel(new BorderLayout(0, 8), 14, ModernTema.YUZEY, ModernTema.KENARLIK_HAFIF);
        kart.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));

        JLabel baslikLabel = new JLabel(baslik);
        baslikLabel.setFont(ModernTema.FONT_ALT_BASLIK);
        baslikLabel.setForeground(ModernTema.METIN_ANA);
        kart.add(baslikLabel, BorderLayout.NORTH);

        kart.add(new YatayCubukGrafikPaneli(veri, renkler), BorderLayout.CENTER);
        return kart;
    }

    private static class YatayCubukGrafikPaneli extends JPanel {
        private final Map<String, Integer> veri;
        private final Color[] renkler;

        YatayCubukGrafikPaneli(Map<String, Integer> veri, Color[] renkler) {
            this.veri = veri;
            this.renkler = renkler;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            ModernBilesenler.kaliteliCizimAc(g2);

            if (veri.isEmpty()) {
                g2.setFont(ModernTema.FONT_KUCUK);
                g2.setColor(ModernTema.METIN_SOLUK);
                g2.drawString("Henüz veri yok.", 4, getHeight() / 2);
                g2.dispose();
                return;
            }

            int max = 1;
            for (int v : veri.values()) {
                if (v > max) {
                    max = v;
                }
            }

            int satirSayisi = veri.size();
            int yukseklik = getHeight();
            int satirYuksekligi = Math.max(22, Math.min(34, yukseklik / Math.max(1, satirSayisi)));
            int etiketGenislik = Math.min(155, getWidth() / 3);
            int sagBosluk = 36;
            int barAlani = Math.max(40, getWidth() - etiketGenislik - sagBosluk - 12);
            int barYuksekligi = Math.max(10, satirYuksekligi - 12);

            int idx = 0;
            for (Map.Entry<String, Integer> entry : veri.entrySet()) {
                int y = idx * satirYuksekligi;
                String etiket = entry.getKey();
                int deger = entry.getValue();
                Color renk = renkler[idx % renkler.length];

                // Etiket
                g2.setFont(ModernTema.FONT_KUCUK);
                g2.setColor(ModernTema.METIN_IKINCIL);
                String kisaEtiket = etiket.length() > 22 ? etiket.substring(0, 20) + ".." : etiket;
                g2.drawString(kisaEtiket, 0, y + barYuksekligi / 2 + 6);

                // Arka plan cubugu
                int bx = etiketGenislik + 6;
                int by = y + 3;
                g2.setColor(ModernTema.GIRDILER_ARKA);
                g2.fillRoundRect(bx, by, barAlani, barYuksekligi, barYuksekligi, barYuksekligi);

                // Dolu cubuk
                if (deger > 0) {
                    int dolguW = Math.max(barYuksekligi, (int) Math.round((double) deger / max * barAlani));
                    g2.setColor(renk);
                    g2.fillRoundRect(bx, by, dolguW, barYuksekligi, barYuksekligi, barYuksekligi);
                }

                // Sayi degeri
                g2.setFont(ModernTema.FONT_KUCUK_KALIN);
                g2.setColor(ModernTema.METIN_ANA);
                g2.drawString(String.valueOf(deger), bx + barAlani + 10, y + barYuksekligi / 2 + 6);

                idx++;
            }

            g2.dispose();
        }
    }
}
