package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import gui.ModernBilesenler.ModernButon;
import gui.ModernBilesenler.ModernComboBox;
import gui.ModernBilesenler.ModernMetinAlani;
import gui.ModernBilesenler.RozetLabel;
import gui.ModernBilesenler.YuvarlakPanel;
import model.MultiPlayerOyun;
import model.Oyun;

/**
 * Bir oyuna cift tiklandiginda kapak gorseli, puan, oynama durumu, favori, platform,
 * sure/kapasite ve kisisel notlarin duzenlenmesini saglayan modern detay penceresi.
 */
public class OyunDetayDiyalogu extends JDialog {

    private final Oyun oyun;
    private final Consumer<Oyun> onKaydet;
    private boolean favoriDurum;

    public OyunDetayDiyalogu(Frame sahip, Oyun oyun, Consumer<Oyun> onKaydet) {
        super(sahip, "Oyun Detayları — " + oyun.getAd(), true);
        this.oyun = oyun;
        this.onKaydet = onKaydet;
        this.favoriDurum = oyun.isFavori();
        pencereyiHazirla();
    }

    private void pencereyiHazirla() {
        setIconImages(ModernBilesenler.uygulamaIkonlariniOlustur());
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setBackground(ModernTema.ARKA_PLAN);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        panel.setPreferredSize(new Dimension(540, 520));

        // Ust ozet karti: kapak + ad + rozetler + favori butonu
        YuvarlakPanel ozetKart = new YuvarlakPanel(new BorderLayout(14, 0), 12, ModernTema.YUZEY, ModernTema.KENARLIK_HAFIF);
        ozetKart.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 14));
        ozetKart.setAlignmentX(Component.LEFT_ALIGNMENT);
        ozetKart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 106));

        JLabel kapakLabel = new JLabel();
        kapakLabel.setPreferredSize(new Dimension(140, 80));
        kapakLabel.setHorizontalAlignment(SwingConstants.CENTER);
        kapakLabel.setIcon(GorselYukleyici.yukle(
            oyun.getGorselUrl(),
            oyun.getAd(),
            140,
            80,
            8,
            yuklenen -> kapakLabel.setIcon(yuklenen)
        ));

        JPanel ozetMetin = new JPanel();
        ozetMetin.setOpaque(false);
        ozetMetin.setLayout(new BoxLayout(ozetMetin, BoxLayout.Y_AXIS));

        JLabel adLabel = new JLabel(oyun.getAd());
        adLabel.setFont(ModernTema.FONT_BASLIK);
        adLabel.setForeground(ModernTema.METIN_ANA);
        adLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        boolean multi = oyun instanceof MultiPlayerOyun;
        JPanel rozetSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rozetSatiri.setOpaque(false);
        rozetSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        rozetSatiri.setBorder(BorderFactory.createEmptyBorder(4, -6, 0, 0));

        RozetLabel turRozet = new RozetLabel(
            oyun.getTur(),
            multi ? ModernTema.BILGI_MULTI_SOLUK : ModernTema.BILGI_SINGLE_SOLUK,
            multi ? ModernTema.BILGI_MULTI : ModernTema.BILGI_SINGLE
        );
        RozetLabel idRozet = new RozetLabel("#" + oyun.getId(), ModernTema.YUZEY_VURGU, ModernTema.METIN_IKINCIL);
        rozetSatiri.add(turRozet);
        rozetSatiri.add(idRozet);

        ModernButon favoriBtn = new ModernButon("", ModernButon.Stil.IKINCIL);
        favoriBtn.setFont(ModernTema.FONT_KUCUK_KALIN);
        favoriBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        favoriBtn.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        Runnable favoriGuncelle = () -> {
            favoriBtn.setText(favoriDurum ? "Favori: Açık" : "Favorilere Ekle");
            favoriBtn.stiliUygula(favoriDurum ? ModernButon.Stil.BIRINCIL : ModernButon.Stil.IKINCIL);
        };
        favoriGuncelle.run();
        favoriBtn.addActionListener(e -> {
            favoriDurum = !favoriDurum;
            favoriGuncelle.run();
        });

        ozetMetin.add(adLabel);
        ozetMetin.add(rozetSatiri);
        ozetMetin.add(Box.createVerticalStrut(6));
        ozetMetin.add(favoriBtn);

        ozetKart.add(kapakLabel, BorderLayout.WEST);
        ozetKart.add(ozetMetin, BorderLayout.CENTER);

        // 1. Satir: Puan + Oynama Durumu
        ModernMetinAlani puanAlani = new ModernMetinAlani("0 - 10 (örn. 9.0)");
        puanAlani.setText(String.format(Locale.US, "%.1f", oyun.getPuan()));
        puanAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        puanAlani.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> durumSecici = new ModernComboBox<>(new String[] {
            Oyun.DURUM_OYNANIYOR,
            Oyun.DURUM_TAMAMLANDI,
            Oyun.DURUM_ISTEK,
            Oyun.DURUM_BIRAKILDI
        });
        durumSecici.setSelectedItem(oyun.getDurum());
        durumSecici.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        durumSecici.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel puanSutun = sutunOlustur("Puan (0 - 10)", puanAlani);
        JPanel durumSutun = sutunOlustur("Oynama Durumu", durumSecici);

        JPanel ilkSatir = new JPanel(new GridLayout(1, 2, 12, 0));
        ilkSatir.setOpaque(false);
        ilkSatir.setAlignmentX(Component.LEFT_ALIGNMENT);
        ilkSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        ilkSatir.add(puanSutun);
        ilkSatir.add(durumSutun);

        // 2. Satir: Platform + Hikaye Suresi / Oyuncu Kapasitesi
        ModernMetinAlani platformAlani = new ModernMetinAlani("Örn: PC, PlayStation 5");
        platformAlani.setText(oyun.getPlatform());
        platformAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        platformAlani.setAlignmentX(Component.LEFT_ALIGNMENT);

        ModernMetinAlani ekstraAlani = new ModernMetinAlani(multi ? "Örn: 5v5 (10 Kişi)" : "Örn: 45 Saat");
        ekstraAlani.setText(oyun.getHamEkstraDeger());
        ekstraAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        ekstraAlani.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel platformSutun = sutunOlustur("Platform", platformAlani);
        JPanel ekstraSutun = sutunOlustur(multi ? "Oyuncu Kapasitesi" : "Hikaye Süresi", ekstraAlani);

        JPanel ikinciSatir = new JPanel(new GridLayout(1, 2, 12, 0));
        ikinciSatir.setOpaque(false);
        ikinciSatir.setAlignmentX(Component.LEFT_ALIGNMENT);
        ikinciSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        ikinciSatir.add(platformSutun);
        ikinciSatir.add(ekstraSutun);

        // 3. Kisisel Notlar / Yorum alani
        JTextArea notlarAlani = new JTextArea(oyun.getNotlar(), 5, 30);
        notlarAlani.setLineWrap(true);
        notlarAlani.setWrapStyleWord(true);
        notlarAlani.setFont(ModernTema.FONT_NORMAL);
        notlarAlani.setBackground(ModernTema.GIRDILER_ARKA);
        notlarAlani.setForeground(ModernTema.METIN_ANA);
        notlarAlani.setCaretColor(ModernTema.BIRINCIL_HOVER);
        notlarAlani.setSelectionColor(ModernTema.BIRINCIL);
        notlarAlani.setSelectedTextColor(Color.WHITE);
        notlarAlani.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane notScroll = new JScrollPane(notlarAlani);
        notScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        notScroll.setBorder(BorderFactory.createLineBorder(ModernTema.KENARLIK, 1, true));
        notScroll.setPreferredSize(new Dimension(490, 120));
        notScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        ModernBilesenler.scrollCubuklariniModernlestir(notScroll);

        // Alt butonlar
        JPanel butonSatiri = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        butonSatiri.setOpaque(false);
        butonSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

        ModernButon iptalBtn = new ModernButon("İptal", ModernButon.Stil.IKINCIL);
        iptalBtn.addActionListener(e -> dispose());

        ModernButon kaydetBtn = new ModernButon("Değişiklikleri Kaydet", ModernButon.Stil.BIRINCIL);
        kaydetBtn.addActionListener(e -> {
            String puanMetni = puanAlani.getText().trim().replace(',', '.');
            String platform = platformAlani.getText().trim();
            String ekstra = ekstraAlani.getText().trim();

            if (platform.isEmpty() || ekstra.isEmpty() || puanMetni.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Lütfen puan, platform ve " + (multi ? "oyuncu kapasitesi" : "hikaye süresi") + " alanlarını doldurun.",
                    "Eksik Bilgi",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            double yeniPuan;
            try {
                yeniPuan = Double.parseDouble(puanMetni);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Geçersiz puan formatı! Lütfen 0 ile 10 arasında sayısal bir değer girin.",
                    "Geçersiz Puan",
                    JOptionPane.WARNING_MESSAGE
                );
                puanAlani.requestFocusInWindow();
                return;
            }
            if (Double.isNaN(yeniPuan) || Double.isInfinite(yeniPuan) || yeniPuan < 0 || yeniPuan > 10) {
                JOptionPane.showMessageDialog(
                    this,
                    "Puan 0 ila 10 arasında olmalıdır.",
                    "Geçersiz Puan",
                    JOptionPane.WARNING_MESSAGE
                );
                puanAlani.requestFocusInWindow();
                return;
            }

            oyun.setPuan(yeniPuan);
            oyun.setPlatform(platform);
            oyun.setHamEkstraDeger(ekstra);
            oyun.setDurum((String) durumSecici.getSelectedItem());
            oyun.setFavori(favoriDurum);
            oyun.setNotlar(notlarAlani.getText().trim());

            dispose();
            if (onKaydet != null) {
                onKaydet.accept(oyun);
            }
        });

        butonSatiri.add(iptalBtn);
        butonSatiri.add(kaydetBtn);

        panel.add(ozetKart);
        panel.add(Box.createVerticalStrut(14));
        panel.add(ilkSatir);
        panel.add(Box.createVerticalStrut(10));
        panel.add(ikinciSatir);
        panel.add(Box.createVerticalStrut(10));
        panel.add(ModernBilesenler.formEtiketi("Kişisel Notlar / Yorum"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(notScroll);
        panel.add(Box.createVerticalStrut(16));
        panel.add(butonSatiri);

        getRootPane().registerKeyboardAction(
            e -> dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        setContentPane(panel);
        pack();
        setLocationRelativeTo(getOwner());
        SwingUtilities.invokeLater(() -> {
            puanAlani.requestFocusInWindow();
            puanAlani.selectAll();
        });
    }

    private JPanel sutunOlustur(String etiket, Component bilesen) {
        JPanel sutun = new JPanel();
        sutun.setOpaque(false);
        sutun.setLayout(new BoxLayout(sutun, BoxLayout.Y_AXIS));
        sutun.add(ModernBilesenler.formEtiketi(etiket));
        sutun.add(Box.createVerticalStrut(4));
        sutun.add(bilesen);
        return sutun;
    }
}
