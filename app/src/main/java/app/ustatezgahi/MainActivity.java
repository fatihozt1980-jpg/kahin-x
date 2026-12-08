package app.ustatezgahi;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Oyunun tamamı assets/index.html içindedir; bu ekran onu tam ekran bir WebView'de çalıştırır. */
public class MainActivity extends Activity {
    /** Sayfaya sabit bir köken verir: ilerleme kaydı (localStorage) kalıcı olur. Ağa hiç çıkılmaz. */
    private static final String BASE = "https://ustatezgahi.local/";

    private FrameLayout root;
    private WebView web;
    private long builtAt;

    /** Oyun, 3B çizim bağlamını kaybederse (arka plandan dönüşte olabilir) sayfanın yeniden kurulmasını ister. */
    private final class Host {
        @JavascriptInterface
        public void reload() {
            runOnUiThread(() -> { if (SystemClock.elapsedRealtime() - builtAt > 3000) rebuild(); });
        }
    }

    private void rebuild() {
        root.removeAllViews();
        if (web != null) { web.destroy(); web = null; }
        build();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        root = new FrameLayout(this);
        root.setBackgroundColor(0xFF2A1C12);
        setContentView(root);
        build();
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void build() {
        builtAt = SystemClock.elapsedRealtime();
        web = new WebView(this);
        web.setBackgroundColor(0xFF2A1C12);
        web.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setTextZoom(100);
        s.setSupportZoom(false);
        web.addJavascriptInterface(new Host(), "Host"); // yalnız paketteki oyun sayfası yüklenir; ağa çıkılmaz
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true; // oyun tek sayfadır, başka adrese gidilmez
            }

            @Override
            public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                // Sistem WebView sürecini öldürdüyse (bellek baskısı) sayfayı yeniden kur; ilerleme kayıtlıdır.
                rebuild();
                return true;
            }
        });
        root.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        web.loadDataWithBaseURL(BASE, readAsset("index.html"), "text/html", "UTF-8", null);
        web.requestFocus();
    }

    private String readAsset(String name) {
        try (InputStream in = getAssets().open(name); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "<html><body style='background:#2a1c12;color:#f6efe0;font-family:sans-serif;padding:24px'>Oyun dosyası açılamadı.</body></html>";
        }
    }

    @Override
    protected void onPause() {
        if (web != null) web.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
    }

    @Override
    public void onBackPressed() {
        if (web == null) { moveTaskToBack(true); return; }
        // Önce oyun kendi içinde geri gitsin (iş listesini aç); liste zaten açıksa uygulamayı arka plana al.
        web.evaluateJavascript("(window.onAndroidBack&&window.onAndroidBack())?1:0", v -> {
            if (!"1".equals(v)) moveTaskToBack(true);
        });
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            root.removeView(web);
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
