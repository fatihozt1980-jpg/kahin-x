package app.anindaceviri;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Çeviri servisinin yanıtını okumak için küçük bir JSON çözücü. Android sınıfı kullanmaz,
 * böylece telefonsuz denenebilir. Diziler ArrayList, nesneler HashMap, sayılar Double olur.
 * Dizilerdeki boş öğeler (",,") null sayılır.
 */
final class Json {
    private final String s;
    private int i;

    private Json(String s) {
        this.s = s;
    }

    static Object coz(String metin) throws Exception {
        if (metin == null) throw new Exception("boş yanıt");
        Json j = new Json(metin);
        j.bosluk();
        Object o = j.deger(0);
        return o;
    }

    private void bosluk() {
        while (i < s.length() && s.charAt(i) <= ' ') i++;
    }

    private Exception bozuk() {
        return new Exception("yanıt çözülemedi (" + i + ". harf)");
    }

    private Object deger(int derinlik) throws Exception {
        if (i >= s.length() || derinlik > 60) throw bozuk();
        char c = s.charAt(i);
        if (c == '[') {
            i++;
            ArrayList<Object> l = new ArrayList<>();
            while (true) {
                bosluk();
                if (i >= s.length()) throw bozuk();
                char d = s.charAt(i);
                if (d == ']') {
                    i++;
                    return l;
                }
                if (d == ',') {
                    // Boş öğe.
                    l.add(null);
                    i++;
                    continue;
                }
                l.add(deger(derinlik + 1));
                bosluk();
                if (i >= s.length()) throw bozuk();
                d = s.charAt(i);
                if (d == ',') {
                    i++;
                } else if (d != ']') {
                    throw bozuk();
                }
            }
        }
        if (c == '{') {
            i++;
            HashMap<String, Object> m = new HashMap<>();
            while (true) {
                bosluk();
                if (i >= s.length()) throw bozuk();
                char d = s.charAt(i);
                if (d == '}') {
                    i++;
                    return m;
                }
                if (d == ',') {
                    i++;
                    continue;
                }
                if (d != '"') throw bozuk();
                String ad = dizgi();
                bosluk();
                if (i >= s.length() || s.charAt(i) != ':') throw bozuk();
                i++;
                bosluk();
                m.put(ad, deger(derinlik + 1));
            }
        }
        if (c == '"') return dizgi();
        if (s.startsWith("null", i)) {
            i += 4;
            return null;
        }
        if (s.startsWith("true", i)) {
            i += 4;
            return Boolean.TRUE;
        }
        if (s.startsWith("false", i)) {
            i += 5;
            return Boolean.FALSE;
        }
        int bas = i;
        while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
        if (i == bas) throw bozuk();
        try {
            return Double.valueOf(s.substring(bas, i));
        } catch (NumberFormatException e) {
            throw bozuk();
        }
    }

    private String dizgi() throws Exception {
        i++; // açılış tırnağı
        StringBuilder b = new StringBuilder();
        while (i < s.length()) {
            char c = s.charAt(i++);
            if (c == '"') return b.toString();
            if (c != '\\') {
                b.append(c);
                continue;
            }
            if (i >= s.length()) throw bozuk();
            char k = s.charAt(i++);
            switch (k) {
                case 'n': b.append('\n'); break;
                case 't': b.append('\t'); break;
                case 'r': b.append('\r'); break;
                case 'b': b.append('\b'); break;
                case 'f': b.append('\f'); break;
                case 'u':
                    if (i + 4 > s.length()) throw bozuk();
                    try {
                        b.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                    } catch (NumberFormatException e) {
                        throw bozuk();
                    }
                    i += 4;
                    break;
                default: b.append(k);
            }
        }
        throw bozuk();
    }
}
