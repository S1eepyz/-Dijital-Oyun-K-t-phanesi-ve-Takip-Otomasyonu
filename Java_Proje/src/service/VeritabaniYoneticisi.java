package service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import exception.GecersizVeriException;
import model.MultiPlayerOyun;
import model.Oyun;
import model.SinglePlayerOyun;
import util.LogYoneticisi;

public class VeritabaniYoneticisi implements IOyunYonetimi {
    private final String URL = "jdbc:mysql://localhost:3306/oyun_kutuphanesi";
    private final String KULLANICI = "root";
    private final String SIFRE = "38973897";

    private Integer aktifKullaniciId = null;
    private String aktifKullaniciAdi = null;
    private boolean kullaniciSutunuHazir = false;
    private boolean gorselSutunuHazir = false;
    private boolean detaySutunlariHazir = false;

    private Connection baglan() throws SQLException {
        return DriverManager.getConnection(URL, KULLANICI, SIFRE);
    }

    private void kullaniciSutunuHazirla(Connection conn) throws SQLException {
        if (kullaniciSutunuHazir) {
            return;
        }
        String kontrolSql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'oyunlar' AND COLUMN_NAME = 'kullanici_id'";
        try (PreparedStatement kontrolStmt = conn.prepareStatement(kontrolSql);
             ResultSet rs = kontrolStmt.executeQuery()) {
            if (rs.next() && rs.getInt(1) == 0) {
                String alterSql = "ALTER TABLE oyunlar ADD COLUMN kullanici_id INT NULL";
                try (PreparedStatement alterStmt = conn.prepareStatement(alterSql)) {
                    alterStmt.executeUpdate();
                }
            }
            kullaniciSutunuHazir = true;
        }
    }

    private void gorselSutunuHazirla(Connection conn) throws SQLException {
        if (gorselSutunuHazir) {
            return;
        }
        String kontrolSql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'oyunlar' AND COLUMN_NAME = 'gorsel_url'";
        try (PreparedStatement kontrolStmt = conn.prepareStatement(kontrolSql);
             ResultSet rs = kontrolStmt.executeQuery()) {
            if (rs.next() && rs.getInt(1) == 0) {
                String alterSql = "ALTER TABLE oyunlar ADD COLUMN gorsel_url VARCHAR(500) NULL";
                try (PreparedStatement alterStmt = conn.prepareStatement(alterSql)) {
                    alterStmt.executeUpdate();
                }
            }
            gorselSutunuHazir = true;
        }
    }

    private void detaySutunlariniHazirla(Connection conn) throws SQLException {
        if (detaySutunlariHazir) {
            return;
        }
        sutunYoksaEkle(conn, "durum", "VARCHAR(40) NULL");
        sutunYoksaEkle(conn, "favori", "TINYINT(1) DEFAULT 0");
        sutunYoksaEkle(conn, "notlar", "TEXT NULL");
        detaySutunlariHazir = true;
    }

