package gui;

import service.IOyunYonetimi;

/**
 * GUI katmaninin veri erisim ihtiyaclarini JDBC/MySQL detaylarindan ayiran servis arayuzu.
 * Mevcut IOyunYonetimi sozlesmesini genisleterek kullanici kimlik dogrulama islemlerini de kapsar.
 */
public interface IOyunServisi extends IOyunYonetimi {

    boolean kullaniciGiris(String kullaniciAdi, String sifre);

    boolean kullaniciKayit(String kullaniciAdi, String sifre);

    String getAktifKullaniciAdi();

    void oturumKapat();

    String getVeriKaynagiAdi();
}
