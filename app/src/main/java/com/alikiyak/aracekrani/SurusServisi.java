package com.alikiyak.aracekrani;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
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
        if (ben != null) ben.balonGuncelle();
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
    }

    @Override public int onStartCommand(Intent i, int f, int id) {
        try { startForeground(1, bildirim()); } catch (RuntimeException e) { stopSelf(); return START_NOT_STICKY; }
        dinle();
        el.removeCallbacks(tik);
        el.post(tik);
        return START_STICKY;
    }

    private void dinle() {
        if (dinliyor || lm == null || !izin(this)) return;
        try {
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0, this, Looper.getMainLooper());
            dinliyor = true;
        } catch (SecurityException | IllegalArgumentException ignored) { }
    }

    private final Runnable tik = new Runnable() {
        @Override public void run() {
            dinle();
            if (!gpsVar()) km.bosluk = true;
            km.bostaKontrol(Saat.simdi());
            long n = SystemClock.elapsedRealtime();
            if (n - sonKayit > 5000) { sonKayit = n; Depo.kaydet(SurusServisi.this); }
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

    // ---- CarPlay üstündeki küçük gösterge ----
    private void balonGuncelle() {
        boolean goster = !ekranOnde && Depo.ayar(this).getBoolean("balon", true) && Settings.canDrawOverlays(this);
        if (goster && balon == null) {
            Balon b = new Balon(this);
            try { wm.addView(b, b.lp); balon = b; } catch (RuntimeException ignored) { }
        } else if (!goster && balon != null) {
            try { wm.removeView(balon); } catch (RuntimeException ignored) { }
            balon = null;
        } else if (balon != null) balon.invalidate();
    }

    private static class Balon extends View {
        final WindowManager.LayoutParams lp;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final Typeface kalin = Typeface.create("sans-serif-medium", Typeface.NORMAL);
        private final int w, h, kayma;
        private float bx, by;
        private int ilkX, ilkY;
        private boolean suruklendi;

        @SuppressWarnings("deprecation")
        Balon(Context c) {
            super(c);
            android.util.DisplayMetrics d = c.getResources().getDisplayMetrics();
            int kisa = Math.min(d.widthPixels, d.heightPixels);
            h = kisa * 15 / 100; w = h * 3 / 2; kayma = Math.max(8, h / 8);
            SharedPreferences a = Depo.ayar(c);
            lp = new WindowManager.LayoutParams(w, h,
                    Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT);
            lp.gravity = Gravity.TOP | Gravity.START;
            lp.x = Math.max(0, Math.min(d.widthPixels - w, a.getInt("bx", d.widthPixels - w - kayma)));
            lp.y = Math.max(0, Math.min(d.heightPixels - h, a.getInt("by", kayma)));
        }

        @Override protected void onDraw(Canvas c) {
            Context x = getContext();
            double hiz = SurusServisi.hizKmh(x);
            int sinir = Depo.ayar(x).getInt("sinir", 120);
            boolean asti = sinir > 0 && hiz > sinir;
            r.set(0, 0, w, h);
            p.setColor(asti ? 0xF0C62828 : 0xE010161F);
            c.drawRoundRect(r, h * .28f, h * .28f, p);
            p.setTypeface(kalin);
            p.setTextAlign(Paint.Align.CENTER);
            p.setColor(Color.WHITE);
            p.setTextSize(h * .52f);
            c.drawText(SurusServisi.hizVar() ? String.valueOf(Math.round(hiz)) : "--", w / 2f, h * .54f, p);
            KmHesap k = Depo.km(x);
            p.setColor(0xFFC3CEDB);
            p.setTextSize(h * .23f);
            c.drawText(Bicim.km1(k.simdi == null ? 0 : k.simdi.metre) + " km", w / 2f, h * .84f, p);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            WindowManager m = (WindowManager) getContext().getSystemService(WINDOW_SERVICE);
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    bx = e.getRawX(); by = e.getRawY(); ilkX = lp.x; ilkY = lp.y; suruklendi = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = e.getRawX() - bx, dy = e.getRawY() - by;
                    if (Math.abs(dx) + Math.abs(dy) > kayma) suruklendi = true;
                    if (suruklendi) {
                        lp.x = ilkX + (int) dx; lp.y = ilkY + (int) dy;
                        m.updateViewLayout(this, lp);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (suruklendi) Depo.ayar(getContext()).edit().putInt("bx", lp.x).putInt("by", lp.y).apply();
                    else {
                        try {
                            getContext().startActivity(new Intent(getContext(), MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                        } catch (RuntimeException ignored) { }
                    }
                    return true;
                default:
                    return true;
            }
        }
    }

    @Override public void onDestroy() {
        obd.kapat(); es.kapat();
        bekci.kapat();
        el.removeCallbacksAndMessages(null);
        if (dinliyor) lm.removeUpdates(this);
        if (balon != null) try { wm.removeView(balon); } catch (RuntimeException ignored) { }
        balon = null;
        Depo.kaydet(this);
        ben = null;
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent i) { return null; }
}
