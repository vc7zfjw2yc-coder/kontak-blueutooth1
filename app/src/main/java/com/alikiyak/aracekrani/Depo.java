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
        if (p.contains("dogruSaat")) Saat.hatirla(p.getLong("dogruSaat", 0), p.getLong("dogruEl", -1), android.os.SystemClock.elapsedRealtime(), System.currentTimeMillis());
        else Saat.sonBilinen(sonSaat, System.currentTimeMillis());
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

    // ---- iPhone'un bulduğu yolculuk yerleri ----
    private static YolYerleri yerler;
    static YolYerleri yolYerleri(Context c) {
        if (yerler != null) return yerler;
        YolYerleri y = new YolYerleri();
        try {
            org.json.JSONArray a = new org.json.JSONArray(c.getSharedPreferences("yolyer", Context.MODE_PRIVATE).getString("liste", "[]"));
            for (int i = 0; i < Math.min(a.length(), 300); i++) {
                org.json.JSONArray s = a.optJSONArray(i);
                if (s != null && s.length() == 6) y.ekle(s.optLong(0) * 1000, s.optLong(1) * 1000, s.optString(2), s.optString(3), s.optString(4), s.optString(5));
            }
        } catch (org.json.JSONException ignored) { }
        return yerler = y;
    }
    static void yolYerleriAl(Context c, org.json.JSONArray a, String iz) {
        c.getSharedPreferences("yolyer", Context.MODE_PRIVATE).edit().putString("liste", a.toString()).putString("iz", iz).apply();
        yerler = null;
    }
    static boolean yolYerleriEski(Context c, String iz) { return !iz.isEmpty() && !iz.equals(c.getSharedPreferences("yolyer", Context.MODE_PRIVATE).getString("iz", "")); }

    private static double say(SharedPreferences p, String a, double v) {
        try { return Double.parseDouble(p.getString(a, String.valueOf(v))); } catch (RuntimeException e) { return v; }
    }

    static void kaydet(Context c) {
        if (km == null) return;
        sonSaat = Saat.dogrulandi ? Saat.simdi() : Math.max(sonSaat, Saat.simdi());     // yanlışlıkla ileri yazılmış saat kalıcı olmasın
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
        if (Saat.dogrulandi) e.putLong("dogruSaat", Saat.simdi()).putLong("dogruEl", android.os.SystemClock.elapsedRealtime());
        if (km.konumVar) e.putString("lat", "" + km.lat).putString("lon", "" + km.lon);
        e.apply();
        if (km.gecmisDegisti) {
            km.gecmisDegisti = false;
            c.getSharedPreferences("gecmis", Context.MODE_PRIVATE).edit().putString("liste", km.gecmisYaz()).apply();
        }
    }
}
