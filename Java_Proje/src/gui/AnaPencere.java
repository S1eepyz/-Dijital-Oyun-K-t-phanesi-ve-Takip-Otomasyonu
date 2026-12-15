package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import exception.GecersizVeriException;
import gui.ModernBilesenler.IstatistikKarti;
import gui.ModernBilesenler.ModernButon;
import gui.ModernBilesenler.ModernComboBox;
import gui.ModernBilesenler.ModernMetinAlani;
import gui.ModernBilesenler.RozetLabel;
import gui.ModernBilesenler.YuvarlakPanel;
import model.MultiPlayerOyun;
import model.Oyun;
import model.SinglePlayerOyun;
import service.RawgAyarlari;

/**
 * Giris sonrasinda oyunlari fotografli kart/tablo gorunumuyle listeleme, RAWG uzerinden arama,
 * filtreleme, ekleme ve silme islemlerini sunan modern ana ekran.
 */
public class AnaPencere extends JFrame {

    private static final String TUR_SINGLE = "Single Player";
    private static final String TUR_MULTI = "Multi Player";
    private static final String FILTRE_TUMU = "Tüm Türler";
    private static final String DURUM_TUMU = "Tüm Durumlar";
    private static final String SIRA_YENI = "Yeni → Eski";
    private static final String SIRA_PUAN_YUKSEK = "Puan (Yüksek)";
    private static final String SIRA_PUAN_DUSUK = "Puan (Düşük)";
    private static final String SIRA_AD_AZ = "İsim (A–Z)";
    private static final String GORUNUM_KART = "KART";
    private static final String GORUNUM_TABLO = "TABLO";

    private final IOyunServisi servis;
    private final String aktifKullanici;
    private List<Oyun> tumOyunlar = new ArrayList<>();
    private Integer seciliKartOyunId = null;

    private ModernButon rawgAyarButonu;
    private ModernButon kartGorunumBtn;
    private ModernButon tabloGorunumBtn;
    private CardLayout gorunumCardLayout;
    private JPanel gorunumKonteyner;
    private KartIzgaraPaneli kartIzgaraPaneli;
    private JScrollPane kartScrollPane;

    private DefaultTableModel tabloModeli;
    private TableRowSorter<DefaultTableModel> tabloSiralayici;
    private JTable oyunTablosu;
    private JLabel toplamOyunLabel;

    private IstatistikKarti toplamKart;
    private IstatistikKarti ortalamaPuanKart;
    private IstatistikKarti singleKart;
    private IstatistikKarti multiKart;
    private IstatistikKarti enCokTurKart;

    private ModernMetinAlani aramaAlani;
    private JComboBox<String> turFiltreSecici;
    private JComboBox<String> durumFiltreSecici;
    private JComboBox<String> siralamaSecici;
    private ModernButon favoriFiltreBtn;
    private boolean sadeceFavoriler = false;

    private ModernMetinAlani rawgHizliAramaAlani;
    private ModernMetinAlani adAlani;
    private ModernMetinAlani platformAlani;
    private ModernMetinAlani puanAlani;
    private JComboBox<String> turSecici;
    private JLabel ekstraBilgiLabel;
    private ModernMetinAlani ekstraBilgiAlani;

    private ModernMetinAlani silIdAlani;
    private JLabel silSecimBilgiLabel;

    public AnaPencere(IOyunServisi servis, String aktifKullanici) {
        if (servis == null) {
            throw new IllegalArgumentException("IOyunServisi null olamaz.");
        }
        this.servis = servis;
        String servisKullanicisi = servis.getAktifKullaniciAdi();
        String cozumlenenKullanici = (servisKullanicisi != null && !servisKullanicisi.trim().isEmpty())
            ? servisKullanicisi
            : aktifKullanici;
        this.aktifKullanici = (cozumlenenKullanici == null || cozumlenenKullanici.trim().isEmpty())
            ? "Kullanıcı"
            : cozumlenenKullanici.trim();

        pencereyiHazirla();
        tabloyuYenile();
    }

