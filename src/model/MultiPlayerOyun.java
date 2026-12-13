package src.model;

public class MultiPlayerOyun extends Oyun{
    private String oyuncuKapasitesi;

    public MultiPlayerOyun (int id, String ad, String platform, double puan, String oyuncuKapasitesi){
        super(id, ad, platform, puan);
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
}
