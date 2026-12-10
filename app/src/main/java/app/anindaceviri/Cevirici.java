package app.anindaceviri;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Çeviri sırası: oyun sözlüğü -> kalıcı bellek -> internet çevirisi -> telefonun içindeki çeviri.
 *
 * İnternet çevirisi daha kalitelidir ama reddedilebilir ya da internet olmayabilir. O zaman bir süre
 * denenmez (her hatada süre uzar), yazılar telefonun içinde çevrilir; internet geri gelince aynı
 * yazılar yeniden, bu kez iyi çeviriyle gelir. Android sınıfı kullanmaz; tek iş parçacığından çağrılır.
 */
class Cevirici {
    /** İnternetten bir adresi getirir; 200 dışındaki yanıtlarda hata verir. */
    interface Ag {
        String al(String adres) throws Exception;
    }

    /** Telefonun içindeki çeviri. */
    interface Yerel {
        String cevir(String metin) throws Exception;
    }

    /** Tek istekte gönderilecek yazıların adreste kaplayacağı en fazla yer. */
    static final int ISTEK_BOY = 1500;
    /** Tek bir yazı bundan uzunsa internete gönderilmez. */
    static final int AZAMI_BOY = 6000;
    static final long ARA = 250;
    /** Toplu istek bozulursa tek tek gönderilecek en fazla yazı. */
    static final int TEK_TEK = 5;
    static final int DAKIKADA = 40;
    private static final long GECICI_OMUR = 90_000;
    private static final Locale TR = new Locale("tr");

    private final String dil;
    private final File dosya;
    private final Ag ag;
    private final Yerel yerel;
    private final boolean cevrimici;
    private final boolean ingilizce;

    private Bellek bellek;
    /** Telefonun içinde yapılan çeviriler (hazır yazı -> {çeviri, zaman}); internet dönünce yenilenir. */
    private final HashMap<String, Object[]> gecici = new HashMap<>();
    /** Son çevirisi telefonun içinden gelen özgün yazılar. */
    private final HashSet<String> geciciKaynak = new HashSet<>();
    private final ArrayDeque<Long> istekler = new ArrayDeque<>();
    private long sonIstek, kapaliKadar;
    private int hataDizisi;

    // --- ana ekranda göstermek için ---
    volatile int agSayisi, yerelSayisi, sozlukSayisi, bellekSayisi;
    volatile String sonHata;
    volatile boolean agCalisiyor;

    Cevirici(String dil, File dosya, Ag ag, Yerel yerel, boolean cevrimici) {
        this.dil = dil;
        this.dosya = dosya;
        this.ag = ag;
        this.yerel = yerel;
        this.cevrimici = cevrimici && ag != null;
        this.ingilizce = "en".equals(dil);
    }

    long simdi() {
        return System.currentTimeMillis();
    }

    void uyu(long ms) throws InterruptedException {
        Thread.sleep(ms);
    }

    /** Bu yazının çevirisi kalıcı mı? Telefonun içinden gelen çeviri, internet dönünce yenilenmek üzere geçicidir. */
    boolean kalici(String metin) {
        return !geciciKaynak.contains(metin);
    }

    /** Yazının çeviriye hazırlanmış hâli ve çevirinin nasıl yazılacağı. */
    static final class Bicim {
        final String hazir;
        final boolean buyuk;

        private Bicim(String hazir, boolean buyuk) {
            this.hazir = hazir;
            this.buyuk = buyuk;
        }

        /**
         * TAMAMI BÜYÜK HARFLİ yazıyı çeviriden önce cümle düzenine getirir: çeviri motorları büyük
         * harfli yazıyı kısaltma ya da özel ad sanıp kötü çevirir. Çeviri sonra yeniden büyütülür.
         */
        static Bicim coz(String metin, boolean ingilizce) {
            int buyuk = 0, kucuk = 0;
            for (int i = 0; i < metin.length(); i++) {
                char c = metin.charAt(i);
                if (Character.isUpperCase(c)) buyuk++;
                else if (Character.isLowerCase(c)) kucuk++;
            }
            if (kucuk > 0 || buyuk < 2) return new Bicim(metin, false);
            char[] h = metin.toLowerCase(Locale.ROOT).toCharArray();
            boolean basta = true;
            for (int i = 0; i < h.length; i++) {
                char c = h[i];
                if (Character.isLetter(c)) {
                    boolean tekI = ingilizce && c == 'i'
                            && (i == 0 || !Character.isLetterOrDigit(h[i - 1]))
                            && (i + 1 == h.length || !Character.isLetterOrDigit(h[i + 1]));
                    if (basta || tekI) h[i] = Character.toUpperCase(c);
                    basta = false;
                } else if (c == '.' || c == '!' || c == '?') {
                    basta = true;
                }
            }
            return new Bicim(new String(h), true);
        }

