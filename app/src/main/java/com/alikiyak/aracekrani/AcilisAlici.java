package com.alikiyak.aracekrani;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;

/** Ekran açılınca uygulamayı başlatır. Android 10+ için "üstte gösterme" izni gerekir. */
public class AcilisAlici extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        SurusServisi.kayit(c, "açılış yayını geldi");
        if (!Depo.ayar(c).getBoolean("acilis", true)) return;
        if (SurusServisi.izin(c)) {                 // servis, ekran öne gelene kadar dener
            SurusServisi.acilisIste = true;
            SurusServisi.baslat(c);
        }
        if (Build.VERSION.SDK_INT >= 29 && !Settings.canDrawOverlays(c)) return;
        try {
            c.startActivity(new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (RuntimeException ignored) { }
    }
}
