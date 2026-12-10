package app.anindaceviri;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/**
 * Google Çeviri'nin anahtarsız, ücretsiz kapısı: adresi kurar ve yanıtı ayıklar.
 * Birden çok yazı tek istekte, satır satır gönderilir. Android sınıfı kullanmaz.
 *
 * Bu kapı resmî bir hizmet değil: Google isteği reddedebilir (429) ya da biçimi değiştirebilir.
 * Öyle olursa Cevirici telefonun içindeki çeviriye döner.
 */
final class GoogleCeviri {
    private static final String ADRES = "https://translate.googleapis.com/translate_a/single";

    private GoogleCeviri() {}

    /** Bir yazının adreste kaplayacağı yer (harf sayısı). */
    static int kodluBoy(String metin) {
        try {
            return URLEncoder.encode(metin, "UTF-8").length();
        } catch (Exception e) {
            return metin.length() * 3;
        }
    }

    static String adres(String kaynakDil, List<String> metinler) throws Exception {
        StringBuilder q = new StringBuilder();
        for (int i = 0; i < metinler.size(); i++) {
            if (i > 0) q.append('\n');
            q.append(metinler.get(i));
        }
        return ADRES + "?client=gtx&sl=" + kaynakDil + "&tl=tr&dt=t&ie=UTF-8&oe=UTF-8&q="
                + URLEncoder.encode(q.toString(), "UTF-8");
    }

    /**
     * Yanıttan çevirileri çıkarır; dönen liste gönderilen yazılarla aynı sırada ve aynı sayıdadır.
     * Satırlar birbirine karışmışsa hata verir (o zaman yazılar tek tek gönderilir).
     */
    static List<String> ayikla(String yanit, int adet) throws Exception {
        Object kok = Json.coz(yanit);
        if (!(kok instanceof List) || ((List<?>) kok).isEmpty() || !(((List<?>) kok).get(0) instanceof List)) {
            throw new Exception("beklenmeyen yanıt");
        }
        List<?> parcalar = (List<?>) ((List<?>) kok).get(0);
        ArrayList<String> tr = new ArrayList<>(), kaynak = new ArrayList<>();
        StringBuilder tum = new StringBuilder();
        for (Object o : parcalar) {
            if (!(o instanceof List)) continue;
            List<?> p = (List<?>) o;
            if (p.isEmpty() || !(p.get(0) instanceof String)) continue;
            String t = (String) p.get(0);
            tr.add(t);
            kaynak.add(p.size() > 1 && p.get(1) instanceof String ? (String) p.get(1) : "");
            tum.append(t);
        }
        if (tr.isEmpty()) throw new Exception("yanıtta çeviri yok");

        ArrayList<String> sonuc = new ArrayList<>();
        if (adet == 1) {
            sonuc.add(Metin.duzelt(tum.toString()));
            return sonuc;
        }

        // 1) Çeviri de aynı sayıda satıra bölünmüşse iş bitti.
        String[] satirlar = tum.toString().split("\n", -1);
        int dolu = 0;
        for (String s : satirlar) {
            if (!s.trim().isEmpty()) dolu++;
        }
        if (dolu == adet) {
            for (String s : satirlar) {
                if (!s.trim().isEmpty()) sonuc.add(Metin.duzelt(s));
            }
            return sonuc;
        }

        // 2) Değilse özgün yazının satır sonlarına göre hizala.
        StringBuilder[] b = new StringBuilder[adet];
        for (int i = 0; i < adet; i++) b[i] = new StringBuilder();
        int sira = 0;
        for (int i = 0; i < tr.size(); i++) {
            String t = tr.get(i), k = kaynak.get(i);
            int ks = say(k), ts = say(t);
            if (ks == 0) {
                if (sira >= adet) throw new Exception("satırlar karıştı");
                b[sira].append(t.replace('\n', ' '));
            } else if (ks == ts) {
                String[] alt = t.split("\n", -1);
                for (int j = 0; j < alt.length; j++) {
                    if (j > 0) sira++;
                    if (alt[j].isEmpty()) continue;
                    if (sira >= adet) throw new Exception("satırlar karıştı");
                    b[sira].append(alt[j]);
                }
            } else if (ks == 1 && k.trim().indexOf('\n') < 0) {
                // Satır sonu özgün yazının ucunda: bu parça o satırı bitiriyor.
                if (sira >= adet) throw new Exception("satırlar karıştı");
                b[sira].append(t.replace('\n', ' '));
                sira++;
            } else {
                throw new Exception("satırlar karıştı");
            }
        }
        for (StringBuilder x : b) {
            String s = Metin.duzelt(x.toString());
            if (s.isEmpty()) throw new Exception("satırlar karıştı");
            sonuc.add(s);
        }
        return sonuc;
    }

    private static int say(String s) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '\n') n++;
        }
        return n;
    }
}
