package com.alikiyak.aracekrani;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.provider.Settings;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;

/** Uzaktan panel: ekranda görünenleri iPhone'a verir, oradan gelen ayarları uygular. Ana iş parçacığında çalışır. */
final class Pano {
    private Pano() { }
    private static final EkranCizici z = new EkranCizici();
    private static String kutuIzi;
    private static String sonKimlik = "", sonCevap = "";

    static JSONObject ekran(Context c) throws JSONException {
        SharedPreferences a = Depo.ayar(c);
        kutuYenile(c, a);
        MainActivity.veri(c, z);
        KmHesap k = Depo.km(c);
        android.util.DisplayMetrics d = c.getResources().getDisplayMetrics();
        JSONObject o = new JSONObject()
                .put("w", Math.max(d.widthPixels, d.heightPixels)).put("h", Math.min(d.widthPixels, d.heightPixels))
                .put("surum", surum(c))
                .put("hiz", yuv(SurusServisi.hizKmh(c), 10)).put("gps", z.gps).put("gpsAd", z.gpsAd).put("sinir", z.sinir)
                .put("bugun", z.bugun).put("ay", z.ay).put("toplam", z.toplam).put("km", Math.round(k.toplam / 1000)).put("oran", yuv(k.oran, 10000))
                .put("yol", z.yol).put("sure", z.sure).put("ort", z.ort).put("enYuksek", z.enYuksek).put("ham", z.ham).put("yolda", k.simdi != null)
                .put("haritaAlt", z.haritaAlt).put("ad", new JSONArray(java.util.Arrays.asList(bos(z.ad))))
                .put("yakitKm", dizi(z.yakitKm)).put("yakitAlt", dizi(z.yakitAlt)).put("tuketim", dizi(z.tuketim)).put("tlKm", dizi(z.tlKm))
                .put("simge", kutuIzi.hashCode())
                .put("arac", new JSONObject().put("ad", z.aracAd).put("plaka", z.plaka))
                .put("canli", a.getBoolean("canli", true)).put("kuzey", a.getBoolean("kuzey", false))
                .put("balon", a.getBoolean("balon", true)).put("acilis", a.getBoolean("acilis", true)).put("ust", Settings.canDrawOverlays(c));
        if (z.lpg != null) o.put("lpg", new JSONArray(java.util.Arrays.asList(z.lpg))).put("lpgAz", z.lpgAz);
        if (z.benzin != null) o.put("benzin", new JSONArray(java.util.Arrays.asList(z.benzin))).put("benzinAz", z.benzinAz);
        if (z.obd != null) o.put("obd", new JSONArray(java.util.Arrays.asList(z.obd))).put("ariza", z.ariza);
        o.put("hizAd", z.hizAd);
        if (k.konumVar) o.put("lat", yuv(k.lat, 1e6)).put("lon", yuv(k.lon, 1e6)).put("yon", Math.round(SurusServisi.harita.yon()));
        // Tutar ve trafik: bu yolculuk ve bugün; süreler ms, ölçülmediyse trafik -1
        long n = Saat.simdi();
        long[] gs = k.gunSure(k.gun(n));
        KmHesap.Yolculuk sy = k.simdi != null ? k.simdi : k.gecmis.isEmpty() ? null : k.gecmis.get(0);
        o.put("yolTl", z.yolTl).put("gunTl", z.gunTl).put("ayTl", z.ayTl).put("gunTr", new JSONArray().put(gs[0]).put(gs[1]));
        if (k.simdi != null) o.put("yolTr", new JSONArray().put(k.sure(k.simdi)).put(k.trafik(k.simdi)));
        // Biten yolculuklar değişmez: panel saniyede bir bakarken yeniden hesaplanmasın
        String iz = k.gecmis.size() + "_" + (sy == null ? 0 : sy.bas) + "_" + k.kmTl();
        if (yollar == null || !iz.equals(yolIz) || Math.abs(n - yolT) > 60_000) { yollar = yollar(c, k); yolIz = iz; yolT = n; }
        JSONArray y = yollar;
        JSONArray f = new JSONArray();
        for (int i = 0; i < Math.min(8, k.yakitlar.size()); i++) {
            KmHesap.Yakit g = k.yakitlar.get(i);
            f.put(new JSONArray().put(g.tur).put(g.saat).put(Math.round(g.metre / 1000)).put(yuv(g.litre, 100)));
        }
        return o.put("yollar", y).put("yakitlar", f);
    }

