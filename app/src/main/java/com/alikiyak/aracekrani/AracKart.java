package com.alikiyak.aracekrani;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/** Aracın adı, plakası ve marka logosu; hepsi iPhone'dan gelir. Ana iş parçacığında çalışır. */
final class AracKart {
    private AracKart() { }
    private static Bitmap logo;
    private static boolean okundu;

    static int no(Context c) { return Depo.ayar(c).getInt("logoNo", 0); }
    private static File dosya(Context c) { return new File(c.getFilesDir(), "logo.png"); }

    static Bitmap logo(Context c) {
        if (!okundu) { okundu = true; logo = no(c) == 0 ? null : BitmapFactory.decodeFile(dosya(c).getPath()); }
        return logo;
    }

    /** Ad ve plakayı alır; logo değişmişse true döner, telefon onu ayrıca yollar */
    static boolean al(Context c, JSONObject o) {
        if (!o.has("logoNo")) return false;                     // telefonun sürümü eski
        SharedPreferences a = Depo.ayar(c);
        String ad = kes(o.optString("ad")), pl = kes(o.optString("plaka"));
        if (!ad.equals(a.getString("aracAd", "")) || !pl.equals(a.getString("aracPlaka", "")))
            a.edit().putString("aracAd", ad).putString("aracPlaka", pl).apply();
        int n = o.optInt("logoNo");
        if (n == no(c)) return false;
        if (n != 0) return true;
        a.edit().putInt("logoNo", 0).apply();
        logo = null; okundu = true;
        dosya(c).delete();
        return false;
    }

    static void logoAl(Context c, JSONObject o) {
        int n = o.optInt("logoNo");
        if (n == 0) return;
        Bitmap b = null;
        try {
            byte[] d = Base64.decode(o.optString("logo"), Base64.DEFAULT);
            BitmapFactory.Options s = new BitmapFactory.Options();
            s.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(d, 0, d.length, s);
            if (s.outWidth > 0 && s.outHeight > 0 && s.outWidth <= 512 && s.outHeight <= 512) {
                b = BitmapFactory.decodeByteArray(d, 0, d.length);
                try (FileOutputStream f = new FileOutputStream(dosya(c))) { f.write(d); }
            }
        } catch (IllegalArgumentException | IOException ignored) { }
        logo = b; okundu = true;
        Depo.ayar(c).edit().putInt("logoNo", n).apply();        // bozuksa da yeniden istenmesin
    }

    private static String kes(String s) { s = s.trim(); return s.length() > 40 ? s.substring(0, 40) : s; }
}
