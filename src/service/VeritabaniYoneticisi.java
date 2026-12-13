package src.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import src.exception.GecersizVeriException;
import src.model.MultiPlayerOyun;
import src.model.Oyun;
import src.model.SinglePlayerOyun;
import src.util.LogYoneticisi;

public class VeritabaniYoneticisi implements IOyunYonetimi {
    private final String URL = "jdbc:mysql://localhost:3306/oyun_kutuphanesi";
    private final String KULLANICI = "mysqlkullaniciadi";
    private final String SIFRE = "mysqlsifre";

    private Connection baglan() throws SQLException {
        return DriverManager.getConnection(URL, KULLANICI, SIFRE);
    }

    @Override
    public void oyunEkle(Oyun oyun) throws GecersizVeriException {
        if (oyun.getPuan() < 0 || oyun.getPuan() > 10) {
            throw new GecersizVeriException("Puan 0 ila 10 arasinda olmalidir.");
        }

        String tur = (oyun instanceof SinglePlayerOyun) ? "SINGLE" : "MULTI";
        String ekstraBilgi = oyun.getEkstraBilgi();

        String sql = "INSERT INTO oyunlar (ad, platform, puan, tur, ekstra_bilgi) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = baglan();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, oyun.getAd());
            pstmt.setString(2, oyun.getPlatform());
            pstmt.setDouble(3, oyun.getPuan());
            pstmt.setString(4, tur);
            pstmt.setString(5, ekstraBilgi);

            pstmt.executeUpdate();
            LogYoneticisi.logYaz("Oyun eklendi: " + oyun.getAd());

        } catch (SQLException e) {
            System.err.println("Veritabanı ekleme hatası: " + e.getMessage());
        }
    }

    @Override
    public void oyunSil(int id) throws GecersizVeriException {
        String sql = "DELETE FROM oyunlar WHERE id = ?";

        try (Connection conn = baglan();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int etkilenenSatir = pstmt.executeUpdate();

            if (etkilenenSatir == 0) {
                throw new GecersizVeriException("Silinecek oyun bulunamadi. ID: " + id);
            }

            LogYoneticisi.logYaz("Oyun silindi. ID: " + id);

        } catch (SQLException e) {
            System.err.println("Veritabanı silme hatası: " + e.getMessage());
        }
    }

    @Override
    public List<Oyun> tumOyunlariGetir() {
        List<Oyun> oyunListesi = new ArrayList<>();
        String sql = "SELECT * FROM oyunlar";

        try (Connection conn = baglan();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String ad = rs.getString("ad");
                String platform = rs.getString("platform");
                double puan = rs.getDouble("puan");
                String tur = rs.getString("tur");
                String ekstraBilgi = rs.getString("ekstra_bilgi");

                if ("SINGLE".equalsIgnoreCase(tur)) {
                    oyunListesi.add(new SinglePlayerOyun(id, ad, platform, puan, ekstraBilgi));
                } else if ("MULTI".equalsIgnoreCase(tur)) {
                    oyunListesi.add(new MultiPlayerOyun(id, ad, platform, puan, ekstraBilgi));
                }
            }

        } catch (SQLException e) {
            System.err.println("Veritabanı listeleme hatası: " + e.getMessage());
        }

        return oyunListesi;
    }
}