    private void pencereyiHazirla() {
        setTitle("Oyun Kütüphanesi — " + aktifKullanici);
        setIconImages(ModernBilesenler.uygulamaIkonlariniOlustur());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 740));
        setPreferredSize(new Dimension(1260, 790));

        JPanel anaPanel = new JPanel(new BorderLayout(0, 12));
        anaPanel.setBackground(ModernTema.ARKA_PLAN);
        anaPanel.setBorder(BorderFactory.createEmptyBorder(14, 20, 12, 20));

        JPanel ustBolum = new JPanel(new BorderLayout(0, 12));
        ustBolum.setOpaque(false);
        ustBolum.add(ustCubukOlustur(), BorderLayout.NORTH);
        ustBolum.add(istatistikKartlariniOlustur(), BorderLayout.CENTER);

        JPanel icerikBolumu = new JPanel(new BorderLayout(16, 0));
        icerikBolumu.setOpaque(false);
        icerikBolumu.add(kutuphaneKartiniOlustur(), BorderLayout.CENTER);
        icerikBolumu.add(sagIslemPaneliniOlustur(), BorderLayout.EAST);

        anaPanel.add(ustBolum, BorderLayout.NORTH);
        anaPanel.add(icerikBolumu, BorderLayout.CENTER);
        anaPanel.add(altDurumCubuguOlustur(), BorderLayout.SOUTH);

        setContentPane(anaPanel);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel ustCubukOlustur() {
        YuvarlakPanel ustPanel = new YuvarlakPanel(new BorderLayout(12, 0), 14, ModernTema.YUZEY, ModernTema.KENARLIK_HAFIF);
        ustPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel baslikMetinleri = new JPanel();
        baslikMetinleri.setOpaque(false);
        baslikMetinleri.setLayout(new BoxLayout(baslikMetinleri, BoxLayout.Y_AXIS));

        JLabel baslik = new JLabel("Oyun Kütüphanesi");
        baslik.setFont(ModernTema.FONT_BASLIK_BUYUK);
        baslik.setForeground(ModernTema.METIN_ANA);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);
        baslikMetinleri.add(baslik);

        JPanel rozetSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rozetSatiri.setOpaque(false);
        rozetSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        rozetSatiri.setBorder(BorderFactory.createEmptyBorder(2, -6, 0, 0));

        RozetLabel kullaniciRozeti = new RozetLabel(
            "Kullanıcı: " + aktifKullanici,
            ModernTema.BIRINCIL_SOLUK,
            ModernTema.BIRINCIL_HOVER
        );
        RozetLabel kaynakRozeti = new RozetLabel(
            servis.getVeriKaynagiAdi(),
            ModernTema.BASARI_SOLUK,
            ModernTema.BASARI
        );

        rozetSatiri.add(kullaniciRozeti);
        rozetSatiri.add(kaynakRozeti);
        baslikMetinleri.add(rozetSatiri);

        ustPanel.add(baslikMetinleri, BorderLayout.WEST);

        JPanel butonPaneli = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        butonPaneli.setOpaque(false);

        rawgAyarButonu = new ModernButon("", ModernButon.Stil.IKINCIL);
        rawgAyarButonu.addActionListener(e -> RawgAramaDiyalogu.apiAnahtariDiyalogunuAc(this, this::rawgButonDurumunuGuncelle));
        rawgButonDurumunuGuncelle();

        ModernButon istatistikButonu = new ModernButon("İstatistikler", ModernButon.Stil.IKINCIL);
        istatistikButonu.addActionListener(e -> new IstatistikDiyalogu(this, tumOyunlar).setVisible(true));

        ModernButon yenileButonu = new ModernButon("Yenile", ModernButon.Stil.IKINCIL);
        yenileButonu.addActionListener(e -> tabloyuYenile());

        ModernButon cikisButonu = new ModernButon("Çıkış Yap", ModernButon.Stil.TEHLIKE);
        cikisButonu.addActionListener(e -> cikisYap());

        butonPaneli.add(istatistikButonu);
        butonPaneli.add(rawgAyarButonu);
        butonPaneli.add(yenileButonu);
        butonPaneli.add(cikisButonu);
        ustPanel.add(butonPaneli, BorderLayout.EAST);

        return ustPanel;
    }

    private void rawgButonDurumunuGuncelle() {
        if (rawgAyarButonu == null) {
            return;
        }
        boolean hazir = RawgAyarlari.apiKeyVarMi();
        rawgAyarButonu.setText(hazir ? "RAWG API (Hazır)" : "RAWG API Ayarla");
        rawgAyarButonu.stiliUygula(hazir ? ModernButon.Stil.IKINCIL : ModernButon.Stil.BIRINCIL);
    }

    private JPanel istatistikKartlariniOlustur() {
        JPanel kartlar = new JPanel(new GridLayout(1, 5, 12, 0));
        kartlar.setOpaque(false);

        toplamKart = new IstatistikKarti("Toplam Oyun", "0", ModernTema.BIRINCIL_HOVER);
        ortalamaPuanKart = new IstatistikKarti("Ortalama Puan", "—", ModernTema.UYARI);
        singleKart = new IstatistikKarti("Single Player", "0", ModernTema.BILGI_SINGLE);
        multiKart = new IstatistikKarti("Multi Player", "0", ModernTema.BILGI_MULTI);
        enCokTurKart = new IstatistikKarti("En Çok Oynanan Tür", "—", ModernTema.BASARI);
        enCokTurKart.setDegerFont(ModernTema.FONT_BASLIK);

        kartlar.add(toplamKart);
        kartlar.add(ortalamaPuanKart);
        kartlar.add(singleKart);
        kartlar.add(multiKart);
        kartlar.add(enCokTurKart);
        return kartlar;
    }

    private JPanel kutuphaneKartiniOlustur() {
        YuvarlakPanel kart = new YuvarlakPanel(new BorderLayout(0, 12), 14, ModernTema.YUZEY, ModernTema.KENARLIK_HAFIF);
        kart.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel ustAracCubugu = new JPanel();
        ustAracCubugu.setOpaque(false);
        ustAracCubugu.setLayout(new BoxLayout(ustAracCubugu, BoxLayout.Y_AXIS));

        JPanel aracCubugu = new JPanel(new BorderLayout(12, 0));
        aracCubugu.setOpaque(false);

        JPanel solBaslikVeGorunum = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        solBaslikVeGorunum.setOpaque(false);
        solBaslikVeGorunum.setBorder(BorderFactory.createEmptyBorder(0, -12, 0, 0));

        JLabel kartBaslik = new JLabel("Kayıtlı Oyunlar");
        kartBaslik.setFont(ModernTema.FONT_BASLIK);
        kartBaslik.setForeground(ModernTema.METIN_ANA);

        YuvarlakPanel gorunumToggle = new YuvarlakPanel(new GridLayout(1, 2, 4, 0), 10, ModernTema.GIRDILER_ARKA, ModernTema.KENARLIK_HAFIF);
        gorunumToggle.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));

        kartGorunumBtn = new ModernButon("Kartlar", ModernButon.Stil.BIRINCIL);
        kartGorunumBtn.setFont(ModernTema.FONT_KUCUK_KALIN);
        kartGorunumBtn.setYaricap(7);
        kartGorunumBtn.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        kartGorunumBtn.addActionListener(e -> gorunumuDegistir(true));

        tabloGorunumBtn = new ModernButon("Tablo", ModernButon.Stil.HAYALET);
        tabloGorunumBtn.setFont(ModernTema.FONT_KUCUK_KALIN);
        tabloGorunumBtn.setYaricap(7);
        tabloGorunumBtn.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        tabloGorunumBtn.addActionListener(e -> gorunumuDegistir(false));

        gorunumToggle.add(kartGorunumBtn);
        gorunumToggle.add(tabloGorunumBtn);

        solBaslikVeGorunum.add(kartBaslik);
        solBaslikVeGorunum.add(gorunumToggle);
        aracCubugu.add(solBaslikVeGorunum, BorderLayout.WEST);

        aramaAlani = new ModernMetinAlani("Oyun adı, platform veya not ara...");
        aramaAlani.setPreferredSize(new Dimension(260, 34));
        aramaAlani.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtreyiUygula();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtreyiUygula();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtreyiUygula();
            }
        });
        aracCubugu.add(aramaAlani, BorderLayout.EAST);

        // 2. satir: Tur, Durum, Favoriler ve Siralama filtreleri
        JPanel filtreSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtreSatiri.setOpaque(false);
        filtreSatiri.setBorder(BorderFactory.createEmptyBorder(6, -8, 0, 0));

        turFiltreSecici = new ModernComboBox<>(new String[] { FILTRE_TUMU, TUR_SINGLE, TUR_MULTI });
        turFiltreSecici.setPreferredSize(new Dimension(132, 32));
        turFiltreSecici.addActionListener(e -> filtreyiUygula());

        durumFiltreSecici = new ModernComboBox<>(new String[] {
            DURUM_TUMU,
            Oyun.DURUM_OYNANIYOR,
            Oyun.DURUM_TAMAMLANDI,
            Oyun.DURUM_ISTEK,
            Oyun.DURUM_BIRAKILDI
        });
        durumFiltreSecici.setPreferredSize(new Dimension(136, 32));
        durumFiltreSecici.addActionListener(e -> filtreyiUygula());

        siralamaSecici = new ModernComboBox<>(new String[] {
            SIRA_YENI, SIRA_PUAN_YUKSEK, SIRA_PUAN_DUSUK, SIRA_AD_AZ
        });
        siralamaSecici.setPreferredSize(new Dimension(138, 32));
        siralamaSecici.addActionListener(e -> filtreyiUygula());

        favoriFiltreBtn = new ModernButon("Favoriler", ModernButon.Stil.IKINCIL);
        favoriFiltreBtn.setFont(ModernTema.FONT_KUCUK_KALIN);
        favoriFiltreBtn.setPreferredSize(new Dimension(96, 32));
        favoriFiltreBtn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        favoriFiltreBtn.addActionListener(e -> {
            sadeceFavoriler = !sadeceFavoriler;
            favoriFiltreBtn.stiliUygula(sadeceFavoriler ? ModernButon.Stil.BIRINCIL : ModernButon.Stil.IKINCIL);
            filtreyiUygula();
        });

        filtreSatiri.add(turFiltreSecici);
        filtreSatiri.add(durumFiltreSecici);
        filtreSatiri.add(siralamaSecici);
        filtreSatiri.add(favoriFiltreBtn);

        ustAracCubugu.add(aracCubugu);
        ustAracCubugu.add(filtreSatiri);
        kart.add(ustAracCubugu, BorderLayout.NORTH);

        gorunumCardLayout = new CardLayout();
        gorunumKonteyner = new JPanel(gorunumCardLayout);
        gorunumKonteyner.setOpaque(false);
        gorunumKonteyner.add(kartGorunumuOlustur(), GORUNUM_KART);
        gorunumKonteyner.add(tabloGorunumuOlustur(), GORUNUM_TABLO);

        kart.add(gorunumKonteyner, BorderLayout.CENTER);
        gorunumuDegistir(true);
        return kart;
    }

    public void gorunumuDegistir(boolean kartGorunumu) {
        gorunumCardLayout.show(gorunumKonteyner, kartGorunumu ? GORUNUM_KART : GORUNUM_TABLO);
        kartGorunumBtn.stiliUygula(kartGorunumu ? ModernButon.Stil.BIRINCIL : ModernButon.Stil.HAYALET);
        tabloGorunumBtn.stiliUygula(kartGorunumu ? ModernButon.Stil.HAYALET : ModernButon.Stil.BIRINCIL);
    }

    private JScrollPane kartGorunumuOlustur() {
        kartIzgaraPaneli = new KartIzgaraPaneli();
        kartScrollPane = new JScrollPane(kartIzgaraPaneli);
        kartScrollPane.setBorder(BorderFactory.createLineBorder(ModernTema.KENARLIK_HAFIF, 1));
        kartScrollPane.getViewport().setBackground(ModernTema.YUZEY_ALT);
        kartScrollPane.setBackground(ModernTema.YUZEY_ALT);
        kartScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ModernBilesenler.scrollCubuklariniModernlestir(kartScrollPane);

        kartScrollPane.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                kartIzgaraPaneli.sutunSayisiniGuncelle(kartScrollPane.getViewport().getWidth());
            }
        });
        return kartScrollPane;
    }

    private JScrollPane tabloGorunumuOlustur() {
        String[] kolonlar = { "Kapak", "ID", "Oyun Adı", "Platform", "Puan", "Durum", "Tür", "Ekstra Bilgi" };
        tabloModeli = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 1) {
                    return Integer.class;
                }
                if (columnIndex == 4) {
                    return Double.class;
                }
                return String.class;
            }
        };

        oyunTablosu = new JTable(tabloModeli);
        tabloSiralayici = new TableRowSorter<>(tabloModeli);
        tabloSiralayici.setSortable(0, false);
        oyunTablosu.setRowSorter(tabloSiralayici);

        oyunTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        oyunTablosu.setRowHeight(54);
        oyunTablosu.setShowVerticalLines(false);
        oyunTablosu.setShowHorizontalLines(true);
        oyunTablosu.setGridColor(ModernTema.KENARLIK_HAFIF);
        oyunTablosu.setIntercellSpacing(new Dimension(0, 1));
        oyunTablosu.setBackground(ModernTema.TABLO_SATIR_1);
        oyunTablosu.setForeground(ModernTema.METIN_ANA);
        oyunTablosu.setSelectionBackground(ModernTema.TABLO_SECILI);
        oyunTablosu.setSelectionForeground(Color.WHITE);
        oyunTablosu.setFont(ModernTema.FONT_NORMAL);
        oyunTablosu.setFillsViewportHeight(true);

        JTableHeader header = oyunTablosu.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setDefaultRenderer(new ModernBaslikRenderer());

        oyunTablosu.getColumnModel().getColumn(0).setPreferredWidth(92);
        oyunTablosu.getColumnModel().getColumn(0).setMaxWidth(98);
        oyunTablosu.getColumnModel().getColumn(0).setCellRenderer(new KapakHucreRenderer(oyunTablosu));

        oyunTablosu.getColumnModel().getColumn(1).setPreferredWidth(52);
        oyunTablosu.getColumnModel().getColumn(1).setMaxWidth(68);
        oyunTablosu.getColumnModel().getColumn(1).setCellRenderer(new IdHucreRenderer());

        oyunTablosu.getColumnModel().getColumn(2).setPreferredWidth(185);
        oyunTablosu.getColumnModel().getColumn(2).setCellRenderer(new MetinHucreRenderer(true, ModernTema.METIN_ANA));

        oyunTablosu.getColumnModel().getColumn(3).setPreferredWidth(115);
        oyunTablosu.getColumnModel().getColumn(3).setCellRenderer(new MetinHucreRenderer(false, ModernTema.METIN_IKINCIL));

        oyunTablosu.getColumnModel().getColumn(4).setPreferredWidth(80);
        oyunTablosu.getColumnModel().getColumn(4).setMaxWidth(90);
        oyunTablosu.getColumnModel().getColumn(4).setCellRenderer(new PuanHucreRenderer());

        oyunTablosu.getColumnModel().getColumn(5).setPreferredWidth(105);
        oyunTablosu.getColumnModel().getColumn(5).setMaxWidth(120);
        oyunTablosu.getColumnModel().getColumn(5).setCellRenderer(new DurumHucreRenderer());

        oyunTablosu.getColumnModel().getColumn(6).setPreferredWidth(100);
        oyunTablosu.getColumnModel().getColumn(6).setMaxWidth(115);
        oyunTablosu.getColumnModel().getColumn(6).setCellRenderer(new TurHucreRenderer());

        oyunTablosu.getColumnModel().getColumn(7).setPreferredWidth(155);
        oyunTablosu.getColumnModel().getColumn(7).setCellRenderer(new MetinHucreRenderer(false, ModernTema.METIN_IKINCIL));

        oyunTablosu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int gorunumSatiri = oyunTablosu.getSelectedRow();
                if (gorunumSatiri >= 0) {
                    int modelSatiri = oyunTablosu.convertRowIndexToModel(gorunumSatiri);
                    int idDegeri = ((Number) tabloModeli.getValueAt(modelSatiri, 1)).intValue();
                    String adDegeri = String.valueOf(tabloModeli.getValueAt(modelSatiri, 2));
                    oyunSeciminiGuncelle(idDegeri, adDegeri);
                }
            }
        });

        oyunTablosu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int gorunumSatiri = oyunTablosu.rowAtPoint(e.getPoint());
                if (gorunumSatiri >= 0 && SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2) {
                    int modelSatiri = oyunTablosu.convertRowIndexToModel(gorunumSatiri);
                    Object obj = tabloModeli.getValueAt(modelSatiri, 0);
                    if (obj instanceof Oyun) {
                        oyunDetayDiyalogunuAc((Oyun) obj);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(oyunTablosu);
        scrollPane.setBorder(BorderFactory.createLineBorder(ModernTema.KENARLIK_HAFIF, 1));
        scrollPane.getViewport().setBackground(ModernTema.YUZEY_ALT);
        scrollPane.setBackground(ModernTema.YUZEY_ALT);
        ModernBilesenler.scrollCubuklariniModernlestir(scrollPane);
        return scrollPane;
    }

    private void oyunSeciminiGuncelle(int oyunId, String oyunAdi) {
        seciliKartOyunId = oyunId;
        silIdAlani.setText(String.valueOf(oyunId));
        if (silSecimBilgiLabel != null) {
            silSecimBilgiLabel.setText("Seçili: " + oyunAdi + " (#" + oyunId + ")");
            silSecimBilgiLabel.setForeground(ModernTema.BIRINCIL_HOVER);
        }
        if (kartIzgaraPaneli != null) {
            kartIzgaraPaneli.secimiVurgula(oyunId);
        }
    }

    private JScrollPane sagIslemPaneliniOlustur() {
        JPanel sagPanel = new JPanel();
        sagPanel.setOpaque(false);
        sagPanel.setLayout(new BoxLayout(sagPanel, BoxLayout.Y_AXIS));

        sagPanel.add(oyunEklePaneliniOlustur());
        sagPanel.add(Box.createVerticalStrut(10));
        sagPanel.add(oyunSilPaneliniOlustur());
        sagPanel.add(Box.createVerticalGlue());

        JScrollPane sagScroll = new JScrollPane(sagPanel);
        sagScroll.setPreferredSize(new Dimension(356, 0));
        sagScroll.setMinimumSize(new Dimension(356, 0));
        sagScroll.setBorder(BorderFactory.createEmptyBorder());
        sagScroll.setOpaque(false);
        sagScroll.getViewport().setOpaque(false);
        sagScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ModernBilesenler.scrollCubuklariniModernlestir(sagScroll);
        return sagScroll;
    }

    private JPanel oyunEklePaneliniOlustur() {
        YuvarlakPanel panel = new YuvarlakPanel(14, ModernTema.YUZEY, ModernTema.KENARLIK_HAFIF);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel baslik = new JLabel("Yeni Oyun Ekle");
        baslik.setFont(ModernTema.FONT_BASLIK);
        baslik.setForeground(ModernTema.METIN_ANA);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        // RAWG hizli arama satiri
        rawgHizliAramaAlani = new ModernMetinAlani("RAWG'da ara (örn. GTA V)...");
        rawgHizliAramaAlani.setPreferredSize(new Dimension(180, 34));
        rawgHizliAramaAlani.addActionListener(e -> rawgAramaAc());

        ModernButon rawgAraBtn = new ModernButon("RAWG Ara", ModernButon.Stil.BIRINCIL);
        rawgAraBtn.setFont(ModernTema.FONT_KUCUK_KALIN);
        rawgAraBtn.setPreferredSize(new Dimension(102, 34));
        rawgAraBtn.addActionListener(e -> rawgAramaAc());

        JPanel rawgSatiri = new JPanel(new BorderLayout(8, 0));
        rawgSatiri.setOpaque(false);
        rawgSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        rawgSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        rawgSatiri.add(rawgHizliAramaAlani, BorderLayout.CENTER);
        rawgSatiri.add(rawgAraBtn, BorderLayout.EAST);

        adAlani = new ModernMetinAlani("Örn: Elden Ring");
        platformAlani = new ModernMetinAlani("Örn: PC, PlayStation 5");
        puanAlani = new ModernMetinAlani("0 - 10 (örn. 9.2)");
        turSecici = new ModernComboBox<>(new String[] { TUR_SINGLE, TUR_MULTI });
        ekstraBilgiLabel = ModernBilesenler.formEtiketi("Hikaye Süresi");
        ekstraBilgiAlani = new ModernMetinAlani("Örn: 45 Saat");

        alanBoyutlandir(adAlani);
        alanBoyutlandir(platformAlani);
        alanBoyutlandir(puanAlani);
        alanBoyutlandir(turSecici);
        alanBoyutlandir(ekstraBilgiAlani);

        turSecici.addActionListener(e -> ekstraAlanEtiketiniGuncelle());
        ekstraBilgiAlani.addActionListener(e -> oyunEkle());

        JPanel puanSutun = new JPanel();
        puanSutun.setOpaque(false);
        puanSutun.setLayout(new BoxLayout(puanSutun, BoxLayout.Y_AXIS));
        puanSutun.add(ModernBilesenler.formEtiketi("Puan (0 - 10)"));
        puanSutun.add(Box.createVerticalStrut(3));
        puanSutun.add(puanAlani);

        JPanel turSutun = new JPanel();
        turSutun.setOpaque(false);
        turSutun.setLayout(new BoxLayout(turSutun, BoxLayout.Y_AXIS));
        turSutun.add(ModernBilesenler.formEtiketi("Tür"));
        turSutun.add(Box.createVerticalStrut(3));
        turSutun.add(turSecici);

        JPanel ikiliSatir = new JPanel(new GridLayout(1, 2, 10, 0));
        ikiliSatir.setOpaque(false);
        ikiliSatir.setAlignmentX(Component.LEFT_ALIGNMENT);
        ikiliSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        ikiliSatir.add(puanSutun);
        ikiliSatir.add(turSutun);

        ModernButon ekleButonu = new ModernButon("+ Kütüphaneye Ekle", ModernButon.Stil.BIRINCIL);
        ekleButonu.setAlignmentX(Component.LEFT_ALIGNMENT);
        ekleButonu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        ekleButonu.addActionListener(e -> oyunEkle());

        panel.add(baslik);
        panel.add(Box.createVerticalStrut(8));
        panel.add(ModernBilesenler.formEtiketi("RAWG'dan Fotoğraflı Oyun Ekle"));
        panel.add(Box.createVerticalStrut(3));
        panel.add(rawgSatiri);
        panel.add(Box.createVerticalStrut(10));

        panel.add(ModernBilesenler.formEtiketi("Oyun Adı"));
        panel.add(Box.createVerticalStrut(3));
        panel.add(adAlani);
        panel.add(Box.createVerticalStrut(6));

        panel.add(ModernBilesenler.formEtiketi("Platform"));
        panel.add(Box.createVerticalStrut(3));
        panel.add(platformAlani);
        panel.add(Box.createVerticalStrut(6));

        panel.add(ikiliSatir);
        panel.add(Box.createVerticalStrut(6));

        panel.add(ekstraBilgiLabel);
        panel.add(Box.createVerticalStrut(3));
        panel.add(ekstraBilgiAlani);
        panel.add(Box.createVerticalStrut(10));

        panel.add(ekleButonu);

        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height + 4));
        return panel;
    }

    private JPanel oyunSilPaneliniOlustur() {
        YuvarlakPanel panel = new YuvarlakPanel(14, ModernTema.YUZEY, ModernTema.KENARLIK_HAFIF);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel baslik = new JLabel("Oyun Sil");
        baslik.setFont(ModernTema.FONT_BASLIK);
        baslik.setForeground(ModernTema.METIN_ANA);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        silIdAlani = new ModernMetinAlani("Oyun ID (örn. 1)");
        silIdAlani.setPreferredSize(new Dimension(170, 36));
        silIdAlani.addActionListener(e -> oyunSil());

        ModernButon silButonu = new ModernButon("Sil", ModernButon.Stil.TEHLIKE);
        silButonu.setPreferredSize(new Dimension(86, 36));
        silButonu.addActionListener(e -> oyunSil());

        JPanel silSatiri = new JPanel(new BorderLayout(8, 0));
        silSatiri.setOpaque(false);
        silSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        silSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        silSatiri.add(silIdAlani, BorderLayout.CENTER);
        silSatiri.add(silButonu, BorderLayout.EAST);

        silSecimBilgiLabel = new JLabel("Kart veya satıra tıklayarak ID seçebilirsiniz.");
        silSecimBilgiLabel.setFont(ModernTema.FONT_KUCUK);
        silSecimBilgiLabel.setForeground(ModernTema.METIN_SOLUK);
        silSecimBilgiLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        silSecimBilgiLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        panel.add(baslik);
        panel.add(Box.createVerticalStrut(8));
        panel.add(silSatiri);
        panel.add(Box.createVerticalStrut(6));
        panel.add(silSecimBilgiLabel);

        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height + 4));
        return panel;
    }

    private JPanel altDurumCubuguOlustur() {
        JPanel altPanel = new JPanel(new BorderLayout());
        altPanel.setOpaque(false);
        altPanel.setBorder(BorderFactory.createEmptyBorder(2, 2, 0, 2));

        toplamOyunLabel = new JLabel("Toplam 0 oyun listeleniyor.");
        toplamOyunLabel.setFont(ModernTema.FONT_KUCUK);
        toplamOyunLabel.setForeground(ModernTema.METIN_IKINCIL);

        JLabel ipucu = new JLabel("Detay, puan, durum ve notları düzenlemek için bir oyuna çift tıklayın.");
        ipucu.setFont(ModernTema.FONT_KUCUK);
        ipucu.setForeground(ModernTema.METIN_SOLUK);

        altPanel.add(toplamOyunLabel, BorderLayout.WEST);
        altPanel.add(ipucu, BorderLayout.EAST);
        return altPanel;
    }

    private void alanBoyutlandir(Component bilesen) {
        bilesen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        if (bilesen instanceof JComponent) {
            ((JComponent) bilesen).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
    }

    private void ekstraAlanEtiketiniGuncelle() {
        String secilenTur = (String) turSecici.getSelectedItem();
        if (TUR_MULTI.equals(secilenTur)) {
            ekstraBilgiLabel.setText("Oyuncu Kapasitesi");
            ekstraBilgiAlani.setYerTutucu("Örn: 5v5 (10 Kişi)");
        } else {
            ekstraBilgiLabel.setText("Hikaye Süresi");
            ekstraBilgiAlani.setYerTutucu("Örn: 45 Saat");
        }
    }

    private boolean kutuphanedeOyunVarMi(String oyunAdi) {
        if (oyunAdi == null || oyunAdi.trim().isEmpty()) {
            return false;
        }
        String hedef = oyunAdi.trim().toLowerCase(Locale.ROOT);
        for (Oyun mevcut : tumOyunlar) {
            if (mevcut.getAd() != null && mevcut.getAd().trim().toLowerCase(Locale.ROOT).equals(hedef)) {
                return true;
            }
        }
        return false;
    }

    private void rawgAramaAc() {
        String sorgu = rawgHizliAramaAlani.getText().trim();
        if (sorgu.isEmpty()) {
            sorgu = adAlani.getText().trim();
        }
        RawgAramaDiyalogu diyalog = new RawgAramaDiyalogu(
            this,
            sorgu,
            this::rawgOyununuEkle,
            this::kutuphanedeOyunVarMi,
            this::rawgButonDurumunuGuncelle
        );
        diyalog.setVisible(true);
    }

    private void rawgOyununuEkle(Oyun yeniOyun) {
        if (yeniOyun == null) {
            return;
        }
        if (kutuphanedeOyunVarMi(yeniOyun.getAd())) {
            JOptionPane.showMessageDialog(
                this,
                "\"" + yeniOyun.getAd() + "\" oyunu kütüphanenizde zaten mevcut!\nAynı oyunu iki kez ekleyemezsiniz.",
                "Aynı Oyun Zaten Var",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        try {
            servis.oyunEkle(yeniOyun);
            rawgHizliAramaAlani.setText("");
            tabloyuYenile();
            JOptionPane.showMessageDialog(
                this,
                "\"" + yeniOyun.getAd() + "\" kapak görseliyle kütüphaneye eklendi.",
                "Eklendi",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (GecersizVeriException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Ekleme Hatası",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void filtreyiUygula() {
        String aranan = aramaAlani == null ? "" : aramaAlani.getText().trim().toLowerCase(Locale.ROOT);
        String secilenTur = turFiltreSecici == null ? FILTRE_TUMU : (String) turFiltreSecici.getSelectedItem();
        String secilenDurum = durumFiltreSecici == null ? DURUM_TUMU : (String) durumFiltreSecici.getSelectedItem();
        String secilenSira = siralamaSecici == null ? SIRA_YENI : (String) siralamaSecici.getSelectedItem();

        List<Oyun> filtrelenen = new ArrayList<>();
        for (Oyun oyun : tumOyunlar) {
            if (!FILTRE_TUMU.equals(secilenTur) && !secilenTur.equalsIgnoreCase(oyun.getTur())) {
                continue;
            }
            if (!DURUM_TUMU.equals(secilenDurum) && !secilenDurum.equalsIgnoreCase(oyun.getDurum())) {
                continue;
            }
            if (sadeceFavoriler && !oyun.isFavori()) {
                continue;
            }
            if (!aranan.isEmpty()) {
                String birlesik = (oyun.getId() + " " + oyun.getAd() + " " + oyun.getPlatform()
                    + " " + oyun.getTur() + " " + oyun.getDurum() + " " + oyun.getEkstraBilgi()
                    + " " + oyun.getNotlar()).toLowerCase(Locale.ROOT);
                if (!birlesik.contains(aranan)) {
                    continue;
                }
            }
            filtrelenen.add(oyun);
        }

        // Siralama uygula
        if (SIRA_PUAN_YUKSEK.equals(secilenSira)) {
            filtrelenen.sort((a, b) -> Double.compare(b.getPuan(), a.getPuan()));
        } else if (SIRA_PUAN_DUSUK.equals(secilenSira)) {
            filtrelenen.sort((a, b) -> Double.compare(a.getPuan(), b.getPuan()));
        } else if (SIRA_AD_AZ.equals(secilenSira)) {
            filtrelenen.sort((a, b) -> a.getAd().compareToIgnoreCase(b.getAd()));
        } else {
            filtrelenen.sort((a, b) -> Integer.compare(b.getId(), a.getId()));
        }

        // Tabloyu ve kartlari ayni filtrelenmis/siralanmis listeyle doldur
        tabloModeli.setRowCount(0);
        for (Oyun oyun : filtrelenen) {
            tabloModeli.addRow(new Object[] {
                oyun,
                oyun.getId(),
                oyun.getAd(),
                oyun.getPlatform(),
                oyun.getPuan(),
                oyun.getDurum(),
                oyun.getTur(),
                oyun.getEkstraBilgi()
            });
        }

        if (kartIzgaraPaneli != null) {
            kartIzgaraPaneli.oyunlariGoster(filtrelenen);
        }
        durumCubugunuGuncelle(filtrelenen.size());
    }

    private void durumCubugunuGuncelle(int gorunen) {
        int toplam = tumOyunlar.size();
        if (gorunen == toplam) {
            toplamOyunLabel.setText("Toplam " + toplam + " oyun listeleniyor.");
        } else {
            toplamOyunLabel.setText("Filtrelenen: " + gorunen + " / " + toplam + " oyun gösteriliyor.");
        }
    }

    private void tabloyuYenile() {
        tumOyunlar = servis.tumOyunlariGetir();

        int singleSayisi = 0;
        int multiSayisi = 0;
        double puanToplami = 0.0;

        for (Oyun oyun : tumOyunlar) {
            puanToplami += oyun.getPuan();
            if (oyun instanceof MultiPlayerOyun || TUR_MULTI.equalsIgnoreCase(oyun.getTur())) {
                multiSayisi++;
            } else {
                singleSayisi++;
            }
        }

        toplamKart.setDeger(String.valueOf(tumOyunlar.size()));
        ortalamaPuanKart.setDeger(
            tumOyunlar.isEmpty() ? "—" : String.format(Locale.US, "%.1f / 10", puanToplami / tumOyunlar.size())
        );
        singleKart.setDeger(String.valueOf(singleSayisi));
        multiKart.setDeger(String.valueOf(multiSayisi));
        if (tumOyunlar.isEmpty()) {
            enCokTurKart.setDeger("—");
        } else if (singleSayisi > multiSayisi) {
            enCokTurKart.setDeger(TUR_SINGLE);
        } else if (multiSayisi > singleSayisi) {
            enCokTurKart.setDeger(TUR_MULTI);
        } else {
            enCokTurKart.setDeger("Eşit");
        }

        filtreyiUygula();
    }

    private void oyunEkle() {
        String ad = adAlani.getText().trim();
        String platform = platformAlani.getText().trim();
        String puanMetni = puanAlani.getText().trim().replace(',', '.');
        String ekstraBilgi = ekstraBilgiAlani.getText().trim();
        String secilenTur = (String) turSecici.getSelectedItem();

        try {
            if (ad.isEmpty() || platform.isEmpty() || ekstraBilgi.isEmpty()) {
                throw new GecersizVeriException(
                    "Lütfen oyun adı, platform ve türe özel bilgi alanlarını eksiksiz doldurun."
                );
            }

            double puan = Double.parseDouble(puanMetni);
            if (Double.isNaN(puan) || Double.isInfinite(puan) || puan < 0 || puan > 10) {
                throw new GecersizVeriException("Puan 0 ila 10 arasında olmalıdır.");
            }

            Oyun yeniOyun = TUR_MULTI.equals(secilenTur)
                ? new MultiPlayerOyun(0, ad, platform, puan, ekstraBilgi)
                : new SinglePlayerOyun(0, ad, platform, puan, ekstraBilgi);

            servis.oyunEkle(yeniOyun);
            tabloyuYenile();
            eklemeFormunuTemizle();

            JOptionPane.showMessageDialog(
                this,
                "\"" + ad + "\" oyunu kütüphaneye eklendi.",
                "Başarılı",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Geçersiz puan formatı! Lütfen 0 ile 10 arasında sayısal bir değer girin (ör. 8.5).",
                "Geçersiz Puan",
                JOptionPane.WARNING_MESSAGE
            );
        } catch (GecersizVeriException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Geçersiz Veri",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void oyunSil() {
        String idMetni = silIdAlani.getText().trim();
        int seciliSatir = oyunTablosu.getSelectedRow();

        try {
            int silinecekId;
            if (!idMetni.isEmpty()) {
                silinecekId = Integer.parseInt(idMetni);
            } else if (seciliSatir >= 0) {
                int modelSatiri = oyunTablosu.convertRowIndexToModel(seciliSatir);
                silinecekId = ((Number) tabloModeli.getValueAt(modelSatiri, 1)).intValue();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Lütfen silmek için bir oyun kartı/satırı seçin veya bir ID girin.",
                    "Seçim Gerekli",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (silinecekId <= 0) {
                throw new GecersizVeriException("Oyun ID değeri 0'dan büyük olmalıdır.");
            }

            int onay = JOptionPane.showConfirmDialog(
                this,
                "ID " + silinecekId + " numaralı oyunu silmek istediğinize emin misiniz?",
                "Silme Onayı",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            if (onay != JOptionPane.YES_OPTION) {
                return;
            }

            servis.oyunSil(silinecekId);
            seciliKartOyunId = null;
            silIdAlani.setText("");
            silSecimBilgiLabel.setText("Kart veya satıra tıklayarak ID seçebilirsiniz.");
            silSecimBilgiLabel.setForeground(ModernTema.METIN_SOLUK);
            tabloyuYenile();

            JOptionPane.showMessageDialog(
                this,
                "Oyun başarıyla silindi. ID: " + silinecekId,
                "Silme Tamamlandı",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Geçersiz ID formatı! Lütfen tam sayı bir oyun ID'si girin.",
                "Geçersiz ID",
                JOptionPane.WARNING_MESSAGE
            );
        } catch (GecersizVeriException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Silme Hatası",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void eklemeFormunuTemizle() {
        adAlani.setText("");
        platformAlani.setText("");
        puanAlani.setText("");
        puanAlani.setYerTutucu("0 - 10 (örn. 9.2)");
        ekstraBilgiAlani.setText("");
        ekstraAlanEtiketiniGuncelle();
        rawgHizliAramaAlani.setText("");
        adAlani.requestFocusInWindow();
    }

    private void puanDuzenlemeDiyalogunuAc(Oyun oyun) {
        if (oyun == null) {
            return;
        }
        JDialog diyalog = new JDialog(this, "Oyun Puanını Güncelle", JDialog.ModalityType.APPLICATION_MODAL);
        diyalog.setIconImages(ModernBilesenler.uygulamaIkonlariniOlustur());
        diyalog.setResizable(false);

        JPanel panel = new JPanel();
        panel.setBackground(ModernTema.ARKA_PLAN);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        panel.setPreferredSize(new Dimension(450, 260));

        // Ust oyun ozet karti
        YuvarlakPanel ozetKart = new YuvarlakPanel(new BorderLayout(12, 0), 12, ModernTema.YUZEY, ModernTema.KENARLIK_HAFIF);
        ozetKart.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 12));
        ozetKart.setAlignmentX(Component.LEFT_ALIGNMENT);
        ozetKart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

        JLabel kapakLabel = new JLabel();
        kapakLabel.setPreferredSize(new Dimension(110, 62));
        kapakLabel.setHorizontalAlignment(SwingConstants.CENTER);
        kapakLabel.setIcon(GorselYukleyici.yukle(
            oyun.getGorselUrl(),
            oyun.getAd(),
            110,
            62,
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

        JLabel altBilgi = new JLabel(oyun.getPlatform() + "  •  Mevcut Puan: " + String.format(Locale.US, "%.1f / 10", oyun.getPuan()));
        altBilgi.setFont(ModernTema.FONT_KUCUK);
        altBilgi.setForeground(ModernTema.METIN_IKINCIL);
        altBilgi.setAlignmentX(Component.LEFT_ALIGNMENT);

        ozetMetin.add(Box.createVerticalGlue());
        ozetMetin.add(adLabel);
        ozetMetin.add(Box.createVerticalStrut(4));
        ozetMetin.add(altBilgi);
        ozetMetin.add(Box.createVerticalGlue());

        ozetKart.add(kapakLabel, BorderLayout.WEST);
        ozetKart.add(ozetMetin, BorderLayout.CENTER);

        ModernMetinAlani yeniPuanAlani = new ModernMetinAlani("0 - 10 arası yeni puan (örn. 9.0)");
        yeniPuanAlani.setText(String.format(Locale.US, "%.1f", oyun.getPuan()));
        yeniPuanAlani.setAlignmentX(Component.LEFT_ALIGNMENT);
        yeniPuanAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JPanel butonSatiri = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        butonSatiri.setOpaque(false);
        butonSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

        ModernButon iptalBtn = new ModernButon("İptal", ModernButon.Stil.IKINCIL);
        iptalBtn.addActionListener(e -> diyalog.dispose());

        ModernButon kaydetBtn = new ModernButon("Puanı Kaydet", ModernButon.Stil.BIRINCIL);

        Runnable kaydetIslemi = () -> {
            String metin = yeniPuanAlani.getText().trim().replace(',', '.');
            if (metin.isEmpty()) {
                JOptionPane.showMessageDialog(
                    diyalog,
                    "Lütfen yeni puanı girin.",
                    "Eksik Bilgi",
                    JOptionPane.WARNING_MESSAGE
                );
                yeniPuanAlani.requestFocusInWindow();
                return;
            }
            double yeniPuan;
            try {
                yeniPuan = Double.parseDouble(metin);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    diyalog,
                    "Geçersiz puan formatı! Lütfen 0 ile 10 arasında sayısal bir değer girin (ör. 8.5).",
                    "Geçersiz Puan",
                    JOptionPane.WARNING_MESSAGE
                );
                yeniPuanAlani.requestFocusInWindow();
                return;
            }
            if (Double.isNaN(yeniPuan) || Double.isInfinite(yeniPuan) || yeniPuan < 0 || yeniPuan > 10) {
                JOptionPane.showMessageDialog(
                    diyalog,
                    "Puan 0 ila 10 arasında olmalıdır.",
                    "Geçersiz Puan",
                    JOptionPane.WARNING_MESSAGE
                );
                yeniPuanAlani.requestFocusInWindow();
                return;
            }

            try {
                servis.oyunPuanGuncelle(oyun.getId(), yeniPuan);
                diyalog.dispose();
                tabloyuYenile();
            } catch (GecersizVeriException ex) {
                JOptionPane.showMessageDialog(
                    diyalog,
                    ex.getMessage(),
                    "Güncelleme Hatası",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        };

        kaydetBtn.addActionListener(e -> kaydetIslemi.run());
        yeniPuanAlani.addActionListener(e -> kaydetIslemi.run());

        butonSatiri.add(iptalBtn);
        butonSatiri.add(kaydetBtn);

        panel.add(ozetKart);
        panel.add(Box.createVerticalStrut(14));
        panel.add(ModernBilesenler.formEtiketi("Yeni Puan (0 - 10)"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(yeniPuanAlani);
        panel.add(Box.createVerticalStrut(16));
        panel.add(butonSatiri);

        diyalog.getRootPane().registerKeyboardAction(
            e -> diyalog.dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        diyalog.setContentPane(panel);
        diyalog.pack();
        diyalog.setLocationRelativeTo(this);
        SwingUtilities.invokeLater(() -> {
            yeniPuanAlani.requestFocusInWindow();
            yeniPuanAlani.selectAll();
        });
        diyalog.setVisible(true);
    }

    private void oyunDetayDiyalogunuAc(Oyun oyun) {
        if (oyun == null) {
            return;
        }
        OyunDetayDiyalogu diyalog = new OyunDetayDiyalogu(this, oyun, guncel -> {
            try {
                servis.oyunGuncelle(guncel);
                tabloyuYenile();
            } catch (GecersizVeriException ex) {
                JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Güncelleme Hatası",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
        diyalog.setVisible(true);
    }

    private void cikisYap() {
        tabloModeli.setRowCount(0);
        oyunTablosu.clearSelection();
        eklemeFormunuTemizle();
        silIdAlani.setText("");
        seciliKartOyunId = null;
        toplamOyunLabel.setText("Toplam 0 oyun listeleniyor.");
        servis.oturumKapat();

        dispose();
        SwingUtilities.invokeLater(() -> {
            GirisEkrani girisEkrani = new GirisEkrani(servis);
            girisEkrani.setVisible(true);
        });
    }

    // --- Kart Izgara Gorunumu ---

    private class KartIzgaraPaneli extends JPanel implements Scrollable {
        private final List<OyunKarti> kartlar = new ArrayList<>();
        private int sonSutunSayisi = 3;

        KartIzgaraPaneli() {
            setBackground(ModernTema.YUZEY_ALT);
            setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
            setLayout(new GridLayout(0, sonSutunSayisi, 14, 14));
        }

        void sutunSayisiniGuncelle(int genislik) {
            int hesaplanan = Math.max(2, Math.min(4, (genislik - 28) / 236));
            if (hesaplanan != sonSutunSayisi) {
                sonSutunSayisi = hesaplanan;
                if (!kartlar.isEmpty()) {
                    setLayout(new GridLayout(0, sonSutunSayisi, 14, 14));
                    revalidate();
                    repaint();
                }
            }
        }

        void oyunlariGoster(List<Oyun> oyunlar) {
            removeAll();
            kartlar.clear();

            if (oyunlar.isEmpty()) {
                setLayout(new BorderLayout());
                YuvarlakPanel bosKart = new YuvarlakPanel(14, ModernTema.YUZEY, ModernTema.KENARLIK_HAFIF);
                bosKart.setLayout(new BoxLayout(bosKart, BoxLayout.Y_AXIS));
                bosKart.setBorder(BorderFactory.createEmptyBorder(44, 24, 44, 24));

                JLabel bosBaslik = new JLabel("Gösterilecek Oyun Bulunamadı");
                bosBaslik.setFont(ModernTema.FONT_BASLIK);
                bosBaslik.setForeground(ModernTema.METIN_ANA);
                bosBaslik.setAlignmentX(Component.CENTER_ALIGNMENT);

                JLabel bosAlt = new JLabel("Sağdaki 'RAWG Ara' ile kapaklı oyun ekleyebilir veya filtreleri temizleyebilirsiniz.");
                bosAlt.setFont(ModernTema.FONT_NORMAL);
                bosAlt.setForeground(ModernTema.METIN_IKINCIL);
                bosAlt.setAlignmentX(Component.CENTER_ALIGNMENT);

                bosKart.add(bosBaslik);
                bosKart.add(Box.createVerticalStrut(6));
                bosKart.add(bosAlt);
                add(bosKart, BorderLayout.NORTH);
            } else {
                setLayout(new GridLayout(0, sonSutunSayisi, 14, 14));
                for (Oyun oyun : oyunlar) {
                    OyunKarti kart = new OyunKarti(oyun);
                    kart.setSecili(seciliKartOyunId != null && seciliKartOyunId.intValue() == oyun.getId());
                    kartlar.add(kart);
                    add(kart);
                }
            }
            revalidate();
            repaint();
        }

        void secimiVurgula(int seciliId) {
            for (OyunKarti kart : kartlar) {
                kart.setSecili(kart.oyun.getId() == seciliId);
            }
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 120;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private class OyunKarti extends YuvarlakPanel {
        final Oyun oyun;

        OyunKarti(Oyun oyun) {
            super(new BorderLayout(0, 10), 14, ModernTema.YUZEY, ModernTema.KENARLIK_HAFIF);
            this.oyun = oyun;
            setBorder(BorderFactory.createEmptyBorder(10, 10, 12, 10));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(224, 224));

            // Ust kapak alani + uzerinde rozetler
            JLayeredPane kapakKatmani = new JLayeredPane();
            kapakKatmani.setPreferredSize(new Dimension(236, 124));

            JLabel kapakLabel = new JLabel();
            kapakLabel.setBounds(0, 0, 236, 124);
            kapakLabel.setHorizontalAlignment(SwingConstants.CENTER);
            ImageIcon ikon = GorselYukleyici.yukle(
                oyun.getGorselUrl(),
                oyun.getAd(),
                236,
                124,
                10,
                yuklenen -> kapakLabel.setIcon(yuklenen)
            );
            kapakLabel.setIcon(ikon);
            kapakKatmani.add(kapakLabel, JLayeredPane.DEFAULT_LAYER);

            double puan = oyun.getPuan();
            Color puanArka = puan >= 8.5 ? new Color(16, 185, 129, 225)
                : (puan >= 6.5 ? new Color(245, 158, 11, 225) : new Color(239, 68, 68, 225));
            RozetLabel puanRozet = new RozetLabel(String.format(Locale.US, "%.1f", puan), puanArka, Color.WHITE);
            int puanW = Math.max(46, puanRozet.getPreferredSize().width + 8);
            int puanH = puanRozet.getPreferredSize().height;
            puanRozet.setBounds(236 - puanW - 8, 8, puanW, puanH);
            kapakKatmani.add(puanRozet, JLayeredPane.PALETTE_LAYER);

            boolean multi = oyun instanceof MultiPlayerOyun || TUR_MULTI.equalsIgnoreCase(oyun.getTur());
            RozetLabel turRozet = new RozetLabel(
                multi ? "Multi" : "Single",
                multi ? new Color(126, 34, 206, 225) : new Color(3, 105, 161, 225),
                Color.WHITE
            );
            int turW = Math.max(58, turRozet.getPreferredSize().width + 8);
            int turH = turRozet.getPreferredSize().height;
            turRozet.setBounds(8, 8, turW, turH);
            kapakKatmani.add(turRozet, JLayeredPane.PALETTE_LAYER);

            if (oyun.isFavori()) {
                RozetLabel favRozet = new RozetLabel("FAV", new Color(245, 158, 11, 235), new Color(15, 23, 42));
                int favW = Math.max(40, favRozet.getPreferredSize().width + 6);
                int favH = favRozet.getPreferredSize().height;
                favRozet.setBounds(8, 124 - favH - 8, favW, favH);
                kapakKatmani.add(favRozet, JLayeredPane.PALETTE_LAYER);
            }

            // Alt metin alani
            JPanel govde = new JPanel();
            govde.setOpaque(false);
            govde.setLayout(new BoxLayout(govde, BoxLayout.Y_AXIS));

            JLabel adLabel = new JLabel(oyun.getAd());
            adLabel.setFont(ModernTema.FONT_KALIN);
            adLabel.setForeground(ModernTema.METIN_ANA);
            adLabel.setToolTipText(oyun.getAd());
            adLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel platformLabel = new JLabel(oyun.getPlatform() + "  •  " + oyun.getDurum());
            platformLabel.setFont(ModernTema.FONT_KUCUK);
            platformLabel.setForeground(durumRengiGetir(oyun.getDurum()));
            platformLabel.setToolTipText(oyun.getPlatform() + " — " + oyun.getDurum());
            platformLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel altSatir = new JPanel(new BorderLayout(6, 0));
            altSatir.setOpaque(false);
            altSatir.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel ekstraLabel = new JLabel(oyun.getEkstraBilgi());
            ekstraLabel.setFont(ModernTema.FONT_ROZET);
            ekstraLabel.setForeground(ModernTema.METIN_SOLUK);
            ekstraLabel.setToolTipText(oyun.getEkstraBilgi());

            JLabel idLabel = new JLabel("#" + oyun.getId());
            idLabel.setFont(ModernTema.FONT_ROZET);
            idLabel.setForeground(ModernTema.METIN_SOLUK);

            altSatir.add(ekstraLabel, BorderLayout.CENTER);
            altSatir.add(idLabel, BorderLayout.EAST);

            govde.add(adLabel);
            govde.add(Box.createVerticalStrut(4));
            govde.add(platformLabel);
            govde.add(Box.createVerticalGlue());
            govde.add(altSatir);

            add(kapakKatmani, BorderLayout.NORTH);
            add(govde, BorderLayout.CENTER);

            MouseAdapter tiklama = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        oyunSeciminiGuncelle(oyun.getId(), oyun.getAd());
                        if (e.getClickCount() == 2) {
                            oyunDetayDiyalogunuAc(oyun);
                        }
                    }
                }
            };
            addMouseListener(tiklama);
            kapakKatmani.addMouseListener(tiklama);
            govde.addMouseListener(tiklama);
            adLabel.addMouseListener(tiklama);
            platformLabel.addMouseListener(tiklama);
            ekstraLabel.addMouseListener(tiklama);
            kapakLabel.addMouseListener(tiklama);
        }

        void setSecili(boolean secili) {
            if (secili) {
                setKartRenkleri(ModernTema.YUZEY_VURGU, ModernTema.BIRINCIL);
            } else {
                setKartRenkleri(ModernTema.YUZEY, ModernTema.KENARLIK_HAFIF);
            }
        }
    }

    // --- Ozel Modern Tablo Rendererlari ---

    private static Color satirArkaPlan(int row, boolean isSelected) {
        if (isSelected) {
            return ModernTema.TABLO_SECILI;
        }
        return (row % 2 == 0) ? ModernTema.TABLO_SATIR_1 : ModernTema.TABLO_SATIR_2;
    }

    private static class ModernBaslikRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
        ) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column
            );
            label.setBackground(ModernTema.TABLO_BASLIK);
            label.setForeground(ModernTema.METIN_IKINCIL);
            label.setFont(ModernTema.FONT_KUCUK_KALIN);
            label.setHorizontalAlignment(column == 0 || column == 1 || column == 4 || column == 5 || column == 6
                ? SwingConstants.CENTER
                : SwingConstants.LEFT);
            label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ModernTema.KENARLIK),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)
            ));
            return label;
        }
    }

    private static class KapakHucreRenderer extends DefaultTableCellRenderer {
        private final JTable tablo;

        KapakHucreRenderer(JTable tablo) {
            this.tablo = tablo;
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
        ) {
            setText("");
            setBackground(satirArkaPlan(row, isSelected));
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

            if (value instanceof Oyun) {
                Oyun o = (Oyun) value;
                ImageIcon ikon = GorselYukleyici.yukle(
                    o.getGorselUrl(),
                    o.getAd(),
                    76,
                    44,
                    8,
                    yuklenen -> tablo.repaint()
                );
                setIcon(ikon);
            } else {
                setIcon(null);
            }
            return this;
        }
    }

    private static class IdHucreRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
        ) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                table, "#" + value, isSelected, hasFocus, row, column
            );
            label.setBackground(satirArkaPlan(row, isSelected));
            label.setForeground(isSelected ? Color.WHITE : ModernTema.METIN_SOLUK);
            label.setFont(ModernTema.FONT_KUCUK_KALIN);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return label;
        }
    }

    private static class MetinHucreRenderer extends DefaultTableCellRenderer {
        private final boolean kalin;
        private final Color metinRengi;

        MetinHucreRenderer(boolean kalin, Color metinRengi) {
            this.kalin = kalin;
            this.metinRengi = metinRengi;
        }

        @Override
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
        ) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column
            );
            label.setBackground(satirArkaPlan(row, isSelected));
            label.setForeground(isSelected ? Color.WHITE : metinRengi);
            label.setFont(kalin ? ModernTema.FONT_KALIN : ModernTema.FONT_NORMAL);
            label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            return label;
        }
    }

    private static class PuanHucreRenderer extends DefaultTableCellRenderer {
        private final JPanel kapsayici = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 14));
        private final RozetLabel rozet = new RozetLabel("", ModernTema.BASARI_SOLUK, ModernTema.BASARI);

        PuanHucreRenderer() {
            kapsayici.setOpaque(true);
            kapsayici.add(rozet);
        }

        @Override
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
        ) {
            kapsayici.setBackground(satirArkaPlan(row, isSelected));
            double puan = (value instanceof Number) ? ((Number) value).doubleValue() : 0.0;
            rozet.setText(String.format(Locale.US, "%.1f / 10", puan));
            if (puan >= 8.5) {
                rozet.setRozetRenkleri(ModernTema.BASARI_SOLUK, ModernTema.BASARI);
            } else if (puan >= 6.5) {
                rozet.setRozetRenkleri(ModernTema.UYARI_SOLUK, ModernTema.UYARI);
            } else {
                rozet.setRozetRenkleri(ModernTema.TEHLIKE_SOLUK, ModernTema.TEHLIKE_HOVER);
            }
            return kapsayici;
        }
    }

    private static Color durumRengiGetir(String durum) {
        if (Oyun.DURUM_TAMAMLANDI.equalsIgnoreCase(durum)) {
            return ModernTema.BASARI;
        }
        if (Oyun.DURUM_ISTEK.equalsIgnoreCase(durum)) {
            return ModernTema.UYARI;
        }
        if (Oyun.DURUM_BIRAKILDI.equalsIgnoreCase(durum)) {
            return ModernTema.METIN_SOLUK;
        }
        return ModernTema.BILGI_SINGLE;
    }

    private static class DurumHucreRenderer extends DefaultTableCellRenderer {
        private final JPanel kapsayici = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 14));
        private final RozetLabel rozet = new RozetLabel("", ModernTema.BILGI_SINGLE_SOLUK, ModernTema.BILGI_SINGLE);

        DurumHucreRenderer() {
            kapsayici.setOpaque(true);
            kapsayici.add(rozet);
        }

        @Override
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
        ) {
            kapsayici.setBackground(satirArkaPlan(row, isSelected));
            String durum = value == null ? Oyun.DURUM_OYNANIYOR : value.toString();
            rozet.setText(durum);
            if (Oyun.DURUM_TAMAMLANDI.equalsIgnoreCase(durum)) {
                rozet.setRozetRenkleri(ModernTema.BASARI_SOLUK, ModernTema.BASARI);
            } else if (Oyun.DURUM_ISTEK.equalsIgnoreCase(durum)) {
                rozet.setRozetRenkleri(ModernTema.UYARI_SOLUK, ModernTema.UYARI);
            } else if (Oyun.DURUM_BIRAKILDI.equalsIgnoreCase(durum)) {
                rozet.setRozetRenkleri(ModernTema.YUZEY_VURGU, ModernTema.METIN_SOLUK);
            } else {
                rozet.setRozetRenkleri(ModernTema.BILGI_SINGLE_SOLUK, ModernTema.BILGI_SINGLE);
            }
            return kapsayici;
        }
    }

    private static class TurHucreRenderer extends DefaultTableCellRenderer {
        private final JPanel kapsayici = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 14));
        private final RozetLabel rozet = new RozetLabel("", ModernTema.BILGI_SINGLE_SOLUK, ModernTema.BILGI_SINGLE);

        TurHucreRenderer() {
            kapsayici.setOpaque(true);
            kapsayici.add(rozet);
        }

        @Override
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
        ) {
            kapsayici.setBackground(satirArkaPlan(row, isSelected));
            String tur = value == null ? "" : value.toString();
            rozet.setText(tur);
            if (TUR_MULTI.equalsIgnoreCase(tur)) {
                rozet.setRozetRenkleri(ModernTema.BILGI_MULTI_SOLUK, ModernTema.BILGI_MULTI);
            } else {
                rozet.setRozetRenkleri(ModernTema.BILGI_SINGLE_SOLUK, ModernTema.BILGI_SINGLE);
            }
            return kapsayici;
        }
    }
}
