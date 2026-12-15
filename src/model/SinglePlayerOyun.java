package src.model;

public class SinglePlayerOyun extends Oyun {
    private String hikayeSuresi;

    public SinglePlayerOyun(int id, String ad, String platform, double puan, String hikayeSuresi){
        super(id, ad, platform, puan);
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
}
