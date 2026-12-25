package com.alikiyak.aracekrani;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.webkit.ProxyConfig;
import androidx.webkit.ProxyController;
import androidx.webkit.WebViewFeature;

/**
 * YouTube'u 240p açar, internetini iPhone'daki Araçlarım'dan alır.
 * Görüntü yalnızca araç dururken: yürüyünce ekran kapanır, ses sürer; araç durunca görüntü geri gelir.
 */
public class YoutubeEkran extends Activity {
    private static final String SITE = "https://m.youtube.com/";
    private static final String KALITE = "(function(){try{var n=Date.now();localStorage.setItem('yt-player-quality',JSON.stringify("
            + "{data:JSON.stringify({quality:240,previousQuality:240}),creation:n,expiration:n+2592000000}));"
            + "var p=document.getElementById('movie_player')||document.querySelector('.html5-video-player');"
            + "if(p&&p.setPlaybackQualityRange)p.setPlaybackQualityRange('small','small');"
            + "else if(p&&p.setPlaybackQuality)p.setPlaybackQuality('small');}catch(e){}})()";
    private static final String CAL_DUR = "(function(){var l=[].slice.call(document.querySelectorAll('video'));"
            + "var c=l.filter(function(v){return !v.paused});if(c.length)c.forEach(function(v){v.pause()});else if(l.length)l[l.length-1].play()})()";
    private static final String DURDUR = "document.querySelectorAll('video').forEach(function(v){v.pause()})";

