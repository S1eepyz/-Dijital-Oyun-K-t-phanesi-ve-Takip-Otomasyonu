# Dijital Oyun Kütüphanesi ve Takip Otomasyonu

**Nesne Tabanlı Programlama (OOP)** dersi proje ödevi kapsamında geliştirilmiş; **Java Swing**, **MySQL (JDBC)** ve **RAWG Video Games Database API** entegrasyonuna sahip modern koyu temalı masaüstü oyun kütüphanesi uygulamasıdır.

Harici bir UI veya JSON kütüphanesi gerektirmez; yalnızca standart Java (JDK 17+ / JDK 25) ve `lib/` klasöründeki MySQL JDBC sürücüsü ile doğrudan derlenip çalıştırılabilir.

---

## Özellikler

- **Modern Koyu Tema (Slate Dark) Arayüz:** Özel çizimli yuvarlak kartlar, butonlar, odak vurgulu metin alanları, ince kaydırma çubukları ve çoklu çözünürlüklü Windows görev çubuğu ikonu.
- **RAWG API Entegrasyonu ve Kapak Fotoğrafları:**
  - Oyun adını yazarak RAWG veritabanında canlı arama yapma.
  - Oyun kapak görsellerini arka planda asenkron indirip önbelleğe alma (çevrimdışı durumda otomatik yer tutucu kapak üretimi).
  - RAWG'dan seçilen oyunlar için kullanıcının **kendi puanını (0–10)**, **hikaye süresini / oyuncu kapasitesini**, **platformunu** ve **türünü** girerek ekleme (RAWG puanı yalnızca referans olarak gösterilir).
  - Kütüphanede zaten bulunan bir oyunun RAWG'dan tekrar eklenmesini engelleyen mükerrer kayıt kontrolü.
- **Kartlar ve Tablo Görünümü:** Kapak fotoğraflı responsive **Kartlar** görünümü ve küçük kapak sütunlu **Tablo** görünümü arasında tek tıkla geçiş.
- **Oynama Durumu, Favoriler ve Detay Penceresi:**
  - Her oyun için durum takibi: `Oynanıyor`, `Tamamlandı`, `İstek Listesi`, `Bırakıldı`.
  - Favori işaretleme (`FAV` rozeti) ve **Favoriler** filtresi.
  - Herhangi bir oyunun üzerine **çift tıklayarak** açılan detay penceresinde puan, durum, favori, platform, süre/kapasite ve çok satırlı **kişisel notlar** düzenleme.
- **Anlık Arama, Filtreleme ve Sıralama:** Oyun adı/platform/not araması, tür/durum/favori filtreleri ve sıralama (`Yeni → Eski`, `Puan Yüksek`, `Puan Düşük`, `İsim A–Z`).
- **Gelişmiş İstatistikler:**
  - Üst KPI kartları: **Toplam Oyun**, **Ortalama Puan**, **Single Player**, **Multi Player**, **En Çok Oynanan Tür**.
  - **İstatistikler** penceresinde Java2D ile çizilen **Oynama Durumu**, **Puan** ve **Platform Dağılımı** grafikleri ile **Toplam Hikaye Süresi** hesabı.
- **Çift Veri Kaynağı Desteği:** Kurulum gerektirmeyen **Mock Veri (Bellek İçi)** modu ve kalıcı **MySQL Veritabanı** modu.

---

## Nesne Tabanlı Programlama (OOP) Mimarisi

- **Soyutlama ve Kalıtım:** `model.Oyun` soyut sınıfından türeyen `SinglePlayerOyun` ve `MultiPlayerOyun` alt sınıfları.
- **Polimorfizm:** `getTur()`, `getEkstraBilgi()`, `getHamEkstraDeger()` metotlarının alt sınıflarda özelleştirilmesi.
- **Arayüzler ve Adaptör Deseni:** `service.IOyunYonetimi` ve `gui.IOyunServisi` arayüzleri; `VeritabaniServisAdaptoru` (MySQL) ve `MockVeriYoneticisi` (bellek içi) implementasyonları.
- **Özel İstisna Yönetimi ve Loglama:** `exception.GecersizVeriException` ile veri doğrulama ve `util.LogYoneticisi` ile işlem kayıtları.

---

## Hızlı Başlangıç (Kurulum ve Çalıştırma)

### Gereksinimler
- **Java JDK 17 veya üzeri** *(JDK 25 ile test edilmiştir)*
- *(İsteğe bağlı)* MySQL Server (Mock modu ile MySQL kurmadan doğrudan test edebilirsiniz)

### 1. Uygulamayı Çalıştırma

#### Yöntem A — VS Code ile (Önerilen)
1. Projeyi VS Code ile açın.
2. **`F5`** tuşuna basın (veya **Run and Debug** sekmesinden **`Oyun Kütüphanesi (GUI)`** profilini seçip çalıştırın).

#### Yöntem B — Terminal (PowerShell) ile
Proje kök klasöründe şu komutları çalıştırın:
```powershell
New-Item -ItemType Directory -Force -Path "Java_Proje\bin" | Out-Null
$files = Get-ChildItem -Path "Java_Proje\src" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -cp "Java_Proje\lib\*" -d "Java_Proje\bin" $files
java -cp "Java_Proje\bin;Java_Proje\lib\*" gui.SwingUygulamasi
```

