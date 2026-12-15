package gui;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import exception.GecersizVeriException;
import model.MultiPlayerOyun;
import model.Oyun;
import model.SinglePlayerOyun;

/**
 * MySQL kurulu olmadan GUI akislarinin test edilebilmesi icin bellek ici mock veri yoneticisi.
 */
public class MockVeriYoneticisi implements IOyunServisi {

    private static final String SINGLE_ONEK = "Hikaye Süresi: ";
    private static final String MULTI_ONEK = "Oyuncu Kapasitesi: ";

    private final Map<String, String> kullanicilar = new LinkedHashMap<>();
    private final Map<String, List<Oyun>> kullaniciOyunlari = new LinkedHashMap<>();
    private String aktifKullaniciAdi;
    private int sonrakiOyunId = 1;

    public MockVeriYoneticisi() {
        kullanicilar.put("admin", "1234");
        kullanicilar.put("oyuncu", "1234");

        List<Oyun> adminOyunlari = new ArrayList<>();
        SinglePlayerOyun witcher = new SinglePlayerOyun(
            sonrakiOyunId++, "The Witcher 3: Wild Hunt", "PC", 9.8, "50 Saat",
            "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b6bcdbc.jpg"
        );
        witcher.setDurum(Oyun.DURUM_TAMAMLANDI);
        witcher.setFavori(true);
        witcher.setNotlar("Hikayesi ve yan görevleri mükemmel. Blood and Wine DLC'si mutlaka oynanmalı.");
        adminOyunlari.add(witcher);

        MultiPlayerOyun cs2 = new MultiPlayerOyun(
            sonrakiOyunId++, "Counter-Strike 2", "PC", 8.9, "5v5 (10 Kişi)",
            "https://media.rawg.io/media/games/736/73619bd336c894d6941d926bfd563946.jpg"
        );
        cs2.setDurum(Oyun.DURUM_OYNANIYOR);
        cs2.setNotlar("Arkadaşlarla rekabetçi maçlar için harika.");
        adminOyunlari.add(cs2);
        kullaniciOyunlari.put("admin", adminOyunlari);

        List<Oyun> oyuncuOyunlari = new ArrayList<>();
        SinglePlayerOyun gow = new SinglePlayerOyun(
            sonrakiOyunId++, "God of War Ragnarök", "PlayStation 5", 9.5, "35 Saat",
            "https://media.rawg.io/media/games/4be/4be6a6ad0364751a96229c56bf69be59.jpg"
        );
        gow.setDurum(Oyun.DURUM_TAMAMLANDI);
        gow.setFavori(true);
        oyuncuOyunlari.add(gow);

        MultiPlayerOyun rl = new MultiPlayerOyun(
            sonrakiOyunId++, "Rocket League", "PC / Konsol", 8.6, "3v3 (6 Kişi)",
            "https://media.rawg.io/media/games/8cc/8cce7c0e99dcc43d66c8efd42f9d03e3.jpg"
        );
        rl.setDurum(Oyun.DURUM_OYNANIYOR);
        oyuncuOyunlari.add(rl);
        kullaniciOyunlari.put("oyuncu", oyuncuOyunlari);
    }

    @Override
    public boolean kullaniciGiris(String kullaniciAdi, String sifre) {
        oturumKapat();
        if (bosMu(kullaniciAdi) || bosMu(sifre)) {
            return false;
        }
        String temizKullanici = kullaniciAdi.trim();
        String kayitliSifre = kullanicilar.get(temizKullanici);
        if (kayitliSifre != null && kayitliSifre.equals(sifre)) {
            aktifKullaniciAdi = temizKullanici;
            kullaniciOyunlari.computeIfAbsent(temizKullanici, k -> new ArrayList<>());
            return true;
        }
        return false;
    }

    @Override
    public boolean kullaniciKayit(String kullaniciAdi, String sifre) {
        if (bosMu(kullaniciAdi) || bosMu(sifre)) {
            return false;
        }
        String temizKullanici = kullaniciAdi.trim();
        if (kullanicilar.containsKey(temizKullanici)) {
            return false;
        }
        kullanicilar.put(temizKullanici, sifre);
        kullaniciOyunlari.put(temizKullanici, new ArrayList<>());
        return true;
    }

    @Override
    public String getAktifKullaniciAdi() {
        return aktifKullaniciAdi;
    }

    @Override
    public void oturumKapat() {
        this.aktifKullaniciAdi = null;
    }

    @Override
    public void oyunEkle(Oyun oyun) throws GecersizVeriException {
        if (bosMu(aktifKullaniciAdi)) {
            throw new GecersizVeriException("Oyun eklemek için önce giriş yapmalısınız.");
        }
        if (oyun == null) {
            throw new GecersizVeriException("Eklenecek oyun nesnesi null olamaz.");
        }
        if (bosMu(oyun.getAd())) {
            throw new GecersizVeriException("Oyun adı boş bırakılamaz.");
        }
        if (bosMu(oyun.getPlatform())) {
            throw new GecersizVeriException("Platform bilgisi boş bırakılamaz.");
        }
        double puan = oyun.getPuan();
        if (Double.isNaN(puan) || Double.isInfinite(puan) || puan < 0 || puan > 10) {
            throw new GecersizVeriException("Puan 0 ila 10 arasında olmalıdır.");
        }

        int atanacakId = oyun.getId() > 0 ? oyun.getId() : sonrakiOyunId++;
        if (atanacakId >= sonrakiOyunId) {
            sonrakiOyunId = atanacakId + 1;
        }

        Oyun kaydedilecekOyun = kimlikliOyunOlustur(oyun, atanacakId);
        kullaniciOyunlari.computeIfAbsent(aktifKullaniciAdi, k -> new ArrayList<>()).add(kaydedilecekOyun);
    }

