package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import gui.ModernBilesenler.ModernButon;
import gui.ModernBilesenler.ModernComboBox;
import gui.ModernBilesenler.ModernMetinAlani;
import gui.ModernBilesenler.ModernSifreAlani;
import gui.ModernBilesenler.OyunLogosu;
import gui.ModernBilesenler.RozetLabel;
import gui.ModernBilesenler.YuvarlakPanel;

/**
 * Kullanici giris ve yeni kayit akislarini yoneten modern Swing penceresi.
 */
public class GirisEkrani extends JFrame {

    private static final String SECENEK_MOCK = "Mock Veri (Bellek İçi)";
    private static final String SECENEK_MYSQL = "MySQL Veritabanı";
    private static final String KART_GIRIS = "GIRIS";
    private static final String KART_KAYIT = "KAYIT";

    private final IOyunServisi mockServis;
    private final IOyunServisi dbServis;
    private IOyunServisi aktifServis;

    private JComboBox<String> veriKaynagiSecici;
    private JLabel kaynakBilgiLabel;
    private RozetLabel modRozeti;

    private CardLayout formKartLayout;
    private JPanel formKartPaneli;
    private ModernButon girisSekmeButonu;
    private ModernButon kayitSekmeButonu;
    private ModernButon demoDoldurButonu;

    private ModernMetinAlani girisKullaniciAlani;
    private ModernSifreAlani girisSifreAlani;

    private ModernMetinAlani kayitKullaniciAlani;
    private ModernSifreAlani kayitSifreAlani;
    private ModernSifreAlani kayitSifreTekrarAlani;

    public GirisEkrani() {
        this(new MockVeriYoneticisi(), new VeritabaniServisAdaptoru(), true);
    }

    public GirisEkrani(IOyunServisi servis) {
        this(
            servis instanceof VeritabaniServisAdaptoru ? new MockVeriYoneticisi() : servis,
            servis instanceof VeritabaniServisAdaptoru ? servis : new VeritabaniServisAdaptoru(),
            !(servis instanceof VeritabaniServisAdaptoru)
        );
    }

    private GirisEkrani(IOyunServisi mockServis, IOyunServisi dbServis, boolean mockVarsayilan) {
        if (mockServis == null || dbServis == null) {
            throw new IllegalArgumentException("Servis nesneleri null olamaz.");
        }
        this.mockServis = mockServis;
        this.dbServis = dbServis;
        this.aktifServis = mockVarsayilan ? mockServis : dbServis;

        pencereyiHazirla(mockVarsayilan);
    }

