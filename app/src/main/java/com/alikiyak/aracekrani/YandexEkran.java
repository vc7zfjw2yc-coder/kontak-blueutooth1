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

import java.util.Locale;

/** Yandex'in harita sayfası (trafik ve yol uyarılarıyla); interneti iPhone'dan, konumu araçtan alır. */
public class YandexEkran extends Activity {
    /** Sayfanın "Konumum" düğmesi aracın konumunu kullansın */
    private static final String KONUM = "(function(){if(window.aeKonum)return;var s=null,L={},n=0;"
            + "function P(){return{coords:{latitude:s[0],longitude:s[1],accuracy:15,heading:s[2],speed:s[3],altitude:null,altitudeAccuracy:null},timestamp:Date.now()}}"
            + "window.aeKonum=function(a,b,h,v){s=[a,b,h,v];for(var k in L)L[k](P())};"
            + "var g={getCurrentPosition:function(o,e){setTimeout(function(){s?o(P()):e&&e({code:2,message:''})},0)},"
            + "watchPosition:function(o){L[++n]=o;if(s)setTimeout(function(){o(P())},0);return n},clearWatch:function(i){delete L[i]}};"
            + "try{Object.defineProperty(navigator,'geolocation',{value:g,configurable:true});"
            + "var q=navigator.permissions&&navigator.permissions.query.bind(navigator.permissions);"
            + "if(q)navigator.permissions.query=function(d){return d&&d.name==='geolocation'?Promise.resolve({state:'granted',addEventListener:function(){},removeEventListener:function(){}}):q(d)}}catch(e){}})()";

    private final Handler el = new Handler(Looper.getMainLooper());
    private WebView w;
    private TextView bilgi;
    private String gecit;
    private boolean yuklendi;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        float y = getResources().getDisplayMetrics().density;
        FrameLayout kok = new FrameLayout(this);
        LinearLayout d = new LinearLayout(this), ust = new LinearLayout(this);
        d.setOrientation(LinearLayout.VERTICAL);
        ust.setBackgroundColor(0xFF10161F);
        ust.addView(yazi("‹  Araç Ekranı", y, v -> donus()), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        ust.addView(yazi("Yerime git", y, v -> git()), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        d.addView(ust, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (48 * y)));
        try { w = new WebView(this); } catch (RuntimeException e) {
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
        setContentView(kok);
        ayarla();
    }

    private TextView yazi(String s, float y, View.OnClickListener l) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(0xFF35C2FF);
        t.setTextSize(20);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding((int) (20 * y), 0, (int) (20 * y), 0);
        t.setOnClickListener(l);
        return t;
    }

    @SuppressWarnings("SetJavaScriptEnabled")
    private void ayarla() {
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        w.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return r.isForMainFrame() && !izinli(r.getUrl()); }
            @Override public void onPageStarted(WebView v, String u, android.graphics.Bitmap i) { konumVer(); }
            @Override public void onPageFinished(WebView v, String u) { konumVer(); }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (!r.isForMainFrame()) return;
                yuklendi = false;
                goster("Yandex açılamadı.\niPhone CarPlay'e bağlı olmalı ve Araçlarım güncel olmalı.\n\nYeniden denemek için dokun.");
            }
        });
    }

    /** Harita sayfası, doğrulama ve çerez onayı; Yandex'in öbür sayfaları açılmaz */
    private static boolean izinli(Uri u) {
        String h = u.getHost(), p = u.getPath() == null ? "" : u.getPath();
        if (h == null || !"https".equals(u.getScheme()) || !(h.equals("yandex.com.tr") || h.equals("yandex.com") || h.equals("yandex.ru"))) return false;
        return p.startsWith("/harita") || p.startsWith("/maps") || p.startsWith("/showcaptcha") || p.startsWith("/checkcaptcha") || p.startsWith("/legal");
    }

    private static String adres(KmHesap k) {
        String s = "https://yandex.com.tr/harita/?l=trf%2Ctrfe";
        return k.konumVar ? s + String.format(Locale.US, "&z=15&ll=%.5f%%2C%.5f", k.lon, k.lat) : s;
    }

    private void git() {
        if (!Depo.km(this).konumVar) { Toast.makeText(this, "Aracın konumu henüz bilinmiyor.", Toast.LENGTH_LONG).show(); return; }
        if (w != null && yuklendi) w.loadUrl(adres(Depo.km(this))); else yukle();
    }

    private void konumVer() {
        KmHesap k = Depo.km(this);
        if (w == null) return;
        w.evaluateJavascript(KONUM + (k.konumVar ? String.format(Locale.US, ";window.aeKonum&&aeKonum(%.6f,%.6f,%.0f,%.1f)", k.lat, k.lon,
                (SurusServisi.harita.yon() % 360 + 360) % 360, SurusServisi.hizKmh(this) / 3.6) : ""), null);
    }

    private void goster(String m) { bilgi.setText(m); bilgi.setVisibility(View.VISIBLE); }

    private void yukle() {
        String v = TelefonEs.vekil();
        if (v == null) { goster("iPhone bağlı değil.\nCarPlay bağlanınca buraya dokun."); return; }
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)) { goster("Bu araç ekranındaki sistem, sayfayı iPhone üzerinden açmayı desteklemiyor."); return; }
        bilgi.setVisibility(View.GONE);
        if (v.equals(gecit) && yuklendi) return;
        gecit = v;
        ProxyController.getInstance().setProxyOverride(new ProxyConfig.Builder().addProxyRule(v).build(), el::post, () -> {
            if (w == null) return;
            yuklendi = true;
            w.loadUrl(adres(Depo.km(this)));
        });
    }

    private final Runnable tik = new Runnable() {
        @Override public void run() { konumVer(); el.postDelayed(this, 2000); }
    };

    private void donus() { startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }

    @Override protected void onResume() {
        super.onResume();
        if (w == null) return;
        tamEkran();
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
        if (w != null) { w.onPause(); w.pauseTimers(); }
    }

    /** Harita sayfası çok bellek tutar: arkada iki dakika kalınca ya da bellek azalınca kapanır */
    private final Runnable kapan = this::finish;
    @Override protected void onStop() { super.onStop(); el.removeCallbacks(kapan); el.postDelayed(kapan, 120_000); }
    @Override public void onTrimMemory(int d) {
        super.onTrimMemory(d);
        if ((d == TRIM_MEMORY_RUNNING_LOW || d == TRIM_MEMORY_RUNNING_CRITICAL || d >= TRIM_MEMORY_BACKGROUND) && !hasWindowFocus()) finish();
    }

    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) tamEkran(); }

    @SuppressWarnings("deprecation")
    private void tamEkran() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    @Override public void onBackPressed() { donus(); }

    @Override protected void onDestroy() {
        el.removeCallbacksAndMessages(null);
        if (w != null) { ((ViewGroup) w.getParent()).removeView(w); w.resumeTimers(); w.destroy(); w = null; }
        super.onDestroy();
    }
}