    private static JSONArray yollar;
    private static String yolIz;
    private static long yolT;
    /** {başlangıç, bitiş, metre, ortalama, en yüksek, süre, trafikte, tutar, kalkış yeri, varış yeri} */
    private static JSONArray yollar(Context c, KmHesap k) throws JSONException {
        YolYerleri yy = Depo.yolYerleri(c);
        JSONArray l = new JSONArray();
        for (int i = 0; i < Math.min(20, k.gecmis.size()); i++) {
            KmHesap.Yolculuk g = k.gecmis.get(i), onceki = i + 1 < k.gecmis.size() ? k.gecmis.get(i + 1) : null, sonraki = i > 0 ? k.gecmis.get(i - 1) : k.simdi;
            l.put(new JSONArray().put(g.bas).put(g.son).put(Math.round(g.metre)).put(Math.round(g.ortalama())).put(g.enYuksek > 200 ? 0 : Math.round(g.enYuksek))
                    .put(k.sure(g)).put(k.trafik(g)).put(yuv(k.tutar(g), 10)).put(YolYerleri.yazi(yy.bas(g, onceki), true)).put(YolYerleri.yazi(yy.son(g, sonraki), true)));
        }
        return l;
    }

    /** Seçili dört uygulamanın simgesi, 72 piksel PNG */
    static JSONArray simgeler(Context c) {
        kutuYenile(c, Depo.ayar(c));
        JSONArray l = new JSONArray();
        for (Bitmap b : z.simge) {
            if (b == null) { l.put(""); continue; }
            Bitmap k = Bitmap.createScaledBitmap(b, 72, 72, true);
            ByteArrayOutputStream s = new ByteArrayOutputStream();
            k.compress(Bitmap.CompressFormat.PNG, 100, s);
            l.put(Base64.encodeToString(s.toByteArray(), Base64.NO_WRAP));
        }
        Bitmap m = AracKart.logo(c);                            // beşinci: marka logosu
        if (m != null) {
            ByteArrayOutputStream s = new ByteArrayOutputStream();
            m.compress(Bitmap.CompressFormat.PNG, 100, s);
            l.put(Base64.encodeToString(s.toByteArray(), Base64.NO_WRAP));
        } else l.put("");
        return l;
    }

    /** {id, ad, deger}: cevap {id, mesaj}; mesaj boşsa yapıldı. Aynı komut iki kez gelirse yeniden yapılmaz. */
    static JSONObject komut(Context c, JSONObject o) throws JSONException {
        String id = o.optString("id"), ad = o.optString("ad");
        if (id.isEmpty()) return null;
        if (!id.equals(sonKimlik)) {
            String m;
            try { m = uygula(c, ad, o); } catch (RuntimeException e) { m = "Yapılamadı."; }
            sonKimlik = id;
            sonCevap = m == null ? "" : m;
            Depo.kaydet(c);
            MainActivity.yenile();
        }
        return new JSONObject().put("id", id).put("mesaj", sonCevap);
    }

    private static String uygula(Context c, String ad, JSONObject o) {
        SharedPreferences a = Depo.ayar(c);
        KmHesap k = Depo.km(c);
        switch (ad) {
            case "km":
                int km = o.optInt("deger", 0);
                if (km < 1 || km > 9_999_999) return "Km geçersiz.";
                k.gostergeGir(km);
                return null;
            case "sinir":
                int s = o.optInt("deger", -1);
                if (s < 0 || s > 200) return "Hız sınırı geçersiz.";
                a.edit().putInt("sinir", s).apply();
                return null;
            case "canli": case "kuzey": case "balon": case "acilis":
                a.edit().putBoolean(ad, o.optBoolean("deger")).apply();
                return null;
            case "yolBitir":
                k.bitir();
                return null;
            case "hedef":                                       // iPhone'da seçilen yer
                return Hedefler.telefondan(c, o.optJSONObject("deger"));
            case "dokun":
                return MainActivity.uzaktanDokun(o.optInt("deger", -1));
            default:
                return "Araçtaki sürüm bu ayarı bilmiyor.";
        }
    }

    private static void kutuYenile(Context c, SharedPreferences a) {
        String iz = a.getString("kutu0", "") + "|" + a.getString("kutu1", "") + "|" + a.getString("kutu2", "") + "|" + a.getString("kutu3", "") + "|" + AracKart.no(c);
        if (iz.equals(kutuIzi)) return;
        MainActivity.kutular(c, z);
        kutuIzi = iz;
    }
    private static String surum(Context c) {
        try { return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName; } catch (android.content.pm.PackageManager.NameNotFoundException e) { return ""; }
    }
    private static double yuv(double v, double n) { return Double.isNaN(v) || Double.isInfinite(v) ? 0 : Math.round(v * n) / n; }
    private static String[] bos(String[] l) {
        String[] r = new String[l.length];
        for (int i = 0; i < l.length; i++) r[i] = l[i] == null ? "" : l[i];
        return r;
    }
    private static JSONArray dizi(String[] l) { return new JSONArray(java.util.Arrays.asList(bos(l))); }
}
