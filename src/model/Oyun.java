package src.model;

public abstract class Oyun {
    private int id;
    private String ad;
    private String platform;
    private double puan;

    public Oyun(int id, String ad, String platform, double puan){
        this.id = id;
        this.ad = ad;
        this.platform = platform;
        this.puan = puan;
    }

    public int getId(){
        return id;
    }

    public String getAd(){
        return ad;
    }

    public String getPlatform(){
        return platform;
    }

    public double getPuan(){
        return puan;
    }

    public void setPuan(double puan){
        this.puan = puan;
    }

    public abstract String getTur();

    public abstract String getEkstraBilgi();

    @Override
    public String toString() {
        return "ID: " + id + " | Oyun Adı: " + ad + " | Platform: " + platform + 
               " | Puan: " + puan + " | Tür: " + getTur() + " | Ekstra Bilgi: " + getEkstraBilgi();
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