    private final Handler el = new Handler(Looper.getMainLooper());
    private FrameLayout kok;
    private WebView w;
    private TextView bilgi;
    private View tam;                                   // tam ekran video
    private WebChromeClient.CustomViewCallback tamGeri;
    private String gecit;
    private final Ortu ortu = new Ortu();
    private LinearLayout kapak;                         // yolda görüntünün üstünü örter
    private TextView hizYazi;
    private boolean yuklendi;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        kok = new FrameLayout(this);
        kok.setBackgroundColor(Color.BLACK);
        LinearLayout d = new LinearLayout(this);
        d.setOrientation(LinearLayout.VERTICAL);
        float y = getResources().getDisplayMetrics().density;
        TextView geri = new TextView(this);
        geri.setText("‹  Araç Ekranı");
        geri.setTextColor(0xFF35C2FF);
        geri.setTextSize(20);
        geri.setGravity(Gravity.CENTER_VERTICAL);
        geri.setPadding((int) (20 * y), 0, (int) (20 * y), 0);
        geri.setBackgroundColor(0xFF10161F);
        geri.setOnClickListener(v -> donus());
        d.addView(geri, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (48 * y)));
        try {
            w = new WebView(this);
        } catch (RuntimeException e) {
            Toast.makeText(this, "Bu araç ekranında internet sayfası bileşeni yok.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        d.addView(w, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        kok.addView(d);
        bilgi = new TextView(this);
        bilgi.setTextColor(Color.WHITE);
        bilgi.setBackgroundColor(0xF010161F);
        bilgi.setTextSize(20);
        bilgi.setGravity(Gravity.CENTER);
        int k = (int) (28 * y);
        bilgi.setPadding(k, k, k, k);
        bilgi.setVisibility(View.GONE);
        bilgi.setOnClickListener(v -> yukle());
        kok.addView(bilgi, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        kapakYap(y);
        setContentView(kok);
        ayarla();
    }

    private void kapakYap(float y) {
        kapak = new LinearLayout(this);
        kapak.setOrientation(LinearLayout.VERTICAL);
        kapak.setGravity(Gravity.CENTER);
        kapak.setBackgroundColor(0xFF10161F);
        kapak.setClickable(true);                       // dokunuşlar alttaki videoya geçmesin
        hizYazi = new TextView(this);
        hizYazi.setTextColor(Color.WHITE);
        hizYazi.setTextSize(96);
        hizYazi.setGravity(Gravity.CENTER);
        kapak.addView(hizYazi);
        TextView a = new TextView(this);
        a.setText("Ses devam ediyor · Görüntü araç durunca gelir");
        a.setTextColor(0xFFC3CEDB);
        a.setTextSize(20);
        a.setGravity(Gravity.CENTER);
        kapak.addView(a);
        LinearLayout s = new LinearLayout(this);
        s.setGravity(Gravity.CENTER);
        s.setPadding(0, (int) (24 * y), 0, 0);
        s.addView(dugme("Çal / Duraklat", y, v -> { if (w != null) w.evaluateJavascript(CAL_DUR, null); }));
        s.addView(dugme("Araç Ekranı", y, v -> donus()));
        kapak.addView(s);
        kapak.setVisibility(View.GONE);
        kok.addView(kapak, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private TextView dugme(String ad, float y, View.OnClickListener l) {
        TextView t = new TextView(this);
        t.setText(ad);
        t.setTextColor(Color.WHITE);
        t.setTextSize(24);
        t.setGravity(Gravity.CENTER);
        t.setBackgroundColor(0xFF27405F);
        t.setPadding((int) (28 * y), (int) (20 * y), (int) (28 * y), (int) (20 * y));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.setMargins((int) (10 * y), 0, (int) (10 * y), 0);
        t.setLayoutParams(p);
        t.setOnClickListener(l);
        return t;
    }

    /** Hıza göre görüntüyü örter ya da açar */
    private void kapakGuncelle() {
        double hiz = SurusServisi.hareketKmh(this);
        boolean bilinir = SurusServisi.hizVar(), k = ortu.adim(hiz, bilinir);
        if (k) {
            hizYazi.setText(bilinir ? Math.round(hiz) + " km/sa" : "-- km/sa");
            kapak.bringToFront();
        }
        kapak.setVisibility(k ? View.VISIBLE : View.GONE);
    }

    @SuppressWarnings("SetJavaScriptEnabled")
    private void ayarla() {
        w.setBackgroundColor(Color.BLACK);
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);    // yoldaki Çal düğmesi için
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        w.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return !izinli(r.getUrl()); }
            @Override public void onPageFinished(WebView v, String u) { v.evaluateJavascript(KALITE, null); }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (!r.isForMainFrame()) return;
                yuklendi = false;
                goster("YouTube açılamadı.\niPhone CarPlay'e bağlı ve Araçlarım açık olmalı.\n\nYeniden denemek için dokun.");
            }
        });
        w.setWebChromeClient(new WebChromeClient() {
            @Override public void onShowCustomView(View v, CustomViewCallback g) {
                if (tam != null) { g.onCustomViewHidden(); return; }
                tam = v; tamGeri = g;
                v.setBackgroundColor(Color.BLACK);
                kok.addView(v, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                if (ortu.kapali) kapak.bringToFront();
            }
            @Override public void onHideCustomView() {
                if (tam == null) return;
                kok.removeView(tam);
                tam = null; tamGeri = null;
            }
        });
    }

    private static boolean izinli(Uri u) {
        String h = u.getHost();
        if (h == null || !"https".equals(u.getScheme())) return false;
        return h.equals("youtube.com") || h.endsWith(".youtube.com") || h.equals("youtu.be")
                || h.equals("consent.google.com") || h.startsWith("consent.google.");
    }

    private void goster(String m) { bilgi.setText(m); bilgi.setVisibility(View.VISIBLE); }

    /** iPhone'un geçidini ayarlar; adres değişmediyse açık sayfaya dokunmaz */
    private void yukle() {
        String v = TelefonEs.vekil();
        if (v == null) { goster("iPhone bağlı değil.\nAraçlarım'da Araç bölümünü aç, sonra buraya dokun."); return; }
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)) {
            goster("Bu araç ekranındaki sistem YouTube'u iPhone üzerinden açmayı desteklemiyor.");
            return;
        }
        bilgi.setVisibility(View.GONE);
        if (v.equals(gecit) && yuklendi) return;
        gecit = v;
        ProxyController.getInstance().setProxyOverride(new ProxyConfig.Builder().addProxyRule(v).build(), el::post, () -> {
            if (w == null) return;
            String u = w.getUrl();
            yuklendi = true;
            if (u == null || !u.startsWith("https://")) w.loadUrl(SITE); else w.reload();
        });
    }

    private final Runnable tik = new Runnable() {
        private int n;
        @Override public void run() {
            kapakGuncelle();
            if (n++ % 3 == 0 && w != null) w.evaluateJavascript(KALITE, null);
            el.postDelayed(this, 1000);
        }
    };

    private void donus() {
        startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    @Override protected void onResume() {
        super.onResume();
        if (w == null) return;
        if (!yuklendi && SurusServisi.hareketKmh(this) > Ortu.KAPA) { donus(); return; }
        kapakGuncelle();
        tamEkran();
        SurusServisi.onde(true);
        w.onResume();
        w.resumeTimers();
        el.removeCallbacks(kapan);
        yukle();
        el.removeCallbacks(tik);
        el.post(tik);
    }

    @Override protected void onPause() {
        super.onPause();
        el.removeCallbacks(tik);
        SurusServisi.onde(false);
        if (w != null) { w.evaluateJavascript(DURDUR, null); w.onPause(); w.pauseTimers(); }
    }

    /** Arkada kalan YouTube çok bellek tutar: üç dakika sonra ya da bellek azalınca kapanır */
    private final Runnable kapan = this::finish;
    @Override protected void onStop() { super.onStop(); el.removeCallbacks(kapan); el.postDelayed(kapan, 180_000); }
    @Override public void onTrimMemory(int d) {
        super.onTrimMemory(d);
        if (d == TRIM_MEMORY_RUNNING_LOW || d == TRIM_MEMORY_RUNNING_CRITICAL || d >= TRIM_MEMORY_BACKGROUND) if (!hasWindowFocus()) finish();
    }

    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) tamEkran(); }

    @SuppressWarnings("deprecation")
    private void tamEkran() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    @Override public void onBackPressed() {
        if (ortu.kapali) donus();
        else if (tam != null) { if (tamGeri != null) tamGeri.onCustomViewHidden(); }
        else if (w != null && w.canGoBack()) w.goBack();
        else donus();
    }

    @Override protected void onDestroy() {
        el.removeCallbacksAndMessages(null);
        if (w != null) { ((ViewGroup) w.getParent()).removeView(w); w.resumeTimers(); w.destroy(); w = null; }
        super.onDestroy();
    }
}
