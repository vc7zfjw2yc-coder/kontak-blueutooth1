package com.alikiyak.aracekrani;

import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.os.SystemClock;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Sürüş boyunca OBD'den devir, su, akü ve depo okur. Yalnızca okur; cihazı bulamazsa seyrek dener ki CarPlay'i yormasın. */
final class ObdOku extends Thread {
    static final class Deger {
        int devir = -1, su = -100, depo = -1;
        double volt = -1;
        boolean ariza;
        List<String> kodlar = new ArrayList<>();
    }
    /** Son okunan değerler; bağlantı yoksa null */
    static volatile Deger son;
    private static volatile long sonT = -1000000;
    /** Deneme sayfası açıkken cihaz ona bırakılır */
    private static volatile boolean birak;
    private static volatile ObdOku ben;
    static void birak(boolean b) {
        birak = b;
        ObdOku o = ben;
        ObdBag g = o == null ? null : o.bag;
        if (b && g != null) g.kapat();
    }
    /** Ayrıntı penceresi açıkken bütün değerler okunur */
    static volatile boolean ayrinti;
    static volatile String[] hepsi;
    static volatile String durum = "bağlı değil";

    private static volatile int hiz = -1;
    private static volatile long hizT = -1000000;
    /** Aracın bildirdiği hız (km/sa); son 3 saniyede gelmediyse -1 */
    static int hiz() { return SystemClock.elapsedRealtime() - hizT < 3000 ? hiz : -1; }

    /** Şeritte gösterilecek değerler; bağlantı 20 saniyeden uzun kesikse null */
    static Deger taze() { return SystemClock.elapsedRealtime() - sonT < 20000 ? son : null; }

    private final Context c;
    private volatile boolean dur;
    private volatile ObdBag bag;

    ObdOku(Context c) { super("obd"); this.c = c.getApplicationContext(); setDaemon(true); setPriority(MIN_PRIORITY); ben = this; }

    void kapat() { dur = true; ObdBag b = bag; if (b != null) b.kapat(); interrupt(); }
    private boolean calis() { return !dur && !birak && Depo.ayar(c).getBoolean("obd", true); }

    private void bekle(long ms) {
        long s = SystemClock.elapsedRealtime() + ms;
        while (!dur && SystemClock.elapsedRealtime() < s) try { Thread.sleep(500); } catch (InterruptedException e) { return; }
    }

    @Override public void run() {
        bekle(8000);                       // açılışta CarPlay önce bağlansın
        int olmadi = 0;
        while (!dur) {
            BluetoothDevice d = null;
            try { if (calis()) d = ObdBag.kayitli(c); } catch (RuntimeException ignored) { }
            if (d == null) { durum = "bağlı değil"; bekle(5000); continue; }
            ObdBag b = bag = new ObdBag();
            boolean okudu = false;
            try {
                durum = "bağlanıyor";
                int y = Depo.ayar(c).getInt("obdYol", 0);
                if (b.baglan(d, olmadi % 3 == 2 ? new int[]{0, 1, 2} : new int[]{y}, null) >= 0) okudu = izle(b);
            } catch (IOException | RuntimeException ignored) { }
            b.kapat();
            bag = null;
            durum = "bağlı değil";
            olmadi = okudu ? 0 : olmadi + 1;
            bekle(okudu ? 5000 : olmadi < 4 ? 15000 : 120000);
        }
    }

