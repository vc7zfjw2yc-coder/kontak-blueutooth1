package com.alikiyak.aracekrani;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** OBD cihazına bağlanıp aracın hangi değerleri verdiğini listeler. Yalnızca okur. */
@SuppressLint("MissingPermission")
public class ObdDeneme extends Activity {
    private static final UUID SERI = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private final Handler el = new Handler(Looper.getMainLooper());
    private TextView yazi, canli;
    private ScrollView kay;
    private Button dugme;
    private BluetoothAdapter bt;
    private volatile BluetoothSocket soket;
    private volatile boolean dur;
    private volatile BluetoothDevice bulunan;
    private volatile CountDownLatch arama;
    private Thread is;
    private int sifre;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        float y = getResources().getDisplayMetrics().density;
        int k = (int) (14 * y);
        LinearLayout d = new LinearLayout(this), ust = new LinearLayout(this);
        d.setOrientation(LinearLayout.VERTICAL);
        d.setBackgroundColor(0xFF05080C);
        d.setPadding(k, k / 2, k, k / 2);
        Button geri = new Button(this);
        geri.setText("‹ Geri");
        geri.setOnClickListener(v -> finish());
        dugme = new Button(this);
        dugme.setText("Denemeyi başlat");
        dugme.setOnClickListener(v -> basla());
        canli = metin(20, 0xFF3DDC84);
        canli.setPadding(k, 0, 0, 0);
        ust.setGravity(android.view.Gravity.CENTER_VERTICAL);
        ust.addView(geri);
        ust.addView(dugme);
        ust.addView(canli);
        d.addView(ust);
        yazi = metin(17, 0xFFFFFFFF);
        yazi.setText("Kontak açık, araç dururken dene. OBD cihazı takılı olsun ve başka telefona bağlı olmasın.\nYalnızca okuma yapılır, araca hiçbir şey yazılmaz.\n");
        kay = new ScrollView(this);
        kay.addView(yazi);
        d.addView(kay, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(d);
        IntentFilter f = new IntentFilter(BluetoothDevice.ACTION_FOUND);
        f.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
        f.addAction(BluetoothDevice.ACTION_PAIRING_REQUEST);
        f.setPriority(IntentFilter.SYSTEM_HIGH_PRIORITY - 1);
        registerReceiver(alici, f);
    }

    private TextView metin(int boy, int renk) {
        TextView t = new TextView(this);
        t.setTextSize(boy);
        t.setTextColor(renk);
        t.setTypeface(Typeface.DEFAULT);
        return t;
    }

    private void yaz(String s) {
        el.post(() -> { yazi.append(s + "\n"); kay.post(() -> kay.fullScroll(ScrollView.FOCUS_DOWN)); });
    }

    private static boolean obdMi(String ad) {
        if (ad == null) return false;
        String s = ad.toUpperCase(Locale.US);
        return s.contains("OBD") || s.contains("ELM") || s.contains("V-LINK") || s.contains("VLINK") || s.contains("CHX");
    }

