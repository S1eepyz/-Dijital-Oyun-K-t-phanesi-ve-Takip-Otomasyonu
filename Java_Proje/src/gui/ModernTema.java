package gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.UIManager;

/**
 * Uygulama genelinde kullanilan modern koyu tema renk paleti, tipografi ve UIManager ayarlari.
 */
public final class ModernTema {

    // Ana arka plan ve yuzey renkleri (Modern Slate Dark)
    public static final Color ARKA_PLAN = new Color(15, 23, 42);           // #0F172A
    public static final Color YUZEY = new Color(30, 41, 59);               // #1E293B
    public static final Color YUZEY_ALT = new Color(22, 32, 50);           // #162032
    public static final Color YUZEY_VURGU = new Color(38, 51, 72);         // #263348
    public static final Color GIRDILER_ARKA = new Color(17, 24, 39);       // #111827
    public static final Color KENARLIK = new Color(51, 65, 85);            // #334155
    public static final Color KENARLIK_HAFIF = new Color(40, 52, 70);      // #283446

    // Metin renkleri
    public static final Color METIN_ANA = new Color(241, 245, 249);        // #F1F5F9
    public static final Color METIN_IKINCIL = new Color(148, 163, 184);    // #94A3B8
    public static final Color METIN_SOLUK = new Color(100, 116, 139);      // #64748B

    // Vurgu renkleri
    public static final Color BIRINCIL = new Color(99, 102, 241);          // #6366F1 (Indigo)
    public static final Color BIRINCIL_HOVER = new Color(129, 140, 248);   // #818CF8
    public static final Color BIRINCIL_BASILI = new Color(79, 70, 229);    // #4F46E5
    public static final Color BIRINCIL_SOLUK = new Color(99, 102, 241, 35);

    public static final Color TEHLIKE = new Color(239, 68, 68);            // #EF4444 (Rose/Red)
    public static final Color TEHLIKE_HOVER = new Color(248, 113, 113);    // #F87171
    public static final Color TEHLIKE_BASILI = new Color(220, 38, 38);     // #DC2626
    public static final Color TEHLIKE_SOLUK = new Color(239, 68, 68, 30);

    public static final Color BASARI = new Color(16, 185, 129);            // #10B981 (Emerald)
    public static final Color BASARI_SOLUK = new Color(16, 185, 129, 32);

    public static final Color UYARI = new Color(245, 158, 11);             // #F59E0B (Amber)
    public static final Color UYARI_SOLUK = new Color(245, 158, 11, 32);

    public static final Color BILGI_SINGLE = new Color(14, 165, 233);      // #0EA5E9 (Sky)
    public static final Color BILGI_SINGLE_SOLUK = new Color(14, 165, 233, 35);

    public static final Color BILGI_MULTI = new Color(168, 85, 247);       // #A855F7 (Purple)
    public static final Color BILGI_MULTI_SOLUK = new Color(168, 85, 247, 35);

    // Tablo renkleri
    public static final Color TABLO_BASLIK = new Color(20, 29, 46);
    public static final Color TABLO_SATIR_1 = new Color(30, 41, 59);
    public static final Color TABLO_SATIR_2 = new Color(25, 35, 52);
    public static final Color TABLO_SECILI = new Color(55, 65, 115);

    // Tipografi
    private static final String YAZI_TIPI = enUygunYaziTipiniSec();

    public static final Font FONT_BASLIK_BUYUK = new Font(YAZI_TIPI, Font.BOLD, 22);
    public static final Font FONT_BASLIK = new Font(YAZI_TIPI, Font.BOLD, 16);
    public static final Font FONT_ALT_BASLIK = new Font(YAZI_TIPI, Font.BOLD, 13);
    public static final Font FONT_NORMAL = new Font(YAZI_TIPI, Font.PLAIN, 13);
    public static final Font FONT_KALIN = new Font(YAZI_TIPI, Font.BOLD, 13);
    public static final Font FONT_KUCUK = new Font(YAZI_TIPI, Font.PLAIN, 12);
    public static final Font FONT_KUCUK_KALIN = new Font(YAZI_TIPI, Font.BOLD, 12);
    public static final Font FONT_ROZET = new Font(YAZI_TIPI, Font.BOLD, 11);
    public static final Font FONT_METRIK = new Font(YAZI_TIPI, Font.BOLD, 24);

