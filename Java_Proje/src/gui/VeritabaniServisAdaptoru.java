package gui;

import java.util.List;
import exception.GecersizVeriException;
import model.Oyun;
import service.VeritabaniYoneticisi;

/**
 * Mevcut VeritabaniYoneticisi sinifini IOyunServisi arayuzune baglayan adaptor.
 * GUI siniflarinin dogrudan JDBC veya VeritabaniYoneticisi detaylarina baglanmasini onler.
 */
public class VeritabaniServisAdaptoru implements IOyunServisi {

    private final VeritabaniYoneticisi veritabaniYoneticisi;

    public VeritabaniServisAdaptoru() {
        this(new VeritabaniYoneticisi());
    }

    public VeritabaniServisAdaptoru(VeritabaniYoneticisi veritabaniYoneticisi) {
        if (veritabaniYoneticisi == null) {
            throw new IllegalArgumentException("VeritabaniYoneticisi null olamaz.");
        }
        this.veritabaniYoneticisi = veritabaniYoneticisi;
    }

    @Override
    public boolean kullaniciGiris(String kullaniciAdi, String sifre) {
        return veritabaniYoneticisi.kullaniciGiris(kullaniciAdi, sifre);
    }

    @Override
    public boolean kullaniciKayit(String kullaniciAdi, String sifre) {
        return veritabaniYoneticisi.kullaniciKayit(kullaniciAdi, sifre);
    }

    @Override
    public void oyunEkle(Oyun oyun) throws GecersizVeriException {
        if (oyun == null) {
            throw new GecersizVeriException("Oyun bilgisi bos olamaz.");
        }
        veritabaniYoneticisi.oyunEkle(oyun);
    }

    @Override
    public void oyunSil(int id) throws GecersizVeriException {
        veritabaniYoneticisi.oyunSil(id);
    }

    @Override
    public void oyunPuanGuncelle(int id, double yeniPuan) throws GecersizVeriException {
        veritabaniYoneticisi.oyunPuanGuncelle(id, yeniPuan);
    }

    @Override
    public void oyunGuncelle(Oyun oyun) throws GecersizVeriException {
        veritabaniYoneticisi.oyunGuncelle(oyun);
    }

    @Override
    public List<Oyun> tumOyunlariGetir() {
        return veritabaniYoneticisi.tumOyunlariGetir();
    }

    @Override
    public String getAktifKullaniciAdi() {
        return veritabaniYoneticisi.getAktifKullaniciAdi();
    }

    @Override
    public void oturumKapat() {
        veritabaniYoneticisi.oturumKapat();
    }

    @Override
    public String getVeriKaynagiAdi() {
        return "MySQL Veritabanı";
    }
}
