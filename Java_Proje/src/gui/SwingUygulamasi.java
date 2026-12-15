package gui;

import javax.swing.SwingUtilities;

/**
 * Oyun Kutuphanesi Java Swing masaustu arayuzu baslangic noktasi.
 */
public class SwingUygulamasi {

    public static void main(String[] args) {
        ModernTema.uygula();
        SwingUtilities.invokeLater(() -> {
            GirisEkrani girisEkrani = new GirisEkrani();
            girisEkrani.setVisible(true);
        });
    }
}