    private ModernTema() {
    }

    private static String enUygunYaziTipiniSec() {
        String[] adaylar = { "Segoe UI", "Inter", "SF Pro Display", "Roboto", "SansSerif" };
        try {
            Set<String> yuklu = new HashSet<>(
                Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames())
            );
            for (String aday : adaylar) {
                if (yuklu.contains(aday)) {
                    return aday;
                }
            }
        } catch (Exception ignored) {
            // Varsayilan font ile devam edilir.
        }
        return "SansSerif";
    }

    /**
     * Swing UIManager varsayilanlarini koyu modern tema ile uyumlu hale getirir.
     */
    public static void uygula() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Varsayilan LAF kullanilir.
        }

        // Genel bilesen varsayilanlari (ozellikle JOptionPane ve acilir menuler icin)
        UIManager.put("Panel.background", YUZEY);
        UIManager.put("Panel.foreground", METIN_ANA);
        UIManager.put("OptionPane.background", YUZEY);
        UIManager.put("OptionPane.messageForeground", METIN_ANA);
        UIManager.put("OptionPane.messageFont", FONT_NORMAL);
        UIManager.put("OptionPane.buttonFont", FONT_KUCUK_KALIN);

        UIManager.put("Button.background", YUZEY_VURGU);
        UIManager.put("Button.foreground", METIN_ANA);
        UIManager.put("Button.select", BIRINCIL);
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
        UIManager.put("Button.border", BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(KENARLIK, 1, true),
            BorderFactory.createEmptyBorder(7, 16, 7, 16)
        ));

        UIManager.put("Label.foreground", METIN_ANA);
        UIManager.put("Label.font", FONT_NORMAL);

        UIManager.put("TextField.background", GIRDILER_ARKA);
        UIManager.put("TextField.foreground", METIN_ANA);
        UIManager.put("TextField.caretForeground", METIN_ANA);
        UIManager.put("TextField.selectionBackground", BIRINCIL);
        UIManager.put("TextField.selectionForeground", Color.WHITE);

        UIManager.put("PasswordField.background", GIRDILER_ARKA);
        UIManager.put("PasswordField.foreground", METIN_ANA);
        UIManager.put("PasswordField.caretForeground", METIN_ANA);
        UIManager.put("PasswordField.selectionBackground", BIRINCIL);
        UIManager.put("PasswordField.selectionForeground", Color.WHITE);

        UIManager.put("ComboBox.background", GIRDILER_ARKA);
        UIManager.put("ComboBox.foreground", METIN_ANA);
        UIManager.put("ComboBox.selectionBackground", BIRINCIL);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("ComboBox.buttonBackground", GIRDILER_ARKA);
        UIManager.put("ComboBox.buttonDarkShadow", KENARLIK);
        UIManager.put("ComboBox.buttonHighlight", YUZEY_VURGU);
        UIManager.put("ComboBox.buttonShadow", KENARLIK);

        UIManager.put("List.background", YUZEY);
        UIManager.put("List.foreground", METIN_ANA);
        UIManager.put("List.selectionBackground", BIRINCIL);
        UIManager.put("List.selectionForeground", Color.WHITE);

        UIManager.put("ScrollPane.background", YUZEY);
        UIManager.put("Viewport.background", YUZEY);

        UIManager.put("ToolTip.background", YUZEY_VURGU);
        UIManager.put("ToolTip.foreground", METIN_ANA);
        UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(KENARLIK, 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
    }
}
