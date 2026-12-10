package app.anindaceviri;

import java.io.File;
import java.io.IOException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/** Çeviri sırasını (sözlük, bellek, internet, telefon içi) sahte bir çeviri servisiyle dener. */
public class CeviriDeneme {
    static int hata = 0;
    static void bekle(boolean kosul, String ne) { System.out.println((kosul ? "  OK   " : "  HATA ") + ne); if (!kosul) hata++; }
    static void baslik(String s) { System.out.println("\n== " + s); }

    static String tirnak(String s) { return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\""; }

    /** Google'ın yanıt biçimini taklit eder: her satır ayrı parça, çeviri = "tr:" + küçük harfli özgün. */
    static class SahteAg implements Cevirici.Ag {
        int istek;
        String mod = "normal";
        final List<List<String>> gelenler = new ArrayList<>();
        @Override public String al(String adres) throws Exception {
            istek++;
            if (mod.startsWith("HTTP")) throw new IOException(mod);
            if (mod.equals("yok")) throw new java.net.UnknownHostException("translate.googleapis.com");
            if (!adres.startsWith("https://translate.googleapis.com/translate_a/single?client=gtx&sl=en&tl=tr&dt=t&")) throw new IOException("yanlış adres: " + adres);
            String q = URLDecoder.decode(adres.substring(adres.indexOf("&q=") + 3), "UTF-8");
            String[] satir = q.split("\n", -1);
            gelenler.add(Arrays.asList(satir));
            StringBuilder b = new StringBuilder("[[");
            if (mod.equals("birlesik")) {
                // Bütün satırlar tek parçada, çeviride satır sonu yok.
                b.append("[").append(tirnak("tr:" + q.replace("\n", " ").toLowerCase())).append(",").append(tirnak(q)).append(",null,null,3]");
            } else {
                for (int i = 0; i < satir.length; i++) {
                    String son = i + 1 < satir.length ? "\n" : "";
                    String trSon = mod.equals("satirsiz") ? (son.isEmpty() ? "" : " ") : son;
                    if (i > 0) b.append(",");
                    b.append("[").append(tirnak("tr:" + satir[i].toLowerCase() + trSon)).append(",").append(tirnak(satir[i] + son)).append(",null,null,10]");
                }
            }
            return b.append("],null,\"en\",null,null,null,1,[],[[\"en\"],null,[1],[\"en\"]]]").toString();
        }
    }

    static class Saatli extends Cevirici {
        long t = 1_000_000;
        int yerelSayac;
        Saatli(File f, Ag ag, boolean cevrimici) { super("en", f, ag, null, cevrimici); }
        @Override long simdi() { return t; }
        @Override void uyu(long ms) { t += ms; }
    }

    static Saatli yeni(File f, SahteAg ag, boolean cevrimici, final int[] yerel) {
        return new Saatli(f, ag, cevrimici) {
            @Override HashMap<String, String> cevir(List<String> m) { return super.cevir(m); }
        };
    }

