package com.alikiyak.aracekrani;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.SystemClock;
import android.util.Base64;
import android.util.LruCache;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Trafik renkleri: iPhone'un TomTom'dan aldığı saydam karolar (yakınlık 16). Yalnızca bellekte durur, iki dakikada bir yenilenir. */
final class TrafikKaro implements HaritaCizici.Karolar {
    static final TrafikKaro ben = new TrafikKaro();
    private static final long YENI = 120_000, BAYAT = 600_000, SOR = 12_000;
    private static final class Karo { Bitmap b; long t; }
    private final LruCache<Long, Karo> bellek = new LruCache<>(9);
    private final Map<Long, Long> gorulen = new HashMap<>(), soruldu = new HashMap<>();
    volatile boolean acik = true;

    private static long no(int x, int y) { return ((long) x << 32) | (y & 0xffffffffL); }

    /** Ana iş parçacığında; ekranda çizilecek karo */
    @Override public Bitmap al(int x, int y) {
        if (!acik) return null;
        long k = no(x, y), n = SystemClock.elapsedRealtime();
        gorulen.put(k, n);
        Karo r = bellek.get(k);
        return r != null && n - r.t < BAYAT ? r.b : null;
    }
    @Override public String durum() { return null; }

    /** Ekranda olup eksik ya da eskimiş karolar */
    List<String> istek() {
        List<String> l = new ArrayList<>();
        long n = SystemClock.elapsedRealtime();
        for (Iterator<Long> i = gorulen.values().iterator(); i.hasNext(); ) if (n - i.next() > 5000) i.remove();
        for (Iterator<Long> i = soruldu.values().iterator(); i.hasNext(); ) if (n - i.next() > SOR) i.remove();
        if (!acik) return l;
        for (Long k : gorulen.keySet()) {
            Karo r = bellek.get(k);
            if (l.size() == 6) break;
            if ((r != null && n - r.t < YENI) || soruldu.containsKey(k)) continue;
            soruldu.put(k, n);
            l.add((k >> 32) + "_" + k.intValue());
        }
        return l;
    }

    /** Ağ iş parçacığında çözülür, sonra ana iş parçacığında yerleştirilir */
    static Map<Long, Bitmap> coz(JSONObject o) {
        Map<Long, Bitmap> m = new HashMap<>();
        int n = 0;
        for (Iterator<String> i = o.keys(); i.hasNext() && n < 8; n++) {
            String ad = i.next();
            if (!ad.matches("\\d{1,5}_\\d{1,5}")) continue;
            try {
                byte[] d = Base64.decode(o.optString(ad), Base64.DEFAULT);
                BitmapFactory.Options s = new BitmapFactory.Options();
                s.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(d, 0, d.length, s);
                if (s.outWidth != 256 || s.outHeight != 256) continue;
                Bitmap b = BitmapFactory.decodeByteArray(d, 0, d.length);
                String[] p = ad.split("_");
                if (b != null) m.put(no(Integer.parseInt(p[0]), Integer.parseInt(p[1])), b);
            } catch (IllegalArgumentException | OutOfMemoryError ignored) { }
        }
        return m;
    }

    void koy(Map<Long, Bitmap> m) {
        for (Map.Entry<Long, Bitmap> e : m.entrySet()) {
            Karo k = new Karo();
            k.b = e.getValue(); k.t = SystemClock.elapsedRealtime();
            bellek.put(e.getKey(), k);
            soruldu.remove(e.getKey());
        }
    }
}
