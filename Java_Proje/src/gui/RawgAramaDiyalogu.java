package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Window;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import gui.ModernBilesenler.ModernButon;
import gui.ModernBilesenler.ModernComboBox;
import gui.ModernBilesenler.ModernMetinAlani;
import gui.ModernBilesenler.RozetLabel;
import gui.ModernBilesenler.YuvarlakPanel;
import model.MultiPlayerOyun;
import model.Oyun;
import model.SinglePlayerOyun;
import service.RawgApiServisi;
import service.RawgAyarlari;
import service.RawgOyunBilgisi;

/**
 * RAWG API uzerinden oyun arayip kapak gorseli ve kullanicinin kendi puan/sure bilgileriyle
 * kutuphaneye ekleme yapmasini saglayan modal pencere.
 */
public class RawgAramaDiyalogu extends JDialog {

    private static final String TUR_SINGLE = "Single Player";
    private static final String TUR_MULTI = "Multi Player";

    private final RawgApiServisi apiServisi = new RawgApiServisi();
    private final Consumer<Oyun> onOyunEkle;
    private final Predicate<String> oyunMevcutMu;
    private final Runnable onApiAnahtariGuncellendi;

    private ModernMetinAlani aramaAlani;
    private ModernButon araButonu;
    private ModernButon apiAnahtariButonu;
    private JLabel durumLabel;
    private JPanel sonuclarPaneli;
    private JScrollPane scrollPane;

    public RawgAramaDiyalogu(
        Frame sahip,
        String baslangicSorgusu,
        Consumer<Oyun> onOyunEkle,
        Predicate<String> oyunMevcutMu,
        Runnable onApiAnahtariGuncellendi
    ) {
        super(sahip, "RAWG Oyun Arama", true);
        this.onOyunEkle = onOyunEkle;
        this.oyunMevcutMu = oyunMevcutMu;
        this.onApiAnahtariGuncellendi = onApiAnahtariGuncellendi;

        pencereyiHazirla(baslangicSorgusu);
        if (baslangicSorgusu != null && !baslangicSorgusu.trim().isEmpty() && RawgAyarlari.apiKeyVarMi()) {
            SwingUtilities.invokeLater(this::aramayiBaslat);
        }
    }

    private void pencereyiHazirla(String baslangicSorgusu) {
        setIconImages(ModernBilesenler.uygulamaIkonlariniOlustur());
        setMinimumSize(new Dimension(760, 580));
        setPreferredSize(new Dimension(780, 620));
        setLocationRelativeTo(getOwner());

        JPanel anaPanel = new JPanel(new BorderLayout(0, 14));
        anaPanel.setBackground(ModernTema.ARKA_PLAN);
        anaPanel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        anaPanel.add(ustAramaCubugunuOlustur(baslangicSorgusu), BorderLayout.NORTH);
        anaPanel.add(sonucAlaniniOlustur(), BorderLayout.CENTER);

        setContentPane(anaPanel);
        pack();
        setLocationRelativeTo(getOwner());
    }

