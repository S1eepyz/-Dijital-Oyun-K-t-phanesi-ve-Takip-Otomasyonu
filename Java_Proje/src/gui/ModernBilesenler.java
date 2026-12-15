package gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;

/**
 * Modern arayuz icin ozel cizimli Swing bilesenleri (yuvarlak kartlar, butonlar, girdiler, rozetler).
 */
public final class ModernBilesenler {

    private ModernBilesenler() {
    }

    public static void kaliteliCizimAc(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    /**
     * Yuvarlatilmis koseli, ince kenarlikli kart paneli.
     */
    public static class YuvarlakPanel extends JPanel {
        private final int yaricap;
        private Color arkaPlan;
        private Color kenarlikRengi;

        public YuvarlakPanel(int yaricap, Color arkaPlan, Color kenarlikRengi) {
            this.yaricap = yaricap;
            this.arkaPlan = arkaPlan;
            this.kenarlikRengi = kenarlikRengi;
            setOpaque(false);
        }

        public YuvarlakPanel(LayoutManager layout, int yaricap, Color arkaPlan, Color kenarlikRengi) {
            super(layout);
            this.yaricap = yaricap;
            this.arkaPlan = arkaPlan;
            this.kenarlikRengi = kenarlikRengi;
            setOpaque(false);
        }

        public void setKartRenkleri(Color arkaPlan, Color kenarlikRengi) {
            this.arkaPlan = arkaPlan;
            this.kenarlikRengi = kenarlikRengi;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            kaliteliCizimAc(g2);

            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D sekil = new RoundRectangle2D.Double(0.5, 0.5, w - 1.0, h - 1.0, yaricap, yaricap);

            if (arkaPlan != null) {
                g2.setColor(arkaPlan);
                g2.fill(sekil);
            }
            if (kenarlikRengi != null) {
                g2.setColor(kenarlikRengi);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(sekil);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Hover ve tiklama gecisli modern yuvarlak buton.
     */
    public static class ModernButon extends JButton {

        public enum Stil {
            BIRINCIL,
            IKINCIL,
            TEHLIKE,
            HAYALET
        }

        private Color normalArka;
        private Color hoverArka;
        private Color basiliArka;
        private Color kenarlikRengi;
        private int yaricap = 10;
        private boolean uzerinde = false;
        private boolean basili = false;

        public ModernButon(String metin, Stil stil) {
            super(metin);
            stiliUygula(stil);

            setFont(ModernTema.FONT_KALIN);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    uzerinde = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    uzerinde = false;
                    basili = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    basili = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    basili = false;
                    repaint();
                }
            });
        }

        public void stiliUygula(Stil stil) {
            switch (stil) {
                case BIRINCIL:
                    normalArka = ModernTema.BIRINCIL;
                    hoverArka = ModernTema.BIRINCIL_HOVER;
                    basiliArka = ModernTema.BIRINCIL_BASILI;
                    kenarlikRengi = null;
                    setForeground(Color.WHITE);
                    break;
                case TEHLIKE:
                    normalArka = ModernTema.TEHLIKE;
                    hoverArka = ModernTema.TEHLIKE_HOVER;
                    basiliArka = ModernTema.TEHLIKE_BASILI;
                    kenarlikRengi = null;
                    setForeground(Color.WHITE);
                    break;
                case HAYALET:
                    normalArka = new Color(0, 0, 0, 0);
                    hoverArka = ModernTema.YUZEY_VURGU;
                    basiliArka = ModernTema.KENARLIK;
                    kenarlikRengi = null;
                    setForeground(ModernTema.METIN_IKINCIL);
                    break;
                case IKINCIL:
                default:
                    normalArka = ModernTema.YUZEY_VURGU;
                    hoverArka = new Color(51, 65, 85);
                    basiliArka = new Color(30, 41, 59);
                    kenarlikRengi = ModernTema.KENARLIK;
                    setForeground(ModernTema.METIN_ANA);
                    break;
            }
            repaint();
        }

        public void setYaricap(int yaricap) {
            this.yaricap = yaricap;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            kaliteliCizimAc(g2);

            Color dolgu = !isEnabled()
                ? ModernTema.YUZEY_ALT
                : (basili ? basiliArka : (uzerinde ? hoverArka : normalArka));

            RoundRectangle2D sekil = new RoundRectangle2D.Double(
                0.5, 0.5, getWidth() - 1.0, getHeight() - 1.0, yaricap, yaricap
            );

            if (dolgu.getAlpha() > 0) {
                g2.setColor(dolgu);
                g2.fill(sekil);
            }
            if (kenarlikRengi != null) {
                g2.setColor(uzerinde ? ModernTema.METIN_SOLUK : kenarlikRengi);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(sekil);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Yer tutucu (placeholder) ve odak vurgulu yuvarlak metin alani.
     */
    public static class ModernMetinAlani extends JTextField {
        private String yerTutucu;
        private boolean odakta = false;

        public ModernMetinAlani(String yerTutucu) {
            super();
            this.yerTutucu = yerTutucu;
            setOpaque(false);
            setFont(ModernTema.FONT_NORMAL);
            setForeground(ModernTema.METIN_ANA);
            setCaretColor(ModernTema.BIRINCIL_HOVER);
            setSelectionColor(ModernTema.BIRINCIL);
            setSelectedTextColor(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    odakta = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    odakta = false;
                    repaint();
                }
            });
        }

        public void setYerTutucu(String yerTutucu) {
            this.yerTutucu = yerTutucu;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            kaliteliCizimAc(g2);

            RoundRectangle2D sekil = new RoundRectangle2D.Double(
                0.5, 0.5, getWidth() - 1.0, getHeight() - 1.0, 10, 10
            );
            g2.setColor(ModernTema.GIRDILER_ARKA);
            g2.fill(sekil);

            g2.dispose();
            super.paintComponent(g);

            if ((getText() == null || getText().isEmpty()) && yerTutucu != null && !yerTutucu.isEmpty()) {
                Graphics2D g3 = (Graphics2D) g.create();
                kaliteliCizimAc(g3);
                g3.setFont(getFont());
                g3.setColor(ModernTema.METIN_SOLUK);
                Insets insets = getInsets();
                FontMetrics fm = g3.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g3.drawString(yerTutucu, insets.left, y);
                g3.dispose();
            }
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            kaliteliCizimAc(g2);
            RoundRectangle2D sekil = new RoundRectangle2D.Double(
                0.75, 0.75, getWidth() - 1.5, getHeight() - 1.5, 10, 10
            );
            g2.setColor(odakta ? ModernTema.BIRINCIL : ModernTema.KENARLIK);
            g2.setStroke(new BasicStroke(odakta ? 1.5f : 1f));
            g2.draw(sekil);
            g2.dispose();
        }
    }

    /**
     * Yer tutucu (placeholder) ve odak vurgulu yuvarlak sifre alani.
     */
    public static class ModernSifreAlani extends JPasswordField {
        private final String yerTutucu;
        private boolean odakta = false;

        public ModernSifreAlani(String yerTutucu) {
            super();
            this.yerTutucu = yerTutucu;
            setOpaque(false);
            setFont(ModernTema.FONT_NORMAL);
            setForeground(ModernTema.METIN_ANA);
            setCaretColor(ModernTema.BIRINCIL_HOVER);
            setSelectionColor(ModernTema.BIRINCIL);
            setSelectedTextColor(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    odakta = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    odakta = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            kaliteliCizimAc(g2);

            RoundRectangle2D sekil = new RoundRectangle2D.Double(
                0.5, 0.5, getWidth() - 1.0, getHeight() - 1.0, 10, 10
            );
            g2.setColor(ModernTema.GIRDILER_ARKA);
            g2.fill(sekil);

            g2.dispose();
            super.paintComponent(g);

            if (getPassword().length == 0 && yerTutucu != null && !yerTutucu.isEmpty()) {
                Graphics2D g3 = (Graphics2D) g.create();
                kaliteliCizimAc(g3);
                g3.setFont(getFont());
                g3.setColor(ModernTema.METIN_SOLUK);
                Insets insets = getInsets();
                FontMetrics fm = g3.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g3.drawString(yerTutucu, insets.left, y);
                g3.dispose();
            }
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            kaliteliCizimAc(g2);
            RoundRectangle2D sekil = new RoundRectangle2D.Double(
                0.75, 0.75, getWidth() - 1.5, getHeight() - 1.5, 10, 10
            );
            g2.setColor(odakta ? ModernTema.BIRINCIL : ModernTema.KENARLIK);
            g2.setStroke(new BasicStroke(odakta ? 1.5f : 1f));
            g2.draw(sekil);
            g2.dispose();
        }
    }

    /**
     * Koyu temali, ozel ok ikonlu modern ComboBox.
     */
    public static class ModernComboBox<T> extends JComboBox<T> {
        public ModernComboBox(T[] ogeler) {
            super(ogeler);
            setFont(ModernTema.FONT_NORMAL);
            setBackground(ModernTema.GIRDILER_ARKA);
            setForeground(ModernTema.METIN_ANA);
            setFocusable(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernTema.KENARLIK, 1, true),
                BorderFactory.createEmptyBorder(4, 8, 4, 6)
            ));

            setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus
                ) {
                    JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                    );
                    label.setFont(ModernTema.FONT_NORMAL);
                    label.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                    if (isSelected) {
                        label.setBackground(ModernTema.BIRINCIL);
                        label.setForeground(Color.WHITE);
                    } else {
                        label.setBackground(index == -1 ? ModernTema.GIRDILER_ARKA : ModernTema.YUZEY);
                        label.setForeground(ModernTema.METIN_ANA);
                    }
                    return label;
                }
            });

            setUI(new BasicComboBoxUI() {
                @Override
                protected JButton createArrowButton() {
                    JButton okButonu = new JButton() {
                        @Override
                        protected void paintComponent(Graphics g) {
                            Graphics2D g2 = (Graphics2D) g.create();
                            kaliteliCizimAc(g2);
                            g2.setColor(ModernTema.METIN_IKINCIL);
                            int cx = getWidth() / 2;
                            int cy = getHeight() / 2;
                            Path2D ok = new Path2D.Double();
                            ok.moveTo(cx - 4, cy - 2);
                            ok.lineTo(cx, cy + 3);
                            ok.lineTo(cx + 4, cy - 2);
                            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                            g2.draw(ok);
                            g2.dispose();
                        }
                    };
                    okButonu.setBorder(BorderFactory.createEmptyBorder());
                    okButonu.setContentAreaFilled(false);
                    okButonu.setFocusPainted(false);
                    okButonu.setOpaque(false);
                    return okButonu;
                }

                @Override
                protected ComboPopup createPopup() {
                    BasicComboPopup popup = new BasicComboPopup(comboBox) {
                        @Override
                        protected JScrollPane createScroller() {
                            JScrollPane scroller = super.createScroller();
                            scroller.getViewport().setBackground(ModernTema.YUZEY);
                            scroller.setBorder(BorderFactory.createEmptyBorder());
                            return scroller;
                        }
                    };
                    popup.setBorder(BorderFactory.createLineBorder(ModernTema.KENARLIK, 1));
                    return popup;
                }

                @Override
                public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                    g.setColor(ModernTema.GIRDILER_ARKA);
                    g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
                }
            });
        }
    }

    /**
     * Ince, yuvarlak hatli modern kaydirma cubugu.
     */
    public static class ModernScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = ModernTema.KENARLIK;
            thumbHighlightColor = ModernTema.METIN_SOLUK;
            trackColor = ModernTema.YUZEY_ALT;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return bosButon();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return bosButon();
        }

        private JButton bosButon() {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            btn.setMinimumSize(new Dimension(0, 0));
            btn.setMaximumSize(new Dimension(0, 0));
            return btn;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(ModernTema.YUZEY_ALT);
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            kaliteliCizimAc(g2);
            g2.setColor(isDragging || isThumbRollover() ? ModernTema.METIN_SOLUK : ModernTema.KENARLIK);
            int pad = 2;
            g2.fillRoundRect(
                thumbBounds.x + pad,
                thumbBounds.y + pad,
                Math.max(4, thumbBounds.width - pad * 2),
                Math.max(16, thumbBounds.height - pad * 2),
                8,
                8
            );
            g2.dispose();
        }
    }

    /**
     * Hap (pill) seklinde renkli rozet etiketi.
     */
    public static class RozetLabel extends JLabel {
        private Color arkaPlan;

        public RozetLabel(String metin, Color arkaPlan, Color metinRengi) {
            super(metin, SwingConstants.CENTER);
            this.arkaPlan = arkaPlan;
            setForeground(metinRengi);
            setFont(ModernTema.FONT_ROZET);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        }

        public void setRozetRenkleri(Color arkaPlan, Color metinRengi) {
            this.arkaPlan = arkaPlan;
            setForeground(metinRengi);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            kaliteliCizimAc(g2);
            g2.setColor(arkaPlan);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Ust kisimda gosterilen KPI / istatistik ozet karti.
     */
    public static class IstatistikKarti extends YuvarlakPanel {
        private final JLabel degerLabel;
        private final Color vurguRengi;

        public IstatistikKarti(String baslik, String baslangicDeger, Color vurguRengi) {
            super(new BorderLayout(0, 4), 14, ModernTema.YUZEY, ModernTema.KENARLIK_HAFIF);
            this.vurguRengi = vurguRengi;
            setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

            JPanel ustSatir = new JPanel();
            ustSatir.setOpaque(false);
            ustSatir.setLayout(new BoxLayout(ustSatir, BoxLayout.X_AXIS));

            JPanel nokta = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    kaliteliCizimAc(g2);
                    g2.setColor(IstatistikKarti.this.vurguRengi);
                    g2.fillOval(0, 2, 8, 8);
                    g2.dispose();
                }
            };
            nokta.setOpaque(false);
            nokta.setPreferredSize(new Dimension(10, 12));
            nokta.setMaximumSize(new Dimension(10, 12));

            JLabel baslikLabel = new JLabel(baslik);
            baslikLabel.setFont(ModernTema.FONT_KUCUK_KALIN);
            baslikLabel.setForeground(ModernTema.METIN_IKINCIL);

            ustSatir.add(nokta);
            ustSatir.add(Box.createHorizontalStrut(6));
            ustSatir.add(baslikLabel);
            ustSatir.add(Box.createHorizontalGlue());

            degerLabel = new JLabel(baslangicDeger);
            degerLabel.setFont(ModernTema.FONT_METRIK);
            degerLabel.setForeground(ModernTema.METIN_ANA);

            add(ustSatir, BorderLayout.NORTH);
            add(degerLabel, BorderLayout.CENTER);
        }

        public void setDeger(String yeniDeger) {
            degerLabel.setText(yeniDeger);
        }

        public void setDegerFont(Font font) {
            degerLabel.setFont(font);
        }
    }

    /**
     * Vektorel cizimli modern oyun kumandasi (gamepad) uygulama logosu.
     */
    public static class OyunLogosu extends JPanel {
        private final int boyut;

        public OyunLogosu(int boyut) {
            this.boyut = boyut;
            setOpaque(false);
            Dimension d = new Dimension(boyut, boyut);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            kaliteliCizimAc(g2);

            int w = getWidth();
            int h = getHeight();
            GradientPaint grad = new GradientPaint(
                0, 0, ModernTema.BIRINCIL,
                w, h, new Color(139, 92, 246)
            );
            g2.setPaint(grad);
            g2.fillRoundRect(0, 0, w, h, w / 3, h / 3);

            // Minimalist gamepad cizimi
            double s = boyut / 40.0;
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke((float) (2.2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int gx = (int) (8 * s);
            int gy = (int) (13 * s);
            int gw = (int) (24 * s);
            int gh = (int) (14 * s);
            g2.drawRoundRect(gx, gy, gw, gh, (int) (10 * s), (int) (10 * s));

            // D-pad (+)
            int dx = (int) (14 * s);
            int dy = (int) (20 * s);
            int arm = (int) (2.8 * s);
            g2.drawLine(dx - arm, dy, dx + arm, dy);
            g2.drawLine(dx, dy - arm, dx, dy + arm);

            // Aksiyon tuslari (iki nokta)
            int r = Math.max(2, (int) (2.2 * s));
            g2.fillOval((int) (24 * s), (int) (17.5 * s), r, r);
            g2.fillOval((int) (27 * s), (int) (20.5 * s), r, r);

            g2.dispose();
        }
    }

    /**
     * Windows gorev cubugu ve pencere basligi icin coklu cozunurluklu modern uygulama ikonu uretir.
     */
    public static java.util.List<java.awt.Image> uygulamaIkonlariniOlustur() {
        int[] boyutlar = { 16, 24, 32, 48, 64, 128, 256 };
        java.util.List<java.awt.Image> ikonlar = new java.util.ArrayList<>(boyutlar.length);
        for (int b : boyutlar) {
            ikonlar.add(uygulamaIkonuCiz(b));
        }
        return ikonlar;
    }

    private static java.awt.image.BufferedImage uygulamaIkonuCiz(int boyut) {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(
            boyut, boyut, java.awt.image.BufferedImage.TYPE_INT_ARGB
        );
        Graphics2D g2 = img.createGraphics();
        kaliteliCizimAc(g2);

        double s = boyut / 64.0;
        int kenar = (int) Math.round(16 * s);

        // Zengin indigo -> mor -> cyan-tint modern gradient arka plan
        GradientPaint arka = new GradientPaint(
            0, 0, new Color(99, 102, 241),
            boyut, boyut, new Color(139, 92, 246)
        );
        g2.setPaint(arka);
        g2.fillRoundRect(0, 0, boyut, boyut, kenar, kenar);

        // Ust kisimda hafif parlama (glassy sheen)
        g2.setColor(new Color(255, 255, 255, 36));
        g2.fillOval((int) (-8 * s), (int) (-14 * s), (int) (52 * s), (int) (42 * s));

        // Ince ic kenarlik
        if (boyut >= 24) {
            g2.setColor(new Color(255, 255, 255, 55));
            g2.setStroke(new BasicStroke((float) Math.max(1.0, 1.5 * s)));
            g2.drawRoundRect(
                (int) Math.max(1, Math.round(1.0 * s)),
                (int) Math.max(1, Math.round(1.0 * s)),
                boyut - (int) Math.max(2, Math.round(2.0 * s)),
                boyut - (int) Math.max(2, Math.round(2.0 * s)),
                kenar, kenar
            );
        }

        // Keskin beyaz oyun kumandasi (gamepad) silueti
        g2.setColor(Color.WHITE);
        float cizgi = (float) Math.max(1.5, 3.6 * s);
        g2.setStroke(new BasicStroke(cizgi, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int gx = (int) Math.round(11 * s);
        int gy = (int) Math.round(20 * s);
        int gw = (int) Math.round(42 * s);
        int gh = (int) Math.round(24 * s);
        int gr = (int) Math.round(16 * s);
        g2.drawRoundRect(gx, gy, gw, gh, gr, gr);

        // Sol D-pad (+)
        int dx = (int) Math.round(22 * s);
        int dy = (int) Math.round(32 * s);
        int arm = (int) Math.max(2, Math.round(4.5 * s));
        g2.drawLine(dx - arm, dy, dx + arm, dy);
        g2.drawLine(dx, dy - arm, dx, dy + arm);

        // Sag aksiyon tuslari (iki parlak nokta)
        int r = (int) Math.max(2, Math.round(4.2 * s));
        g2.fillOval((int) Math.round(38 * s), (int) Math.round(27 * s), r, r);
        g2.fillOval((int) Math.round(43 * s), (int) Math.round(33 * s), r, r);

        g2.dispose();
        return img;
    }

    /**
     * Form alanlari icin tutarli ust etiket olusturur.
     */
    public static JLabel formEtiketi(String metin) {
        JLabel label = new JLabel(metin);
        label.setFont(ModernTema.FONT_KUCUK_KALIN);
        label.setForeground(ModernTema.METIN_IKINCIL);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    /**
     * ScrollPane icindeki kaydirma cubuklarina modern stil uygular.
     */
    public static void scrollCubuklariniModernlestir(JScrollPane scrollPane) {
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scrollPane.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    }
}