        String uygula(String ceviri) {
            return buyuk ? ceviri.toUpperCase(TR) : ceviri;
        }
    }

    /** İki harfli büyük kısaltmalar (HP, XP, LV) çevrilmez. */
    private static boolean kisaltma(String metin, Bicim b) {
        if (!b.buyuk) return false;
        int harf = 0;
        for (int i = 0; i < metin.length(); i++) {
            char c = metin.charAt(i);
            if (Character.isLetter(c)) harf++;
            else if (Character.isWhitespace(c)) return false;
        }
        return harf <= 2;
    }

    private boolean agAcik(long an) {
        if (!cevrimici || an < kapaliKadar) return false;
        while (!istekler.isEmpty() && an - istekler.peekFirst() > 60_000) istekler.pollFirst();
        return istekler.size() < DAKIKADA;
    }

    private void hataKaydet(Exception e, long an) {
        hataDizisi++;
        long sure = Math.min(600_000L, 20_000L << Math.min(hataDizisi - 1, 5));
        kapaliKadar = an + sure;
        agCalisiyor = false;
        sonHata = aciklama(e);
    }

    static String aciklama(Exception e) {
        String m = e.getMessage() == null ? "" : e.getMessage();
        if (e instanceof java.net.UnknownHostException || e instanceof java.net.ConnectException) return "internet yok";
        if (e instanceof java.net.SocketTimeoutException) return "internet yavaş, yanıt gelmedi";
        if (m.contains("HTTP 429")) return "Google çok istek geldiğini söyleyip reddetti (429)";
        if (m.startsWith("HTTP ")) return "Google isteği reddetti (" + m.substring(5) + ")";
        return m.isEmpty() ? e.getClass().getSimpleName() : m;
    }

    /** Bir isteği yollar; başarılıysa çevirileri belleğe koyar ve true döner. */
    private boolean gonder(List<String> parca) throws InterruptedException {
        long an = simdi();
        if (!agAcik(an)) return false;
        long bekle = sonIstek + ARA - an;
        if (bekle > 0) {
            uyu(Math.min(bekle, ARA));
            an = simdi();
        }
        sonIstek = an;
        istekler.addLast(an);
        try {
            List<String> sonuc = GoogleCeviri.ayikla(ag.al(GoogleCeviri.adres(dil, parca)), parca.size());
            for (int i = 0; i < parca.size(); i++) bellek.koy(parca.get(i), sonuc.get(i));
            agSayisi += parca.size();
            hataDizisi = 0;
            agCalisiyor = true;
            sonHata = null;
            return true;
        } catch (InterruptedException e) {
            throw e;
        } catch (Exception e) {
            if (parca.size() > 1 && e.getMessage() != null && e.getMessage().contains("satırlar karıştı")) {
                // Servis çalışıyor ama satırları birleştirmiş: yazılar tek tek gönderilecek.
                return false;
            }
            hataKaydet(e, simdi());
            return false;
        }
    }

