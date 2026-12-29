package com.alikiyak.aracekrani;

import android.content.Context;
import android.content.SharedPreferences;

/** Kayıtlar ve ayarlar. */
final class Depo {
    private static KmHesap km;
    private static long sonSaat;
    private Depo() { }

    static SharedPreferences ayar(Context c) { return c.getSharedPreferences("ayar", Context.MODE_PRIVATE); }
    private static SharedPreferences kayit(Context c) { return c.getSharedPreferences("km", Context.MODE_PRIVATE); }

    static KmHesap km(Context c) {
        if (km != null) return km;
        SharedPreferences p = kayit(c);
        sonSaat = p.getLong("saat", 0);
        Saat.sonBilinen(sonSaat, System.currentTimeMillis());
        KmHesap k = new KmHesap();
        k.toplam = say(p, "toplam", 0);
        k.oran = say(p, "oran", 1);
        k.sonAyar = say(p, "sonAyar", -1);
        k.telEl = say(p, "telEl", -1);
        k.elleGirildi = p.getBoolean("elleGirildi", false);
        k.hamBeri = say(p, "hamBeri", 0);
        k.elleFark = say(p, "elleFark", 0);
        k.elleSaat = p.getLong("elleSaat", 0);
        k.ayBas = say(p, "ayBas", 0);
        k.ayAd = p.getString("ayAd", "");
        k.hamToplam = say(p, "hamToplam", 0);
        k.lat = say(p, "lat", 0);
        k.lon = say(p, "lon", 0);
        k.konumVar = p.contains("lat");
        k.motorSaat = p.getLong("motorSaat", 0);
        k.motorEl = p.getLong("motorEl", -1);
        k.yolEl = p.getLong("yolEl", -1);
        k.simdi = KmHesap.yolOku(p.getString("simdi", ""));
        k.gunOku(p.getString("gunler", ""));
        k.yakitOku(p.getString("yakit", ""));
        k.gecmisOku(c.getSharedPreferences("gecmis", Context.MODE_PRIVATE).getString("liste", ""));
        km = k;
        return k;
    }

    private static double say(SharedPreferences p, String a, double v) {
        try { return Double.parseDouble(p.getString(a, String.valueOf(v))); } catch (RuntimeException e) { return v; }
    }

    static void kaydet(Context c) {
        if (km == null) return;
        sonSaat = Math.max(sonSaat, Saat.simdi());
        SharedPreferences.Editor e = kayit(c).edit().putLong("saat", sonSaat)
                .putString("toplam", "" + km.toplam).putString("oran", "" + km.oran)
                .putString("sonAyar", "" + km.sonAyar).putString("hamBeri", "" + km.hamBeri)
                .putString("hamToplam", "" + km.hamToplam)
                .putString("simdi", km.simdi == null ? "" : KmHesap.yolYaz(km.simdi))
                .putLong("motorSaat", km.motorSaat).putLong("motorEl", km.motorEl).putLong("yolEl", km.yolEl)
                .putString("gunler", km.gunYaz())
                .putString("yakit", km.yakitYaz())
                .putString("elleFark", "" + km.elleFark).putLong("elleSaat", km.elleSaat)
                .putString("ayBas", "" + km.ayBas).putString("ayAd", km.ayAd)
                .putString("telEl", "" + km.telEl).putBoolean("elleGirildi", km.elleGirildi);
        if (km.konumVar) e.putString("lat", "" + km.lat).putString("lon", "" + km.lon);
        e.apply();
        if (km.gecmisDegisti) {
            km.gecmisDegisti = false;
            c.getSharedPreferences("gecmis", Context.MODE_PRIVATE).edit().putString("liste", km.gecmisYaz()).apply();
        }
    }
}
