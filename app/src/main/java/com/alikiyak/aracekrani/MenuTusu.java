package com.alikiyak.aracekrani;

import android.app.AppOpsManager;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.os.Handler;
import android.os.Process;
import android.os.SystemClock;
import android.provider.Settings;

import java.util.HashSet;
import java.util.Set;

/**
 * Bu araç ekranında MENU tuşu varsayılan ana ekranı değil üreticininkini açıyor. Tuş yayını ya da
 * üreticinin ekranının öne geldiği görülünce Araç Ekranı açılır. Araç Ekranı açıkken basılırsa karışılmaz:
 * böylece ikinci basışta üreticinin ekranına ulaşılır.
 */
final class MenuTusu extends BroadcastReceiver {
    private final Context c;
    private final Handler el;
    private final Runnable ac, perde;
    private final Set<String> ekranlar = new HashSet<>();
    private long sonBasis = -100000, basildi = -100000, bakilan, bizdeT = -100000;
    private String onde = "";

    MenuTusu(Context c, Handler el, Runnable ac, Runnable perde) {
        this.c = c; this.el = el; this.ac = ac; this.perde = perde;
        for (ResolveInfo r : c.getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0))
            if (!r.activityInfo.packageName.equals(c.getPackageName())) ekranlar.add(r.activityInfo.packageName);
        ekranlar.remove("com.android.settings");
        try { c.registerReceiver(this, new IntentFilter(Intent.ACTION_CLOSE_SYSTEM_DIALOGS)); } catch (RuntimeException ignored) { }
    }

    void kapat() { el.removeCallbacks(dene); try { c.unregisterReceiver(this); } catch (RuntimeException ignored) { } }

    static boolean izin(Context c) {
        AppOpsManager a = (AppOpsManager) c.getSystemService(Context.APP_OPS_SERVICE);
        try { return a != null && a.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), c.getPackageName()) == AppOpsManager.MODE_ALLOWED; }
        catch (RuntimeException e) { return false; }
    }

    private boolean acik() {
        return Depo.ayar(c).getBoolean("menuTusu", true) && (Build.VERSION.SDK_INT < 29 || Settings.canDrawOverlays(c));
    }
    /** Ekranımız şu an ya da az önce açık mıydı */
    private boolean bizdeydi() { return SurusServisi.ekranOnde || SystemClock.elapsedRealtime() - bizdeT < 1500; }

    @Override public void onReceive(Context x, Intent i) {
        if (!"homekey".equals(i.getStringExtra("reason")) || !acik()) return;
        long n = SystemClock.elapsedRealtime();
        if (n - sonBasis < 700) return;                     // aynı basış iki kez bildirilebilir
        sonBasis = n;
        boolean biz = bizdeydi() || SurusServisi.perdeVar();
        SurusServisi.kayit(c, "MENU tuşu" + (biz ? ", bizdeydi" : ""));
        if (!biz) { baslat(); return; }
        if (SurusServisi.perdeVar()) vazgecT = n;           // sıradaki açılış iptal
        birak();
        SurusServisi.perdeKaldir();
    }

    private static long vazgecT = -100000;
    /** Üst üste iki kez basıldı: Android'in beklettiği açılış geldiğinde geri çekil */
    static boolean vazgecildi() {
        boolean v = SystemClock.elapsedRealtime() - vazgecT < 7000;
        vazgecT = -100000;
        return v;
    }
    void acildi() {
        long s = SystemClock.elapsedRealtime() - basildi;
        if (s < 15000) SurusServisi.kayit(c, "MENU sonrası " + String.format(java.util.Locale.US, "%.1f", s / 1000.0) + " sn'de açıldı");
        basildi = -100000;
        birak();
    }

    private void baslat() { perde.run(); vazgecT = -100000; basildi = SystemClock.elapsedRealtime(); el.removeCallbacks(dene); el.postDelayed(dene, 250); }
    void birak() { el.removeCallbacks(dene); }

    /** Android, ana ekran tuşundan sonra uygulama açmayı 5 saniye bekletir; o sırada perde görünür */
    private final Runnable dene = new Runnable() {
        @Override public void run() {
            if (SurusServisi.ekranOnde || SystemClock.elapsedRealtime() - basildi > 8000) return;
            ac.run();
            el.postDelayed(this, 2600);
        }
    };

    /** Saniyede bir: tuş yayını gelmiyorsa öne gelen ekrana bakılır; "kullanım erişimi" izni ister */
    void bak() {
        if (SurusServisi.ekranOnde) { bizdeT = SystemClock.elapsedRealtime(); onde = c.getPackageName(); bakilan = System.currentTimeMillis(); return; }
        if (!acik() || !izin(c)) return;
        UsageStatsManager u = (UsageStatsManager) c.getSystemService(Context.USAGE_STATS_SERVICE);
        long n = System.currentTimeMillis();
        if (u == null) return;
        String yeni = null;
        try {
            UsageEvents l = u.queryEvents(bakilan > 0 && n - bakilan > 0 && n - bakilan < 60000 ? bakilan : n - 3000, n + 1000);
            UsageEvents.Event e = new UsageEvents.Event();
            while (l != null && l.hasNextEvent()) { l.getNextEvent(e); if (e.getEventType() == UsageEvents.Event.MOVE_TO_FOREGROUND) yeni = e.getPackageName(); }
        } catch (RuntimeException ignored) { return; }
        bakilan = n;
        if (yeni == null || yeni.equals(onde)) return;
        boolean biz = onde.equals(c.getPackageName());
        onde = yeni;
        if (ekranlar.contains(yeni) && !biz) { SurusServisi.kayit(c, "üretici ekranı öne geldi"); baslat(); }
    }
}