    /**
     * Yazıları çevirir. Dönen haritada çevrilemeyen yazı bulunmaz.
     * Yazılar önceden Metin.duzelt'ten geçmiş (tek satır) olmalıdır.
     */
    HashMap<String, String> cevir(List<String> metinler) {
        if (bellek == null) bellek = new Bellek(dosya);
        HashMap<String, String> sonuc = new HashMap<>();
        LinkedHashMap<String, Bicim> bekleyen = new LinkedHashMap<>();
        ArrayList<String> agIcin = new ArrayList<>();
        long an = simdi();
        boolean acik = agAcik(an);

        for (String m : metinler) {
            if (m == null || m.isEmpty() || sonuc.containsKey(m) || bekleyen.containsKey(m)) continue;
            Bicim b = Bicim.coz(m, ingilizce);
            String c = ingilizce ? Sozluk.bul(b.hazir) : null;
            boolean eldeki = false;
            if (c != null) {
                sozlukSayisi++;
            } else if (kisaltma(m, b)) {
                c = m;
            } else if ((c = bellek.al(b.hazir)) != null) {
                bellekSayisi++;
            } else if (!acik) {
                // İnternet şu an kapalı: az önce telefonda çevrildiyse onu kullan.
                Object[] g = gecici.get(b.hazir);
                if (g != null && an - (Long) g[1] < GECICI_OMUR) {
                    c = (String) g[0];
                    eldeki = true;
                }
            }
            if (c != null) {
                sonuc.put(m, b.uygula(c));
                if (!eldeki) geciciKaynak.remove(m);
                continue;
            }
            bekleyen.put(m, b);
            if (!agIcin.contains(b.hazir) && GoogleCeviri.kodluBoy(b.hazir) <= AZAMI_BOY) agIcin.add(b.hazir);
        }
        if (bekleyen.isEmpty()) return sonuc;

        // İnternet çevirisi: yazılar adrese sığacak öbekler hâlinde, mümkün olduğunca az istekle.
        try {
            int i = 0;
            while (acik && i < agIcin.size()) {
                ArrayList<String> parca = new ArrayList<>();
                int boy = 0;
                while (i < agIcin.size()) {
                    int b = GoogleCeviri.kodluBoy(agIcin.get(i)) + 3;
                    if (!parca.isEmpty() && boy + b > ISTEK_BOY) break;
                    parca.add(agIcin.get(i++));
                    boy += b;
                }
                if (!gonder(parca) && parca.size() > 1 && agAcik(simdi())) {
                    // Toplu istek satırları karıştırdıysa en büyük birkaçını tek tek dene;
                    // kalanı telefonda çevrilir, sonraki turda yeniden denenir.
                    int tekSayisi = 0;
                    for (String tek : parca) {
                        if (++tekSayisi > TEK_TEK) break;
                        ArrayList<String> bir = new ArrayList<>();
                        bir.add(tek);
                        if (!gonder(bir)) break;
                    }
                }
                acik = agAcik(simdi());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        bellek.yaz();

        // Kalanlar telefonun içinde çevrilir.
        an = simdi();
        if (gecici.size() > 3000) gecici.clear();
        if (geciciKaynak.size() > 3000) geciciKaynak.clear();
        for (Map.Entry<String, Bicim> e : bekleyen.entrySet()) {
            String m = e.getKey();
            Bicim b = e.getValue();
            String c = bellek.al(b.hazir);
            if (c != null) {
                geciciKaynak.remove(m);
            } else {
                Object[] g = gecici.get(b.hazir);
                if (g != null && an - (Long) g[1] < GECICI_OMUR) {
                    c = (String) g[0];
                } else if (yerel != null) {
                    try {
                        c = yerel.cevir(b.hazir);
                    } catch (Exception ex) {
                        c = null;
                    }
                    if (c != null) {
                        c = Metin.duzelt(c);
                        gecici.put(b.hazir, new Object[]{c, an});
                        yerelSayisi++;
                    }
                }
                // İnternet çevirisi isteniyorsa bu sonuç geçicidir: sonra yeniden denenir.
                if (c != null && cevrimici) geciciKaynak.add(m);
            }
            if (c != null) sonuc.put(m, b.uygula(c));
        }
        return sonuc;
    }

    /** Ana ekranda gösterilecek kısa durum. */
    String durum() {
        if (!cevrimici) return "Çeviri telefonun içinde yapılıyor (internet çevirisi kapalı).";
        StringBuilder s = new StringBuilder();
        if (agCalisiyor) {
            s.append("İnternet çevirisi çalışıyor.");
        } else if (sonHata != null) {
            s.append("İnternet çevirisi şu an çalışmıyor: ").append(sonHata)
                    .append(". Telefonun içindeki çeviri kullanılıyor, ara ara yeniden denenir.");
        } else {
            s.append("İnternet çevirisi açık, henüz yazı gönderilmedi.");
        }
        s.append("\nİnternetten: ").append(agSayisi).append(" · bellekten: ").append(bellekSayisi)
                .append(" · sözlükten: ").append(sozlukSayisi).append(" · telefonda: ").append(yerelSayisi);
        return s.toString();
    }
}