    @Override
    public void oyunSil(int id) throws GecersizVeriException {
        if (bosMu(aktifKullaniciAdi)) {
            throw new GecersizVeriException("Oyun silmek için önce giriş yapmalısınız.");
        }
        List<Oyun> aktifOyunlar = kullaniciOyunlari.get(aktifKullaniciAdi);
        if (aktifOyunlar != null) {
            Iterator<Oyun> iterator = aktifOyunlar.iterator();
            while (iterator.hasNext()) {
                if (iterator.next().getId() == id) {
                    iterator.remove();
                    return;
                }
            }
        }
        throw new GecersizVeriException("Silinecek oyun bulunamadı. ID: " + id);
    }

    @Override
    public void oyunPuanGuncelle(int id, double yeniPuan) throws GecersizVeriException {
        if (bosMu(aktifKullaniciAdi)) {
            throw new GecersizVeriException("Puan güncellemek için önce giriş yapmalısınız.");
        }
        if (Double.isNaN(yeniPuan) || Double.isInfinite(yeniPuan) || yeniPuan < 0 || yeniPuan > 10) {
            throw new GecersizVeriException("Puan 0 ila 10 arasında olmalıdır.");
        }
        List<Oyun> aktifOyunlar = kullaniciOyunlari.get(aktifKullaniciAdi);
        if (aktifOyunlar != null) {
            for (Oyun oyun : aktifOyunlar) {
                if (oyun.getId() == id) {
                    oyun.setPuan(yeniPuan);
                    return;
                }
            }
        }
        throw new GecersizVeriException("Puanı güncellenecek oyun bulunamadı. ID: " + id);
    }

    @Override
    public void oyunGuncelle(Oyun guncel) throws GecersizVeriException {
        if (bosMu(aktifKullaniciAdi)) {
            throw new GecersizVeriException("Oyun güncellemek için önce giriş yapmalısınız.");
        }
        if (guncel == null) {
            throw new GecersizVeriException("Güncellenecek oyun bilgisi null olamaz.");
        }
        if (bosMu(guncel.getPlatform())) {
            throw new GecersizVeriException("Platform bilgisi boş bırakılamaz.");
        }
        double puan = guncel.getPuan();
        if (Double.isNaN(puan) || Double.isInfinite(puan) || puan < 0 || puan > 10) {
            throw new GecersizVeriException("Puan 0 ila 10 arasında olmalıdır.");
        }
        List<Oyun> aktifOyunlar = kullaniciOyunlari.get(aktifKullaniciAdi);
        if (aktifOyunlar != null) {
            for (Oyun mevcut : aktifOyunlar) {
                if (mevcut.getId() == guncel.getId()) {
                    mevcut.setPlatform(guncel.getPlatform().trim());
                    mevcut.setPuan(puan);
                    mevcut.setHamEkstraDeger(guncel.getHamEkstraDeger());
                    mevcut.setDurum(guncel.getDurum());
                    mevcut.setFavori(guncel.isFavori());
                    mevcut.setNotlar(guncel.getNotlar());
                    return;
                }
            }
        }
        throw new GecersizVeriException("Güncellenecek oyun bulunamadı. ID: " + guncel.getId());
    }

    @Override
    public List<Oyun> tumOyunlariGetir() {
        if (bosMu(aktifKullaniciAdi)) {
            return new ArrayList<>();
        }
        List<Oyun> aktifOyunlar = kullaniciOyunlari.get(aktifKullaniciAdi);
        return aktifOyunlar == null ? new ArrayList<>() : new ArrayList<>(aktifOyunlar);
    }

    @Override
    public String getVeriKaynagiAdi() {
        return "Mock Veri (Bellek İçi)";
    }

    private Oyun kimlikliOyunOlustur(Oyun kaynak, int yeniId) throws GecersizVeriException {
        String ad = kaynak.getAd().trim();
        String platform = kaynak.getPlatform().trim();
        double puan = kaynak.getPuan();
        String gorselUrl = kaynak.getGorselUrl();
        String temizGorsel = bosMu(gorselUrl) ? null : gorselUrl.trim();

        if (kaynak instanceof SinglePlayerOyun) {
            String sure = onekTemizle(kaynak.getEkstraBilgi(), SINGLE_ONEK);
            if (bosMu(sure)) {
                throw new GecersizVeriException("Hikaye süresi boş bırakılamaz.");
            }
            SinglePlayerOyun yeni = new SinglePlayerOyun(yeniId, ad, platform, puan, sure, temizGorsel);
            yeni.setDurum(kaynak.getDurum());
            yeni.setFavori(kaynak.isFavori());
            yeni.setNotlar(kaynak.getNotlar());
            return yeni;
        }

        if (kaynak instanceof MultiPlayerOyun) {
            String kapasite = onekTemizle(kaynak.getEkstraBilgi(), MULTI_ONEK);
            if (bosMu(kapasite)) {
                throw new GecersizVeriException("Oyuncu kapasitesi boş bırakılamaz.");
            }
            MultiPlayerOyun yeni = new MultiPlayerOyun(yeniId, ad, platform, puan, kapasite, temizGorsel);
            yeni.setDurum(kaynak.getDurum());
            yeni.setFavori(kaynak.isFavori());
            yeni.setNotlar(kaynak.getNotlar());
            return yeni;
        }

        throw new GecersizVeriException("Desteklenmeyen oyun türü: " + kaynak.getTur());
    }

    private String onekTemizle(String metin, String onek) {
        if (metin == null) {
            return "";
        }
        if (metin.startsWith(onek)) {
            return metin.substring(onek.length()).trim();
        }
        return metin.trim();
    }

    private boolean bosMu(String metin) {
        return metin == null || metin.trim().isEmpty();
    }
}
