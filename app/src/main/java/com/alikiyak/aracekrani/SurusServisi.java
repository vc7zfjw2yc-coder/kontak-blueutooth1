package com.alikiyak.aracekrani;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.PixelFormat;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

/** GPS'i dinler, km'yi yazar; başka uygulama açıkken (CarPlay) küçük göstergeyi gösterir. */
public class SurusServisi extends Service implements LocationListener {
    static long sonNokta = -100000;      // SystemClock.elapsedRealtime
    static boolean ekranOnde;
    static final HaritaCizici harita = new HaritaCizici();
    static boolean videoAcik;            // YouTube açıldı; araç yürüyünce ana ekrana dönülür
    private static SurusServisi ben;

    private final Handler el = new Handler(Looper.getMainLooper());
    private KmHesap km;
    private LocationManager lm;
    private boolean dinliyor;
    private long sonKayit;
    private WindowManager wm;
    private Balon balon;
    private TelefonEs es;

    static boolean izin(Context c) {
        return c.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    static void baslat(Context c) {
        if (!izin(c)) return;
        Intent i = new Intent(c, SurusServisi.class);
        try {
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i); else c.startService(i);
        } catch (RuntimeException ignored) { }
    }

    static boolean gpsVar() { return SystemClock.elapsedRealtime() - sonNokta < 5000; }
    /** Aracın GPS'i yoksa iPhone'unki */
    static boolean hizVar() { return ObdOku.hiz() >= 0 || gpsVar() || TelefonEs.konumVar(); }
    /** Önce aracın kendi hızı (OBD), yoksa GPS, o da yoksa iPhone */
    static double hizKmh(Context c) { int o = ObdOku.hiz(); return o >= 0 ? o : gpsVar() ? Depo.km(c).hiz * 3.6 : TelefonEs.gpsHizi(); }

    /** Araç ekranının GPS'i geç açılabildiği için telefonun hızına da bakar */
    static double hareketKmh(Context c) { return Math.max(hizKmh(c), TelefonEs.telefonHizi()); }

    static void onde(boolean o) {
        ekranOnde = o;
        if (ben == null) return;
        if (o) { ben.menu.acildi(); ben.el.postDelayed(SurusServisi::perdeKaldir, 350); }
        ben.balonGuncelle();
    }

    private Bekci bekci;
    private ObdOku obd;

    @Override public void onCreate() {
        super.onCreate();
        ben = this;
        km = Depo.km(this);
        if (km.konumVar) harita.konum(km.lat, km.lon, 0, Double.NaN, SystemClock.elapsedRealtime());
        harita.rota = Rota.ben;
        Hedefler.yukle(this);
        lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        es = new TelefonEs(this, el);
        es.start();
        obd = new ObdOku(this);
        obd.start();
        bekci = new Bekci(this);
        bekci.start();
        IntentFilter f = new IntentFilter(Intent.ACTION_SCREEN_ON);
        f.addAction(Intent.ACTION_SCREEN_OFF);
        try { registerReceiver(uyku, f); } catch (RuntimeException ignored) { }
        kayit(this, "servis başladı, cihaz " + SystemClock.elapsedRealtime() / 60000 + " dk önce açılmış");
        Nabiz.kur(this);
        menu = new MenuTusu(this, el, this::anaEkran, this::perdeAc);
        if (SystemClock.elapsedRealtime() < 180000) acilisIste = true;      // cihaz yeni açılmış
    }

    @Override public int onStartCommand(Intent i, int f, int id) {
        try { startForeground(1, bildirim()); } catch (RuntimeException e) { stopSelf(); return START_NOT_STICKY; }
        dinle();
        el.removeCallbacks(tik);
        el.post(tik);
        if (acilisIste) { acilisIste = false; if (acilisT < 0) acilis("açılışta başladı"); }
        return START_STICKY;
    }

