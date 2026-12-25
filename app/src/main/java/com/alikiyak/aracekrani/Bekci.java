package com.alikiyak.aracekrani;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Debug;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Ekran iki saniyeden uzun cevap vermezse o an ne yapıldığını kaydeder; Ayarlar → Cihaz bilgisi'nde görünür. */
class Bekci extends Thread {
    private final Context c;
    private volatile boolean dur;
    private volatile long cevap;

    Bekci(Context c) { super("bekci"); this.c = c.getApplicationContext(); setDaemon(true); }
    void kapat() { dur = true; interrupt(); }

    @Override public void run() {
        Handler ana = new Handler(Looper.getMainLooper());
        while (!dur) {
            long t = SystemClock.uptimeMillis();
            cevap = 0;
            ana.post(() -> cevap = SystemClock.uptimeMillis());
            String iz = null;
            while (!dur && cevap == 0) {
                if (!bekle(250)) return;
                if (iz == null && SystemClock.uptimeMillis() - t > 2000) iz = iz();
            }
            if (iz != null && !dur) yaz(iz, cevap - t);
            if (!bekle(1000)) return;
        }
    }

    private boolean bekle(long ms) { try { Thread.sleep(ms); return true; } catch (InterruptedException e) { return false; } }

    private String iz() {
        StringBuilder s = new StringBuilder();
        StackTraceElement[] l = Looper.getMainLooper().getThread().getStackTrace();
        for (int i = 0, n = 0; i < l.length && n < 9; i++) {
            boolean biz = l[i].getClassName().startsWith("com.alikiyak");
            if (i < 4 || biz) { s.append(l[i].getClassName().replaceAll(".*\\.", "")).append('.').append(l[i].getMethodName()).append(':').append(l[i].getLineNumber()).append('\n'); n++; }
        }
        return s.toString();
    }

    private void yaz(String iz, long sure) {
        String m = "";
        try {
            ActivityManager.MemoryInfo b = new ActivityManager.MemoryInfo();
            ((ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(b);
            m = "boş bellek " + b.availMem / 1048576 + " MB" + (b.lowMemory ? " (az)" : "") + ", bizim " + Debug.getPss() / 1024 + " MB\n";
        } catch (RuntimeException ignored) { }
        android.content.SharedPreferences a = Depo.ayar(c);
        a.edit().putInt("donmaSay", a.getInt("donmaSay", 0) + 1)
                .putString("donma", new SimpleDateFormat("dd.MM HH:mm:ss", Locale.US).format(new Date(Saat.simdi())) + ", " + sure / 1000 + " sn\n" + m + iz).apply();
    }

    static String rapor(Context c) {
        android.content.SharedPreferences a = Depo.ayar(c);
        int n = a.getInt("donmaSay", 0);
        return n == 0 ? "Donma kaydı: yok" : "Donma kaydı: " + n + " kez, sonuncusu " + a.getString("donma", "");
    }
}
