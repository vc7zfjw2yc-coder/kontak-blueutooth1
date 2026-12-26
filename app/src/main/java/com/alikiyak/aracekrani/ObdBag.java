package com.alikiyak.aracekrani;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.SystemClock;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

/** OBD cihazıyla tek bağlantı: kurar, komut yollar, kapatır. Arka plan iş parçacığında kullanılır. */
@SuppressLint("MissingPermission")
final class ObdBag {
    private static final UUID SERI = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    interface Yaz { void yaz(String s); }
    private volatile BluetoothSocket soket;
    private volatile boolean kapali;

    static boolean izin(Context c) {
        return Build.VERSION.SDK_INT < 31 || c.checkSelfPermission("android.permission.BLUETOOTH_CONNECT") == PackageManager.PERMISSION_GRANTED;
    }

    static boolean obdMi(String ad) {
        if (ad == null) return false;
        String s = ad.toUpperCase(Locale.US);
        return s.contains("OBD") || s.contains("ELM") || s.contains("V-LINK") || s.contains("VLINK") || s.contains("CHX");
    }

    /** Denemede bulunan ya da ekranla eşleşmiş OBD cihazı; yoksa null. Arama yapmaz. */
    static BluetoothDevice kayitli(Context c) {
        BluetoothAdapter bt = BluetoothAdapter.getDefaultAdapter();
        if (bt == null || !izin(c) || !bt.isEnabled()) return null;
        String a = Depo.ayar(c).getString("obdAdres", "");
        if (BluetoothAdapter.checkBluetoothAddress(a)) return bt.getRemoteDevice(a);
        for (BluetoothDevice d : bt.getBondedDevices()) if (obdMi(d.getName())) return d;
        return null;
    }

    /** yollar: denenecek bağlantı yolları (0-3); başarılı olanı döndürür, olmazsa -1 */
    int baglan(BluetoothDevice d, int[] yollar, Yaz y) {
        for (int i : yollar) {
            if (kapali) return -1;
            BluetoothSocket s = null;
            try {
                if (i == 0) s = d.createInsecureRfcommSocketToServiceRecord(SERI);
                else if (i == 1) s = d.createRfcommSocketToServiceRecord(SERI);
                else s = (BluetoothSocket) d.getClass().getMethod(i == 2 ? "createInsecureRfcommSocket" : "createRfcommSocket", int.class).invoke(d, 1);
                soket = s;
                s.connect();
                return i;
            } catch (Exception e) {
                if (y != null) y.yaz("   " + (i + 1) + ". yol olmadı: " + e.getMessage());
                soket = null;
                if (s != null) try { s.close(); } catch (IOException ignored) { }
                SystemClock.sleep(800);
            }
        }
        return -1;
    }

    /** Komutu yollar, ">" işaretine kadar okur */
    String sor(String k, long enFazla) throws IOException {
        BluetoothSocket s = soket;
        if (s == null || kapali) throw new IOException("kapandı");
        InputStream in = s.getInputStream();
        while (in.available() > 0) if (in.read() < 0) break;
        s.getOutputStream().write((k + "\r").getBytes(StandardCharsets.US_ASCII));
        s.getOutputStream().flush();
        StringBuilder b = new StringBuilder();
        long son = SystemClock.elapsedRealtime() + enFazla;
        while (SystemClock.elapsedRealtime() < son && !kapali) {
            if (in.available() == 0) { SystemClock.sleep(15); continue; }
            int c = in.read();
            if (c < 0 || c == '>') break;
            if (c != 0) b.append((char) c);
        }
        return b.toString();
    }

    int[] oku(int pid, long enFazla) throws IOException { return Obd.veri(sor(String.format(Locale.US, "01%02X", pid), enFazla), 1, pid); }

    void kapat() {
        kapali = true;
        BluetoothSocket s = soket;
        soket = null;
        if (s != null) try { s.close(); } catch (IOException ignored) { }
    }
}
