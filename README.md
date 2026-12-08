# Usta Tezgâhı 3B

Üç boyutlu tamir oyunu (Android uygulaması). 11 cihazda 56 arıza: sök, temizle, onar, topla. İlk iş adım adım gösterir, sonrakilerde arızayı oyuncu bulur.

- Oyunun kendisi tek dosyadır: `app/src/main/assets/index.html` (WebGL, kütüphanesiz).
- Android kabuğu (`app/src/main/java/app/ustatezgahi`) onu tam ekran çalıştırır. İnternet izni yoktur, oyun çevrimdışıdır.
- Uygulama kimliği `app.ustatezgahi3b`: eski iki boyutlu Usta Tezgâhı ile yan yana kurulur, onun yerine geçmez.
- Bu dal (`usta-tezgahi-3b`) KAHİN X reposunda ayrı durur, ana koda dokunmaz. Her değişiklikte GitHub Actions APK'yı derler ve **Releases → Usta Tezgâhı 3B (son sürüm)** altına koyar.
- Gömülü yazı tipleri (Rajdhani, Barlow, Share Tech Mono) SIL Open Font License 1.1 ile dağıtılır; metinler `lisanslar/` klasöründedir.

Oyun arıza bulmayı ve işlem sırasını öğretir, el becerisinin yerini tutmaz. Şebeke gerilimi olan cihazları fişten çekmeden açma.
