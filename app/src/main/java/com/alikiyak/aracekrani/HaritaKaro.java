package com.alikiyak.aracekrani;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Harita karolarını indirir, saklar (geçilen yollar internetsiz de görünür) ve koyu renge çevirir. */
class HaritaKaro implements HaritaCizici.Karolar {
    private static final String KIM = "AracEkrani/1.2 (+https://github.com/vc7zfjw2yc-coder/kontak-blueutooth1)";
    private static final long TAZE = 30L * 24 * 3600 * 1000, SINIR = 200L * 1024 * 1024;
    private final File yer;
    private final Runnable hazir;
    private final Handler ana = new Handler(Looper.getMainLooper());
    private final ExecutorService is = Executors.newFixedThreadPool(2, r -> new Thread(() -> {
        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);      // CarPlay'in sesi beklemesin
        r.run();
    }));
    private final LruCache<Long, Bitmap> bellek = new LruCache<>(36);   // 565, yaklaşık 4,5 MB
    private final Set<Long> bekleyen = new HashSet<>();
    private final Map<Long, Long> hatali = new HashMap<>();
    private final Paint koyu = new Paint();
    private final Map<Long, Long> istenen = new HashMap<>();     // ekranda eksik olanlar ve son istenme anı
    private volatile boolean agYok;
    /** Açık haritanın deposu; telefon karoları buraya yollar */
    static volatile HaritaKaro ben;

    HaritaKaro(Context c, Runnable hazir) {
        this.hazir = hazir;
        ben = this;
        yer = new File(c.getNoBackupFilesDir(), "harita");
        // Ters çevir, renkleri geri döndür, biraz karart
        ColorMatrix m = new ColorMatrix(new float[]{-1, 0, 0, 0, 255, 0, -1, 0, 0, 255, 0, 0, -1, 0, 255, 0, 0, 0, 1, 0});
        ColorMatrix h = new ColorMatrix(new float[]{
                -.574f, 1.43f, .144f, 0, 0, .426f, .43f, .144f, 0, 0, .426f, 1.43f, -.856f, 0, 0, 0, 0, 0, 1, 0});
        m.postConcat(h);
        m.postConcat(new ColorMatrix(new float[]{.9f, 0, 0, 0, 14, 0, .92f, 0, 0, 20, 0, 0, .95f, 0, 28, 0, 0, 0, 1, 0}));
        koyu.setColorFilter(new ColorMatrixColorFilter(m));
        is.execute(this::temizle);
    }

    @Override public String durum() {
        if (!agYok) return null;
        return TelefonEs.yakinda() ? "Harita iPhone'dan geliyor" : "Harita için iPhone bekleniyor";
    }

    /** Telefondan istenecek karolar ("x_y"). Aracın kendi interneti varsa boş. Ana iş parçacığında. */
    List<String> istek() {
        List<String> l = new ArrayList<>();
        if (!agYok) return l;
        long n = System.nanoTime();
        for (java.util.Iterator<Long> i = istenen.values().iterator(); i.hasNext(); ) if (n - i.next() > 5_000_000_000L) i.remove();
        for (Long k : istenen.keySet()) {
            if (l.size() == 12) break;
            if (bellek.get(k) == null) l.add((k >> 32) + "_" + k.intValue());
        }
        return l;
    }

    /** Telefonun indirdiği karo */
    void geldi(final int x, final int y, final byte[] d) {
        is.execute(() -> {
            Bitmap b = null;
            try { b = BitmapFactory.decodeByteArray(d, 0, d.length); } catch (RuntimeException | OutOfMemoryError ignored) { }
            if (b == null) return;
            yaz(new File(yer, x + "_" + y + ".png"), d);
            final Bitmap s = koyult(b);
            final long k = ((long) x << 32) | (y & 0xffffffffL);
            ana.post(() -> { bellek.put(k, s); hatali.remove(k); istenen.remove(k); hazir.run(); });
        });
    }

    /** Ana iş parçacığından çağrılır; karo hazır değilse arkada yükler ve null döner. */
    @Override public Bitmap al(final int x, final int y) {
        final long k = ((long) x << 32) | (y & 0xffffffffL);
        Bitmap b = bellek.get(k);
        if (b != null) return b;
        istenen.put(k, System.nanoTime());
        Long h = hatali.get(k);
        if (bekleyen.contains(k) || (h != null && System.nanoTime() - h < 20_000_000_000L)) return null;
        bekleyen.add(k);
        is.execute(() -> {
            Bitmap s = null;
            try { s = yukle(x, y); } catch (IOException | RuntimeException | OutOfMemoryError ignored) { }
            final Bitmap son = s;
            ana.post(() -> {
                bekleyen.remove(k);
                if (son == null) { if (hatali.size() > 500) hatali.clear(); hatali.put(k, System.nanoTime()); }
                else { hatali.remove(k); bellek.put(k, son); istenen.remove(k); }
                hazir.run();
            });
        });
        return null;
    }

    private Bitmap yukle(int x, int y) throws IOException {
        File f = new File(yer, x + "_" + y + ".png");
        boolean eski = f.exists();
        if (!eski || Math.abs(System.currentTimeMillis() - f.lastModified()) > TAZE) {
            try {
                byte[] d = indir(x, y);
                agYok = false;
                Bitmap b = BitmapFactory.decodeByteArray(d, 0, d.length);
                if (b != null) {
                    yaz(f, d);
                    return koyult(b);
                }
            } catch (IOException e) { agYok = true; if (!eski) throw e; }
        }
        Bitmap b = BitmapFactory.decodeFile(f.getPath());
        if (b == null) { f.delete(); return null; }
        return koyult(b);
    }

    private byte[] indir(int x, int y) throws IOException {
        HttpURLConnection h = (HttpURLConnection) new URL("https://tile.openstreetmap.org/" + HaritaCizici.Z + "/" + x + "/" + y + ".png").openConnection();
        try {
            h.setRequestProperty("User-Agent", KIM);
            h.setConnectTimeout(8000);
            h.setReadTimeout(10000);
            if (h.getResponseCode() != 200) throw new IOException("kod " + h.getResponseCode());
            InputStream in = h.getInputStream();
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            while ((n = in.read(b)) > 0 && o.size() < 2_000_000) o.write(b, 0, n);
            return o.toByteArray();
        } finally { h.disconnect(); }
    }

    private void yaz(File f, byte[] d) {
        yer.mkdirs();
        File g = new File(yer, f.getName() + ".yeni");
        try (FileOutputStream o = new FileOutputStream(g)) { o.write(d); } catch (IOException e) { g.delete(); return; }
        if (!g.renameTo(f)) g.delete();
    }

    private Bitmap koyult(Bitmap b) {
        Bitmap s = Bitmap.createBitmap(b.getWidth(), b.getHeight(), Bitmap.Config.RGB_565);
        synchronized (koyu) { new Canvas(s).drawBitmap(b, 0, 0, koyu); }
        b.recycle();
        return s;
    }

    private void temizle() {
        File[] l = yer.listFiles();
        if (l == null) return;
        long t = 0;
        for (File f : l) t += f.length();
        if (t < SINIR) return;
        final Map<File, Long> z = new HashMap<>();
        for (File f : l) z.put(f, f.lastModified());
        Arrays.sort(l, (a, b) -> Long.compare(z.get(a), z.get(b)));
        for (File f : l) { if (t < SINIR * 3 / 4) break; t -= f.length(); f.delete(); }
    }
}
