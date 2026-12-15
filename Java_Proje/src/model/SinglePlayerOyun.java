package model;

public class SinglePlayerOyun extends Oyun {
    private String hikayeSuresi;

    public SinglePlayerOyun(int id, String ad, String platform, double puan, String hikayeSuresi) {
        this(id, ad, platform, puan, hikayeSuresi, null);
    }

    public SinglePlayerOyun(int id, String ad, String platform, double puan, String hikayeSuresi, String gorselUrl) {
        super(id, ad, platform, puan, gorselUrl);
        this.hikayeSuresi = hikayeSuresi;
    }

    @Override
    public String getTur() {
        return "Single Player";
    }

    @Override
    public String getEkstraBilgi() {
        return "Hikaye Süresi: " + hikayeSuresi;
    }

    @Override
    public String getHamEkstraDeger() {
        return hikayeSuresi == null ? "" : hikayeSuresi;
    }

    @Override
    public void setHamEkstraDeger(String deger) {
        this.hikayeSuresi = deger == null ? "" : deger.trim();
    }
}