    private void pencereyiHazirla(boolean mockVarsayilan) {
        setTitle("Oyun Kütüphanesi — Giriş ve Kayıt");
        setIconImages(ModernBilesenler.uygulamaIkonlariniOlustur());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel kokPanel = new JPanel(new BorderLayout());
        kokPanel.setBackground(ModernTema.ARKA_PLAN);
        kokPanel.setPreferredSize(new Dimension(820, 520));

        kokPanel.add(solTanitimPaneliniOlustur(mockVarsayilan), BorderLayout.WEST);
        kokPanel.add(sagFormPaneliniOlustur(), BorderLayout.CENTER);

        kaynakBilgisiniGuncelle();
        sekmeSec(KART_GIRIS);

        setContentPane(kokPanel);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel solTanitimPaneliniOlustur(boolean mockVarsayilan) {
        JPanel solPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                ModernBilesenler.kaliteliCizimAc(g2);
                GradientPaint grad = new GradientPaint(
                    0, 0, new Color(24, 34, 62),
                    getWidth(), getHeight(), new Color(15, 23, 42)
                );
                g2.setPaint(grad);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Dekoratif yumusak isik halkalari
                g2.setColor(new Color(99, 102, 241, 24));
                g2.fillOval(-60, -50, 220, 220);
                g2.setColor(new Color(168, 85, 247, 18));
                g2.fillOval(getWidth() - 120, getHeight() - 140, 220, 220);

                // Sag kenar ince ayirici
                g2.setColor(ModernTema.KENARLIK_HAFIF);
                g2.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());
                g2.dispose();
            }
        };
        solPanel.setLayout(new BoxLayout(solPanel, BoxLayout.Y_AXIS));
        solPanel.setPreferredSize(new Dimension(340, 520));
        solPanel.setBorder(BorderFactory.createEmptyBorder(34, 30, 28, 30));

        OyunLogosu logo = new OyunLogosu(52);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        solPanel.add(logo);
        solPanel.add(Box.createVerticalStrut(18));

        JLabel baslik = new JLabel("Oyun Kütüphanesi");
        baslik.setFont(ModernTema.FONT_BASLIK_BUYUK);
        baslik.setForeground(ModernTema.METIN_ANA);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);
        solPanel.add(baslik);
        solPanel.add(Box.createVerticalStrut(8));

        JLabel aciklama = new JLabel(
            "<html><body style='width:210px;'>Kişisel oyun koleksiyonunuzu tek ekrandan düzenleyin, "
            + "puanlayın ve anlık filtreleyin.</body></html>"
        );
        aciklama.setFont(ModernTema.FONT_NORMAL);
        aciklama.setForeground(ModernTema.METIN_IKINCIL);
        aciklama.setAlignmentX(Component.LEFT_ALIGNMENT);
        aciklama.setMaximumSize(new Dimension(280, 64));
        solPanel.add(aciklama);
        solPanel.add(Box.createVerticalStrut(24));

        solPanel.add(ozellikSatiri("Single & Multi Player oyun takibi", ModernTema.BILGI_SINGLE));
        solPanel.add(Box.createVerticalStrut(10));
        solPanel.add(ozellikSatiri("Anlık arama, sıralama ve istatistikler", ModernTema.BIRINCIL_HOVER));
        solPanel.add(Box.createVerticalStrut(10));
        solPanel.add(ozellikSatiri("Bellek içi Mock ve MySQL veritabanı desteği", ModernTema.BASARI));

        solPanel.add(Box.createVerticalGlue());

        // Veri kaynagi secim karti
        YuvarlakPanel kaynakKarti = new YuvarlakPanel(14, new Color(30, 41, 59, 190), ModernTema.KENARLIK);
        kaynakKarti.setLayout(new BoxLayout(kaynakKarti, BoxLayout.Y_AXIS));
        kaynakKarti.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        kaynakKarti.setAlignmentX(Component.LEFT_ALIGNMENT);
        kaynakKarti.setMaximumSize(new Dimension(280, 140));

        JPanel ustKaynakSatiri = new JPanel(new BorderLayout());
        ustKaynakSatiri.setOpaque(false);
        ustKaynakSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel kaynakBaslik = new JLabel("Veri Kaynağı");
        kaynakBaslik.setFont(ModernTema.FONT_KUCUK_KALIN);
        kaynakBaslik.setForeground(ModernTema.METIN_IKINCIL);

        modRozeti = new RozetLabel("MOCK", ModernTema.BASARI_SOLUK, ModernTema.BASARI);

        ustKaynakSatiri.add(kaynakBaslik, BorderLayout.WEST);
        ustKaynakSatiri.add(modRozeti, BorderLayout.EAST);

        veriKaynagiSecici = new ModernComboBox<>(new String[] { SECENEK_MOCK, SECENEK_MYSQL });
        veriKaynagiSecici.setSelectedItem(mockVarsayilan ? SECENEK_MOCK : SECENEK_MYSQL);
        veriKaynagiSecici.setAlignmentX(Component.LEFT_ALIGNMENT);
        veriKaynagiSecici.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        veriKaynagiSecici.addActionListener(e -> veriKaynaginiDegistir());

        kaynakBilgiLabel = new JLabel();
        kaynakBilgiLabel.setFont(ModernTema.FONT_KUCUK);
        kaynakBilgiLabel.setForeground(ModernTema.METIN_SOLUK);
        kaynakBilgiLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        kaynakKarti.add(ustKaynakSatiri);
        kaynakKarti.add(Box.createVerticalStrut(8));
        kaynakKarti.add(veriKaynagiSecici);
        kaynakKarti.add(Box.createVerticalStrut(8));
        kaynakKarti.add(kaynakBilgiLabel);

        solPanel.add(kaynakKarti);
        return solPanel;
    }

    private JPanel ozellikSatiri(String metin, Color noktaRengi) {
        JPanel satir = new JPanel();
        satir.setOpaque(false);
        satir.setLayout(new BoxLayout(satir, BoxLayout.X_AXIS));
        satir.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel nokta = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                ModernBilesenler.kaliteliCizimAc(g2);
                g2.setColor(noktaRengi);
                g2.fillOval(0, 4, 7, 7);
                g2.dispose();
            }
        };
        nokta.setOpaque(false);
        nokta.setPreferredSize(new Dimension(10, 16));
        nokta.setMaximumSize(new Dimension(10, 16));

        JLabel label = new JLabel(metin);
        label.setFont(ModernTema.FONT_KUCUK);
        label.setForeground(ModernTema.METIN_ANA);

        satir.add(nokta);
        satir.add(Box.createHorizontalStrut(8));
        satir.add(label);
        satir.add(Box.createHorizontalGlue());
        return satir;
    }

    private JPanel sagFormPaneliniOlustur() {
        JPanel sagPanel = new JPanel(new BorderLayout(0, 20));
        sagPanel.setBackground(ModernTema.ARKA_PLAN);
        sagPanel.setBorder(BorderFactory.createEmptyBorder(34, 42, 34, 42));

        // Segmented sekme secici
        YuvarlakPanel sekmeCubugu = new YuvarlakPanel(new GridLayout(1, 2, 6, 0), 12, ModernTema.YUZEY, ModernTema.KENARLIK_HAFIF);
        sekmeCubugu.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        girisSekmeButonu = new ModernButon("Giriş Yap", ModernButon.Stil.BIRINCIL);
        girisSekmeButonu.setYaricap(9);
        girisSekmeButonu.addActionListener(e -> sekmeSec(KART_GIRIS));

        kayitSekmeButonu = new ModernButon("Kayıt Ol", ModernButon.Stil.HAYALET);
        kayitSekmeButonu.setYaricap(9);
        kayitSekmeButonu.addActionListener(e -> sekmeSec(KART_KAYIT));

        sekmeCubugu.add(girisSekmeButonu);
        sekmeCubugu.add(kayitSekmeButonu);

        sagPanel.add(sekmeCubugu, BorderLayout.NORTH);

        formKartLayout = new CardLayout();
        formKartPaneli = new JPanel(formKartLayout);
        formKartPaneli.setOpaque(false);
        formKartPaneli.add(girisFormunuOlustur(), KART_GIRIS);
        formKartPaneli.add(kayitFormunuOlustur(), KART_KAYIT);

        sagPanel.add(formKartPaneli, BorderLayout.CENTER);
        return sagPanel;
    }

    private JPanel girisFormunuOlustur() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel baslik = new JLabel("Tekrar Hoş Geldiniz");
        baslik.setFont(ModernTema.FONT_BASLIK_BUYUK);
        baslik.setForeground(ModernTema.METIN_ANA);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel altBaslik = new JLabel("Devam etmek için kullanıcı bilgilerinizi girin.");
        altBaslik.setFont(ModernTema.FONT_NORMAL);
        altBaslik.setForeground(ModernTema.METIN_IKINCIL);
        altBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);
        altBaslik.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        girisKullaniciAlani = new ModernMetinAlani("Kullanıcı adınızı girin");
        girisKullaniciAlani.setAlignmentX(Component.LEFT_ALIGNMENT);
        girisKullaniciAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        girisSifreAlani = new ModernSifreAlani("Şifrenizi girin");
        girisSifreAlani.setAlignmentX(Component.LEFT_ALIGNMENT);
        girisSifreAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        girisSifreAlani.addActionListener(e -> girisYap());

        ModernButon girisButonu = new ModernButon("Giriş Yap", ModernButon.Stil.BIRINCIL);
        girisButonu.setAlignmentX(Component.LEFT_ALIGNMENT);
        girisButonu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        girisButonu.addActionListener(e -> girisYap());

        demoDoldurButonu = new ModernButon("Demo Hesabı Doldur (admin / 1234)", ModernButon.Stil.IKINCIL);
        demoDoldurButonu.setFont(ModernTema.FONT_KUCUK_KALIN);
        demoDoldurButonu.setAlignmentX(Component.LEFT_ALIGNMENT);
        demoDoldurButonu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        demoDoldurButonu.addActionListener(e -> {
            girisKullaniciAlani.setText("admin");
            girisSifreAlani.setText("1234");
            girisButonu.requestFocusInWindow();
        });

        panel.add(Box.createVerticalStrut(8));
        panel.add(baslik);
        panel.add(Box.createVerticalStrut(4));
        panel.add(altBaslik);
        panel.add(Box.createVerticalStrut(26));

        panel.add(ModernBilesenler.formEtiketi("Kullanıcı Adı"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(girisKullaniciAlani);
        panel.add(Box.createVerticalStrut(16));

        panel.add(ModernBilesenler.formEtiketi("Şifre"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(girisSifreAlani);
        panel.add(Box.createVerticalStrut(24));

        panel.add(girisButonu);
        panel.add(Box.createVerticalStrut(10));
        panel.add(demoDoldurButonu);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel kayitFormunuOlustur() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel baslik = new JLabel("Yeni Hesap Oluştur");
        baslik.setFont(ModernTema.FONT_BASLIK_BUYUK);
        baslik.setForeground(ModernTema.METIN_ANA);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel altBaslik = new JLabel("Kendi oyun arşivinizi oluşturmak için kayıt olun.");
        altBaslik.setFont(ModernTema.FONT_NORMAL);
        altBaslik.setForeground(ModernTema.METIN_IKINCIL);
        altBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);
        altBaslik.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        kayitKullaniciAlani = new ModernMetinAlani("Benzersiz bir kullanıcı adı");
        kayitKullaniciAlani.setAlignmentX(Component.LEFT_ALIGNMENT);
        kayitKullaniciAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        kayitSifreAlani = new ModernSifreAlani("Şifrenizi belirleyin");
        kayitSifreAlani.setAlignmentX(Component.LEFT_ALIGNMENT);
        kayitSifreAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        kayitSifreTekrarAlani = new ModernSifreAlani("Şifrenizi tekrar girin");
        kayitSifreTekrarAlani.setAlignmentX(Component.LEFT_ALIGNMENT);
        kayitSifreTekrarAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        kayitSifreTekrarAlani.addActionListener(e -> kayitOl());

        ModernButon kayitButonu = new ModernButon("Hesap Oluştur", ModernButon.Stil.BIRINCIL);
        kayitButonu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kayitButonu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        kayitButonu.addActionListener(e -> kayitOl());

        panel.add(Box.createVerticalStrut(8));
        panel.add(baslik);
        panel.add(Box.createVerticalStrut(4));
        panel.add(altBaslik);
        panel.add(Box.createVerticalStrut(20));

        panel.add(ModernBilesenler.formEtiketi("Kullanıcı Adı"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(kayitKullaniciAlani);
        panel.add(Box.createVerticalStrut(12));

        panel.add(ModernBilesenler.formEtiketi("Şifre"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(kayitSifreAlani);
        panel.add(Box.createVerticalStrut(12));

        panel.add(ModernBilesenler.formEtiketi("Şifre (Tekrar)"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(kayitSifreTekrarAlani);
        panel.add(Box.createVerticalStrut(20));

        panel.add(kayitButonu);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private void sekmeSec(String kartAdi) {
        formKartLayout.show(formKartPaneli, kartAdi);
        boolean girisSecili = KART_GIRIS.equals(kartAdi);
        girisSekmeButonu.stiliUygula(girisSecili ? ModernButon.Stil.BIRINCIL : ModernButon.Stil.HAYALET);
        kayitSekmeButonu.stiliUygula(girisSecili ? ModernButon.Stil.HAYALET : ModernButon.Stil.BIRINCIL);
    }

    private void veriKaynaginiDegistir() {
        aktifServis.oturumKapat();
        String secilen = (String) veriKaynagiSecici.getSelectedItem();
        aktifServis = SECENEK_MYSQL.equals(secilen) ? dbServis : mockServis;
        kaynakBilgisiniGuncelle();
    }

    private void kaynakBilgisiniGuncelle() {
        boolean mockAktif = (aktifServis == mockServis);
        if (mockAktif) {
            modRozeti.setText("MOCK");
            modRozeti.setRozetRenkleri(ModernTema.BASARI_SOLUK, ModernTema.BASARI);
            kaynakBilgiLabel.setText("Demo giriş: admin / 1234 veya oyuncu / 1234");
        } else {
            modRozeti.setText("MYSQL");
            modRozeti.setRozetRenkleri(ModernTema.BILGI_SINGLE_SOLUK, ModernTema.BILGI_SINGLE);
            kaynakBilgiLabel.setText("Veritabanı: oyun_kutuphanesi (JDBC)");
        }
        if (demoDoldurButonu != null) {
            demoDoldurButonu.setVisible(mockAktif);
        }
    }

    private void girisYap() {
        String kullaniciAdi = girisKullaniciAlani.getText().trim();
        String sifre = new String(girisSifreAlani.getPassword());

        if (kullaniciAdi.isEmpty() || sifre.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Kullanıcı adı ve şifre alanları boş bırakılamaz.",
                "Eksik Bilgi",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (aktifServis.kullaniciGiris(kullaniciAdi, sifre)) {
            String oturumKullanicisi = aktifServis.getAktifKullaniciAdi();
            String gosterilecekKullanici = (oturumKullanicisi == null || oturumKullanicisi.trim().isEmpty())
                ? kullaniciAdi
                : oturumKullanicisi.trim();
            girisSifreAlani.setText("");
            dispose();
            SwingUtilities.invokeLater(() -> {
                AnaPencere anaPencere = new AnaPencere(aktifServis, gosterilecekKullanici);
                anaPencere.setVisible(true);
            });
        } else {
            String ekMesaj = (aktifServis == dbServis)
                ? "\n(MySQL sunucusunun çalıştığından emin olun veya Mock Veri modunu seçin.)"
                : "";
            JOptionPane.showMessageDialog(
                this,
                "Kullanıcı adı veya şifre hatalı!" + ekMesaj,
                "Giriş Başarısız",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void kayitOl() {
        String kullaniciAdi = kayitKullaniciAlani.getText().trim();
        String sifre = new String(kayitSifreAlani.getPassword());
        String sifreTekrar = new String(kayitSifreTekrarAlani.getPassword());

        if (kullaniciAdi.isEmpty() || sifre.isEmpty() || sifreTekrar.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Kayıt için tüm alanları doldurun.",
                "Eksik Bilgi",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!sifre.equals(sifreTekrar)) {
            JOptionPane.showMessageDialog(
                this,
                "Girilen şifreler birbiriyle eşleşmiyor.",
                "Şifre Uyuşmazlığı",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (aktifServis.kullaniciKayit(kullaniciAdi, sifre)) {
            JOptionPane.showMessageDialog(
                this,
                "Kayıt başarılı! Şimdi giriş yapabilirsiniz.",
                "Kayıt Tamamlandı",
                JOptionPane.INFORMATION_MESSAGE
            );
            girisKullaniciAlani.setText(kullaniciAdi);
            girisSifreAlani.setText("");
            kayitKullaniciAlani.setText("");
            kayitSifreAlani.setText("");
            kayitSifreTekrarAlani.setText("");
            sekmeSec(KART_GIRIS);
            girisSifreAlani.requestFocusInWindow();
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Kayıt oluşturulamadı. Bu kullanıcı adı zaten kullanılıyor olabilir veya veri kaynağına erişilemedi.",
                "Kayıt Hatası",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