    private void sutunYoksaEkle(Connection conn, String sutunAdi, String tipTanimi) throws SQLException {
        String kontrolSql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'oyunlar' AND COLUMN_NAME = ?";
        try (PreparedStatement kontrolStmt = conn.prepareStatement(kontrolSql)) {
            kontrolStmt.setString(1, sutunAdi);
            try (ResultSet rs = kontrolStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    String alterSql = "ALTER TABLE oyunlar ADD COLUMN " + sutunAdi + " " + tipTanimi;
                    try (PreparedStatement alterStmt = conn.prepareStatement(alterSql)) {
                        alterStmt.executeUpdate();
                    }
                }
            }
        }
    }

    public Integer getAktifKullaniciId() {
        return aktifKullaniciId;
    }

    public String getAktifKullaniciAdi() {
        return aktifKullaniciAdi;
    }

    public void oturumKapat() {
        this.aktifKullaniciId = null;
        this.aktifKullaniciAdi = null;
    }

    public boolean kullaniciGiris(String kullaniciAdi, String sifre) {
        oturumKapat();
        String sql = "SELECT id, kullanici_adi FROM kullanicilar WHERE kullanici_adi = ? AND sifre = ?";

        try (Connection conn = baglan();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, kullaniciAdi);
            pstmt.setString(2, sifre);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    this.aktifKullaniciId = rs.getInt("id");
                    this.aktifKullaniciAdi = rs.getString("kullanici_adi");
                    return true;
                }
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Kullanici giris hatasi: " + e.getMessage());
            return false;
        }
    }

    public boolean kullaniciKayit(String kullaniciAdi, String sifre) {
        String kontrolSql = "SELECT id FROM kullanicilar WHERE kullanici_adi = ?";
        String ekleSql = "INSERT INTO kullanicilar (kullanici_adi, sifre) VALUES (?, ?)";

        try (Connection conn = baglan();
             PreparedStatement kontrolStmt = conn.prepareStatement(kontrolSql)) {

            kontrolStmt.setString(1, kullaniciAdi);
            try (ResultSet rs = kontrolStmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Bu kullanici adi zaten alinmis.");
                    return false;
                }
            }

            try (PreparedStatement ekleStmt = conn.prepareStatement(ekleSql)) {
                ekleStmt.setString(1, kullaniciAdi);
                ekleStmt.setString(2, sifre);
                ekleStmt.executeUpdate();
                LogYoneticisi.logYaz("Yeni kullanici kaydoldu: " + kullaniciAdi);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Kullanici kayit hatasi: " + e.getMessage());
            return false;
        }
    }

    @Override
    public void oyunEkle(Oyun oyun) throws GecersizVeriException {
        if (aktifKullaniciId == null) {
            throw new GecersizVeriException("Oyun eklemek icin once giris yapmalisiniz.");
        }
        if (oyun.getPuan() < 0 || oyun.getPuan() > 10) {
            throw new GecersizVeriException("Puan 0 ila 10 arasinda olmalidir.");
        }

        String tur = (oyun instanceof SinglePlayerOyun) ? "SINGLE" : "MULTI";
        String ekstraBilgi = oyun.getEkstraBilgi();
        String gorselUrl = oyun.getGorselUrl();

        String sql = "INSERT INTO oyunlar (ad, platform, puan, tur, ekstra_bilgi, kullanici_id, gorsel_url, durum, favori, notlar) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = baglan()) {
            kullaniciSutunuHazirla(conn);
            gorselSutunuHazirla(conn);
            detaySutunlariniHazirla(conn);

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, oyun.getAd());
                pstmt.setString(2, oyun.getPlatform());
                pstmt.setDouble(3, oyun.getPuan());
                pstmt.setString(4, tur);
                pstmt.setString(5, ekstraBilgi);
                pstmt.setInt(6, aktifKullaniciId);
                pstmt.setString(7, (gorselUrl == null || gorselUrl.trim().isEmpty()) ? null : gorselUrl.trim());
                pstmt.setString(8, oyun.getDurum());
                pstmt.setBoolean(9, oyun.isFavori());
                pstmt.setString(10, oyun.getNotlar());

                pstmt.executeUpdate();
                LogYoneticisi.logYaz("Oyun eklendi (" + aktifKullaniciAdi + "): " + oyun.getAd());
            }

        } catch (SQLException e) {
            System.err.println("Veritabani ekleme hatasi: " + e.getMessage());
        }
    }

    @Override
    public void oyunSil(int id) throws GecersizVeriException {
        if (aktifKullaniciId == null) {
            throw new GecersizVeriException("Oyun silmek icin once giris yapmalisiniz.");
        }

        String sql = "DELETE FROM oyunlar WHERE id = ? AND kullanici_id = ?";

        try (Connection conn = baglan()) {
            kullaniciSutunuHazirla(conn);

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                pstmt.setInt(2, aktifKullaniciId);
                int etkilenenSatir = pstmt.executeUpdate();

                if (etkilenenSatir == 0) {
                    throw new GecersizVeriException("Silinecek oyun bulunamadi. ID: " + id);
                }

                LogYoneticisi.logYaz("Oyun silindi (" + aktifKullaniciAdi + "). ID: " + id);
            }

        } catch (SQLException e) {
            System.err.println("Veritabani silme hatasi: " + e.getMessage());
        }
    }

    @Override
    public void oyunPuanGuncelle(int id, double yeniPuan) throws GecersizVeriException {
        if (aktifKullaniciId == null) {
            throw new GecersizVeriException("Puan guncellemek icin once giris yapmalisiniz.");
        }
        if (Double.isNaN(yeniPuan) || Double.isInfinite(yeniPuan) || yeniPuan < 0 || yeniPuan > 10) {
            throw new GecersizVeriException("Puan 0 ila 10 arasinda olmalidir.");
        }

        String sql = "UPDATE oyunlar SET puan = ? WHERE id = ? AND kullanici_id = ?";

        try (Connection conn = baglan()) {
            kullaniciSutunuHazirla(conn);

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setDouble(1, yeniPuan);
                pstmt.setInt(2, id);
                pstmt.setInt(3, aktifKullaniciId);
                int etkilenenSatir = pstmt.executeUpdate();

                if (etkilenenSatir == 0) {
                    throw new GecersizVeriException("Puani guncellenecek oyun bulunamadi. ID: " + id);
                }

                LogYoneticisi.logYaz("Oyun puani guncellendi (" + aktifKullaniciAdi + "). ID: " + id + " -> " + yeniPuan);
            }

        } catch (SQLException e) {
            System.err.println("Veritabani puan guncelleme hatasi: " + e.getMessage());
            throw new GecersizVeriException("Veritabani puan guncelleme hatasi: " + e.getMessage());
        }
    }

    @Override
    public void oyunGuncelle(Oyun oyun) throws GecersizVeriException {
        if (aktifKullaniciId == null) {
            throw new GecersizVeriException("Oyun guncellemek icin once giris yapmalisiniz.");
        }
        if (oyun == null) {
            throw new GecersizVeriException("Oyun bilgisi bos olamaz.");
        }
        if (Double.isNaN(oyun.getPuan()) || Double.isInfinite(oyun.getPuan()) || oyun.getPuan() < 0 || oyun.getPuan() > 10) {
            throw new GecersizVeriException("Puan 0 ila 10 arasinda olmalidir.");
        }

        String sql = "UPDATE oyunlar SET platform = ?, puan = ?, ekstra_bilgi = ?, durum = ?, favori = ?, notlar = ? "
                + "WHERE id = ? AND kullanici_id = ?";

        try (Connection conn = baglan()) {
            kullaniciSutunuHazirla(conn);
            detaySutunlariniHazirla(conn);

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, oyun.getPlatform());
                pstmt.setDouble(2, oyun.getPuan());
                pstmt.setString(3, oyun.getEkstraBilgi());
                pstmt.setString(4, oyun.getDurum());
                pstmt.setBoolean(5, oyun.isFavori());
                pstmt.setString(6, oyun.getNotlar());
                pstmt.setInt(7, oyun.getId());
                pstmt.setInt(8, aktifKullaniciId);

                int etkilenen = pstmt.executeUpdate();
                if (etkilenen == 0) {
                    throw new GecersizVeriException("Guncellenecek oyun bulunamadi. ID: " + oyun.getId());
                }
                LogYoneticisi.logYaz("Oyun guncellendi (" + aktifKullaniciAdi + "): " + oyun.getAd());
            }

        } catch (SQLException e) {
            System.err.println("Veritabani oyun guncelleme hatasi: " + e.getMessage());
            throw new GecersizVeriException("Veritabani oyun guncelleme hatasi: " + e.getMessage());
        }
    }

    @Override
    public List<Oyun> tumOyunlariGetir() {
        List<Oyun> oyunListesi = new ArrayList<>();
        if (aktifKullaniciId == null) {
            return oyunListesi;
        }

        String sql = "SELECT * FROM oyunlar WHERE kullanici_id = ?";

        try (Connection conn = baglan()) {
            kullaniciSutunuHazirla(conn);
            gorselSutunuHazirla(conn);
            detaySutunlariniHazirla(conn);

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, aktifKullaniciId);

                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        int id = rs.getInt("id");
                        String ad = rs.getString("ad");
                        String platform = rs.getString("platform");
                        double puan = rs.getDouble("puan");
                        String tur = rs.getString("tur");
                        String ekstraBilgi = rs.getString("ekstra_bilgi");
                        String gorselUrl = rs.getString("gorsel_url");
                        String durum = rs.getString("durum");
                        boolean favori = rs.getBoolean("favori");
                        String notlar = rs.getString("notlar");

                        Oyun oyun = null;
                        if ("SINGLE".equalsIgnoreCase(tur)) {
                            oyun = new SinglePlayerOyun(id, ad, platform, puan, ekstraBilgi, gorselUrl);
                        } else if ("MULTI".equalsIgnoreCase(tur)) {
                            oyun = new MultiPlayerOyun(id, ad, platform, puan, ekstraBilgi, gorselUrl);
                        }
                        if (oyun != null) {
                            oyun.setDurum(durum);
                            oyun.setFavori(favori);
                            oyun.setNotlar(notlar);
                            oyunListesi.add(oyun);
                        }
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Veritabani listeleme hatasi: " + e.getMessage());
        }

        return oyunListesi;
    }
}