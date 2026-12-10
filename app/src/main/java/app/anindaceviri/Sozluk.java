package app.anindaceviri;

import java.util.HashMap;
import java.util.Locale;

/**
 * Oyun sözlüğü: tek başına duran kısa İngilizce oyun terimlerinin yerleşik Türkçe karşılıkları.
 * Makine çevirisi bu kısa yazıları bağlamsız çevirip saçmalar ("Resume" -> "Özgeçmiş",
 * "Back" -> "Sırt", "Save" -> "Kurtarmak"). Yalnızca yazının TAMAMI terimle aynıysa kullanılır;
 * cümle içindeki sözcüklere dokunmaz. Android sınıfı kullanmaz.
 */
final class Sozluk {
    private static final HashMap<String, String> S = new HashMap<>();

    private Sozluk() {}

    private static void e(String... ciftler) {
        for (int i = 0; i + 1 < ciftler.length; i += 2) S.put(ciftler[i], ciftler[i + 1]);
    }

    static {
        // Menü
        e("new game", "Yeni oyun", "continue", "Devam et", "resume", "Devam et", "resume game", "Oyuna dön",
                "load", "Yükle", "load game", "Oyunu yükle", "save", "Kaydet", "save game", "Oyunu kaydet",
                "save and quit", "Kaydet ve çık", "save and exit", "Kaydet ve çık",
                "settings", "Ayarlar", "options", "Seçenekler", "quit", "Çık", "quit game", "Oyundan çık",
                "exit", "Çıkış", "exit game", "Oyundan çık", "main menu", "Ana menü", "menu", "Menü",
                "back", "Geri", "next", "İleri", "previous", "Önceki", "skip", "Geç", "close", "Kapat",
                "cancel", "İptal", "confirm", "Onayla", "accept", "Kabul et", "decline", "Reddet",
                "ok", "Tamam", "okay", "Tamam", "yes", "Evet", "no", "Hayır", "done", "Bitti",
                "play", "Oyna", "play again", "Tekrar oyna", "start", "Başla", "start game", "Oyunu başlat",
                "go", "Başla", "pause", "Duraklat", "paused", "Duraklatıldı", "restart", "Yeniden başlat",
                "retry", "Tekrar dene", "try again", "Tekrar dene", "loading", "Yükleniyor",
                "saving", "Kaydediliyor", "connecting", "Bağlanıyor", "please wait", "Lütfen bekle",
                "credits", "Emeği geçenler", "controls", "Kontroller", "audio", "Ses", "sound", "Ses",
                "music", "Müzik", "graphics", "Grafikler", "language", "Dil", "difficulty", "Zorluk",
                "easy", "Kolay", "medium", "Orta", "hard", "Zor", "tutorial", "Öğretici", "help", "Yardım",
                "apply", "Uygula", "reset", "Sıfırla", "default", "Varsayılan", "on", "Açık", "off", "Kapalı",
                "home", "Ana sayfa", "profile", "Profil", "account", "Hesap", "friends", "Arkadaşlar",
                "mail", "Posta", "inbox", "Gelen kutusu", "news", "Haberler", "chat", "Sohbet",
                "log in", "Giriş yap", "login", "Giriş yap", "sign in", "Giriş yap", "log out", "Çıkış yap",
                "tap to continue", "Devam etmek için dokun", "tap to start", "Başlamak için dokun",
                "touch to start", "Başlamak için dokun", "touch to continue", "Devam etmek için dokun",
                "press any key", "Bir tuşa bas", "press any button", "Bir tuşa bas",
                "press start", "Başlamak için bas", "click to continue", "Devam etmek için tıkla");
        // Oynanış
        e("level", "Seviye", "level up", "Seviye atladın", "score", "Puan", "high score", "En yüksek puan",
                "best", "En iyi", "health", "Can", "stamina", "Dayanıklılık", "energy", "Enerji",
                "damage", "Hasar", "attack", "Saldırı", "defense", "Savunma", "defence", "Savunma",
                "armor", "Zırh", "armour", "Zırh", "speed", "Hız", "power", "Güç", "strength", "Kuvvet",
                "skills", "Yetenekler", "skill", "Yetenek", "abilities", "Yetenekler", "ability", "Yetenek",
                "inventory", "Envanter", "equipment", "Ekipman", "equip", "Kuşan", "unequip", "Çıkar",
                "items", "Eşyalar", "item", "Eşya", "quest", "Görev", "quests", "Görevler",
                "mission", "Görev", "missions", "Görevler", "objective", "Hedef", "objectives", "Hedefler",
                "map", "Harita", "world map", "Dünya haritası", "shop", "Dükkân", "store", "Mağaza",
                "buy", "Satın al", "sell", "Sat", "upgrade", "Yükselt", "upgrades", "Yükseltmeler",
                "craft", "Üret", "crafting", "Üretim", "use", "Kullan", "drop", "Bırak", "take", "Al",
                "open", "Aç", "talk", "Konuş", "leave", "Ayrıl", "reward", "Ödül", "rewards", "Ödüller",
                "claim", "Al", "claim all", "Hepsini al", "collect", "Topla", "collect all", "Hepsini topla",
                "daily reward", "Günlük ödül", "daily rewards", "Günlük ödüller",
                "achievements", "Başarımlar", "leaderboard", "Sıralama", "ranking", "Sıralama",
                "stats", "İstatistikler", "character", "Karakter", "characters", "Karakterler",
                "party", "Takım", "team", "Takım", "enemy", "Düşman", "enemies", "Düşmanlar",
                "victory", "Zafer", "defeat", "Yenilgi", "game over", "Oyun bitti", "you win", "Kazandın",
                "you lose", "Kaybettin", "you died", "Öldün", "checkpoint", "Kayıt noktası",
                "respawn", "Yeniden doğ", "revive", "Diril", "gold", "Altın", "coins", "Para",
                "gems", "Elmas", "free", "Ücretsiz", "locked", "Kilitli", "unlock", "Kilidi aç",
                "unlocked", "Kilit açıldı", "new", "Yeni", "battle", "Savaş", "fight", "Savaş",
                "guild", "Lonca", "clan", "Klan", "bag", "Çanta", "backpack", "Sırt çantası",
                "heroes", "Kahramanlar", "hero", "Kahraman", "summon", "Çağır", "enhance", "Güçlendir",
                "auto", "Otomatik", "total", "Toplam", "time", "Süre", "round", "Tur", "stage", "Bölüm",
                "chapter", "Bölüm", "wave", "Dalga", "critical", "Kritik", "miss", "Iska", "ready", "Hazır",
                "jump", "Zıpla", "shoot", "Ateş et", "reload", "Şarjör değiştir", "aim", "Nişan al",
                "crouch", "Eğil", "sprint", "Depar", "interact", "Etkileşim", "hold", "Basılı tut",
                "tap", "Dokun", "swipe", "Kaydır", "events", "Etkinlikler", "event", "Etkinlik",
                "all", "Tümü", "max", "Maks", "empty", "Boş", "full", "Dolu", "info", "Bilgi",
                "details", "Ayrıntılar", "weapons", "Silahlar", "weapon", "Silah", "ammo", "Cephane",
                "journal", "Günlük", "notes", "Notlar", "hint", "İpucu", "hints", "İpuçları",
                "warning", "Uyarı", "error", "Hata", "success", "Başarılı", "failed", "Başarısız",
                "completed", "Tamamlandı", "complete", "Tamamlandı", "mission complete", "Görev tamamlandı",
                "mission failed", "Görev başarısız", "quest complete", "Görev tamamlandı",
                "quest completed", "Görev tamamlandı", "quest updated", "Görev güncellendi",
                "new quest", "Yeni görev", "new objective", "Yeni hedef", "wasted", "Öldün",
                "busted", "Yakalandın", "mission passed", "Görev başarılı");
    }

    /**
     * Yazının tamamı bir oyun terimiyse Türkçesini döner, değilse null.
     * Baştaki ve sondaki noktalama ("Loading...", "Level:") korunur.
     */
    static String bul(String metin) {
        int bas = 0, son = metin.length();
        while (bas < son && !Character.isLetterOrDigit(metin.charAt(bas))) bas++;
        while (son > bas && !Character.isLetterOrDigit(metin.charAt(son - 1))) son--;
        if (son - bas < 2 || son - bas > 28) return null;
        String tr = S.get(metin.substring(bas, son).toLowerCase(Locale.ROOT));
        if (tr == null) return null;
        return metin.substring(0, bas) + tr + metin.substring(son);
    }
}