### 2. Demo Giriş Bilgileri (Mock Modu)
Uygulama varsayılan olarak **Mock Veri (Bellek İçi)** modunda açılır; veritabanı kurmadan tüm özellikleri anında test edebilirsiniz:
- **Kullanıcı Adı:** `admin` — **Şifre:** `1234` *(Giriş ekranındaki **"Demo Hesabı Doldur"** butonunu kullanabilirsiniz)*
- Alternatif hesap: `oyuncu` / `1234` veya **Kayıt Ol** sekmesinden yeni kullanıcı oluşturabilirsiniz.

---

## RAWG API Anahtarı Kurulumu

Güvenlik amacıyla kişisel RAWG API anahtarı (`rawg.properties`) GitHub deposuna yüklenmemiştir (`.gitignore` içinde yer alır).

> **Not:** API anahtarı girmeden de uygulamanın tüm özellikleri (manuel oyun ekleme, düzenleme, puan/durum/favori/not yönetimi, filtreleme, sıralama ve istatistikler) eksiksiz çalışır. RAWG üzerinden canlı oyun arayıp kapak fotoğrafı çekmek için aşağıdaki adımlarla ücretsiz anahtarınızı ekleyebilirsiniz.

### Ücretsiz API Anahtarı Alma
1. [https://rawg.io/apidocs](https://rawg.io/apidocs) adresine gidin ve ücretsiz bir hesap oluşturun.
2. Hesap sayfanızdan **Get API Key** seçeneğiyle kişisel API anahtarınızı kopyalayın.

### API Anahtarını Uygulamaya Tanımlama (3 Yöntem)

1. **Uygulama İçinden (En Kolay):**
   - Uygulamaya giriş yaptıktan sonra sağ üstteki **`RAWG API Ayarla`** butonuna tıklayın.
   - Kopyaladığınız API anahtarını yapıştırıp **Kaydet**'e basın.
   - Anahtar yerel olarak `Java_Proje/rawg.properties` dosyasına kaydedilir ve buton **`RAWG API (Hazır)`** olarak güncellenir.
2. **Dosya Oluşturarak:**
   - `Java_Proje/rawg.properties` dosyasını oluşturup içine şu satırı ekleyin:
     ```properties
     rawg.api.key=BURAYA_RAWG_API_ANAHTARINIZ
     ```
3. **Ortam Değişkeni ile:**
   - Sistem ortam değişkeni olarak `RAWG_API_KEY` tanımlayabilirsiniz.

---

## MySQL Veritabanı Kurulumu (İsteğe Bağlı)

Verileri kalıcı olarak MySQL'de saklamak isterseniz:
1. MySQL üzerinde `oyun_kutuphanesi` veritabanını ve temel tabloları oluşturun:
   ```sql
   CREATE DATABASE IF NOT EXISTS oyun_kutuphanesi;
   USE oyun_kutuphanesi;

   CREATE TABLE IF NOT EXISTS kullanicilar (
       id INT AUTO_INCREMENT PRIMARY KEY,
       kullanici_adi VARCHAR(100) NOT NULL UNIQUE,
       sifre VARCHAR(100) NOT NULL
   );

   CREATE TABLE IF NOT EXISTS oyunlar (
       id INT AUTO_INCREMENT PRIMARY KEY,
       ad VARCHAR(255) NOT NULL,
       platform VARCHAR(150) NOT NULL,
       puan DOUBLE NOT NULL,
       tur VARCHAR(20) NOT NULL,
       ekstra_bilgi VARCHAR(255),
       kullanici_id INT NULL,
       gorsel_url VARCHAR(500) NULL,
       durum VARCHAR(40) NULL,
       favori TINYINT(1) DEFAULT 0,
       notlar TEXT NULL
   );
   ```
   *(Not: `kullanici_id`, `gorsel_url`, `durum`, `favori` ve `notlar` sütunları tabloda eksikse uygulama ilk bağlantıda otomatik olarak ekler.)*
2. Gerekirse `Java_Proje/src/service/VeritabaniYoneticisi.java` dosyasındaki `URL`, `KULLANICI` ve `SIFRE` bilgilerini kendi MySQL ayarlarınıza göre güncelleyin.
3. Giriş ekranında veri kaynağını **MySQL Veritabanı** olarak seçin.

---

## Proje Klasör Yapısı

```text
Java_Proje/
├── README.md
├── .gitignore
├── .vscode/                        # VS Code derleme ve çalıştırma (F5) ayarları
└── Java_Proje/
    ├── lib/
    │   └── mysql-connector-j-26.10.0.jar
    └── src/
        ├── exception/
        │   └── GecersizVeriException.java
        ├── model/
        │   ├── Oyun.java
        │   ├── SinglePlayerOyun.java
        │   └── MultiPlayerOyun.java
        ├── service/
        │   ├── IOyunYonetimi.java
        │   ├── VeritabaniYoneticisi.java
        │   ├── BasitJsonParser.java
        │   ├── RawgApiServisi.java
        │   ├── RawgAyarlari.java
        │   └── RawgOyunBilgisi.java
        ├── gui/
        │   ├── SwingUygulamasi.java        # Masaüstü arayüzü başlangıç noktası
        │   ├── GirisEkrani.java
        │   ├── AnaPencere.java
        │   ├── OyunDetayDiyalogu.java
        │   ├── IstatistikDiyalogu.java
        │   ├── RawgAramaDiyalogu.java
        │   ├── GorselYukleyici.java
        │   ├── ModernTema.java
        │   ├── ModernBilesenler.java
        │   ├── IOyunServisi.java
        │   ├── MockVeriYoneticisi.java
        │   └── VeritabaniServisAdaptoru.java
        ├── util/
        │   └── LogYoneticisi.java
        └── lab/
            └── lab.java                    # Konsol arayüzü
```