    public static void main(String[] a) throws Exception {
        File klasor = new File(System.getProperty("java.io.tmpdir"), "ceviri-deneme-" + System.nanoTime());
        klasor.mkdirs();

        baslik("A. Yanıt çözme");
        String y = "[[[\"Merhaba\\n\",\"Hello\\n\",null,null,10],[\"D\\u00fcnya\",\"World\",null,null,10]],null,\"en\",null,null,null,null,[]]";
        bekle(GoogleCeviri.ayikla(y, 2).equals(Arrays.asList("Merhaba", "Dünya")), "iki satır ayrıldı, \\u kaçışı çözüldü");
        y = "[[[\"Merhaba. \",\"Hello. \",,,3],[\"Nasılsın?\\n\",\"How are you?\\n\",,,3],[\"Tamam\",\"Ok\",,,3]],,\"en\"]";
        bekle(GoogleCeviri.ayikla(y, 2).equals(Arrays.asList("Merhaba. Nasılsın?", "Tamam")), "bir satırdaki iki cümle birleşti, boş öğeler (,,) sorun olmadı");
        y = "[[[\"Merhaba \",\"Hello\\n\",null],[\"Dünya\",\"World\",null]],null,\"en\"]";
        bekle(GoogleCeviri.ayikla(y, 2).equals(Arrays.asList("Merhaba", "Dünya")), "çeviride satır sonu kaybolunca özgün yazıya göre hizalandı");
        boolean patladi = false;
        try { GoogleCeviri.ayikla("[[[\"Merhaba Dünya\",\"Hello\\nWorld\",null]],null,\"en\"]", 2); } catch (Exception e) { patladi = true; }
        bekle(patladi, "karışan satırlar yanlış eşleştirilmedi, hata verildi");
        patladi = false;
        try { GoogleCeviri.ayikla("<html>Sorry...</html>", 1); } catch (Exception e) { patladi = true; }
        bekle(patladi, "JSON olmayan yanıt (engel sayfası) hata sayıldı");
        bekle(GoogleCeviri.ayikla("[[[\"\\\"Evet\\\" dedi.\",\"\\\"Yes\\\" he said.\",null]],null,\"en\"]", 1).get(0).equals("\"Evet\" dedi."), "tırnaklı yazı doğru çözüldü");

        baslik("B. Sözlük ve büyük harf");
        SahteAg ag = new SahteAg();
        final int[] yerelSayac = {0};
        Cevirici.Yerel yerel = m -> { yerelSayac[0]++; return "yerel:" + m; };
        Saatli c = new Saatli(new File(klasor, "b.tsv"), ag, true);
        HashMap<String, String> s = c.cevir(Arrays.asList("RESUME", "Back", "Loading...", "Save", "HP", "NEW GAME"));
        bekle("DEVAM ET".equals(s.get("RESUME")) && "Geri".equals(s.get("Back")) && "Yükleniyor...".equals(s.get("Loading...")) && "Kaydet".equals(s.get("Save")) && "YENİ OYUN".equals(s.get("NEW GAME")),
                "oyun terimleri sözlükten geldi: " + s);
        bekle("HP".equals(s.get("HP")), "iki harfli kısaltma olduğu gibi kaldı");
        bekle(ag.istek == 0, "bunlar için internete gidilmedi");
        Cevirici.Bicim b = Cevirici.Bicim.coz("TALK TO THE KING. I AM HERE", true);
        bekle(b.buyuk && b.hazir.equals("Talk to the king. I am here"), "büyük harfli yazı cümle düzenine geldi: " + b.hazir);
        bekle(b.uygula("kralla git konuş").equals("KRALLA GİT KONUŞ"), "çeviri Türkçe kurallarıyla büyütüldü (i -> İ)");
        bekle(!Cevirici.Bicim.coz("Talk to the King", true).buyuk, "normal yazıya dokunulmadı");
        s = c.cevir(Arrays.asList("GO BACK TO THE VILLAGE", "Go back to the village"));
        bekle(ag.istek == 1 && ag.gelenler.get(0).equals(Arrays.asList("Go back to the village")), "büyük ve küçük yazılışı tek istek, tek yazı olarak gitti");
        bekle("TR:GO BACK TO THE VİLLAGE".equals(s.get("GO BACK TO THE VILLAGE")) && "tr:go back to the village".equals(s.get("Go back to the village")), "ikisi de kendi biçiminde döndü: " + s);

        baslik("C. Toplu istek ve kalıcı bellek");
        ag = new SahteAg();
        File f = new File(klasor, "c.tsv");
        c = new Saatli(f, ag, true);
        List<String> bes = Arrays.asList("The gate is closed tonight.", "Bring me the silver ring.", "Beware of the northern woods.", "Your reward waits in the chest.", "Ters \\n bölü \\ burada");
        s = c.cevir(bes);
        bekle(ag.istek == 1, "beş yazı tek istekte gitti (" + ag.istek + ")");
        bekle(s.size() == 5 && "tr:bring me the silver ring.".equals(s.get("Bring me the silver ring.")), "beşi de doğru yazıyla eşleşti");
        boolean hepKalici = true; for (String m : bes) if (!c.kalici(m)) hepKalici = false;
        bekle(hepKalici, "internet çevirileri kalıcı sayıldı");
        c.cevir(bes);
        bekle(ag.istek == 1, "ikinci kez sorulunca internete gidilmedi");
        c = new Saatli(f, ag, true);
        s = c.cevir(bes);
        bekle(ag.istek == 1 && s.size() == 5 && c.bellekSayisi == 5, "uygulama yeniden açılınca çeviriler dosyadan geldi");
        bekle("tr:ters \\n bölü \\ burada".equals(s.get("Ters \\n bölü \\ burada")), "özel karakterli yazı dosyada bozulmadı");
        Bellek bl = new Bellek(new File(klasor, "bl.tsv"));
        bl.koy("a\tb\\n", "c\nd\\"); bl.yaz();
        bekle("c\nd\\".equals(new Bellek(new File(klasor, "bl.tsv")).al("a\tb\\n")), "sekme, satır sonu ve ters bölü dosyadan aynen geri okundu");
        List<String> cok = new ArrayList<>();
        for (int i = 0; i < 40; i++) cok.add("This is a fairly long dialogue line number " + i + " that the hero says to the villagers.");
        int once = ag.istek;
        s = c.cevir(cok);
        bekle(s.size() == 40 && ag.istek - once >= 2 && ag.istek - once <= 4, "40 uzun yazı " + (ag.istek - once) + " isteğe bölündü");
        boolean dogru = true; for (String m : cok) if (!("tr:" + m.toLowerCase()).equals(s.get(m))) dogru = false;
        bekle(dogru, "40 yazının hepsi kendi çevirisiyle eşleşti");

        baslik("D. Google reddediyor (429): telefonun içine dön, sonra yeniden dene");
        ag = new SahteAg(); ag.mod = "HTTP 429";
        yerelSayac[0] = 0;
        final SahteAg ag4 = ag;
        Saatli d = new Saatli(new File(klasor, "d.tsv"), ag, true) { };
        java.lang.reflect.Field yf = Cevirici.class.getDeclaredField("yerel"); yf.setAccessible(true); yf.set(d, yerel);
        s = d.cevir(Arrays.asList("Open the door.", "Find the key."));
        bekle("yerel:Open the door.".equals(s.get("Open the door.")) && yerelSayac[0] == 2, "çeviri telefonun içinden geldi");
        bekle(!d.kalici("Open the door."), "bu çeviri geçici sayıldı (sonra yenilenecek)");
        bekle(d.durum().contains("429"), "durum satırı nedeni söylüyor: " + d.durum().split("\n")[0]);
        int ist = ag.istek;
        for (int i = 0; i < 10; i++) { d.t += 1000; d.cevir(Arrays.asList("Open the door.", "Line " + i + " of text.")); }
        bekle(ag.istek == ist, "kapalı sürede Google'a yeniden gidilmedi (10 turda " + (ag.istek - ist) + " istek)");
        bekle(yerelSayac[0] == 12, "aynı yazı telefonda bir kez çevrildi (toplam " + yerelSayac[0] + ")");
        ag.mod = "normal"; d.t += 25_000;
        s = d.cevir(Arrays.asList("Open the door.", "Find the key."));
        bekle("tr:open the door.".equals(s.get("Open the door.")) && d.kalici("Open the door."), "süre dolunca internet çevirisi geldi ve kalıcı oldu");
        bekle(d.durum().startsWith("İnternet çevirisi çalışıyor"), "durum satırı düzeldi");
        // Arka arkaya hatalarda bekleme uzar.
        ag.mod = "yok"; ist = ag.istek;
        for (int i = 0; i < 600; i++) { d.t += 1000; d.cevir(Arrays.asList("Sentence number " + i + " here.")); }
        bekle(ag.istek - ist <= 7, "10 dakika internet yokken yalnızca " + (ag.istek - ist) + " kez denendi");
        bekle(d.durum().contains("internet yok"), "durum satırı: internet yok");

        baslik("E. Servis satırları birleştiriyor: tek tek gönder");
        ag = new SahteAg(); ag.mod = "birlesik";
        Saatli e = new Saatli(new File(klasor, "e.tsv"), ag, true);
        yf.set(e, yerel); yerelSayac[0] = 0;
        s = e.cevir(Arrays.asList("First line here.", "Second line here.", "Third line here."));
        bekle(ag.istek == 4 && "tr:second line here.".equals(s.get("Second line here.")), "toplu istek tutmayınca üç yazı tek tek çevrildi (" + ag.istek + " istek)");
        bekle(e.sonHata == null && e.agCalisiyor, "bu durum hata sayılmadı, internet çevirisi açık kaldı");
        ag = new SahteAg(); ag.mod = "satirsiz";
        e = new Saatli(new File(klasor, "e2.tsv"), ag, true);
        s = e.cevir(Arrays.asList("First line here.", "Second line here.", "Third line here."));
        bekle(ag.istek == 1 && "tr:third line here.".equals(s.get("Third line here.")), "çeviride satır sonu kaybolsa da tek istek yetti");

        baslik("F. İnternet çevirisi kapalı");
        ag = new SahteAg(); yerelSayac[0] = 0;
        Saatli k = new Saatli(new File(klasor, "f.tsv"), ag, false);
        yf.set(k, yerel);
        s = k.cevir(Arrays.asList("Open the door.", "SETTINGS"));
        bekle(ag.istek == 0 && "yerel:Open the door.".equals(s.get("Open the door.")) && "AYARLAR".equals(s.get("SETTINGS")), "hiç internete gidilmedi, sözlük yine çalıştı");
        bekle(k.kalici("Open the door."), "telefon içi çeviri bu modda kalıcı");

        baslik("G. İstek sınırı");
        ag = new SahteAg(); yerelSayac[0] = 0;
        Saatli g = new Saatli(new File(klasor, "g.tsv"), ag, true);
        yf.set(g, yerel);
        for (int i = 0; i < 200; i++) { g.t += 300; g.cevir(Arrays.asList("Unique sentence number " + i + " appears.")); }
        bekle(ag.istek <= Cevirici.DAKIKADA + 1, "bir dakikada en fazla " + Cevirici.DAKIKADA + " istek (giden: " + ag.istek + ")");
        bekle(g.sonHata == null, "sınıra takılmak hata sayılmadı");
        long enKisa = Long.MAX_VALUE;
        bekle(yerelSayac[0] == 200 - ag.istek, "sınırı aşan yazılar telefonda çevrildi (" + yerelSayac[0] + ")");

        for (File x : klasor.listFiles()) x.delete();
        klasor.delete();
        System.out.println(hata == 0 ? "\nÇEVİRİ DENEMELERİ GEÇTİ" : "\n" + hata + " ÇEVİRİ DENEMESİ BAŞARISIZ");
        System.exit(hata == 0 ? 0 : 1);
    }
}
