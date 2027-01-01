package com.alikiyak.aracekrani;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.SystemClock;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

/**
 * iPhone'daki Araçlarım ile yerel ağdan eşleşir (internete çıkmaz).
 * Telefon tek satır JSON yollar, araç güncel km'yi döndürür. İlk eşleşen telefondan başkası kabul edilmez.
 */
class TelefonEs extends Thread {
    static final int KAPI = 47811;
    private static volatile long sonEs = -1000000;
    /** Telefon son bir dakikada bağlandı mı */
    static boolean yakinda() { return SystemClock.elapsedRealtime() - sonEs < 60000; }

    private static volatile String vekil;          // iPhone'un internet geçidi, "ip:kapı"
    private static volatile double telHiz;
    private static volatile long telHizT = -1000000;
    /** YouTube için iPhone'un internet geçidi; telefon hiç bağlanmadıysa ya da sürümü eskiyse null */
    static String vekil() { return vekil; }
    /** Telefonun son 6 saniyede bildirdiği hız (km/sa), yoksa eksi */
    static double tazeHiz() { return SystemClock.elapsedRealtime() - telHizT < 6000 ? telHiz : -1000; }
    /** Telefonun son 15 saniyede bildirdiği hız (km/sa), yoksa 0 */
    static double telefonHizi() { return SystemClock.elapsedRealtime() - telHizT < 15000 ? telHiz : 0; }

