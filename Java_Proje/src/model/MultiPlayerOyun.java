package model;

public class MultiPlayerOyun extends Oyun {
    private String oyuncuKapasitesi;

    public MultiPlayerOyun(int id, String ad, String platform, double puan, String oyuncuKapasitesi) {
        this(id, ad, platform, puan, oyuncuKapasitesi, null);
    }

    public MultiPlayerOyun(int id, String ad, String platform, double puan, String oyuncuKapasitesi, String gorselUrl) {
        super(id, ad, platform, puan, gorselUrl);
        this.oyuncuKapasitesi = oyuncuKapasitesi;
    }

    @Override
    public String getTur() {
        return "Multi Player";
    }

    @Override
    public String getEkstraBilgi() {
        return "Oyuncu Kapasitesi: " + oyuncuKapasitesi;
    }

    @Override
    public String getHamEkstraDeger() {
        return oyuncuKapasitesi == null ? "" : oyuncuKapasitesi;
    }

    @Override
    public void setHamEkstraDeger(String deger) {
        this.oyuncuKapasitesi = deger == null ? "" : deger.trim();
    }
}
