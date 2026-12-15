package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Harici kutuphane gerektirmeden JSON verilerini cozen hafif ozyinelemeli parser.
 */
public final class BasitJsonParser {

    private final String json;
    private int pos;

    private BasitJsonParser(String json) {
        this.json = json == null ? "" : json;
        this.pos = 0;
    }

    public static Object parse(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw new IllegalArgumentException("JSON metni bos olamaz.");
        }
        BasitJsonParser parser = new BasitJsonParser(json);
        Object sonuc = parser.degerOku();
        parser.boslukAtla();
        if (parser.pos < parser.json.length()) {
            throw new IllegalArgumentException("JSON sonunda beklenmeyen karakter: konum " + parser.pos);
        }
        return sonuc;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> asMap(Object obj) {
        if (obj instanceof Map) {
            return (Map<String, Object>) obj;
        }
        return Collections.emptyMap();
    }

    @SuppressWarnings("unchecked")
    public static List<Object> asList(Object obj) {
        if (obj instanceof List) {
            return (List<Object>) obj;
        }
        return Collections.emptyList();
    }

    public static String asString(Map<String, Object> map, String key) {
        if (map == null || key == null) {
            return null;
        }
        Object val = map.get(key);
        return val == null ? null : String.valueOf(val);
    }

    public static double asDouble(Map<String, Object> map, String key, double varsayilan) {
        if (map == null || key == null) {
            return varsayilan;
        }
        Object val = map.get(key);
        if (val instanceof Number) {
            return ((Number) val).doubleValue();
        }
        if (val instanceof String) {
            try {
                return Double.parseDouble(((String) val).trim());
            } catch (NumberFormatException ignored) {
                return varsayilan;
            }
        }
        return varsayilan;
    }

    public static int asInt(Map<String, Object> map, String key, int varsayilan) {
        if (map == null || key == null) {
            return varsayilan;
        }
        Object val = map.get(key);
        if (val instanceof Number) {
            return ((Number) val).intValue();
        }
        if (val instanceof String) {
            try {
                return Integer.parseInt(((String) val).trim());
            } catch (NumberFormatException ignored) {
                return varsayilan;
            }
        }
        return varsayilan;
    }

    private Object degerOku() {
        boslukAtla();
        if (pos >= json.length()) {
            throw new IllegalArgumentException("Beklenmeyen JSON sonu.");
        }
        char c = json.charAt(pos);
        switch (c) {
            case '{':
                return nesneOku();
            case '[':
                return diziOku();
            case '"':
                return metinOku();
            case 't':
            case 'f':
                return booleanOku();
            case 'n':
                nullOku();
                return null;
            default:
                if (c == '-' || (c >= '0' && c <= '9')) {
                    return sayiOku();
                }
                throw new IllegalArgumentException("Gecersiz JSON karakteri '" + c + "' konum " + pos);
        }
    }

    private Map<String, Object> nesneOku() {
        bekle('{');
        Map<String, Object> map = new LinkedHashMap<>();
        boslukAtla();
        if (mevcut('}')) {
            pos++;
            return map;
        }
        while (true) {
            boslukAtla();
            String anahtar = metinOku();
            boslukAtla();
            bekle(':');
            Object deger = degerOku();
            map.put(anahtar, deger);
            boslukAtla();
            if (mevcut(',')) {
                pos++;
            } else if (mevcut('}')) {
                pos++;
                break;
            } else {
                throw new IllegalArgumentException("Nesnede ',' veya '}' bekleniyordu, konum " + pos);
            }
        }
        return map;
    }

    private List<Object> diziOku() {
        bekle('[');
        List<Object> list = new ArrayList<>();
        boslukAtla();
        if (mevcut(']')) {
            pos++;
            return list;
        }
        while (true) {
            list.add(degerOku());
            boslukAtla();
            if (mevcut(',')) {
                pos++;
            } else if (mevcut(']')) {
                pos++;
                break;
            } else {
                throw new IllegalArgumentException("Dizide ',' veya ']' bekleniyordu, konum " + pos);
            }
        }
        return list;
    }

    private String metinOku() {
        bekle('"');
        StringBuilder sb = new StringBuilder();
        while (pos < json.length()) {
            char c = json.charAt(pos++);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\') {
                if (pos >= json.length()) {
                    throw new IllegalArgumentException("Metin icinde tamamlanmamis kacis dizisi.");
                }
                char esc = json.charAt(pos++);
                switch (esc) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'u':
                        if (pos + 4 > json.length()) {
                            throw new IllegalArgumentException("Gecersiz unicode kacis dizisi.");
                        }
                        String hex = json.substring(pos, pos + 4);
                        pos += 4;
                        sb.append((char) Integer.parseInt(hex, 16));
                        break;
                    default:
                        throw new IllegalArgumentException("Gecersiz kacis karakteri: \\" + esc);
                }
            } else {
                sb.append(c);
            }
        }
        throw new IllegalArgumentException("Kapanmamis JSON metni.");
    }

    private Double sayiOku() {
        int baslangic = pos;
        if (mevcut('-')) {
            pos++;
        }
        while (pos < json.length() && Character.isDigit(json.charAt(pos))) {
            pos++;
        }
        if (mevcut('.')) {
            pos++;
            while (pos < json.length() && Character.isDigit(json.charAt(pos))) {
                pos++;
            }
        }
        if (mevcut('e') || mevcut('E')) {
            pos++;
            if (mevcut('+') || mevcut('-')) {
                pos++;
            }
            while (pos < json.length() && Character.isDigit(json.charAt(pos))) {
                pos++;
            }
        }
        String sayiMetni = json.substring(baslangic, pos);
        try {
            return Double.valueOf(sayiMetni);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Gecersiz sayi: " + sayiMetni);
        }
    }

    private Boolean booleanOku() {
        if (json.startsWith("true", pos)) {
            pos += 4;
            return Boolean.TRUE;
        }
        if (json.startsWith("false", pos)) {
            pos += 5;
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException("Gecersiz boolean degeri, konum " + pos);
    }

    private void nullOku() {
        if (json.startsWith("null", pos)) {
            pos += 4;
            return;
        }
        throw new IllegalArgumentException("Gecersiz null degeri, konum " + pos);
    }

    private void boslukAtla() {
        while (pos < json.length()) {
            char c = json.charAt(pos);
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                pos++;
            } else {
                break;
            }
        }
    }

    private boolean mevcut(char c) {
        return pos < json.length() && json.charAt(pos) == c;
    }

    private void bekle(char c) {
        if (!mevcut(c)) {
            throw new IllegalArgumentException("'" + c + "' bekleniyordu, konum " + pos);
        }
        pos++;
    }
}
