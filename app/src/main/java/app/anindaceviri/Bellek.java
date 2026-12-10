package app.anindaceviri;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Kalıcı çeviri belleği: internetten gelen çeviriler telefonda bir dosyada tutulur.
 * Aynı yazı ikinci kez çıkınca internete gidilmez; oyun oynandıkça hızlanır.
 * Dosya okunamaz ya da yazılamazsa bellek yalnızca o oturum için çalışır. Android sınıfı kullanmaz.
 */
final class Bellek {
    static final int AZAMI = 30000;
    private final File dosya;
    private final LinkedHashMap<String, String> harita = new LinkedHashMap<>();
    private final ArrayList<String[]> yazilacak = new ArrayList<>();

    Bellek(File dosya) {
        this.dosya = dosya;
        yukle();
    }

    int boy() {
        return harita.size();
    }

    String al(String kaynak) {
        return harita.get(kaynak);
    }

    void koy(String kaynak, String ceviri) {
        if (kaynak == null || ceviri == null || kaynak.isEmpty()) return;
        if (ceviri.equals(harita.put(kaynak, ceviri))) return;
        yazilacak.add(new String[]{kaynak, ceviri});
    }

    /** Bekleyen yeni çevirileri dosyaya ekler. */
    void yaz() {
        if (dosya == null || yazilacak.isEmpty()) return;
        try {
            if (harita.size() > AZAMI) {
                // En eski yarıyı at, dosyayı baştan yaz.
                Iterator<Map.Entry<String, String>> it = harita.entrySet().iterator();
                for (int i = harita.size() / 2; i > 0 && it.hasNext(); i--) {
                    it.next();
                    it.remove();
                }
                try (BufferedWriter w = yazici(false)) {
                    for (Map.Entry<String, String> e : harita.entrySet()) satirYaz(w, e.getKey(), e.getValue());
                }
            } else {
                try (BufferedWriter w = yazici(true)) {
                    for (String[] c : yazilacak) satirYaz(w, c[0], c[1]);
                }
            }
        } catch (Throwable ignored) {
            // Dosyaya yazılamadı: bellek bu oturum için yine de çalışır.
        }
        yazilacak.clear();
    }

    private BufferedWriter yazici(boolean ekle) throws Exception {
        return new BufferedWriter(new OutputStreamWriter(new FileOutputStream(dosya, ekle), StandardCharsets.UTF_8));
    }

    private static void satirYaz(BufferedWriter w, String k, String c) throws Exception {
        w.write(kacis(k));
        w.write('\t');
        w.write(kacis(c));
        w.write('\n');
    }

    private void yukle() {
        if (dosya == null || !dosya.isFile()) return;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(dosya), StandardCharsets.UTF_8))) {
            String satir;
            while ((satir = r.readLine()) != null) {
                int t = satir.indexOf('\t');
                if (t <= 0) continue;
                harita.put(coz(satir.substring(0, t)), coz(satir.substring(t + 1)));
            }
        } catch (Throwable ignored) {
            // Bozuk dosya: okunabilen kadarıyla devam.
        }
    }

    private static String kacis(String s) {
        if (s.indexOf('\\') < 0 && s.indexOf('\t') < 0 && s.indexOf('\n') < 0 && s.indexOf('\r') < 0) return s;
        StringBuilder b = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\') b.append("\\\\");
            else if (c == '\t') b.append("\\t");
            else if (c == '\n') b.append("\\n");
            else if (c == '\r') b.append(' ');
            else b.append(c);
        }
        return b.toString();
    }

    private static String coz(String s) {
        if (s.indexOf('\\') < 0) return s;
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char k = s.charAt(++i);
                b.append(k == 't' ? '\t' : k == 'n' ? '\n' : k);
            } else {
                b.append(c);
            }
        }
        return b.toString();
    }
}
