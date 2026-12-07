# Usta Tezgâhı

Aletlerle cihaz onarma oyunu (Android uygulaması). Fenerden televizyona, seviye seviye zorlaşır ve gerçek arıza bulma mantığını öğretir.

- Oyunun kendisi tek dosyadır: `app/src/main/assets/index.html`
- Android kabuğu (`app/src/main/java/app/ustatezgahi`) onu tam ekran çalıştırır. İnternet izni yoktur, oyun çevrimdışıdır.
- Bu dal (`usta-tezgahi`) KAHİN X reposunda ayrı durur, ana koda dokunmaz. Her değişiklikte GitHub Actions APK'yı derler ve **Releases → Usta Tezgâhı (son sürüm)** altına koyar.
- Gömülü yazı tipleri (Rajdhani, Barlow, Share Tech Mono) SIL Open Font License 1.1 ile dağıtılır; metinler `lisanslar/` klasöründedir.

Oyun arıza bulmayı ve işlem sırasını öğretir, el becerisinin yerini tutmaz. Şebeke gerilimi olan cihazları fişten çekmeden açma.