    private static volatile long konumT = -1000000, esT;
    /** Telefon son bir dakikada konumunu bildirdi mi */
    static boolean konumVar() { return SystemClock.elapsedRealtime() - konumT < 60000; }
    /** Telefonun GPS hızı; dururken telefon yeni konum yollamaz, o zaman 0 */
    static double gpsHizi() { return SystemClock.elapsedRealtime() - konumT < 5000 ? telHiz : 0; }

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
        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
        while (!dur) {
            try (ServerSocket s = new ServerSocket(KAPI)) {
                ss = s;
                while (!dur) try (Socket k = s.accept()) { konus(k); } catch (IOException e) { if (s.isClosed()) break; }
            } catch (IOException ignored) { }
            if (!dur) try { Thread.sleep(5000); } catch (InterruptedException e) { return; }
        }
    }

    private void konus(Socket k) throws IOException {
        k.setSoTimeout(4000);
        InputStream in = new BufferedInputStream(k.getInputStream(), 16384);
        ByteArrayOutputStream b = new ByteArrayOutputStream(4096);
        int x;
        while (b.size() < 3_000_000 && (x = in.read()) >= 0 && x != '\n') b.write(x);
        final JSONObject o;
        try {
            o = new JSONObject(new String(b.toByteArray(), StandardCharsets.UTF_8));
            if (!tanidik(o)) return;
            karolariAl(o.optJSONObject("karolar"));
            JSONObject tr = o.optJSONObject("trafikKaro");
            if (tr != null) {
                final java.util.Map<Long, android.graphics.Bitmap> m = TrafikKaro.coz(tr);
                ana.post(() -> { TrafikKaro.ben.koy(m); MainActivity.tazele(); });
            }
            int kapi = o.optInt("vekil", 0);
            if (kapi > 0 && kapi < 65536) vekil = k.getInetAddress().getHostAddress() + ":" + kapi;
            if (o.has("hiz")) { telHiz = o.optDouble("hiz", 0); telHizT = SystemClock.elapsedRealtime(); }
        } catch (JSONException | IllegalArgumentException e) { return; }
        FutureTask<String> is = new FutureTask<>(() -> isle(o));
        ana.post(is);
        String y;
        try { y = is.get(3, TimeUnit.SECONDS); } catch (Exception e) { return; }
        if (y == null) return;
        k.getOutputStream().write((y + "\n").getBytes(StandardCharsets.UTF_8));
        k.getOutputStream().flush();
    }

    private boolean tanidik(JSONObject o) {
        String kim = o.optString("kim"), kayitli = Depo.ayar(c).getString("telefon", "");
        if (!"araclarim".equals(o.optString("app")) || kim.length() < 8) return false;
        return kayitli.isEmpty() ? !o.has("karolar") && !o.has("simge") && !o.has("logo") && !o.has("yolSonuc") && !o.has("trafikKaro") && !o.has("yolYer") : kayitli.equals(kim);
    }

    /** {"x_y": png(base64)} */
    private void karolariAl(JSONObject k) throws JSONException {
        HaritaKaro h = HaritaKaro.ben;
        if (k == null || h == null) return;
        int n = 0;
        for (Iterator<String> i = k.keys(); i.hasNext() && n < 16; n++) {
            String ad = i.next();
            if (!ad.matches("\\d{1,6}_\\d{1,6}")) continue;
            String[] p = ad.split("_");
            byte[] d = Base64.decode(k.getString(ad), Base64.DEFAULT);
            if (d.length > 50) h.geldi(Integer.parseInt(p[0]), Integer.parseInt(p[1]), d);
        }
    }

    /** Ana iş parçacığında çalışır */
    private String isle(JSONObject o) throws JSONException {
        sonEs = SystemClock.elapsedRealtime();
        HaritaKaro h = HaritaKaro.ben;
        List<String> ist = h == null ? new ArrayList<>() : h.istek();
        if (o.has("simge")) return new JSONObject().put("app", "aracekrani").put("simge", Pano.simgeler(c)).toString();
        if (o.has("yolSonuc")) { Hedefler.sonuc(o.getJSONObject("yolSonuc")); return new JSONObject().put("app", "aracekrani").toString(); }
        if (o.has("logo")) { AracKart.logoAl(c, o); return new JSONObject().put("app", "aracekrani").toString(); }
        if (o.has("yolYer")) {
            JSONArray yl = o.optJSONArray("yolYer");
            if (yl != null) Depo.yolYerleriAl(c, yl, o.optString("yolIz"));
            return new JSONObject().put("app", "aracekrani").toString();
        }
        if (o.has("trafikKaro")) return new JSONObject().put("app", "aracekrani").toString();
        if (o.has("karolar")) {
            // Az önce gelenler henüz işlenmemiş olabilir, yeniden isteme
            JSONObject gelen = o.getJSONObject("karolar");
            JSONArray kalan = new JSONArray();
            for (String s : ist) if (!gelen.has(s)) kalan.put(s);
            return new JSONObject().put("app", "aracekrani").put("karo", kalan).toString();
        }
        String kim = o.optString("kim");
        SharedPreferences a = Depo.ayar(c);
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
            y.litre = Math.max(0, f.optDouble("m", 0));
            y.yarim = f.optInt("yr", 0) == 1;
            y.eksik = f.optDouble("ek", -1);
            if (y.metre > 0 && y.saat > 0) l.add(y);
        }
        if (o.has("saat")) Saat.ogren(o.optLong("saat"));
        long simdi = SystemClock.elapsedRealtime();
        boolean gps = SurusServisi.gpsVar();
        if (!gps && o.has("lat") && o.has("lon") && o.optDouble("hata", 999) <= 60) {
            double la = o.getDouble("lat"), lo = o.getDouble("lon");
            konumT = simdi;
            km.telefonKonum(la, lo);
            double yon = o.has("yon") ? o.getDouble("yon") : Double.NaN, hz = o.optDouble("hiz", 0) / 3.6;
            SurusServisi.harita.konum(la, lo, hz, yon, simdi);
            Rota.ben.konum(la, lo, hz, yon, simdi);
        }
        km.telefonEsle(o.optDouble("km", 0), o.optDouble("oran", 1), o.optDouble("el", 0), o.optDouble("ham", 0),
                gps, o.optDouble("hiz", 0), esT == 0 ? 0 : simdi - esT, Saat.simdi());
        esT = simdi;
        km.telefonYakit(l);
        if (o.optDouble("ayBas", 0) > 0 && o.optString("ay").matches("\\d{4}-\\d{2}")) {
            km.ayBas = o.optDouble("ayBas") * 1000;
            km.ayAd = o.optString("ay");
        }
        if (o.has("yerler")) Hedefler.yerlerGeldi(c, o.optJSONArray("yerler"));
        a.edit().putString("telefon", kim).putLong("esZaman", Saat.simdi()).apply();
        Depo.kaydet(c);
        // Panelden gelen ayar, telefonun km'si işlendikten sonra: elle girilen km ezilmesin
        JSONObject kmt = o.has("kmd") ? Pano.komut(c, o.getJSONObject("kmd")) : null;
        JSONObject y = new JSONObject().put("app", "aracekrani").put("km", km.toplam / 1000).put("gps", gps).put("karo", new JSONArray(ist));
        // Kalan yakıt: iPhone'daki kart da göstersin
        ObdOku.Deger dg = ObdOku.taze();
        JSONObject dp = new JSONObject().put("lt", MainActivity.lpgTank(c)).put("dl", MainActivity.benzinDepo(c)).put("bl", MainActivity.benzinL100(c));
        if (dg != null && dg.depo >= 0) dp.put("y", dg.depo);
        int dy = MainActivity.depoSimdi(c);
        if (dy >= 0) dp.put("k", MainActivity.benzinYol(c, dy, km.sonYakit(KmHesap.BENZIN)));
        // Bugünün ve son yolculuğun süresi, trafikte geçeni
        long sn = Saat.simdi();
        long[] gs = km.gunSure(km.gun(sn));
        dp.put("ab", new JSONObject().put("a", km.gun(sn).substring(0, 7)).put("k", (km.toplam - km.ay(sn)) / 1000));      // ayın başladığı km
        dp.put("gd", new JSONObject().put("g", km.gun(sn)).put("m", Math.round(km.bugun(sn))).put("s", gs[0]).put("t", gs[1]));
        KmHesap.Yolculuk sy = km.simdi != null ? km.simdi : km.gecmis.isEmpty() ? null : km.gecmis.get(0);
        if (sy != null) dp.put("sy", new JSONObject().put("b", sy.bas).put("e", sy.son).put("s", km.sure(sy)).put("t", km.trafik(sy)));
        // Son yolculuklar: telefonun yolculuğu araçtakiyle aynı yerde bölünmemiş olabilir, süreyi kendisi toplar
        JSONArray sl = new JSONArray();
        for (int i = km.simdi != null ? -1 : 0; i < Math.min(6, km.gecmis.size()); i++) {
            KmHesap.Yolculuk x = i < 0 ? km.simdi : km.gecmis.get(i);
            sl.put(new JSONObject().put("b", x.bas).put("e", x.son).put("s", km.sure(x)).put("t", km.trafik(x)));
        }
        dp.put("sl", sl);
        y.put("depo", dp);
        if (o.has("trafik")) {
            List<String> t = TrafikKaro.ben.istek();
            if (!t.isEmpty()) y.put("trafik", new JSONArray(t));
        }
        JSONArray yy = Hedefler.yeniYerler(c);
        if (yy != null) y.put("yerYeni", yy);
        JSONObject yi = Hedefler.istek();
        if (yi != null) y.put("yol", yi);
        if (yi != null || Hedefler.acik) y.put("acele", true);
        if (AracKart.al(c, o)) y.put("logoIste", true);
        if (Depo.yolYerleriEski(c, o.optString("yolIz"))) y.put("yolIste", true);
        if (kmt != null) y.put("kmdOk", kmt);
        // Biten yolculuklar: telefondaki Yolculuklarım sayfası trafik süresini ve kendisinde olmayan yolculukları buradan alır
        if (o.has("gecIz")) {
            String iz = km.gecmis.isEmpty() ? "0" : km.gecmis.size() + "_" + km.gecmis.get(0).bas + "_" + km.gecmis.get(km.gecmis.size() - 1).bas;
            if (!iz.equals(o.optString("gecIz"))) {
                JSONArray gl = new JSONArray();
                for (int i = 0; i < Math.min(400, km.gecmis.size()); i++) {
                    KmHesap.Yolculuk x = km.gecmis.get(i);
                    gl.put(new JSONArray().put(x.bas / 1000).put(x.son / 1000).put(Math.round(x.metre)).put(km.sure(x) / 1000).put(x.trafikMs < 0 ? -1 : km.trafik(x) / 1000));
                }
                y.put("gec", gl).put("gecIz", iz);
            }
        }
        if (o.has("pano")) y.put("ekran", Pano.ekran(c));
        return y.toString();
    }
}
