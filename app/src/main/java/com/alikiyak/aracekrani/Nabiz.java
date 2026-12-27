package com.alikiyak.aracekrani;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;

/**
 * Bu araç ekranı kontak kapanınca uyur ve uygulamayı kapatır; uyanınca da haber vermez.
 * Dakikada bir çalan alarm uykuda birikir, uyanınca hemen gelir ve uygulamayı yeniden başlatır.
 */
public class Nabiz extends BroadcastReceiver {
    private static PendingIntent niyet(Context c, int bayrak) {
        return PendingIntent.getBroadcast(c, 7, new Intent(c, Nabiz.class), bayrak | PendingIntent.FLAG_IMMUTABLE);
    }

    static void kur(Context c) {
        SharedPreferences a = Depo.ayar(c);
        // Sistem uygulamayı "zorla durdurmuşsa" alarmı da siler; kayıtta görünsün
        if (a.getBoolean("nabiz", false) && niyet(c, PendingIntent.FLAG_NO_CREATE) == null) SurusServisi.kayit(c, "zorla durdurulmuş, alarm silinmiş");
        a.edit().putBoolean("nabiz", true).apply();
        try {
            ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).setRepeating(AlarmManager.ELAPSED_REALTIME,
                    SystemClock.elapsedRealtime() + 60000, 60000, niyet(c, PendingIntent.FLAG_UPDATE_CURRENT));
        } catch (RuntimeException e) { SurusServisi.kayit(c, "alarm kurulamadı"); }
    }

    /** Uygulama sağken yazılır; sonraki açılışta ne kadar uyunduğu buradan bulunur */
    static void yaz(Context c) {
        Depo.ayar(c).edit().putLong("canliEl", SystemClock.elapsedRealtime()).putLong("canliUp", SystemClock.uptimeMillis()).apply();
    }

    static boolean ekranAcik(Context c) {
        PowerManager p = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
        return p == null || p.isInteractive();
    }

    @Override public void onReceive(Context c, Intent i) {
        if (SurusServisi.calisiyor()) return;
        SharedPreferences a = Depo.ayar(c);
        long el = SystemClock.elapsedRealtime() - a.getLong("canliEl", 0), uyku = el - (SystemClock.uptimeMillis() - a.getLong("canliUp", 0));
        boolean acik = ekranAcik(c), yeni = acik && (uyku > 15000 || el > 100000);
        SurusServisi.kayit(c, "alarm: uygulama " + el / 1000 + " sn kapalı, " + Math.max(0, uyku / 1000) + " sn uyku, ekran " + (acik ? "açık" : "kapalı"));
        if (yeni && a.getBoolean("acilis", true)) SurusServisi.acilisIste = true;
        SurusServisi.baslat(c);
        if (!yeni || !a.getBoolean("acilis", true) || (Build.VERSION.SDK_INT >= 29 && !Settings.canDrawOverlays(c))) return;
        try { c.startActivity(new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (RuntimeException ignored) { }
    }
}