    private final BroadcastReceiver alici = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            String a = i.getAction();
            BluetoothDevice d = i.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            CountDownLatch m = arama;
            if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(a)) { if (m != null) m.countDown(); return; }
            if (d == null) return;
            String ad = i.getStringExtra(BluetoothDevice.EXTRA_NAME);
            if (ad == null) ad = d.getName();
            if (BluetoothDevice.ACTION_FOUND.equals(a)) {
                if (m == null || bulunan != null) return;
                yaz("  görüldü: " + (ad == null ? "adsız" : ad));
                if (obdMi(ad)) { bulunan = d; m.countDown(); }
            } else if (bulunan != null && d.getAddress().equals(bulunan.getAddress())
                    && i.getIntExtra(BluetoothDevice.EXTRA_PAIRING_VARIANT, -1) == BluetoothDevice.PAIRING_VARIANT_PIN) {
                String s = sifre++ % 2 == 0 ? "1234" : "0000";
                try {
                    if (d.setPin(s.getBytes(StandardCharsets.UTF_8))) { yaz("Şifre girildi: " + s); if (isOrderedBroadcast()) abortBroadcast(); }
                } catch (RuntimeException e) { yaz("Şifre girilemedi, ekranda sorarsa 1234 yaz."); }
            }
        }
    };

    private void basla() {
        if (Build.VERSION.SDK_INT >= 31 && checkSelfPermission("android.permission.BLUETOOTH_CONNECT") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.BLUETOOTH_CONNECT", "android.permission.BLUETOOTH_SCAN"}, 1);
            return;
        }
        if (is != null && is.isAlive()) return;
        if (SurusServisi.hareketKmh(this) > 5) { yaz("Araç dururken dene."); return; }
        yazi.setText("");
        canli.setText("");
        dugme.setEnabled(false);
        dur = false;
        is = new Thread(() -> {
            try { dene(); } catch (Exception e) { if (!dur) yaz("\nDurdu: " + e.getClass().getSimpleName() + (e.getMessage() == null ? "" : ", " + e.getMessage())); }
            kapat();
            el.post(() -> dugme.setEnabled(true));
        }, "obd-deneme");
        is.setDaemon(true);
        is.start();
    }
    @Override public void onRequestPermissionsResult(int k, String[] a, int[] s) { if (s.length > 0 && s[0] == PackageManager.PERMISSION_GRANTED) basla(); }

    private void dene() throws Exception {
        bt = BluetoothAdapter.getDefaultAdapter();
        if (bt == null) { yaz("SONUÇ: Bu ekranın Bluetooth'u uygulamalara kapalı. iPhone uyumlu (BLE) bir OBD cihazı gerekir."); return; }
        yaz("1) Bluetooth: " + (bt.isEnabled() ? "açık" : "KAPALI") + (bt.getName() == null ? "" : " (" + bt.getName() + ")"));
        if (!bt.isEnabled()) { yaz("SONUÇ: Bluetooth uygulamalara kapalı görünüyor. Ayarlardan açıp yeniden dene."); return; }
        bulunan = null;
        for (BluetoothDevice d : bt.getBondedDevices()) {
            yaz("  eşleşmiş: " + d.getName());
            if (bulunan == null && obdMi(d.getName())) bulunan = d;
        }
        if (bulunan == null) {
            arama = new CountDownLatch(1);
            boolean o = bt.startDiscovery();
            yaz("2) Cihaz aranıyor…" + (o ? "" : " (arama başlatılamadı)"));
            if (o) arama.await(20, TimeUnit.SECONDS);
            arama = null;
        }
        bt.cancelDiscovery();
        if (dur) return;
        if (bulunan == null) { yaz("SONUÇ: OBD cihazı bulunamadı. Cihazın ışığı yanıyor mu bak, başka telefona bağlıysa ayır."); return; }
        yaz("3) Bağlanılıyor: " + bulunan.getName() + " " + bulunan.getAddress());
        if (!baglan()) { yaz("SONUÇ: Cihaz görülüyor ama bağlantı kurulamadı. Cihazı çıkarıp tak, yeniden dene."); return; }
        yaz("   BAĞLANDI");
        Thread.sleep(300);
        String z = sor("ATZ", 4000);
        yaz("4) Cihaz: " + kisa(z));
        for (String s : new String[]{"ATE0", "ATL0", "ATS0", "ATH0", "ATAT1"}) sor(s, 2000);
        yaz("   Akü voltajı: " + kisa(sor("ATRV", 2000)));
        sor("ATSP0", 2000);
        yaz("5) Araçla konuşuluyor, 20 saniye sürebilir…");
        String c = sor("0100", 25000);
        int[] v = Obd.veri(c, 1, 0);
        if (v == null) { c = sor("0100", 25000); v = Obd.veri(c, 1, 0); }
        if (v == null) { yaz("   Cevap: " + kisa(c) + "\nSONUÇ: Cihaz çalışıyor ama araç cevap vermedi. Kontak açık mı bak, motoru çalıştırıp yeniden dene."); return; }
        String pr = kisa(sor("ATDPN", 2000));
        String pn = pr.replaceFirst("^A(?=.)", "");
        boolean can = pn.length() == 1 && "6789ABC".contains(pn);
        yaz("   ARAÇ CEVAP VERDİ (protokol " + pr + ")\n\n--- ARACIN VERDİĞİ DEĞERLER ---");
        int[][] ds = new int[8][];
        ds[0] = v;
        for (int i = 0; i < 7 && Obd.destek(ds[i], i * 32, i * 32 + 32); i++) ds[i + 1] = Obd.veri(sor(String.format(Locale.US, "01%02X", i * 32 + 32), 4000), 1, i * 32 + 32);
        StringBuilder yok = new StringBuilder();
        for (int i = 0; i < Obd.NO.length && !dur; i++) {
            int p = Obd.NO[i], g = (p - 1) / 32;
            String s = Obd.destek(ds[g], g * 32, p) ? Obd.yazi(p, Obd.veri(sor(String.format(Locale.US, "01%02X", p), 3000), 1, p)) : null;
            if (s != null) yaz("✓ " + Obd.AD[i] + ": " + s); else yok.append(yok.length() == 0 ? "" : ", ").append(Obd.AD[i]);
        }
        int[] m = Obd.veri(sor("0101", 3000), 1, 1);
        if (m != null && m.length > 0) {
            boolean lamba = (m[0] & 128) != 0;
            List<String> l = Obd.kodlar(Obd.veri(sor("03", 5000), 3, -1), can);
            yaz("✓ Arıza lambası: " + (lamba ? "YANIYOR" : "yanmıyor") + (l.isEmpty() ? "" : ", kod " + l));
        }
        yaz("✗ Yok: " + (yok.length() == 0 ? "hepsi var" : yok));
        StringBuilder h = new StringBuilder();
        for (int[] x : ds) if (x != null) for (int q : x) h.append(String.format(Locale.US, "%02X", q));
        yaz("Destek: " + h + "\n\nSONUÇ: ÇALIŞIYOR. Bu ekranın fotoğrafını gönder. Üstteki yeşil değerler canlı.");
        int hata = 0;
        while (!dur && hata < 5) {
            long t = System.currentTimeMillis();
            String a = Obd.yazi(0x0C, Obd.veri(sor("010C", 2000), 1, 0x0C)), b = Obd.yazi(0x05, Obd.veri(sor("0105", 2000), 1, 5));
            long g = System.currentTimeMillis() - t;
            hata = a == null && b == null ? hata + 1 : 0;
            el.post(() -> canli.setText((a == null ? "–" : a) + "   ·   " + (b == null ? "–" : b) + "   ·   " + g + " ms"));
            Thread.sleep(500);
        }
        if (!dur) yaz("Canlı okuma kesildi.");
    }

    private boolean baglan() {
        for (int i = 0; i < 4 && !dur; i++) {
            BluetoothSocket s = null;
            try {
                if (i == 0) s = bulunan.createInsecureRfcommSocketToServiceRecord(SERI);
                else if (i == 1) s = bulunan.createRfcommSocketToServiceRecord(SERI);
                else s = (BluetoothSocket) bulunan.getClass().getMethod(i == 2 ? "createInsecureRfcommSocket" : "createRfcommSocket", int.class).invoke(bulunan, 1);
                soket = s;
                s.connect();
                return true;
            } catch (Exception e) {
                yaz("   " + (i + 1) + ". yol olmadı: " + e.getMessage());
                if (s != null) try { s.close(); } catch (IOException ignored) { }
                try { Thread.sleep(800); } catch (InterruptedException x) { return false; }
            }
        }
        return false;
    }

    /** Komutu yollar, ">" işaretine kadar okur */
    private String sor(String k, long enFazla) throws IOException, InterruptedException {
        BluetoothSocket s = soket;
        if (s == null || dur) throw new IOException("kapandı");
        InputStream in = s.getInputStream();
        while (in.available() > 0) if (in.read() < 0) break;
        s.getOutputStream().write((k + "\r").getBytes(StandardCharsets.US_ASCII));
        s.getOutputStream().flush();
        StringBuilder b = new StringBuilder();
        long son = android.os.SystemClock.elapsedRealtime() + enFazla;
        while (android.os.SystemClock.elapsedRealtime() < son && !dur) {
            if (in.available() == 0) { Thread.sleep(10); continue; }
            int c = in.read();
            if (c < 0 || c == '>') break;
            if (c != 0) b.append((char) c);
        }
        return b.toString();
    }

    private static String kisa(String s) {
        s = s == null ? "" : s.replaceAll("[\\r\\n]+", " ").trim();
        return s.isEmpty() ? "cevap yok" : s.length() > 60 ? s.substring(0, 60) : s;
    }

    private void kapat() {
        BluetoothSocket s = soket;
        soket = null;
        if (s != null) try { s.close(); } catch (IOException ignored) { }
    }

    @Override protected void onStop() {
        super.onStop();
        dur = true;
        CountDownLatch m = arama;
        if (m != null) m.countDown();
        new Thread(this::kapat).start();
    }
    @Override protected void onDestroy() { unregisterReceiver(alici); el.removeCallbacksAndMessages(null); super.onDestroy(); }
}