    // ---- araç açılınca öne gelme ----
    /** Üreticinin menüsü açılışta üste çıkabildiği için ekran bir süre denenir; dokunulunca bırakılır */
    private static final long DENE = 45000;
    static boolean acilisIste;
    static boolean calisiyor() { return ben != null; }
    private boolean acikti = true;
    private MenuTusu menu;
    private static long acilisT = -1000000;
    private long kapandi = -1, sonTik;
    private int deneme;

    private final BroadcastReceiver uyku = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            long n = SystemClock.elapsedRealtime();
            if (Intent.ACTION_SCREEN_OFF.equals(i.getAction())) { kapandi = n; return; }
            if (kapandi >= 0 && n - kapandi > 20000) acilis("ekran uyandı");
            kapandi = -1;
        }
    };

    private void acilis(String neden) {
        if (!Depo.ayar(this).getBoolean("acilis", true)) return;
        if (Build.VERSION.SDK_INT >= 29 && !Settings.canDrawOverlays(this)) { kayit(this, neden + ", izin yok"); return; }
        kayit(this, neden);
        acilisT = SystemClock.elapsedRealtime();
        deneme = 0;
        el.removeCallbacks(oneGel);
        el.post(oneGel);
    }

    private final Runnable oneGel = new Runnable() {
        @Override public void run() {
            if (ekranOnde) {
                // CarPlay biraz sonra bağlanıp üste çıkabildiği için süre dolana kadar bakılır
                if (SystemClock.elapsedRealtime() - acilisT > DENE) { kayit(SurusServisi.this, "ekranda kaldı, " + deneme + " deneme"); return; }
            } else {
                if (SystemClock.elapsedRealtime() - acilisT > DENE) { kayit(SurusServisi.this, "öne gelemedi, " + deneme + " deneme"); return; }
                deneme++;
                anaEkran();
            }
            el.postDelayed(this, 2000);
        }
    };

    /** Kullanıcı bir şeye dokundu: artık öne gelmeye çalışma */
    static void acilisBirak() { if (ben != null) { ben.el.removeCallbacks(ben.oneGel); ben.menu.birak(); } }

    /** Son açılışlarda ne olduğu; Ayarlar → Cihaz bilgisi'nde görünür */
    static void kayit(Context c, String s) {
        String e = new java.text.SimpleDateFormat("dd.MM HH:mm:ss", java.util.Locale.US).format(new java.util.Date(Saat.simdi())) + "  " + s;
        String[] l = (Depo.ayar(c).getString("acilisKayit", "") + "\n" + e).trim().split("\n");
        StringBuilder b = new StringBuilder();
        for (int i = Math.max(0, l.length - 12); i < l.length; i++) b.append(l[i]).append('\n');
        Depo.ayar(c).edit().putString("acilisKayit", b.toString().trim()).apply();
    }

    private void dinle() {
        if (dinliyor || lm == null || !izin(this)) return;
        try {
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0, this, Looper.getMainLooper());
            dinliyor = true;
        } catch (SecurityException | IllegalArgumentException ignored) { }
    }

    private boolean onceOnde = true;
    private final Runnable tik = new Runnable() {
        @Override public void run() {
            dinle();
            if (!gpsVar()) km.bosluk = true;
            km.bostaKontrol(Saat.simdi());
            long n = SystemClock.elapsedRealtime();
            // Kontak kapanınca cihaz uyur, uygulama da durur: bu sayaç o kadar süre yazılmamıştır
            long canli = Depo.ayar(SurusServisi.this).getLong("canliEl", 0);
            if (canli > 0 && n > canli) km.uyandi(n - canli, n - canli - (SystemClock.uptimeMillis() - Depo.ayar(SurusServisi.this).getLong("canliUp", 0)), Saat.simdi(), n);
            else if (canli > n) { km.yenidenAcildi(); Nabiz.yaz(SurusServisi.this); }
            if (km.bitisNeden != null) { kayit(SurusServisi.this, km.bitisNeden); km.bitisNeden = null; }
            // CarPlay öndeyken onun sesi ve görüntüsü önceliklidir
            if (onceOnde != ekranOnde) { onceOnde = ekranOnde; android.os.Process.setThreadPriority(ekranOnde ? android.os.Process.THREAD_PRIORITY_DEFAULT : android.os.Process.THREAD_PRIORITY_BACKGROUND); }
            ObdOku.Deger od = ObdOku.taze();
            if (od != null && od.devir > 200) { long t = ObdOku.sonT; km.motor(Saat.simdi() - (n - t), t); }
            else if (od != null && od.devir == 0) km.motorDurdu();
            if (ObdOku.hiz() >= 0) km.obdHiz(ObdOku.hiz(), n, Saat.simdi());
            // Saniyede bir çalışan sayaç uzun süre durmuşsa cihaz uyumuştur; bazı ekranlar bunu yayınla bildirmiyor
            if (sonTik > 0 && n - sonTik > 20000 && n - acilisT > 20000) acilis("uykudan uyandı, " + (n - sonTik) / 60000 + " dk uyumuş");
            sonTik = n;
            boolean acik = Nabiz.ekranAcik(SurusServisi.this);
            menu.bak();
            if (acik != acikti) { acikti = acik; kayit(SurusServisi.this, acik ? "ekran açıldı" : "ekran kapandı"); }
            if (n - sonKayit > 5000) { sonKayit = n; Depo.kaydet(SurusServisi.this); Nabiz.yaz(SurusServisi.this); }
            if (videoAcik && !ekranOnde && hizKmh(SurusServisi.this) > 10) {
                try {
                    startActivity(new Intent(SurusServisi.this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                } catch (RuntimeException ignored) { }
            }
            balonGuncelle();
            el.postDelayed(this, 1000);
        }
    };

    @Override public void onLocationChanged(Location l) {
        long saat = l.getTime();
        Saat.ogren(saat + (SystemClock.elapsedRealtimeNanos() - l.getElapsedRealtimeNanos()) / 1000000L);
        if (saat < 1704067200000L) saat = Saat.simdi();   // eski GPS yongası tarihi yanlış verebilir
        sonNokta = SystemClock.elapsedRealtime();
        double hiz = l.hasSpeed() ? l.getSpeed() : -1, tel = TelefonEs.tazeHiz() / 3.6;
        if (tel >= 0 && hiz > tel + 20) hiz = tel;      // iPhone 70 km/sa'ten fazla düşük diyorsa araç GPS'i yanılıyor
        km.konum(l.getLatitude(), l.getLongitude(), l.hasAccuracy() ? l.getAccuracy() : 20,
                hiz, l.getElapsedRealtimeNanos() / 1000000L, saat);
        if (!l.hasAccuracy() || l.getAccuracy() <= 50) {
            double yon = l.hasBearing() ? l.getBearing() : Double.NaN;
            harita.konum(l.getLatitude(), l.getLongitude(), km.hiz, yon, sonNokta);
            Rota.ben.konum(l.getLatitude(), l.getLongitude(), km.hiz, yon, sonNokta);
        }
    }
    @Override public void onStatusChanged(String p, int s, Bundle b) { }
    @Override public void onProviderEnabled(String p) { }
    @Override public void onProviderDisabled(String p) { }

    private Notification bildirim() {
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel k = new NotificationChannel("surus", "Km sayımı", NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(k);
            b = new Notification.Builder(this, "surus");
        } else b = new Notification.Builder(this);
        PendingIntent p = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        return b.setSmallIcon(R.drawable.ic_stat).setContentTitle("Araç Ekranı").setContentText("Km sayılıyor")
                .setContentIntent(p).setOngoing(true).build();
    }

    // ---- CarPlay üstündeki küçük kutu ve büyük panel ----
    /** Araç Ekranı'ndan CarPlay dışında bir uygulama açıldı: onun üstüne büyük panel gelmez */
    static boolean digerAcik;
    private final UstteCizici cizim = new UstteCizici();
    private Panel panel;

    private void balonGuncelle() {
        boolean goster = !ekranOnde && perde == null && Depo.ayar(this).getBoolean("balon", true) && Settings.canDrawOverlays(this);
        boolean buyuk = goster && Depo.ayar(this).getBoolean("panel", false) && panelOlur();
        if (goster) {
            MainActivity.veri(this, cizim.e);
            cizim.e.hiz = (float) hizKmh(this);
        }
        if (buyuk && panel == null) {
            Panel b = new Panel();
            try { wm.addView(b, b.lp); panel = b; } catch (RuntimeException ignored) { buyuk = false; }
        } else if (!buyuk && panel != null) { kaldir(panel); panel = null; }
        else if (panel != null) panel.invalidate();
        boolean kucuk = goster && !buyuk;
        if (kucuk && balon == null) {
            Balon b = new Balon();
            try { wm.addView(b, b.lp); balon = b; } catch (RuntimeException ignored) { }
        } else if (!kucuk && balon != null) { kaldir(balon); balon = null; }
        else if (balon != null) balon.invalidate();
    }
    private void kaldir(View v) { try { wm.removeView(v); } catch (RuntimeException ignored) { } }

    private android.util.DisplayMetrics ekran() { return getResources().getDisplayMetrics(); }
    private boolean panelOlur() { return !digerAcik && ekran().widthPixels >= ekran().heightPixels * 1.25f; }
    private void panelAc(boolean ac) { Depo.ayar(this).edit().putBoolean("panel", ac).apply(); balonGuncelle(); }
    private void anaEkran() {
        try { startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (RuntimeException ignored) { }
    }

    @SuppressWarnings("deprecation")
    private static WindowManager.LayoutParams pencere(int w, int h) {
        return new WindowManager.LayoutParams(w, h,
                Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
    }

    // ---- MENU tuşundan sonra, uygulama açılana kadar aynı ekranı gösteren perde ----
    /** Perdedeyken dokunulan düğme; uygulama açılınca yapılır */
    static int bekleyen = -1;
    private Perde perde;
    private EkranCizici perdeCizim;
    static boolean perdeVar() { return ben != null && ben.perde != null; }
    static void perdeKaldir() {
        if (ben == null || ben.perde == null) return;
        ben.el.removeCallbacks(ben.perdeSure);
        ben.kaldir(ben.perde);
        ben.perde = null;
        ben.balonGuncelle();
    }
    private final Runnable perdeSure = () -> { bekleyen = -1; perdeKaldir(); };

    private void perdeAc() {
        if (perde != null || ekranOnde || !Settings.canDrawOverlays(this)) return;
        bekleyen = -1;
        if (perdeCizim == null) perdeCizim = new EkranCizici();
        perdeCizim.basili = -1;
        MainActivity.gorunumKoy(this, Depo.ayar(this), perdeCizim);
        perdeCizim.harita = Depo.ayar(this).getBoolean("canli", true) ? harita : null;
        MainActivity.kutular(this, perdeCizim);
        Perde p = new Perde();
        try { wm.addView(p, p.lp); perde = p; } catch (RuntimeException e) { return; }
        balonGuncelle();
        el.postDelayed(perdeSure, 8000);
    }

    private class Perde extends View {
        final WindowManager.LayoutParams lp = pencere(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        Perde() { super(SurusServisi.this); }
        @Override protected void onSizeChanged(int w, int h, int a, int b) { perdeCizim.boyut(w, h); }
        @Override protected void onDraw(Canvas c) {
            EkranCizici z = perdeCizim;
            MainActivity.veri(SurusServisi.this, z);
            z.hiz = (float) hizKmh(SurusServisi.this);
            ObdOku.Deger o = ObdOku.taze();
            z.devir = o == null ? 0 : o.devir;
            z.simdi = SystemClock.elapsedRealtime();
            z.ciz(c);
            postInvalidateDelayed(250);
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) { perdeCizim.basili = bekleyen = perdeCizim.bul(e.getX(), e.getY()); invalidate(); }
            return true;
        }
    }

    private class Panel extends View {
        final WindowManager.LayoutParams lp;
        Panel() {
            super(SurusServisi.this);
            android.util.DisplayMetrics d = ekran();
            float u = Math.min(d.heightPixels / 600f, d.widthPixels / 1024f);
            lp = pencere((int) (UstteCizici.PANEL_EN * u), WindowManager.LayoutParams.MATCH_PARENT);
            lp.gravity = Gravity.TOP | Gravity.END;
        }
        @Override protected void onDraw(Canvas c) { cizim.panel(c, getWidth(), getHeight()); }
        @Override public boolean onTouchEvent(MotionEvent e) {
            int n = cizim.bul(e.getX(), e.getY(), getWidth(), getHeight()), a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) cizim.e.basili = n;
            else if (a == MotionEvent.ACTION_UP) {
                boolean bas = n > 0 && n == cizim.e.basili;
                cizim.e.basili = -1;
                if (bas) { if (n == UstteCizici.GIZLE) panelAc(false); else anaEkran(); }
            } else if (a == MotionEvent.ACTION_CANCEL) cizim.e.basili = -1;
            invalidate();
            return true;
        }
    }

    private class Balon extends View {
        final WindowManager.LayoutParams lp;
        private final int w, h, kayma;
        private float bx, by;
        private int ilkX, ilkY;
        private boolean suruklendi;

        Balon() {
            super(SurusServisi.this);
            android.util.DisplayMetrics d = ekran();
            h = Math.min(d.widthPixels, d.heightPixels) * 15 / 100;
            w = (int) (h * UstteCizici.KUTU_EN / UstteCizici.KUTU_BOY);
            kayma = Math.max(8, h / 8);
            SharedPreferences a = Depo.ayar(SurusServisi.this);
            lp = pencere(w, h);
            lp.gravity = Gravity.TOP | Gravity.START;
            lp.x = Math.max(0, Math.min(d.widthPixels - w, a.getInt("bx", d.widthPixels - w - kayma)));
            lp.y = Math.max(0, Math.min(d.heightPixels - h, a.getInt("by", kayma)));
        }

        @Override protected void onDraw(Canvas c) { cizim.kutu(c, w, h); }

        @Override public boolean onTouchEvent(MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    bx = e.getRawX(); by = e.getRawY(); ilkX = lp.x; ilkY = lp.y; suruklendi = false;
                    break;
                case MotionEvent.ACTION_MOVE:
                    float dx = e.getRawX() - bx, dy = e.getRawY() - by;
                    if (Math.abs(dx) + Math.abs(dy) > kayma) suruklendi = true;
                    if (suruklendi) {
                        lp.x = ilkX + (int) dx; lp.y = ilkY + (int) dy;
                        try { wm.updateViewLayout(this, lp); } catch (RuntimeException ignored) { }
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    if (suruklendi) Depo.ayar(getContext()).edit().putInt("bx", lp.x).putInt("by", lp.y).apply();
                    else if (panelOlur()) panelAc(true);
                    else anaEkran();
                    break;
                default:
            }
            return true;
        }
    }

    @Override public void onDestroy() {
        obd.kapat(); es.kapat();
        bekci.kapat();
        el.removeCallbacksAndMessages(null);
        menu.kapat();
        try { unregisterReceiver(uyku); } catch (RuntimeException ignored) { }
        if (dinliyor) lm.removeUpdates(this);
        if (balon != null) kaldir(balon);
        if (panel != null) kaldir(panel);
        if (perde != null) kaldir(perde);
        perde = null;
        balon = null; panel = null;
        Depo.kaydet(this);
        ben = null;
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent i) { return null; }
}
