# Anında Çeviri

Oyunlardaki ve uygulamalardaki yabancı yazıyı ekranda Türkçeye çeviren Android uygulaması.

## Nasıl çalışır

1. Ekranı yakalar (kullanıcı her başlatmada izin verir).
2. Yazıyı telefonun içinde okur (ML Kit Text Recognition, model APK'da).
3. Türkçeye çevirir. Sıra şöyle:
   - **Oyun sözlüğü:** tek başına duran kısa oyun terimleri (Resume, Back, Save…) hazır karşılığıyla gelir.
   - **Kalıcı bellek:** daha önce internetten çevrilmiş yazı telefondaki dosyadan gelir.
   - **İnternet çevirisi:** yeni yazılar toplu hâlde Google Çeviri'nin anahtarsız kapısına gönderilir. Bu kapı resmî bir hizmet değildir; reddederse ya da internet yoksa bir süre denenmez.
   - **Telefon içi çeviri:** (ML Kit Translate) internet çevirisi kapalıyken ya da yanıt vermediğinde kullanılır.
4. Çeviriyi özgün yazının üstüne kutu olarak çizer. Dokunmalar alttaki oyuna geçer.

Ekran görüntüsü telefondan çıkmaz. İnternet çevirisi açıksa okunan yazılar Google'a gider; ana ekrandaki kutucuktan kapatılabilir, o zaman hiçbir şey telefondan çıkmaz.

## Dosyalar

- `app/src/main/java/app/anindaceviri/Motor.java`: neyin ne zaman okunup çevrileceğine, hangi kutunun eskidiğine karar veren mantık.
- `Cevirici.java`: çeviri sırası (sözlük, bellek, internet, telefon içi), istek sınırı ve hata sonrası bekleme.
- `GoogleCeviri.java`, `Json.java`, `HttpAg.java`: internet çevirisinin isteği ve yanıtı.
- `Sozluk.java`: oyun terimleri sözlüğü. `Bellek.java`: kalıcı çeviri belleği.
- `CeviriServisi.java`: ekran yakalama, yazı okuma, baloncuk ve kutuların çizimi.
- `MainActivity.java`: ana ekran, dil seçimi ve izinler.
- `deneme/`: motoru sahte oyun ekranlarıyla, çeviri sırasını sahte bir çeviri servisiyle telefonsuz deneyen düzenek (`deneme/calistir.sh`).

Her değişiklikte GitHub Actions APK'yı derler ve **Releases → Anında Çeviri (son sürüm)** altına koyar.