    private boolean izle(ObdBag b) throws IOException {
        SystemClock.sleep(300);
        b.sor("ATZ", 4000);
        for (String s : new String[]{"ATE0", "ATL0", "ATS0", "ATH0", "ATAT1", "ATSP0"}) b.sor(s, 2000);
        if (Obd.veri(b.sor("0100", 25000), 1, 0) == null) { durum = "araç cevap vermiyor"; return false; }
        String p = b.sor("ATDPN", 2000).trim().replaceFirst("^A(?=.)", "");
        boolean can = p.length() == 1 && "6789ABC".contains(p);
        durum = "bağlı";
        Deger d = new Deger();
        int hata = 0;
        int[] depolar = new int[15];
        int depoAdet = 0;
        double suz = Depo.ayar(c).getFloat("depoSuz", -1), suzKm = 0;
        try { suzKm = Double.parseDouble(Depo.ayar(c).getString("depoSuzKm", "0")); } catch (NumberFormatException e) { suz = -1; }
        final boolean ilkKez = suz < 0;      // önceki süzülmüş değer yoksa ilk beş okuma olduğu gibi alınır
        long depoYaz = 0;
        long yavas = -1000000, lamba = -1000000;
        while (calis() && hata < 6) {
            long t = SystemClock.elapsedRealtime();
            int[] v = b.oku(0x0C, 2000);
            if (v == null || v.length < 2) { hata++; bekle(500); continue; }
            hata = 0;
            int[] h = b.oku(0x0D, 1500);
            if (h != null && h.length > 0) { hiz = h[0]; hizT = SystemClock.elapsedRealtime(); }
            Deger n = new Deger();
            n.devir = (v[0] * 256 + v[1]) / 4;
            n.su = d.su; n.volt = d.volt; n.depo = d.depo; n.ariza = d.ariza; n.kodlar = d.kodlar;
            if (t - yavas > 8000) {
                yavas = t;
                if ((v = b.oku(0x05, 1000)) != null && v.length > 0) n.su = v[0] - 40;
                if ((v = b.oku(0x42, 2000)) != null && v.length > 1) n.volt = (v[0] * 256 + v[1]) / 1000.0;
                if ((v = b.oku(0x2F, 2000)) != null && v.length > 0) {
                    depolar[depoAdet++ % depolar.length] = (int) Math.round(v[0] * 100 / 255.0);
                    int okunan = Obd.ortanca(depolar, depoAdet);
                    double km = Depo.km(c).toplam / 1000;
                    if (depoAdet >= 5 || ilkKez) {                      // ilk okumalar oturmadan eldeki değer değişmez
                        suz = Obd.depoSuz(ilkKez && depoAdet <= 5 ? -1 : suz, suzKm, okunan, km);
                        suzKm = km;
                    }
                    n.depo = (int) Math.round(suz);
                    if (n.depo != d.depo || t - depoYaz > 60000) {      // OBD kopunca son ölçüm gösterilsin
                        depoYaz = t;
                        Depo.ayar(c).edit().putInt("depoSon", n.depo).putFloat("depoSuz", ilkKez && depoAdet < 5 ? -1 : (float) suz).putString("depoSuzKm", String.valueOf(suzKm)).putLong("depoT", Saat.simdi()).apply();
                    }
                }
            }
            if (t - lamba > 60000) {
                lamba = t;
                if ((v = b.oku(0x01, 3000)) != null && v.length > 0) {
                    n.ariza = (v[0] & 128) != 0;
                    n.kodlar = Obd.kodlar(Obd.veri(b.sor("03", 5000), 3, -1), can);
                }
            }
            d = n;
            son = n;
            sonT = SystemClock.elapsedRealtime();
            if (ayrinti) {
                List<String> l = new ArrayList<>();
                for (int i = 0; i < Obd.NO.length && ayrinti && !dur; i++) {
                    if (Obd.NO[i] == 0x10 || Obd.NO[i] == 0x46 || Obd.NO[i] >= 0x51) continue;      // bu araç vermiyor
                    if (i % 3 == 2 && (h = b.oku(0x0D, 1500)) != null && h.length > 0) { hiz = h[0]; hizT = SystemClock.elapsedRealtime(); }   // liste okunurken hız eskimesin
                    String s = Obd.yazi(Obd.NO[i], b.oku(Obd.NO[i], 2000));
                    if (s != null) l.add(Obd.AD[i] + ": " + s);
                }
                hepsi = l.toArray(new String[0]);
            }
            long k = 600 - (SystemClock.elapsedRealtime() - t);
            if (k > 0) SystemClock.sleep(k);
        }
        return true;
    }

    static String kodYazi(Deger d) {
        return d == null ? "" : !d.kodlar.isEmpty() ? "Arıza kodu: " + android.text.TextUtils.join(", ", d.kodlar) + (d.ariza ? " (lamba yanıyor)" : " (lamba yanmıyor)")
                : d.ariza ? "Arıza lambası yanıyor" : "Arıza lambası yanmıyor, kayıtlı kod yok";
    }
}
