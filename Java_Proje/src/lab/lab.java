package lab;

import java.util.List;
import java.util.Scanner;
import exception.GecersizVeriException;
import model.MultiPlayerOyun;
import model.Oyun;
import model.SinglePlayerOyun;
import service.VeritabaniYoneticisi;

public class lab {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        VeritabaniYoneticisi db = new VeritabaniYoneticisi();

        String aktifKullanici = null;

        while (aktifKullanici == null) {
            System.out.println("\n--- GIRIS / KAYIT ---");
            System.out.println("1 - Giris Yap");
            System.out.println("2 - Kayit Ol");
            System.out.println("0 - Cikis");
            System.out.print("Secim: ");

            String girisSecim = scanner.nextLine().trim();

            if ("1".equals(girisSecim)) {
                System.out.print("Kullanici Adi: ");
                String kullaniciAdi = scanner.nextLine().trim();

                System.out.print("Sifre: ");
                String sifre = scanner.nextLine().trim();

                if (db.kullaniciGiris(kullaniciAdi, sifre)) {
                    aktifKullanici = kullaniciAdi;
                    System.out.println("Giris basarili! Hos geldin, " + aktifKullanici);
                } else {
                    System.out.println("Giris basarisiz! Kullanici adi veya sifre hatali.");
                }
            } else if ("2".equals(girisSecim)) {
                System.out.print("Yeni Kullanici Adi: ");
                String yeniKullanici = scanner.nextLine().trim();

                System.out.print("Yeni Sifre: ");
                String yeniSifre = scanner.nextLine().trim();

                if (yeniKullanici.isEmpty() || yeniSifre.isEmpty()) {
                    System.out.println("Kullanici adi ve sifre bos olamaz.");
                } else if (db.kullaniciKayit(yeniKullanici, yeniSifre)) {
                    System.out.println("Kayit basarili! Simdi giris yapabilirsin.");
                }
            } else if ("0".equals(girisSecim)) {
                System.out.println("Cikis yapiliyor.");
                scanner.close();
                return;
            } else {
                System.out.println("Gecersiz secim.");
            }
        }

        while (true) {
            System.out.println("\n--- OYUN KUTUPHANESI ---");
            System.out.println("1 - Oyun Ekle");
            System.out.println("2 - Oyunlari Listele");
            System.out.println("3 - ID ile Oyun Sil");
            System.out.println("0 - Cikis");
            System.out.print("Secim: ");

            String secim = scanner.nextLine().trim();

            switch (secim) {
                case "1":
                    try {
                        System.out.print("Oyun Adi: ");
                        String ad = scanner.nextLine().trim();

                        System.out.print("Platform: ");
                        String platform = scanner.nextLine().trim();

                        System.out.print("Puan (0-10): ");
                        double puan = Double.parseDouble(scanner.nextLine().trim());

                        System.out.print("Tur (1: Single Player, 2: Multi Player): ");
                        String turSecim = scanner.nextLine().trim();

                        Oyun yeniOyun;
                        if ("1".equals(turSecim)) {
                            System.out.print("Hikaye Suresi: ");
                            String sure = scanner.nextLine().trim();
                            yeniOyun = new SinglePlayerOyun(0, ad, platform, puan, sure);
                        } else if ("2".equals(turSecim)) {
                            System.out.print("Oyuncu Kapasitesi: ");
                            String kapasite = scanner.nextLine().trim();
                            yeniOyun = new MultiPlayerOyun(0, ad, platform, puan, kapasite);
                        } else {
                            System.out.println("Gecersiz tur secimi.");
                            break;
                        }

                        db.oyunEkle(yeniOyun);
                        System.out.println("Oyun eklendi.");
                    } catch (NumberFormatException e) {
                        System.out.println("Gecersiz sayisal deger girdin.");
                    } catch (GecersizVeriException e) {
                        System.out.println("Hata: " + e.getMessage());
                    }
                    break;

                case "2":
                    List<Oyun> oyunlar = db.tumOyunlariGetir();
                    if (oyunlar.isEmpty()) {
                        System.out.println("Kayitli oyun yok.");
                    } else {
                        for (Oyun o : oyunlar) {
                            System.out.println(o);
                        }
                    }
                    break;

                case "3":
                    try {
                        System.out.print("Silinecek Oyun ID: ");
                        int id = Integer.parseInt(scanner.nextLine().trim());
                        db.oyunSil(id);
                        System.out.println("Silme islemi tamamlandi.");
                    } catch (NumberFormatException e) {
                        System.out.println("ID sayisal olmalidir.");
                    } catch (GecersizVeriException e) {
                        System.out.println("Hata: " + e.getMessage());
                    }
                    break;

                case "0":
                    System.out.println("Cikis yapiliyor.");
                    scanner.close();
                    return;

                default:
                    System.out.println("Gecersiz secim.");
                    break;
            }
        }
    }
}