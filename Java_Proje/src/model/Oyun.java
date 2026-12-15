package model;

public abstract class Oyun {
    public static final String DURUM_OYNANIYOR = "Oynanıyor";
    public static final String DURUM_TAMAMLANDI = "Tamamlandı";
    public static final String DURUM_ISTEK = "İstek Listesi";
    public static final String DURUM_BIRAKILDI = "Bırakıldı";

    private int id;
    private String ad;
    private String platform;
    private double puan;
    private String gorselUrl;
    private String durum;
    private boolean favori;
    private String notlar;

    public Oyun(int id, String ad, String platform, double puan) {
        this(id, ad, platform, puan, null);
    }

    public Oyun(int id, String ad, String platform, double puan, String gorselUrl) {
        this.id = id;
        this.ad = ad;
        this.platform = platform;
        this.puan = puan;
        this.gorselUrl = gorselUrl;
        this.durum = DURUM_OYNANIYOR;
        this.favori = false;
        this.notlar = "";
    }

    public int getId() {
        return id;
    }

    public String getAd() {
        return ad;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public double getPuan() {
        return puan;
    }

    public void setPuan(double puan) {
        this.puan = puan;
    }

    public String getGorselUrl() {
        return gorselUrl;
    }

    public void setGorselUrl(String gorselUrl) {
        this.gorselUrl = gorselUrl;
    }

    public String getDurum() {
        return (durum == null || durum.trim().isEmpty()) ? DURUM_OYNANIYOR : durum;
    }

    public void setDurum(String durum) {
        this.durum = (durum == null || durum.trim().isEmpty()) ? DURUM_OYNANIYOR : durum.trim();
    }

    public boolean isFavori() {
        return favori;
    }

    public void setFavori(boolean favori) {
        this.favori = favori;
    }

    public String getNotlar() {
        return notlar == null ? "" : notlar;
    }

    public void setNotlar(String notlar) {
        this.notlar = notlar == null ? "" : notlar;
    }

    public abstract String getTur();

    public abstract String getEkstraBilgi();

    public abstract String getHamEkstraDeger();

    public abstract void setHamEkstraDeger(String deger);

    @Override
    public String toString() {
        return "ID: " + id + " | Oyun Adı: " + ad + " | Platform: " + platform +
               " | Puan: " + puan + " | Tür: " + getTur() + " | Durum: " + getDurum() +
               " | Ekstra Bilgi: " + getEkstraBilgi();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        Oyun that = (Oyun) o;
        return this.id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
