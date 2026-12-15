package service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * RAWG Video Games Database REST API uzerinden oyun arama ve bilgi cekme servisi.
 */
public class RawgApiServisi {

    private static final String API_BASE = "https://api.rawg.io/api/games";
    private static final HttpClient HTTP = HttpClient.newBuilder()
        .version(HttpClient.Version.HTTP_1_1)
        .connectTimeout(Duration.ofSeconds(10))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build();

    public List<RawgOyunBilgisi> oyunAra(String sorgu) throws IOException, InterruptedException {
        String apiKey = RawgAyarlari.getApiKey();
        if (apiKey.isEmpty()) {
            throw new IllegalStateException(
                "RAWG API anahtarı tanımlı değil. Lütfen 'RAWG API' butonundan anahtarınızı girin."
            );
        }

        String temizSorgu = sorgu == null ? "" : sorgu.trim();
        if (temizSorgu.isEmpty()) {
            throw new IllegalArgumentException("Aramak için bir oyun adı yazın.");
        }

        String url = API_BASE
            + "?key=" + URLEncoder.encode(apiKey, StandardCharsets.UTF_8)
            + "&search=" + URLEncoder.encode(temizSorgu, StandardCharsets.UTF_8)
            + "&page_size=10";

        HttpRequest istek = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(Duration.ofSeconds(12))
            .header("User-Agent", "OyunKutuphanesi/1.0")
            .header("Accept", "application/json")
            .GET()
            .build();

        HttpResponse<String> yanit = null;
        IOException sonHata = null;
        for (int deneme = 1; deneme <= 2; deneme++) {
            try {
                yanit = HTTP.send(istek, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                sonHata = null;
                break;
            } catch (IOException ex) {
                sonHata = ex;
                if (deneme < 2) {
                    Thread.sleep(300);
                }
            }
        }
        if (sonHata != null || yanit == null) {
            String msg = sonHata == null ? "" : String.valueOf(sonHata.getMessage()).toLowerCase(Locale.ROOT);
            if (msg.contains("handshake") || msg.contains("connection reset") || (sonHata instanceof javax.net.ssl.SSLHandshakeException)) {
                throw new IOException(
                    "RAWG sunucusuyla bağlantı ağ tarafından sıfırlandı (SSL/TLS Reset). "
                    + "Mevcut ağ, güvenlik duvarı veya Güvenli İnternet api.rawg.io erişimini engelliyor olabilir."
                );
            }
            throw new IOException("RAWG sunucusuna bağlanılamadı: " + (sonHata != null ? sonHata.getMessage() : "Bilinmeyen hata"));
        }
        int durum = yanit.statusCode();
        if (durum == 401 || durum == 403) {
            throw new IOException("RAWG API anahtarı geçersiz veya yetkisiz (HTTP " + durum + ").");
        }
        if (durum < 200 || durum >= 300) {
            throw new IOException("RAWG API isteği başarısız oldu (HTTP " + durum + ").");
        }

        return jsonSonuclariniCoz(yanit.body());
    }

    public static List<RawgOyunBilgisi> jsonSonuclariniCoz(String json) {
        Map<String, Object> kok = BasitJsonParser.asMap(BasitJsonParser.parse(json));
        List<Object> sonuclar = BasitJsonParser.asList(kok.get("results"));
        List<RawgOyunBilgisi> liste = new ArrayList<>();

        for (Object oge : sonuclar) {
            Map<String, Object> oyunMap = BasitJsonParser.asMap(oge);
            int rawgId = BasitJsonParser.asInt(oyunMap, "id", 0);
            String ad = BasitJsonParser.asString(oyunMap, "name");
            if (ad == null || ad.trim().isEmpty()) {
                continue;
            }
            String cikis = BasitJsonParser.asString(oyunMap, "released");
            String gorselUrl = BasitJsonParser.asString(oyunMap, "background_image");
            int playtime = Math.max(0, BasitJsonParser.asInt(oyunMap, "playtime", 0));

            double rating5 = BasitJsonParser.asDouble(oyunMap, "rating", 0.0);
            double puan10;
            if (rating5 > 0) {
                puan10 = Math.round(rating5 * 20.0) / 10.0;
            } else {
                double metacritic = BasitJsonParser.asDouble(oyunMap, "metacritic", 0.0);
                puan10 = metacritic > 0 ? Math.round(metacritic) / 10.0 : 0.0;
            }
            puan10 = Math.max(0.0, Math.min(10.0, puan10));

            String platformlar = platformlariCoz(oyunMap);
            String turler = turleriCoz(oyunMap);
            boolean multiOnerisi = multiPlayerMi(oyunMap);

            liste.add(new RawgOyunBilgisi(
                rawgId,
                ad.trim(),
                cikis,
                gorselUrl,
                platformlar,
                turler,
                puan10,
                playtime,
                multiOnerisi
            ));
        }
        return liste;
    }

    private static String platformlariCoz(Map<String, Object> oyunMap) {
        List<Object> platformListesi = BasitJsonParser.asList(oyunMap.get("platforms"));
        List<String> adlar = new ArrayList<>();
        for (Object pObj : platformListesi) {
            Map<String, Object> sarmal = BasitJsonParser.asMap(pObj);
            Map<String, Object> detay = BasitJsonParser.asMap(sarmal.get("platform"));
            String pAdi = BasitJsonParser.asString(detay, "name");
            if (pAdi != null && !pAdi.trim().isEmpty()) {
                adlar.add(pAdi.trim());
                if (adlar.size() >= 3) {
                    break;
                }
            }
        }
        return adlar.isEmpty() ? "PC" : String.join(", ", adlar);
    }

    private static String turleriCoz(Map<String, Object> oyunMap) {
        List<Object> genreListesi = BasitJsonParser.asList(oyunMap.get("genres"));
        List<String> adlar = new ArrayList<>();
        for (Object gObj : genreListesi) {
            Map<String, Object> gMap = BasitJsonParser.asMap(gObj);
            String gAdi = BasitJsonParser.asString(gMap, "name");
            if (gAdi != null && !gAdi.trim().isEmpty()) {
                adlar.add(gAdi.trim());
                if (adlar.size() >= 3) {
                    break;
                }
            }
        }
        return adlar.isEmpty() ? "Oyun" : String.join(", ", adlar);
    }

    private static boolean multiPlayerMi(Map<String, Object> oyunMap) {
        List<Object> etiketler = BasitJsonParser.asList(oyunMap.get("tags"));
        boolean multiVar = false;
        boolean singleVar = false;
        for (Object tObj : etiketler) {
            Map<String, Object> tMap = BasitJsonParser.asMap(tObj);
            String slug = BasitJsonParser.asString(tMap, "slug");
            String name = BasitJsonParser.asString(tMap, "name");
            String birlesik = ((slug == null ? "" : slug) + " " + (name == null ? "" : name)).toLowerCase(Locale.ROOT);
            if (birlesik.contains("multiplayer") || birlesik.contains("co-op") || birlesik.contains("pvp") || birlesik.contains("mmorpg")) {
                multiVar = true;
            }
            if (birlesik.contains("singleplayer") || birlesik.contains("single-player")) {
                singleVar = true;
            }
        }
        return multiVar && !singleVar;
    }
}