    private JPanel ustAramaCubugunuOlustur(String baslangicSorgusu) {
        YuvarlakPanel ustKart = new YuvarlakPanel(new BorderLayout(0, 10), 14, ModernTema.YUZEY, ModernTema.KENARLIK_HAFIF);
        ustKart.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));

        JPanel ustSatir = new JPanel(new BorderLayout(10, 0));
        ustSatir.setOpaque(false);

        aramaAlani = new ModernMetinAlani("Oyun adı yazın (örn: The Witcher 3, GTA V, Elden Ring)...");
        if (baslangicSorgusu != null && !baslangicSorgusu.trim().isEmpty()) {
            aramaAlani.setText(baslangicSorgusu.trim());
        }
        aramaAlani.setPreferredSize(new Dimension(420, 40));
        aramaAlani.addActionListener(e -> aramayiBaslat());

        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        butonlar.setOpaque(false);

        araButonu = new ModernButon("Ara", ModernButon.Stil.BIRINCIL);
        araButonu.setPreferredSize(new Dimension(92, 40));
        araButonu.addActionListener(e -> aramayiBaslat());

        apiAnahtariButonu = new ModernButon(
            RawgAyarlari.apiKeyVarMi() ? "API Anahtarı ✓" : "API Anahtarı Ayarla",
            RawgAyarlari.apiKeyVarMi() ? ModernButon.Stil.IKINCIL : ModernButon.Stil.TEHLIKE
        );
        apiAnahtariButonu.setPreferredSize(new Dimension(176, 40));
        apiAnahtariButonu.addActionListener(e -> apiAnahtariniDuzenle());

        butonlar.add(araButonu);
        butonlar.add(apiAnahtariButonu);

        ustSatir.add(aramaAlani, BorderLayout.CENTER);
        ustSatir.add(butonlar, BorderLayout.EAST);

        durumLabel = new JLabel();
        durumLabel.setFont(ModernTema.FONT_KUCUK);
        varsayilanDurumuAyarla();

        ustKart.add(ustSatir, BorderLayout.NORTH);
        ustKart.add(durumLabel, BorderLayout.SOUTH);
        return ustKart;
    }

    private JScrollPane sonucAlaniniOlustur() {
        sonuclarPaneli = new JPanel();
        sonuclarPaneli.setBackground(ModernTema.ARKA_PLAN);
        sonuclarPaneli.setLayout(new BoxLayout(sonuclarPaneli, BoxLayout.Y_AXIS));
        sonuclarPaneli.setBorder(BorderFactory.createEmptyBorder(2, 2, 6, 4));

        bosDurumGoster(
            "RAWG Veritabanında Oyun Ara",
            "Yukarıya bir oyun adı yazıp 'Ara' butonuna basın. Seçtiğiniz oyun için kendi puan ve sürenizi girebilirsiniz."
        );

        scrollPane = new JScrollPane(sonuclarPaneli);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(ModernTema.ARKA_PLAN);
        scrollPane.setBackground(ModernTema.ARKA_PLAN);
        ModernBilesenler.scrollCubuklariniModernlestir(scrollPane);
        return scrollPane;
    }

    private void varsayilanDurumuAyarla() {
        if (RawgAyarlari.apiKeyVarMi()) {
            durumLabel.setText("RAWG API bağlantısı hazır. Aramak istediğiniz oyunun adını yazın.");
            durumLabel.setForeground(ModernTema.BASARI);
        } else {
            durumLabel.setText("API anahtarı henüz girilmemiş. Sağdaki 'API Anahtarı Ayarla' butonundan anahtarınızı kaydedin.");
            durumLabel.setForeground(ModernTema.UYARI);
        }
    }

    private void apiAnahtariniDuzenle() {
        apiAnahtariDiyalogunuAc(this, () -> {
            boolean var = RawgAyarlari.apiKeyVarMi();
            apiAnahtariButonu.setText(var ? "API Anahtarı ✓" : "API Anahtarı Ayarla");
            apiAnahtariButonu.stiliUygula(var ? ModernButon.Stil.IKINCIL : ModernButon.Stil.TEHLIKE);
            varsayilanDurumuAyarla();
            if (onApiAnahtariGuncellendi != null) {
                onApiAnahtariGuncellendi.run();
            }
            if (var && !aramaAlani.getText().trim().isEmpty()) {
                aramayiBaslat();
            }
        });
    }

    private void aramayiBaslat() {
        String sorgu = aramaAlani.getText().trim();
        if (sorgu.isEmpty()) {
            durumLabel.setText("Lütfen aramak için bir oyun adı girin.");
            durumLabel.setForeground(ModernTema.UYARI);
            aramaAlani.requestFocusInWindow();
            return;
        }
        if (!RawgAyarlari.apiKeyVarMi()) {
            durumLabel.setText("Önce RAWG API anahtarınızı tanımlamanız gerekiyor.");
            durumLabel.setForeground(ModernTema.TEHLIKE_HOVER);
            apiAnahtariniDuzenle();
            return;
        }

        araButonu.setEnabled(false);
        araButonu.setText("Aranıyor...");
        durumLabel.setText("RAWG üzerinde \"" + sorgu + "\" aranıyor...");
        durumLabel.setForeground(ModernTema.BIRINCIL_HOVER);

        new SwingWorker<List<RawgOyunBilgisi>, Void>() {
            @Override
            protected List<RawgOyunBilgisi> doInBackground() throws Exception {
                return apiServisi.oyunAra(sorgu);
            }

            @Override
            protected void done() {
                araButonu.setEnabled(true);
                araButonu.setText("Ara");
                try {
                    List<RawgOyunBilgisi> sonuclar = get();
                    sonuclariGoster(sonuclar, sorgu);
                } catch (Exception ex) {
                    Throwable neden = ex.getCause() != null ? ex.getCause() : ex;
                    String mesaj = neden.getMessage() != null ? neden.getMessage() : "Bilinmeyen hata";
                    durumLabel.setText("Arama hatası: " + mesaj);
                    durumLabel.setForeground(ModernTema.TEHLIKE_HOVER);
                    bosDurumGoster("Arama Tamamlanamadı", mesaj);
                }
            }
        }.execute();
    }

    public void sonuclariGoster(List<RawgOyunBilgisi> sonuclar, String sorgu) {
        sonuclarPaneli.removeAll();
        if (sonuclar == null || sonuclar.isEmpty()) {
            durumLabel.setText("\"" + sorgu + "\" için sonuç bulunamadı.");
            durumLabel.setForeground(ModernTema.UYARI);
            bosDurumGoster("Sonuç Bulunamadı", "Farklı veya İngilizce oyun adı ile yeniden aramayı deneyin.");
        } else {
            durumLabel.setText("\"" + sorgu + "\" için " + sonuclar.size() + " oyun bulundu.");
            durumLabel.setForeground(ModernTema.BASARI);
            for (RawgOyunBilgisi oyun : sonuclar) {
                sonuclarPaneli.add(sonucKartiOlustur(oyun));
                sonuclarPaneli.add(Box.createVerticalStrut(10));
            }
        }
        sonuclarPaneli.revalidate();
        sonuclarPaneli.repaint();
        SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
    }

    private void bosDurumGoster(String baslikMetni, String altMetin) {
        sonuclarPaneli.removeAll();
        YuvarlakPanel kart = new YuvarlakPanel(14, ModernTema.YUZEY, ModernTema.KENARLIK_HAFIF);
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));
        kart.setBorder(BorderFactory.createEmptyBorder(36, 24, 36, 24));
        kart.setAlignmentX(Component.LEFT_ALIGNMENT);
        kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JLabel baslik = new JLabel(baslikMetni);
        baslik.setFont(ModernTema.FONT_BASLIK);
        baslik.setForeground(ModernTema.METIN_ANA);
        baslik.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel aciklama = new JLabel(altMetin);
        aciklama.setFont(ModernTema.FONT_NORMAL);
        aciklama.setForeground(ModernTema.METIN_IKINCIL);
        aciklama.setAlignmentX(Component.CENTER_ALIGNMENT);

        kart.add(baslik);
        kart.add(Box.createVerticalStrut(6));
        kart.add(aciklama);
        sonuclarPaneli.add(kart);
    }

    private JPanel sonucKartiOlustur(RawgOyunBilgisi oyun) {
        YuvarlakPanel kart = new YuvarlakPanel(new BorderLayout(14, 0), 14, ModernTema.YUZEY, ModernTema.KENARLIK_HAFIF);
        kart.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 14));
        kart.setAlignmentX(Component.LEFT_ALIGNMENT);
        kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));

        // Sol: Kapak gorseli (136x78)
        JLabel kapakLabel = new JLabel();
        kapakLabel.setPreferredSize(new Dimension(136, 78));
        kapakLabel.setHorizontalAlignment(SwingConstants.CENTER);
        ImageIcon ilkIkon = GorselYukleyici.yukle(
            oyun.getGorselUrl(),
            oyun.getAd(),
            136,
            78,
            10,
            yuklenen -> kapakLabel.setIcon(yuklenen)
        );
        kapakLabel.setIcon(ilkIkon);
        kart.add(kapakLabel, BorderLayout.WEST);

        // Orta: Oyun bilgileri ve rozetler
        JPanel orta = new JPanel();
        orta.setOpaque(false);
        orta.setLayout(new BoxLayout(orta, BoxLayout.Y_AXIS));

        JLabel adLabel = new JLabel(oyun.getAd());
        adLabel.setFont(ModernTema.FONT_BASLIK);
        adLabel.setForeground(ModernTema.METIN_ANA);
        adLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel metaLabel = new JLabel(oyun.getCikisYili() + "  •  " + oyun.getTurler());
        metaLabel.setFont(ModernTema.FONT_KUCUK);
        metaLabel.setForeground(ModernTema.METIN_IKINCIL);
        metaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel platformLabel = new JLabel("Platform: " + oyun.getPlatformlar());
        platformLabel.setFont(ModernTema.FONT_KUCUK);
        platformLabel.setForeground(ModernTema.METIN_SOLUK);
        platformLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel rozetler = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rozetler.setOpaque(false);
        rozetler.setAlignmentX(Component.LEFT_ALIGNMENT);
        rozetler.setBorder(BorderFactory.createEmptyBorder(4, -6, 0, 0));

        double puan = oyun.getPuan10();
        Color puanArka = puan >= 8.5 ? ModernTema.BASARI_SOLUK : (puan >= 6.5 ? ModernTema.UYARI_SOLUK : ModernTema.TEHLIKE_SOLUK);
        Color puanYazi = puan >= 8.5 ? ModernTema.BASARI : (puan >= 6.5 ? ModernTema.UYARI : ModernTema.TEHLIKE_HOVER);
        RozetLabel puanRozeti = new RozetLabel(String.format(Locale.US, "RAWG %.1f", puan), puanArka, puanYazi);

        boolean multi = oyun.isMultiPlayerOnerisi();
        RozetLabel turRozeti = new RozetLabel(
            oyun.getOnerilenTur(),
            multi ? ModernTema.BILGI_MULTI_SOLUK : ModernTema.BILGI_SINGLE_SOLUK,
            multi ? ModernTema.BILGI_MULTI : ModernTema.BILGI_SINGLE
        );

        rozetler.add(puanRozeti);
        rozetler.add(turRozeti);

        orta.add(adLabel);
        orta.add(Box.createVerticalStrut(2));
        orta.add(metaLabel);
        orta.add(Box.createVerticalStrut(2));
        orta.add(platformLabel);
        orta.add(rozetler);

        kart.add(orta, BorderLayout.CENTER);

        // Sag: Aksiyon butonu
        JPanel aksiyonlar = new JPanel();
        aksiyonlar.setOpaque(false);
        aksiyonlar.setLayout(new BoxLayout(aksiyonlar, BoxLayout.Y_AXIS));
        aksiyonlar.setPreferredSize(new Dimension(136, 78));

        ModernButon ekleBtn = new ModernButon("+ Ekle", ModernButon.Stil.BIRINCIL);
        ekleBtn.setFont(ModernTema.FONT_KUCUK_KALIN);
        ekleBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        ekleBtn.setMaximumSize(new Dimension(136, 38));
        ekleBtn.addActionListener(e -> {
            if (oyunMevcutMu != null && oyunMevcutMu.test(oyun.getAd())) {
                JOptionPane.showMessageDialog(
                    this,
                    "\"" + oyun.getAd() + "\" oyunu kütüphanenizde zaten mevcut!\nAynı oyunu iki kez ekleyemezsiniz.",
                    "Aynı Oyun Zaten Var",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }
            kullanicidanBilgiAlVeEkle(oyun);
        });

        aksiyonlar.add(Box.createVerticalGlue());
        aksiyonlar.add(ekleBtn);
        aksiyonlar.add(Box.createVerticalGlue());

        kart.add(aksiyonlar, BorderLayout.EAST);
        return kart;
    }

    /**
     * Kullanicidan kendi puanini, hikaye suresi / oyuncu kapasitesini, platformunu ve turunu ister.
     */
    private void kullanicidanBilgiAlVeEkle(RawgOyunBilgisi bilgi) {
        JDialog detayDiyalogu = new JDialog(this, "Oyunu Kütüphaneye Ekle", JDialog.ModalityType.APPLICATION_MODAL);
        detayDiyalogu.setIconImages(ModernBilesenler.uygulamaIkonlariniOlustur());
        detayDiyalogu.setResizable(false);

        JPanel panel = new JPanel();
        panel.setBackground(ModernTema.ARKA_PLAN);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        panel.setPreferredSize(new Dimension(490, 415));

        // Ust ozet karti: kapak + ad + RAWG referans bilgisi
        YuvarlakPanel ozetKart = new YuvarlakPanel(new BorderLayout(12, 0), 12, ModernTema.YUZEY, ModernTema.KENARLIK_HAFIF);
        ozetKart.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 12));
        ozetKart.setAlignmentX(Component.LEFT_ALIGNMENT);
        ozetKart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JLabel kapakLabel = new JLabel();
        kapakLabel.setPreferredSize(new Dimension(120, 68));
        kapakLabel.setHorizontalAlignment(SwingConstants.CENTER);
        kapakLabel.setIcon(GorselYukleyici.yukle(
            bilgi.getGorselUrl(),
            bilgi.getAd(),
            120,
            68,
            8,
            yuklenen -> kapakLabel.setIcon(yuklenen)
        ));

        JPanel ozetMetin = new JPanel();
        ozetMetin.setOpaque(false);
        ozetMetin.setLayout(new BoxLayout(ozetMetin, BoxLayout.Y_AXIS));

        JLabel oyunAdLabel = new JLabel(bilgi.getAd());
        oyunAdLabel.setFont(ModernTema.FONT_BASLIK);
        oyunAdLabel.setForeground(ModernTema.METIN_ANA);
        oyunAdLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel metaLabel = new JLabel(bilgi.getCikisYili() + "  •  " + bilgi.getTurler());
        metaLabel.setFont(ModernTema.FONT_KUCUK);
        metaLabel.setForeground(ModernTema.METIN_IKINCIL);
        metaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        StringBuilder refBuilder = new StringBuilder("RAWG Referans:");
        if (bilgi.getPuan10() > 0) {
            refBuilder.append(String.format(Locale.US, " Puan %.1f/10", bilgi.getPuan10()));
        }
        if (bilgi.getOynamaSuresiSaat() > 0) {
            refBuilder.append("  •  Ort. Süre ~").append(bilgi.getOynamaSuresiSaat()).append(" Saat");
        }
        JLabel referansLabel = new JLabel(refBuilder.toString());
        referansLabel.setFont(ModernTema.FONT_ROZET);
        referansLabel.setForeground(ModernTema.METIN_SOLUK);
        referansLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        ozetMetin.add(Box.createVerticalGlue());
        ozetMetin.add(oyunAdLabel);
        ozetMetin.add(Box.createVerticalStrut(3));
        ozetMetin.add(metaLabel);
        ozetMetin.add(Box.createVerticalStrut(4));
        ozetMetin.add(referansLabel);
        ozetMetin.add(Box.createVerticalGlue());

        ozetKart.add(kapakLabel, BorderLayout.WEST);
        ozetKart.add(ozetMetin, BorderLayout.CENTER);

        // Kullanici form alanlari
        ModernMetinAlani platformAlani = new ModernMetinAlani("Örn: PC, PlayStation 5");
        platformAlani.setText(bilgi.getPlatformlar());
        platformAlani.setAlignmentX(Component.LEFT_ALIGNMENT);
        platformAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        ModernMetinAlani puanAlani = new ModernMetinAlani("0 - 10 arası puanını gir (örn. 9.0)");
        puanAlani.setAlignmentX(Component.LEFT_ALIGNMENT);
        puanAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JComboBox<String> turSecici = new ModernComboBox<>(new String[] { TUR_SINGLE, TUR_MULTI });
        turSecici.setSelectedItem(bilgi.isMultiPlayerOnerisi() ? TUR_MULTI : TUR_SINGLE);
        turSecici.setAlignmentX(Component.LEFT_ALIGNMENT);
        turSecici.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        boolean baslangicMulti = bilgi.isMultiPlayerOnerisi();
        JLabel ekstraLabel = ModernBilesenler.formEtiketi(baslangicMulti ? "Oyuncu Kapasitesi" : "Hikaye Süresi");
        ModernMetinAlani ekstraAlani = new ModernMetinAlani(
            baslangicMulti ? "Örn: 5v5 (10 Kişi)" : "Örn: 40 Saat"
        );
        ekstraAlani.setAlignmentX(Component.LEFT_ALIGNMENT);
        ekstraAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        turSecici.addActionListener(e -> {
            boolean multiSecili = TUR_MULTI.equals(turSecici.getSelectedItem());
            ekstraLabel.setText(multiSecili ? "Oyuncu Kapasitesi" : "Hikaye Süresi");
            ekstraAlani.setYerTutucu(multiSecili ? "Örn: 5v5 (10 Kişi)" : "Örn: 40 Saat");
        });

        JPanel puanSutun = new JPanel();
        puanSutun.setOpaque(false);
        puanSutun.setLayout(new BoxLayout(puanSutun, BoxLayout.Y_AXIS));
        puanSutun.add(ModernBilesenler.formEtiketi("Senin Puanın (0 - 10)"));
        puanSutun.add(Box.createVerticalStrut(4));
        puanSutun.add(puanAlani);

        JPanel turSutun = new JPanel();
        turSutun.setOpaque(false);
        turSutun.setLayout(new BoxLayout(turSutun, BoxLayout.Y_AXIS));
        turSutun.add(ModernBilesenler.formEtiketi("Tür"));
        turSutun.add(Box.createVerticalStrut(4));
        turSutun.add(turSecici);

        JPanel ikiliSatir = new JPanel(new GridLayout(1, 2, 12, 0));
        ikiliSatir.setOpaque(false);
        ikiliSatir.setAlignmentX(Component.LEFT_ALIGNMENT);
        ikiliSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        ikiliSatir.add(puanSutun);
        ikiliSatir.add(turSutun);

        JPanel butonSatiri = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        butonSatiri.setOpaque(false);
        butonSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

        ModernButon iptalBtn = new ModernButon("İptal", ModernButon.Stil.IKINCIL);
        iptalBtn.addActionListener(e -> detayDiyalogu.dispose());

        ModernButon kaydetBtn = new ModernButon("Kütüphaneye Ekle", ModernButon.Stil.BIRINCIL);

        Runnable ekleIslemi = () -> {
            String platform = platformAlani.getText().trim();
            String puanMetni = puanAlani.getText().trim().replace(',', '.');
            String ekstra = ekstraAlani.getText().trim();
            boolean multi = TUR_MULTI.equals(turSecici.getSelectedItem());

            if (platform.isEmpty() || puanMetni.isEmpty() || ekstra.isEmpty()) {
                JOptionPane.showMessageDialog(
                    detayDiyalogu,
                    "Lütfen platform, kendi puanınız ve " + (multi ? "oyuncu kapasitesi" : "hikaye süresi")
                        + " alanlarını eksiksiz doldurun.",
                    "Eksik Bilgi",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            double puan;
            try {
                puan = Double.parseDouble(puanMetni);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    detayDiyalogu,
                    "Geçersiz puan formatı! Lütfen 0 ile 10 arasında sayısal bir değer girin (ör. 8.5).",
                    "Geçersiz Puan",
                    JOptionPane.WARNING_MESSAGE
                );
                puanAlani.requestFocusInWindow();
                return;
            }

            if (Double.isNaN(puan) || Double.isInfinite(puan) || puan < 0 || puan > 10) {
                JOptionPane.showMessageDialog(
                    detayDiyalogu,
                    "Puan 0 ila 10 arasında olmalıdır.",
                    "Geçersiz Puan",
                    JOptionPane.WARNING_MESSAGE
                );
                puanAlani.requestFocusInWindow();
                return;
            }

            Oyun yeniOyun = multi
                ? new MultiPlayerOyun(0, bilgi.getAd(), platform, puan, ekstra, bilgi.getGorselUrl())
                : new SinglePlayerOyun(0, bilgi.getAd(), platform, puan, ekstra, bilgi.getGorselUrl());

            detayDiyalogu.dispose();
            if (onOyunEkle != null) {
                onOyunEkle.accept(yeniOyun);
            }
            dispose();
        };

        kaydetBtn.addActionListener(e -> ekleIslemi.run());
        ekstraAlani.addActionListener(e -> ekleIslemi.run());

        butonSatiri.add(iptalBtn);
        butonSatiri.add(kaydetBtn);

        panel.add(ozetKart);
        panel.add(Box.createVerticalStrut(14));
        panel.add(ModernBilesenler.formEtiketi("Platform"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(platformAlani);
        panel.add(Box.createVerticalStrut(10));
        panel.add(ikiliSatir);
        panel.add(Box.createVerticalStrut(10));
        panel.add(ekstraLabel);
        panel.add(Box.createVerticalStrut(4));
        panel.add(ekstraAlani);
        panel.add(Box.createVerticalStrut(18));
        panel.add(butonSatiri);

        detayDiyalogu.setContentPane(panel);
        detayDiyalogu.pack();
        detayDiyalogu.setLocationRelativeTo(this);
        SwingUtilities.invokeLater(puanAlani::requestFocusInWindow);
        detayDiyalogu.setVisible(true);
    }

    /**
     * RAWG API anahtarini goruntulemek ve kaydetmek icin koyu temali ayar penceresi acar.
     */
    public static void apiAnahtariDiyalogunuAc(Component sahip, Runnable onKaydedildi) {
        Window ustPencere = SwingUtilities.getWindowAncestor(sahip);
        if (sahip instanceof Window) {
            ustPencere = (Window) sahip;
        }
        JDialog diyalog = new JDialog(ustPencere, "RAWG API Anahtarı Ayarları", JDialog.ModalityType.APPLICATION_MODAL);
        diyalog.setIconImages(ModernBilesenler.uygulamaIkonlariniOlustur());
        diyalog.setResizable(false);

        JPanel panel = new JPanel();
        panel.setBackground(ModernTema.ARKA_PLAN);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        panel.setPreferredSize(new Dimension(470, 240));

        JLabel baslik = new JLabel("RAWG API Anahtarı");
        baslik.setFont(ModernTema.FONT_BASLIK);
        baslik.setForeground(ModernTema.METIN_ANA);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel bilgi = new JLabel(
            "<html><body style='width:390px;'>rawg.io/apidocs adresinden aldığınız API anahtarını girin. "
            + "Anahtar yerel olarak <b>" + RawgAyarlari.getAyarDosyasiYolu().getFileName()
            + "</b> dosyasına kaydedilir.</body></html>"
        );
        bilgi.setFont(ModernTema.FONT_KUCUK);
        bilgi.setForeground(ModernTema.METIN_IKINCIL);
        bilgi.setAlignmentX(Component.LEFT_ALIGNMENT);
        bilgi.setMaximumSize(new Dimension(430, 44));

        ModernMetinAlani keyAlani = new ModernMetinAlani("RAWG API anahtarınızı buraya yapıştırın");
        keyAlani.setText(RawgAyarlari.getApiKey());
        keyAlani.setAlignmentX(Component.LEFT_ALIGNMENT);
        keyAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JPanel butonSatiri = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        butonSatiri.setOpaque(false);
        butonSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

        ModernButon iptalBtn = new ModernButon("İptal", ModernButon.Stil.IKINCIL);
        iptalBtn.addActionListener(e -> diyalog.dispose());

        ModernButon kaydetBtn = new ModernButon("Kaydet", ModernButon.Stil.BIRINCIL);
        Runnable kaydetIslemi = () -> {
            try {
                RawgAyarlari.kaydetApiKey(keyAlani.getText());
                diyalog.dispose();
                if (onKaydedildi != null) {
                    onKaydedildi.run();
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(
                    diyalog,
                    "API anahtarı kaydedilemedi: " + ex.getMessage(),
                    "Kayıt Hatası",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        };
        kaydetBtn.addActionListener(e -> kaydetIslemi.run());
        keyAlani.addActionListener(e -> kaydetIslemi.run());

        butonSatiri.add(iptalBtn);
        butonSatiri.add(kaydetBtn);

        panel.add(baslik);
        panel.add(Box.createVerticalStrut(6));
        panel.add(bilgi);
        panel.add(Box.createVerticalStrut(14));
        panel.add(ModernBilesenler.formEtiketi("API Key"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(keyAlani);
        panel.add(Box.createVerticalStrut(18));
        panel.add(butonSatiri);

        diyalog.setContentPane(panel);
        diyalog.pack();
        diyalog.setLocationRelativeTo(sahip);
        diyalog.setVisible(true);
    }
}
