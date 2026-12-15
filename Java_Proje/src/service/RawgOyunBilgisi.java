package service;

import model.MultiPlayerOyun;
import model.Oyun;
import model.SinglePlayerOyun;

/**
 * RAWG API arama sonucundan donen oyun bilgilerini tasiyan DTO sinifi.
 */
public class RawgOyunBilgisi {

    private final int rawgId;
    private final String ad;
    private final String cikisTarihi;
    private final String gorselUrl;
    private final String platformlar;
    private final String turler;
    private final double puan10;
    private final int oynamaSuresiSaat;
    private final boolean multiPlayerOnerisi;

    public RawgOyunBilgisi(
        int rawgId,
        String ad,
        String cikisTarihi,
        String gorselUrl,
        String platformlar,
        String turler,
        double puan10,
        int oynamaSuresiSaat,
        boolean multiPlayerOnerisi
    ) {
        this.rawgId = rawgId;
        this.ad = ad;
        this.cikisTarihi = cikisTarihi;
        this.gorselUrl = gorselUrl;
        this.platformlar = platformlar;
        this.turler = turler;
        this.puan10 = puan10;
        this.oynamaSuresiSaat = oynamaSuresiSaat;
        this.multiPlayerOnerisi = multiPlayerOnerisi;
    }

    public int getRawgId() {
        return rawgId;
    }

    public String getAd() {
        return ad;
    }

    public String getCikisTarihi() {
        return cikisTarihi;
    }

    public String getCikisYili() {
        if (cikisTarihi != null && cikisTarihi.length() >= 4) {
            return cikisTarihi.substring(0, 4);
        }
        return "—";
    }

    public String getGorselUrl() {
        return gorselUrl;
    }

    public String getPlatformlar() {
        return platformlar;
    }

    public String getTurler() {
        return turler;
    }

    public double getPuan10() {
        return puan10;
    }

    public int getOynamaSuresiSaat() {
        return oynamaSuresiSaat;
    }

    public boolean isMultiPlayerOnerisi() {
        return multiPlayerOnerisi;
    }

    public String getOnerilenTur() {
        return multiPlayerOnerisi ? "Multi Player" : "Single Player";
    }

    public String getOnerilenEkstraBilgi() {
        if (multiPlayerOnerisi) {
            return "Online / Çok Oyunculu";
        }
        return oynamaSuresiSaat > 0 ? (oynamaSuresiSaat + " Saat") : "Belirtilmedi";
    }

    public Oyun toOyun() {
        String temizAd = (ad == null || ad.trim().isEmpty()) ? "Bilinmeyen Oyun" : ad.trim();
        String temizPlatform = (platformlar == null || platformlar.trim().isEmpty()) ? "PC" : platformlar.trim();
        double guvenliPuan = Math.max(0.0, Math.min(10.0, puan10));
        if (multiPlayerOnerisi) {
            return new MultiPlayerOyun(0, temizAd, temizPlatform, guvenliPuan, getOnerilenEkstraBilgi(), gorselUrl);
        }
        return new SinglePlayerOyun(0, temizAd, temizPlatform, guvenliPuan, getOnerilenEkstraBilgi(), gorselUrl);
    }
}
