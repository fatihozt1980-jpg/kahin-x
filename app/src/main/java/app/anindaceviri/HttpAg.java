package app.anindaceviri;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** İnternet çevirisi için kısa süreli, tek seferlik bağlantı. */
final class HttpAg implements Cevirici.Ag {
    @Override
    public String al(String adres) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(adres).openConnection();
        try {
            // Oyun akarken uzun beklemek anlamsız: yanıt gecikirse telefonun içindeki çeviriye dönülür.
            c.setConnectTimeout(2500);
            c.setReadTimeout(3500);
            c.setUseCaches(false);
            c.setRequestProperty("User-Agent", "Mozilla/5.0");
            c.setRequestProperty("Accept", "*/*");
            int kod = c.getResponseCode();
            if (kod != 200) throw new IOException("HTTP " + kod);
            try (InputStream g = c.getInputStream()) {
                ByteArrayOutputStream b = new ByteArrayOutputStream();
                byte[] t = new byte[8192];
                int n;
                while ((n = g.read(t)) > 0) {
                    b.write(t, 0, n);
                    if (b.size() > 2_000_000) throw new IOException("yanıt çok büyük");
                }
                return b.toString("UTF-8");
            }
        } finally {
            c.disconnect();
        }
    }
}
