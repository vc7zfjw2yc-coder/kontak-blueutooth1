package com.alikiyak.aracekrani;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

/**
 * iPhone'daki Araçlarım ile yerel ağdan eşleşir (internete çıkmaz).
 * Telefon tek satır JSON yollar, araç güncel km'yi döndürür. İlk eşleşen telefondan başkası kabul edilmez.
 */
class TelefonEs extends Thread {
    static final int KAPI = 47811;
    private final Context c;
    private final Handler ana;
    private volatile boolean dur;
    private volatile ServerSocket ss;

    TelefonEs(Context c, Handler ana) { super("telefon-es"); this.c = c; this.ana = ana; setDaemon(true); }

    void kapat() {
        dur = true;
        ServerSocket s = ss;
        if (s != null) try { s.close(); } catch (IOException ignored) { }
    }

    @Override public void run() {
        while (!dur) {
            try (ServerSocket s = new ServerSocket(KAPI)) {
                ss = s;
                while (!dur) try (Socket k = s.accept()) { konus(k); } catch (IOException e) { if (s.isClosed()) break; }
            } catch (IOException ignored) { }
            if (!dur) try { Thread.sleep(5000); } catch (InterruptedException e) { return; }
        }
    }

    private void konus(Socket k) throws IOException {
        k.setSoTimeout(3000);
        InputStream in = k.getInputStream();
        byte[] b = new byte[4096];
        int n = 0, x;
        while (n < b.length && (x = in.read()) >= 0 && x != '\n') b[n++] = (byte) x;
        final String s = new String(b, 0, n, StandardCharsets.UTF_8);
        FutureTask<String> is = new FutureTask<>(() -> isle(s));
        ana.post(is);
        String y;
        try { y = is.get(3, TimeUnit.SECONDS); } catch (Exception e) { return; }
        if (y == null) return;
        k.getOutputStream().write((y + "\n").getBytes(StandardCharsets.UTF_8));
        k.getOutputStream().flush();
    }

    /** Ana iş parçacığında çalışır */
    private String isle(String s) throws JSONException {
        JSONObject o = new JSONObject(s);
        if (!"araclarim".equals(o.optString("app"))) return null;
        String kim = o.optString("kim");
        SharedPreferences a = Depo.ayar(c);
        String kayitli = a.getString("telefon", "");
        if (kim.length() < 8 || (!kayitli.isEmpty() && !kayitli.equals(kim))) return null;
        KmHesap km = Depo.km(c);
        List<KmHesap.Yakit> l = new ArrayList<>();
        JSONArray d = o.optJSONArray("yakit");
        for (int i = 0; d != null && i < Math.min(d.length(), 20); i++) {
            JSONObject f = d.getJSONObject(i);
            KmHesap.Yakit y = new KmHesap.Yakit();
            y.tur = "lpg".equals(f.optString("tur")) ? KmHesap.LPG : KmHesap.BENZIN;
            y.saat = f.optLong("t");
            y.metre = f.optDouble("km", 0) * 1000;
            y.l100 = Math.max(0, f.optDouble("l", 0));
            y.tlKm = Math.max(0, f.optDouble("c", 0));
            if (y.metre > 0 && y.saat > 0) l.add(y);
        }
        km.telefonEsle(o.optDouble("km", 0), o.optDouble("oran", 1), o.optDouble("el", 0), o.optDouble("ham", 0));
        km.telefonYakit(l);
        a.edit().putString("telefon", kim).putLong("esZaman", System.currentTimeMillis()).apply();
        Depo.kaydet(c);
        return new JSONObject().put("app", "aracekrani").put("km", km.toplam / 1000).toString();
    }
}
