package com.alikiyak.aracekrani;

import android.Manifest;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.location.LocationManager;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.StatFs;
import android.os.Environment;
import android.provider.Settings;
import android.text.InputType;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class MainActivity extends Activity {
    private static final Locale TR = new Locale("tr", "TR");
    /** Araç ekranlarında iPhone'u yansıtan uygulamaların bilinen adları */
    private static final String[] CARPLAY = {"zlink", "tlink", "carplay", "car play", "speedplay", "autokit", "auto kit",
            "phonemirror", "carlink", "carbit", "easyconn", "car auto", "phonelink", "phone link"};
    private static final String[][] KUTULAR = {
            {"müzik", "music", "spotify"}, {"radyo", "radio"}, {"bluetooth", "telefon", "phone"}, {"kamera", "camera", "dvr"}};

    private final Handler el = new Handler(Looper.getMainLooper());
    private final EkranCizici cz = new EkranCizici();
    private Ekran ekran;
    private SharedPreferences ayar;
    private float hedef, devirHedef;
    private static final SimpleDateFormat saatB = new SimpleDateFormat("HH:mm", TR), tarihB = new SimpleDateFormat("d MMM EEE", TR);

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        ayar = Depo.ayar(this);
        ben = this;
        ekran = new Ekran(this);
        setContentView(ekran);
        if (!ayar.getBoolean("ilk", false)) otomatikSec();
        kutulariYukle();
        haritaAyarla();
        if (!SurusServisi.izin(this)) izinIste();
    }

    private HaritaKaro karo;
    private void haritaAyarla() {
        boolean acik = ayar.getBoolean("canli", true);
        if (acik && karo == null) karo = new HaritaKaro(getApplicationContext(), () -> ekran.invalidate());
        SurusServisi.harita.karolar = karo;
        TrafikKaro.ben.acik = ayar.getBoolean("trafik", true);
        SurusServisi.harita.trafik = TrafikKaro.ben;
        SurusServisi.harita.kuzey = ayar.getBoolean("kuzey", false);
        gorunumKoy(this, ayar, cz);
        cz.harita = acik ? SurusServisi.harita : null;
        ekran.invalidate();
    }

    private void izinIste() {
        List<String> l = new ArrayList<>();
        l.add(Manifest.permission.ACCESS_FINE_LOCATION);
        l.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        if (Build.VERSION.SDK_INT >= 33) l.add("android.permission.POST_NOTIFICATIONS");
        requestPermissions(l.toArray(new String[0]), 1);
    }

    @Override public void onRequestPermissionsResult(int k, String[] a, int[] s) {
        super.onRequestPermissionsResult(k, a, s);
        if (SurusServisi.izin(this)) { SurusServisi.baslat(this); ustteIzin(); }
        else mesaj("Km sayabilmem için konum izni gerekli. Ayarlar'dan tekrar isteyebilirsin.");
    }

    /** CarPlay üstündeki küçük gösterge ve otomatik açılış için */
    private void ustteIzin() {
        if (Settings.canDrawOverlays(this) || ayar.getBoolean("ustteSoruldu", false)) return;
        ayar.edit().putBoolean("ustteSoruldu", true).apply();
        new AlertDialog.Builder(this).setTitle("Bir izin daha")
                .setMessage("CarPlay açıkken hızını köşede gösterebilmem ve araç açılınca kendiliğinden başlayabilmem için \"diğer uygulamaların üzerinde göster\" iznini aç.")
                .setPositiveButton("İzni aç", (d, w) -> ustteAc()).setNegativeButton("Şimdi değil", null).show();
    }
    private void ustteAc() { ac(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))); }

    @Override protected void onResume() {
        super.onResume();
        tamEkran();
        SurusServisi.baslat(this);
        SurusServisi.onde(true);
        if (MenuTusu.vazgecildi()) { SurusServisi.bekleyen = -1; el.post(() -> moveTaskToBack(true)); }
        final int bek = SurusServisi.bekleyen;
        SurusServisi.bekleyen = -1;
        if (bek >= 0) el.postDelayed(() -> dokun(bek), 300);
        SurusServisi.videoAcik = false;
        SurusServisi.digerAcik = false;
        Rota.ben.vardi = () -> { Hedefler.kaydet(this); Toast.makeText(this, "Vardın.", Toast.LENGTH_LONG).show(); };
        el.removeCallbacks(tik);
        el.post(tik);
    }
    @Override protected void onPause() {
        super.onPause();
        el.removeCallbacks(tik);
        SurusServisi.onde(false);
        Depo.kaydet(this);
    }
    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) tamEkran(); }
    @Override public void onBackPressed() { moveTaskToBack(true); }

    @SuppressWarnings("deprecation")
    private void tamEkran() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    private final Runnable tik = new Runnable() {
        @Override public void run() { doldur(); ekran.invalidate(); el.postDelayed(this, 500); }
    };

    private void doldur() {
        veri(this, cz);
        hedef = (float) SurusServisi.hizKmh(this);
        ObdOku.Deger o = ObdOku.taze();
        devirHedef = o == null ? 0 : o.devir;
    }

    static double benzinDepo(Context c) { return Depo.ayar(c).getFloat("benzinDepo", 45); }
    static double benzinL100(Context c) { return Obd.benzinTuketim(Depo.ayar(c).getFloat("benzinL100", 0), Depo.km(c).tuketim(KmHesap.LPG)); }

    /** Kalan yol: araçtaki menzil girildiyse ona eşitlenmiş, yoksa 6 litre yedekle */
    static int benzinYol(Context c, int depo, KmHesap.Yakit f) {
        SharedPreferences a = Depo.ayar(c);
        float m = a.getFloat("menzil", 0);
        if (m <= 0) return Obd.kalanYol(depo, benzinDepo(c), benzinL100(c));
        return Obd.esitYol(depo, benzinDepo(c), benzinL100(c), a.getFloat("menzilYedek", 6), m, a.getFloat("menzilYuzde", 0), f != null && f.saat > a.getLong("menzilT", 0));
    }
    /** Son ölçülen depo yüzdesi, yoksa -1 */
    static int depoSimdi(Context c) {
        ObdOku.Deger d = ObdOku.taze();
        return d != null && d.depo >= 0 ? d.depo : Depo.ayar(c).getInt("depoSon", -1);
    }

    /** Depo OBD'den geliyorsa benzin kartında kalan yol */
    private static void benzinKart(Context c, EkranCizici cz) {
        ObdOku.Deger d = ObdOku.taze();
        KmHesap k = Depo.km(c);
        KmHesap.Yakit f = k.sonYakit(KmHesap.BENZIN);
        int depo = d == null ? -1 : d.depo;
        String alt = f == null ? "yaklaşık, benzinle" : alim(k, f);
        if (depo < 0) {                                     // OBD bağlı değil: son ölçüm, sonrasında benzin alınmadıysa
            long t = Depo.ayar(c).getLong("depoT", 0);
            if (Obd.olcumGecerli(t, f == null ? 0 : f.saat, f != null && f.tel)) depo = Depo.ayar(c).getInt("depoSon", -1);
            alt = "Son ölçüm " + gunAySaat.format(new Date(t));
        }
        if (depo < 0) { cz.benzin = null; return; }
        int yol = benzinYol(c, depo, f);
        cz.benzin = new String[]{yol > 0 ? "~" + yol + " km" : "Yedekte", "%" + depo, Math.round(depo * benzinDepo(c) / 100) + " L", alt};
        cz.benzinAz = yol <= 30;
    }

    /** Alttaki satır: son alım, o günden beri km ve gün */
    private static String alim(KmHesap k, KmHesap.Yakit f) {
        return "Alım " + gunAy.format(new Date(f.saat)) + " · " + Bicim.km0(Math.max(0, k.toplam - f.metre)) + " km · " + gunYaz(KmHesap.gunFarki(f.saat, Saat.simdi()));
    }

    static double lpgTank(Context c) { return Depo.ayar(c).getFloat("lpgTank", 32); }

    /** OBD LPG deposunu bilmez: son alımdan beri gidilen km ve tüketimden hesaplanır */
    private static void lpgKart(Context c, EkranCizici cz) {
        KmHesap k = Depo.km(c);
        KmHesap.Yakit f = k.sonYakit(KmHesap.LPG);
        double t = k.tuketim(KmHesap.LPG);
        if (f == null || t < 5 || t > 25) { cz.lpg = null; return; }
        double km = Math.max(0, k.toplam - f.metre) / 1000, l = Obd.lpgLitre(lpgTank(c), t, km);
        int yol = Obd.lpgYol(lpgTank(c), t, km);
        cz.lpg = new String[]{yol > 0 ? "~" + yol + " km" : "LPG al", "%" + Math.round(l / lpgTank(c) * 100), Math.round(l) + " L",
                "Alım " + gunAy.format(new Date(f.saat)) + " · " + Bicim.km0(km * 1000) + " km · " + String.format(TR, "%.1f L/100", t)};
        cz.lpgAz = yol <= 30;
    }

    private void benzinGir() {
        final EditText e1 = new EditText(this), e2 = new EditText(this), e3 = new EditText(this), e4 = new EditText(this);
        for (EditText e : new EditText[]{e1, e2, e3, e4}) {
            e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            e.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789.,"));
        }
        e4.setHint("Göstergede yazan km, örnek 63");
        e3.setHint("LPG doldurunca kaç litre alıyor? (32)");
        e3.setText(String.format(TR, "%.0f", lpgTank(this)));
        e1.setHint("Benzin deposu kaç litre? (45)");
        e1.setText(String.format(TR, "%.0f", benzinDepo(this)));
        e2.setHint("100 km'de kaç litre benzin? (boş: otomatik)");
        float v = ayar.getFloat("benzinL100", 0);
        if (v > 0) e2.setText(String.format(TR, "%.1f", v));
        android.widget.LinearLayout l = new android.widget.LinearLayout(this);
        l.setOrientation(android.widget.LinearLayout.VERTICAL);
        int b = (int) (20 * getResources().getDisplayMetrics().density);
        l.setPadding(b, 0, b, 0);
        for (int i = -1; i < 3; i++) {
            TextView t = new TextView(this);
            t.setText(i < 0 ? "Aracın gösterdiği benzin menzili, km (boş: değişmez)" : new String[]{"LPG, dolumda aldığı litre", "Benzin deposu, litre", "Benzin tüketimi, L/100 (boş: otomatik)"}[i]);
            l.addView(t);
            l.addView(i < 0 ? e4 : i == 0 ? e3 : i == 1 ? e1 : e2);
        }
        android.widget.ScrollView kay = new android.widget.ScrollView(this);
        kay.addView(l);
        new AlertDialog.Builder(this).setTitle("Kalan yol")
                .setMessage("Her LPG alımında tam doldurduğun varsayılır. Araçtaki benzin menzilini yazarsan kalan yol ona eşitlenir; aracınki değişince yeniden yazabilirsin.").setView(kay)
                .setPositiveButton("Kaydet", (d, w) -> {
                    double a = 0, c = 0, g = 0, m = 0;
                    try {
                        a = Double.parseDouble(e1.getText().toString().trim().replace(',', '.'));
                        g = Double.parseDouble(e3.getText().toString().trim().replace(',', '.'));
                        String s = e2.getText().toString().trim().replace(',', '.');
                        c = s.isEmpty() ? 0 : Double.parseDouble(s);
                        s = e4.getText().toString().trim().replace(',', '.');
                        m = s.isEmpty() ? 0 : Double.parseDouble(s);
                    } catch (NumberFormatException x) { a = 0; }
                    if (a < 10 || a > 150 || g < 10 || g > 150 || (c != 0 && (c < 3 || c > 30)) || m < 0 || m > 900) { mesaj("Kaydedilmedi, sayıları kontrol et."); return; }
                    ayar.edit().putFloat("lpgTank", (float) g).putFloat("benzinDepo", (float) a).putFloat("benzinL100", (float) c).apply();
                    if (m > 0) {
                        int dp = depoSimdi(this);
                        if (dp < 0) mesaj("Menzil için önce OBD bağlanıp depo okunmalı.");
                        else ayar.edit().putFloat("menzil", (float) m).putFloat("menzilYuzde", dp).putLong("menzilT", Saat.simdi())
                                .putFloat("menzilYedek", (float) Obd.yedekBul(dp, a, benzinL100(this), m)).apply();
                    }
                    doldur(); ekran.invalidate();
                }).setNegativeButton("Vazgeç", null).show();
    }

    /** Ekrandaki bütün yazılar; uzaktan panel de bunları kullanır */
    static void veri(android.content.Context c, EkranCizici cz) {
        SharedPreferences ayar = Depo.ayar(c);
        KmHesap k = Depo.km(c);
        long n = Saat.simdi();
        Date d = new Date(n);
        cz.saat = saatB.format(d);
        cz.tarih = tarihB.format(d);
        cz.gps = SurusServisi.hizVar();
        cz.gpsAd = SurusServisi.gpsVar() ? "GPS" : TelefonEs.konumVar() ? "iPhone" : "OBD";
        cz.hizAd = ObdOku.hiz() >= 0 ? "km/sa · araçtan" : "km/sa";
        cz.sinir = ayar.getInt("sinir", 120);
        obdDoldur(cz, ObdOku.taze());
        benzinKart(c, cz);
        lpgKart(c, cz);
        cz.hedef = Rota.ben.yazi(TelefonEs.yakinda(), n);
        Rota.Donus dn = Rota.ben.donus();
        if (dn == null) cz.okGizli = false;
        cz.donus = dn;
        cz.donusYol = dn == null ? "" : Rota.mesafe(Rota.ben.donusUzak(dn));
        cz.aracAd = ayar.getString("aracAd", "");
        cz.plaka = ayar.getString("aracPlaka", "");
        cz.logo = AracKart.logo(c);
        cz.bugun = Bicim.km1(k.bugun(n));
        cz.ay = Bicim.km1(k.ay(n));
        cz.toplam = Bicim.km0(k.toplam);
        cz.ham = "GPS " + Bicim.km1(k.hamToplam) + " km · " + oranYazi(k);
        KmHesap.Yolculuk y = k.simdi;
        cz.yol = Bicim.km1(y == null ? 0 : y.metre);
        cz.gunTl = tl(k.bugun(n) / 1000 * k.kmTl());
        cz.ayTl = tl(k.ay(n) / 1000 * k.kmTl());
        cz.yolTl = tl(k.tutar(y));
        cz.sure = y == null ? "0 dk" : Bicim.sure(y.son - y.bas);
        cz.ort = Math.round(y == null ? 0 : y.ortalama()) + " km/sa";
        cz.enYuksek = enYuksekYazi(y);
        for (int i = 0; i < 2; i++) {
            KmHesap.Yakit f = k.sonYakit(i);
            cz.yakitKm[i] = f == null ? null : Bicim.km0(Math.max(0, k.toplam - f.metre));
            double t = k.tuketim(i);
            cz.tuketim[i] = t > 0 ? String.format(TR, "%.1f L/100", t) : "";
            cz.tlKm[i] = t > 0 && f.tlKm > 0 ? String.format(TR, "%.2f ₺/km", f.tlKm) : "";
            cz.alim[i] = f == null ? "" : "Alım " + gunAy.format(new Date(f.saat)) + " · " + onceYaz(KmHesap.gunFarki(f.saat, n));
            cz.yakitAlt[i] = f == null ? "" : gunAy.format(new Date(f.saat)) + " · " + Bicim.km0(f.metre) + " km · " + gunYaz(KmHesap.gunFarki(f.saat, n));
        }
        String h = ayar.getString("harita", "");
        cz.haritaAlt = h.isEmpty() ? "seçmek için dokun" : "telefondan açılır";
    }

    private static void obdDoldur(EkranCizici cz, ObdOku.Deger d) {
        if (d == null) { cz.obd = null; cz.ariza = false; return; }
        cz.obd = new String[]{"" + d.devir, d.su > -50 ? d.su + "°" : "–", d.volt > 0 ? String.format(TR, "%.1f V", d.volt) : "–"};
        int k = EkranCizici.KIRMIZI, b = EkranCizici.YAZI;
        cz.obdRenk[0] = d.devir > 5500 ? k : b;
        cz.obdRenk[1] = d.su >= 108 ? k : d.su > -50 && d.su < 50 ? EkranCizici.MAVI : b;
        cz.obdRenk[2] = d.volt > 0 && (d.volt > 15.2 || (d.devir > 1000 ? d.volt < 12.8 : d.volt < 11.8)) ? k : b;
        cz.ariza = d.ariza;
    }

    /** Aracın verdiği bütün değerler, açıkken yenilenir */
    private void obdPencere() {
        final TextView t = new TextView(this);
        t.setTextSize(19);
        int b = (int) (22 * getResources().getDisplayMetrics().density);
        t.setPadding(b, b / 2, b, 0);
        t.setText("Okunuyor…");
        android.widget.ScrollView s = new android.widget.ScrollView(this);
        s.addView(t);
        ObdOku.hepsi = null;
        ObdOku.ayrinti = true;
        final Runnable[] r = new Runnable[1];
        r[0] = () -> {
            String[] l = ObdOku.hepsi;
            ObdOku.Deger d = ObdOku.taze();
            if (d == null) t.setText("OBD cihazı " + ObdOku.durum + ".");
            else if (l != null) t.setText(android.text.TextUtils.join("\n", l) + "\n\n" + ObdOku.kodYazi(d));
            el.postDelayed(r[0], 700);
        };
        r[0].run();
        AlertDialog a = new AlertDialog.Builder(this).setTitle("Araç bilgileri").setView(s).setPositiveButton("Kapat", null).create();
        a.setOnDismissListener(x -> { ObdOku.ayrinti = false; el.removeCallbacks(r[0]); });
        a.show();
    }

    static final SimpleDateFormat gunAy = trBicim("dd.MM"), gunAySaat = trBicim("dd.MM HH:mm"), gunAyYil = trBicim("dd.MM.yyyy");
    private static SimpleDateFormat trBicim(String s) {
        SimpleDateFormat f = new SimpleDateFormat(s, TR);
        f.setTimeZone(TimeZone.getTimeZone("Europe/Istanbul"));
        return f;
    }
    private static String onceYaz(long g) { return g <= 0 ? "bugün" : g == 1 ? "dün" : g + " gün"; }
    private static String gunYaz(long g) { return g == 0 ? "bugün" : g + " gün"; }

    // ---- yakıt ----
    private static final String[] YAKIT_AD = {"LPG", "Benzin"};

    private void yakit() {
        final KmHesap k = Depo.km(this);
        final List<String> l = new ArrayList<>();
        l.add("+  LPG aldım");
        l.add("+  Benzin aldım");
        for (KmHesap.Yakit y : k.yakitlar)
            l.add(YAKIT_AD[y.tur == 0 ? 0 : 1] + ", " + gunAyYil.format(new Date(y.saat)) + "\n" + Bicim.km0(y.metre) + " km'de" + (y.litre > 0 ? String.format(TR, ", %.2f litre", y.litre) : "") + (y.tel ? " (iPhone'dan)" : ""));
        new AlertDialog.Builder(this).setTitle("Yakıt")
                .setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, l), (d, w) -> {
                    if (w < 2) { yakitGir(w, Saat.simdi(), "", ""); return; }
                    final KmHesap.Yakit y = k.yakitlar.get(w - 2);
                    if (y.tel) { mesaj("Bu kayıt iPhone'dan geldi, oradan değiştir."); return; }
                    new AlertDialog.Builder(this).setMessage("Bu yakıt kaydı silinsin mi?\n\n" + l.get(w))
                            .setPositiveButton("Sil", (d2, w2) -> { k.yakitlar.remove(y); Depo.kaydet(this); doldur(); ekran.invalidate(); })
                            .setNegativeButton("Vazgeç", null).show();
                }).setNegativeButton("Kapat", null).show();
    }

    private void yakitGir(final int tur, final long saat, String yazilan, String yazilanLitre) {
        final KmHesap k = Depo.km(this);
        if (k.toplam < 1000) { mesaj("Önce aracın göstergesindeki km'yi gir."); kmGir(); return; }
        final EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setText(yazilan.isEmpty() ? String.valueOf((long) (k.toplam / 1000)) : yazilan);
        e.setSelectAllOnFocus(true);
        final EditText m = new EditText(this);
        m.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        m.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789.,"));
        m.setHint("Kaç litre? (tüketim için, boş kalabilir)");
        m.setText(yazilanLitre);
        final android.widget.LinearLayout kutu = new android.widget.LinearLayout(this);
        kutu.setOrientation(android.widget.LinearLayout.VERTICAL);
        kutu.addView(e);
        kutu.addView(m);
        new AlertDialog.Builder(this).setTitle(YAKIT_AD[tur] + " aldım, " + gunAyYil.format(new Date(saat))).setView(kutu)
                .setMessage("Yakıt aldığında göstergede yazan km ve aldığın litre:")
                .setPositiveButton("Kaydet", (d, w) -> {
                    String t = e.getText().toString().trim();
                    if (t.isEmpty() || t.length() > 7 || Integer.parseInt(t) > k.toplam / 1000 + 1) {
                        mesaj("Kaydedilmedi. Yakıt km'si şimdiki göstergeden büyük olamaz.");
                        return;
                    }
                    double lt = 0;
                    String ms = m.getText().toString().trim().replace(',', '.');
                    if (!ms.isEmpty()) {
                        try { lt = Double.parseDouble(ms); } catch (NumberFormatException x) { lt = -1; }
                        if (lt <= 0 || lt > 200) { mesaj("Kaydedilmedi. Litreyi kontrol et."); return; }
                    }
                    k.yakitEkle(tur, saat, Integer.parseInt(t)).litre = lt;
                    Depo.kaydet(this);
                    doldur(); ekran.invalidate();
                })
                .setNeutralButton("Tarihi değiştir", (d, w) -> {
                    final Calendar c = Calendar.getInstance(TimeZone.getTimeZone("Europe/Istanbul"));
                    c.setTimeInMillis(Saat.simdi());
                    c.setTimeInMillis(saat);
                    new DatePickerDialog(this, (v, yil, ay, gun) -> {
                        c.set(yil, ay, gun);
                        yakitGir(tur, Math.min(c.getTimeInMillis(), Saat.simdi()), e.getText().toString().trim(), m.getText().toString().trim());
                    }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
                })
                .setNegativeButton("Vazgeç", null).show();
    }

    // ---- uygulamalar ----
    private static class Uyg { String ad, kim; ResolveInfo r; @Override public String toString() { return ad; } }

    private List<Uyg> uygulamalar() {
        PackageManager pm = getPackageManager();
        List<Uyg> l = new ArrayList<>();
        for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)) {
            if (r.activityInfo.packageName.equals(getPackageName())) continue;
            Uyg u = new Uyg();
            u.r = r;
            u.ad = String.valueOf(r.loadLabel(pm));
            u.kim = new ComponentName(r.activityInfo.packageName, r.activityInfo.name).flattenToString();
            l.add(u);
        }
        Collections.sort(l, (a, b) -> a.ad.compareToIgnoreCase(b.ad));
        return l;
    }

    private static Uyg ara(List<Uyg> l, String[] adlar, boolean paket) {
        for (String s : adlar) for (Uyg u : l)
            if (u.ad.toLowerCase(TR).contains(s) || u.ad.toLowerCase(Locale.US).contains(s)
                    || (paket && u.r.activityInfo.packageName.toLowerCase(Locale.US).contains(s))) return u;
        return null;
    }

    private void otomatikSec() {
        List<Uyg> l = uygulamalar();
        SharedPreferences.Editor e = ayar.edit().putBoolean("ilk", true);
        Uyg h = ara(l, CARPLAY, true);
        if (h != null) { e.putString("harita", h.kim); l.remove(h); }
        for (int i = 0; i < 4; i++) {
            Uyg u = ara(l, KUTULAR[i], false);
            if (u != null) { e.putString("kutu" + i, u.kim); l.remove(u); }
        }
        e.apply();
    }

    /** Boş duran ilk kutuya bir kez Yandex Harita konur; kullanıcı değiştirirse dokunulmaz */
    private void yandexKutu() {
        if (ayar.getBoolean("yandexKutu", false)) return;
        SharedPreferences.Editor e = ayar.edit().putBoolean("yandexKutu", true);
        for (int i = 3; i >= 0; i--)
            if (ayar.getString("kutu" + i, "").isEmpty()) { e.putString("kutu" + i, new ComponentName(this, YandexEkran.class).flattenToString()); break; }
        e.apply();
    }

    private void kutulariYukle() { yandexKutu(); kutular(this, cz); }

    static void kutular(android.content.Context c0, EkranCizici cz) {
        SharedPreferences ayar = Depo.ayar(c0);
        PackageManager pm = c0.getPackageManager();
        for (int i = 0; i < 4; i++) {
            cz.ad[i] = null; cz.simge[i] = null;
            ComponentName c = ComponentName.unflattenFromString(ayar.getString("kutu" + i, ""));
            if (c == null) continue;
            try {
                cz.ad[i] = String.valueOf(pm.getActivityInfo(c, 0).loadLabel(pm));
                Drawable d = pm.getActivityIcon(c);
                Bitmap b = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888);
                d.setBounds(0, 0, 128, 128);
                d.draw(new Canvas(b));
                cz.simge[i] = b;
            } catch (PackageManager.NameNotFoundException ignored) { }
        }
    }

    private void uygSec(String baslik, String anahtar) {
        final List<Uyg> l = uygulamalar();
        ResolveInfo yr = getPackageManager().resolveActivity(new Intent(this, YandexEkran.class), 0);
        if (yr != null) {
            Uyg yu = new Uyg();
            yu.r = yr; yu.ad = "Yandex Harita (internetten)";
            yu.kim = new ComponentName(this, YandexEkran.class).flattenToString();
            l.add(0, yu);
        }
        AlertDialog.Builder b = new AlertDialog.Builder(this).setTitle(baslik)
                .setAdapter(new UygListe(l), (d, w) -> {
                    if (anahtar == null) baslat(l.get(w).kim);
                    else { ayar.edit().putString(anahtar, l.get(w).kim).apply(); kutulariYukle(); doldur(); ekran.invalidate(); }
                }).setNegativeButton("Kapat", null);
        if (anahtar != null) b.setNeutralButton("Boşalt", (d, w) -> { ayar.edit().remove(anahtar).apply(); kutulariYukle(); });
        b.show();
    }

    private class UygListe extends ArrayAdapter<Uyg> {
        UygListe(List<Uyg> l) { super(MainActivity.this, android.R.layout.simple_list_item_1, l); }
        @Override public View getView(int i, View v, ViewGroup g) {
            TextView t = (TextView) super.getView(i, v, g);
            float y = getResources().getDisplayMetrics().density;
            Drawable d = getItem(i).r.loadIcon(getPackageManager());
            d.setBounds(0, 0, (int) (40 * y), (int) (40 * y));
            t.setCompoundDrawables(d, null, null, null);
            t.setCompoundDrawablePadding((int) (16 * y));
            return t;
        }
    }

    private void baslat(String kim) {
        ComponentName c = ComponentName.unflattenFromString(kim);
        if (c == null) return;
        if (video(c.getPackageName()) && !videoIzin()) return;
        SurusServisi.digerAcik = !kim.equals(ayar.getString("harita", ""));
        ac(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(c)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
    }
    private void ac(Intent i) {
        try { startActivity(i); } catch (RuntimeException e) { mesaj("Bu ekran açılamadı."); }
    }
    private void mesaj(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }

    // ---- YouTube ----
    private static boolean video(String paket) { return paket.contains("youtube") && !paket.contains("music"); }

    /** Video yalnızca araç dururken açılır; araç yürüyünce servis ana ekrana döner. */
    private boolean videoIzin() {
        if (SurusServisi.hareketKmh(this) > 5) { mesaj("YouTube araç dururken açılır."); return false; }
        if (Build.VERSION.SDK_INT >= 29 && !Settings.canDrawOverlays(this)) {
            mesaj("YouTube için önce \"üzerinde göster\" iznini aç. Araç yürüyünce ekranı bununla kapatıyorum.");
            ustteAc();
            return false;
        }
        SurusServisi.videoAcik = true;
        return true;
    }

    private void youtube() {
        SurusServisi.digerAcik = true;
        if (TelefonEs.vekil() != null) {
            if (SurusServisi.hareketKmh(this) > 5) mesaj("YouTube araç dururken açılır.");
            else ac(new Intent(this, YoutubeEkran.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return;
        }
        for (Uyg u : uygulamalar()) if (video(u.r.activityInfo.packageName)) { baslat(u.kim); return; }
        if (videoIzin()) ac(new Intent(Intent.ACTION_VIEW, Uri.parse("https://m.youtube.com")));
    }

    /** Seçilmişse araç ekranındaki uygulama, yoksa telefondan CarPlay */
    private void youtubeMusic() {
        String m = ayar.getString("ytmuzik", ""), h = ayar.getString("harita", "");
        if (!m.isEmpty()) baslat(m);
        else if (h.isEmpty()) uygSec("Araç ekranındaki CarPlay uygulaması hangisi?", "harita");
        else { mesaj("CarPlay'de YouTube Music simgesine dokun."); baslat(h); }
    }

    // ---- uzaktan panel ----
    static MainActivity ben;

    @Override protected void onDestroy() { if (ben == this) ben = null; super.onDestroy(); }

    /** Panelden değişen ayarları ekrana yansıtır */
    static void yenile() {
        MainActivity m = ben;
        if (m == null) return;
        m.haritaAyarla();
        m.doldur();
        m.ekran.invalidate();
    }

    static void tazele() { MainActivity m = ben; if (m != null) m.ekran.invalidate(); }

    /** Panelden basılan düğme; araçta soru penceresi açacak olanlar yapılmaz */
    static String uzaktanDokun(int n) {
        MainActivity m = ben;
        if (m == null) return "Araç Ekranı şu an açık değil.";
        if (n >= EkranCizici.GERI && n <= EkranCizici.ILERI) { m.dokun(n); return null; }
        if (SurusServisi.hareketKmh(m) > 5) return "Araç giderken ekrandaki uygulama değiştirilmez.";
        boolean carplay = !m.ayar.getString("harita", "").isEmpty();
        if (n == EkranCizici.HARITA ? carplay : n == EkranCizici.MUZIK ? carplay || !m.ayar.getString("ytmuzik", "").isEmpty()
                : n == EkranCizici.VIDEO || (n >= EkranCizici.KUTU && n < EkranCizici.KUTU + 4 && m.cz.ad[n - EkranCizici.KUTU] != null)) {
            m.dokun(n);
            return null;
        }
        return "Bu düğmenin uygulaması araçta seçilmemiş.";
    }

    // ---- dokunma ----
    private void dokun(int n) {
        if (n == EkranCizici.HEDEF) Hedefler.ac(this);
        else if (n == EkranCizici.GECIS) cz.okGizli = !cz.okGizli;
        else if (n == EkranCizici.OBD) obdPencere();
        else if (n == EkranCizici.HARITA) {
            String h = ayar.getString("harita", "");
            if (h.isEmpty()) uygSec("Araç ekranındaki CarPlay uygulaması hangisi?", "harita"); else baslat(h);
        } else if (n == EkranCizici.YOLCULUK) yolculuklar();
        else if (n == EkranCizici.YAKIT) yakit();
        else if (n == EkranCizici.MUZIK) youtubeMusic();
        else if (n == EkranCizici.VIDEO) youtube();
        else if (n == EkranCizici.UYGULAMA) uygSec("Uygulamalar", null);
        else if (n == EkranCizici.AYAR) ayarlar();
        else if (n == EkranCizici.GERI) tus(KeyEvent.KEYCODE_MEDIA_PREVIOUS);
        else if (n == EkranCizici.OYNAT) tus(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
        else if (n == EkranCizici.ILERI) tus(KeyEvent.KEYCODE_MEDIA_NEXT);
        else if (n >= EkranCizici.KUTU) {
            int i = n - EkranCizici.KUTU;
            if (cz.ad[i] == null) uygSec("Buraya hangi uygulama gelsin?", "kutu" + i);
            else baslat(ayar.getString("kutu" + i, ""));
        }
    }
    private void uzun(int n) {
        if (n == EkranCizici.HEDEF || n == EkranCizici.OBD || n == EkranCizici.GECIS) dokun(n);
        else if (n == EkranCizici.HARITA) uygSec("Araç ekranındaki CarPlay uygulaması hangisi?", "harita");
        else if (n == EkranCizici.MUZIK) uygSec("YouTube Music hangi uygulamayla açılsın?", "ytmuzik");
        else if (n == EkranCizici.YAKIT || n == EkranCizici.VIDEO) dokun(n);
        else if (n >= EkranCizici.KUTU) uygSec("Buraya hangi uygulama gelsin?", "kutu" + (n - EkranCizici.KUTU));
    }
    private void tus(int k) {
        AudioManager a = (AudioManager) getSystemService(AUDIO_SERVICE);
        a.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, k));
        a.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, k));
    }

    private static String tl(double t) { return t < .05 ? "" : String.format(TR, t < 100 ? "%.1f ₺" : "%,.0f ₺", t); }
    private void yolculuklar() {
        final KmHesap k = Depo.km(this);
        SimpleDateFormat f = new SimpleDateFormat("d MMMM EEE, HH:mm", TR), s = new SimpleDateFormat("HH:mm", TR);
        f.setTimeZone(TimeZone.getTimeZone("Europe/Istanbul"));
        s.setTimeZone(TimeZone.getTimeZone("Europe/Istanbul"));
        List<String> l = new ArrayList<>();
        l.add("Bu yolculuk: " + Bicim.km1(k.simdi == null ? 0 : k.simdi.metre) + " km" + (k.tutar(k.simdi) >= .05 ? ", yakıt yaklaşık " + tl(k.tutar(k.simdi)) : "") + "\nGPS ile toplam (ham): " + Bicim.km1(k.hamToplam)
                + " km\nTahmini km (gösterge): " + Bicim.km0(k.toplam) + " km\nDüzeltme oranı " + oranYazi(k)
                + (ayar.contains("telefon") ? " (iPhone'dan)" : ""));
        for (KmHesap.Yolculuk y : k.gecmis)
            l.add(f.format(new Date(y.bas)) + "–" + s.format(new Date(y.son)) + "\n" + Bicim.km1(y.metre) + " km, "
                    + Bicim.sure(y.son - y.bas) + ", ortalama " + Math.round(y.ortalama()) + ", en yüksek " + enYuksekYazi(y) + (y.tutar >= .05 ? "\nYakıt yaklaşık " + tl(y.tutar) : ""));
        AlertDialog.Builder b = new AlertDialog.Builder(this).setTitle("Yolculuk takibi").setPositiveButton("Kapat", null);
        if (k.gecmis.isEmpty()) l.add("Henüz biten yolculuk yok. Motor 1 dakikadan uzun kapalı kalınca ya da araç 10 dakika durunca yolculuk buraya kaydedilir.");
        b.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, l), null);
        if (k.simdi != null) b.setNeutralButton("Bu yolculuğu bitir", (d, w) -> { k.bitir(); Depo.kaydet(this); doldur(); ekran.invalidate(); });
        b.show();
    }

    private void ayarlar() {
        final KmHesap k = Depo.km(this);
        final boolean balon = ayar.getBoolean("balon", true), acilis = ayar.getBoolean("acilis", true);
        final boolean canli = ayar.getBoolean("canli", true), kuzey = ayar.getBoolean("kuzey", false);
        boolean ust = Settings.canDrawOverlays(this);
        int sn = ayar.getInt("sinir", 120);
        String[] m = {
                "Gösterge km'sini gir (" + Bicim.km0(k.toplam) + " km)",
                "CarPlay uygulamasını seç",
                "CarPlay üstünde gösterge (hız, km, yakıt): " + (!balon ? "kapalı" : ust ? "açık" : "izin bekliyor"),
                "Hız uyarısı: " + (sn > 0 ? sn + " km/sa" : "kapalı"),
                "Araç açılınca kendiliğinden başla: " + (!acilis ? "kapalı" : ust ? "açık" : "izin bekliyor"),
                "Ana ekran olarak ayarla",
                "iPhone eşleşmesi: " + esYazi(),
                "Düzeltme oranı: " + oranYazi(k),
                "İzinler (konum)",
                "Canlı harita: " + (canli ? "açık" : "kapalı"),
                "Harita yönü: " + (kuzey ? "kuzey üstte" : "gittiğin yön üstte"),
                "Cihaz bilgisi ve donma kaydı",
                "OBD denemesi (aracın kendi bilgileri)",
                "OBD bilgileri (devir, su, akü, benzin): " + (ayar.getBoolean("obd", true) ? ObdOku.taze() != null ? "açık, bağlı" : "açık, " + ObdOku.durum : "kapalı"),
                String.format(TR, "Kalan yol ayarı: LPG %.0f L, benzin %.0f L", lpgTank(this), benzinDepo(this)),
                "Haritada trafik renkleri: " + (ayar.getBoolean("trafik", true) ? "açık" : "kapalı"),
                "Ekran tasarımı: " + gorunumAd(gorunum(ayar)),
                "Ekranın MENU tuşu Araç Ekranı'nı açsın: " + (!ayar.getBoolean("menuTusu", true) ? "kapalı" : MenuTusu.izin(this) ? "açık" : "açık (çalışmıyorsa dokun, izin ver)")};
        new AlertDialog.Builder(this).setTitle("Ayarlar  ·  Design: Ali Kıyak").setItems(m, (d, w) -> {
            switch (w) {
                case 0: kmGir(); break;
                case 1: uygSec("Araç ekranındaki CarPlay uygulaması hangisi?", "harita"); break;
                case 2: anahtar("balon", balon); break;
                case 3: sinirSec(); break;
                case 4: anahtar("acilis", acilis); break;
                case 5: ac(new Intent(Settings.ACTION_HOME_SETTINGS)); break;
                case 6: esPencere(); break;
                case 7: oranGir(); break;
                case 8:
                    if (SurusServisi.izin(this)) {
                        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
                        if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) mesaj("Konum izni ve GPS açık.");
                        else ac(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                    } else ac(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName())));
                    break;
                case 9: ayar.edit().putBoolean("canli", !canli).apply(); haritaAyarla(); ayarlar(); break;
                case 10: ayar.edit().putBoolean("kuzey", !kuzey).apply(); haritaAyarla(); ayarlar(); break;
                case 12: startActivity(new Intent(this, ObdDeneme.class)); break;
                case 13: ayar.edit().putBoolean("obd", !ayar.getBoolean("obd", true)).apply(); ayarlar(); break;
                case 14: benzinGir(); break;
                case 15: ayar.edit().putBoolean("trafik", !ayar.getBoolean("trafik", true)).apply(); haritaAyarla(); ayarlar(); break;
                case 16: tasarimSec(); break;
                case 17:
                    boolean tus = ayar.getBoolean("menuTusu", true);
                    if (tus && !MenuTusu.izin(this)) {
                        new AlertDialog.Builder(this).setTitle("MENU tuşu")
                                .setMessage("Tuş hâlâ üreticinin ekranını açıyorsa \"kullanım erişimi\" izni gerekir. Açılan listeden Araç Ekranı'nı seçip izni aç.\n\nAraç Ekranı açıkken MENU'ye basarsan üreticinin ekranı gelir.")
                                .setPositiveButton("İzni aç", (d2, w2) -> ac(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)))
                                .setNeutralButton("Kapat, istemiyorum", (d2, w2) -> { ayar.edit().putBoolean("menuTusu", false).apply(); ayarlar(); })
                                .setNegativeButton("Vazgeç", null).show();
                    } else { ayar.edit().putBoolean("menuTusu", !tus).apply(); ayarlar(); }
                    break;
                default: cihaz();
            }
        }).setPositiveButton("Kapat", null).show();
    }

    /** Eski sürümde kaydedilmiş sahte GPS hızları gösterilmez */
    private static String enYuksekYazi(KmHesap.Yolculuk y) {
        return y != null && y.enYuksek > 200 ? "–" : Math.round(y == null ? 0 : y.enYuksek) + " km/sa";
    }

    private static String oranYazi(KmHesap k) { return String.format(TR, "×%.3f", k.oran); }

    private void oranGir() {
        final KmHesap k = Depo.km(this);
        if (ayar.contains("telefon")) { mesaj("Düzeltme oranı iPhone'dan geliyor, oradan değişir."); return; }
        final EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_TEXT);
        e.setText(String.format(TR, "%.3f", k.oran));
        new AlertDialog.Builder(this).setTitle("Düzeltme oranı").setView(e)
                .setMessage("GPS km'si bu sayıyla çarpılır. 1 yazarsan düzeltme yapılmaz.")
                .setPositiveButton("Kaydet", (d, w) -> {
                    double v = 0;
                    try { v = Double.parseDouble(e.getText().toString().trim().replace(',', '.')); } catch (NumberFormatException ignored) { }
                    if (v < 0.86 || v > 1.19) { mesaj("Kaydedilmedi. Oran 0,86 ile 1,19 arasında olmalı."); return; }
                    k.oran = v;
                    Depo.kaydet(this);
                    doldur(); ekran.invalidate();
                }).setNegativeButton("Vazgeç", null).show();
    }

    private String esYazi() {
        long t = ayar.getLong("esZaman", 0);
        return t == 0 ? "henüz yok" : trBicim("dd.MM HH:mm").format(new Date(t));
    }

    private void esPencere() {
        AlertDialog.Builder b = new AlertDialog.Builder(this).setTitle("iPhone eşleşmesi")
                .setMessage("Son eşleşme: " + esYazi() + "\n\nİki cihaz aynı Wi-Fi'de olmalı. iPhone'da Araçlarım'ı, Fatura Takip içindeki Araç bölümünü açınca km ve yakıt kayıtları buraya gelir. Yeni telefon kullanacaksan önce eşleşmeyi sıfırla.")
                .setPositiveButton("Kapat", null);
        if (ayar.contains("telefon")) b.setNeutralButton("Eşleşmeyi sıfırla", (d, w) -> {
            ayar.edit().remove("telefon").remove("esZaman").apply();
            mesaj("Sıfırlandı. İlk bağlanan telefonla yeniden eşleşir.");
        });
        b.show();
    }

    private void anahtar(String a, boolean simdi) {
        if (simdi && !Settings.canDrawOverlays(this)) { ustteAc(); return; }
        ayar.edit().putBoolean(a, !simdi).apply();
        if (!simdi && !Settings.canDrawOverlays(this)) ustteAc(); else ayarlar();
    }

    private void sinirSec() {
        final int[] v = {0, 50, 70, 80, 90, 100, 110, 120, 130, 140};
        String[] s = new String[v.length];
        for (int i = 0; i < v.length; i++) s[i] = v[i] == 0 ? "Kapalı" : v[i] + " km/sa";
        new AlertDialog.Builder(this).setTitle("Hangi hızı geçince kırmızı olsun?").setItems(s, (d, w) -> {
            ayar.edit().putInt("sinir", v[w]).apply(); doldur(); ekran.invalidate();
        }).show();
    }

    private void kmGir() {
        final EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setHint("Örnek: 154320");
        new AlertDialog.Builder(this).setTitle("Aracın göstergesinde yazan km").setView(e)
                .setMessage("Uygulama bu sayının üstüne sayar. En az 50 km gittikten sonra tekrar girersen aradaki farkı da düzeltir.")
                .setPositiveButton("Kaydet", (d, w) -> {
                    String t = e.getText().toString().trim();
                    if (t.isEmpty() || t.length() > 7) { mesaj("Km kaydedilmedi, sayıyı kontrol et."); return; }
                    final KmHesap k = Depo.km(this);
                    final double r = k.gostergeGir(Integer.parseInt(t));
                    Depo.kaydet(this);
                    doldur(); ekran.invalidate();
                    if (r > 0 && Math.abs(r - k.oran) > .002)
                        new AlertDialog.Builder(this).setTitle("Km düzeltmesi")
                                .setMessage(String.format(TR, "Aracın göstergesi GPS'ten %%%.1f %s sayıyor. Bundan sonra buna göre sayayım mı? Arada uygulama kapalıyken yol gittiysen \"Hayır\" de.",
                                        Math.abs(r - 1) * 100, r >= 1 ? "fazla" : "az"))
                                .setPositiveButton("Evet", (d2, w2) -> { k.oran = r; Depo.kaydet(this); })
                                .setNegativeButton("Hayır", null).show();
                }).setNegativeButton("Vazgeç", null).show();
    }

    private void cihaz() {
        ActivityManager.MemoryInfo m = new ActivityManager.MemoryInfo();
        ((ActivityManager) getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(m);
        StatFs f = new StatFs(Environment.getDataDirectory().getPath());
        double g = 1024.0 * 1024 * 1024;
        new AlertDialog.Builder(this).setTitle("Cihaz bilgisi").setMessage("Açılış kaydı:\n" + ayar.getString("acilisKayit", "yok") + "\n\n" + Bekci.rapor(this) + "\n\n" + String.format(TR,
                "Yazan Android sürümü: %s\nSistemin API seviyesi: %d\n(29 = Android 10, 30 = 11, 31-32 = 12, 33 = 13, 34 = 14)\n\nRAM: %.1f GB (boş %.1f GB)\nDepolama: %.1f GB\nİşlemci: %s, %d çekirdek\nModel: %s %s\n\nBazı araç ekranlarında yazılım bu değerleri de değiştirebilir.",
                Build.VERSION.RELEASE, Build.VERSION.SDK_INT, m.totalMem / g, m.availMem / g, f.getTotalBytes() / g,
                Build.HARDWARE, Runtime.getRuntime().availableProcessors(), Build.MANUFACTURER, Build.MODEL))
                .setPositiveButton("Kapat", null).show();
    }

    /** Ana ekran görünümü */
    // ---- ekran tasarımı ----
    /** 0 kadranlı, 1-30 hazır tasarım, 31-34 kadranlı ekranın renk temaları, 35 kartlı (ilk ekran), 36 ve sonrası 31. tasarımdan devam (kayıtlı seçimler kaymasın) */
    private static final int GORUNUM = 6 + TasarimlarEk.ADET;
    /** Listedeki ve kaydırmadaki sıra: kadranlı, bütün tasarımlar, renk temaları, kartlı */
    private static int sira(int k) { return k <= 30 ? k : k <= TasarimlarEk.ADET ? k + 5 : k - TasarimlarEk.ADET + 30; }
    private static int siradaki(int n) { int k = 0; while (sira(k) != n) k++; return k; }
    static int gorunum(SharedPreferences a) {
        int n = a.getInt("tasarim", a.getBoolean("kadranli", true) ? 0 : 35);
        return n < 0 || n >= GORUNUM ? 0 : n;
    }
    static void gorunumKoy(Context c, SharedPreferences a, EkranCizici z) {
        int n = gorunum(a);
        z.tasarim = n <= 30 ? n : n > 35 ? n - 5 : 0;
        int i = TasarimlarEk.arabaNo(z.tasarim);
        if (i >= 0) z.araba[i] = araba(c, i);
        z.kadranli = n != 35;
        z.temaKoy(n > 30 && n < 35 ? n - 30 : 0);
    }
    private static final int[] ARABA_R = {R.drawable.araba_arka, R.drawable.araba_yan, R.drawable.araba_on, R.drawable.araba_arkacap, R.drawable.vitrin_on, R.drawable.vitrin_cap};
    private static final android.graphics.Bitmap[] ARABA = new android.graphics.Bitmap[ARABA_R.length];
    private static android.graphics.Bitmap araba(Context c, int i) {
        if (ARABA[i] == null) {
            ARABA[i] = android.graphics.BitmapFactory.decodeResource(c.getResources(), ARABA_R[i]);
            if (ARABA[i] != null) ARABA[i].setHasMipMap(true);
        }
        return ARABA[i];
    }
    private static String gorunumAd(int n) {
        if (n > 35) return n - 5 + ". " + TasarimlarEk.ad(n - 5);
        return n == 0 ? "Kadranlı (mavi-gri)" : n <= 30 ? n + ". " + Tasarimlar.ADLAR[n - 1] : n == 35 ? "Kartlı (ilk ekran)" : "Kadranlı, " + KadranCizici.TEMA_AD[n - 31];
    }
    private void gorunumSec(int n) {
        ayar.edit().putInt("tasarim", n).apply();
        gorunumKoy(this, ayar, cz);
        ekran.invalidate();
        if (gorunumYazi != null) gorunumYazi.cancel();
        gorunumYazi = Toast.makeText(this, gorunumAd(n), Toast.LENGTH_SHORT);
        gorunumYazi.show();
    }
    private Toast gorunumYazi;
    private void tasarimSec() {
        String[] a = new String[GORUNUM];
        for (int i = 0; i < GORUNUM; i++) a[i] = gorunumAd(sira(i));
        new AlertDialog.Builder(this).setTitle("Ekran tasarımı (ekranı yana kaydırarak da değişir)")
                .setSingleChoiceItems(a, siradaki(gorunum(ayar)), (d, i) -> { d.dismiss(); gorunumSec(sira(i)); })
                .setNegativeButton("Kapat", null).show();
    }

    private class Ekran extends View {
        private boolean uzunOldu;
        private float ilkX, ilkY;
        private final Runnable uzunBas = () -> {
            int n = cz.basili;
            if (n < 0) return;
            uzunOldu = true; cz.basili = -1;
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            invalidate();
            uzun(n);
        };
        Ekran(Context c) { super(c); }
        @Override protected void onSizeChanged(int w, int h, int a, int b) { cz.boyut(w, h); }
        @Override protected void onDraw(Canvas c) {
            float f = hedef - cz.hiz;
            boolean akiyor = Math.abs(f) > .3f;
            cz.hiz = akiyor ? cz.hiz + f * .15f : hedef;
            float g = devirHedef - cz.devir;
            boolean kd = cz.kadranVar() || cz.tasarimVar(), doner = kd && Math.abs(g) > 12;
            cz.devir = doner ? cz.devir + g * .3f : devirHedef;
            cz.simdi = android.os.SystemClock.elapsedRealtime();
            cz.ciz(c);
            if (akiyor) postInvalidateDelayed(kd ? 50 : 33);
            else if (doner) postInvalidateDelayed(66);
            else if (cz.harita != null && cz.harita.hareketli()) postInvalidateDelayed(66);
            else if (cz.tasarim == 8 || (cz.tasarim == 15 || TasarimlarEk.yollu(cz.tasarim)) && cz.hiz > 1) postInvalidateDelayed(100);     // radar ve yol çizgileri
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    SurusServisi.acilisBirak();
                    uzunOldu = false;
                    ilkX = e.getX(); ilkY = e.getY();
                    cz.basili = cz.bul(e.getX(), e.getY());
                    el.postDelayed(uzunBas, 700);
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (Math.abs(e.getX() - ilkX) > getWidth() * .06f) el.removeCallbacks(uzunBas);
                    if (cz.basili >= 0 && cz.bul(e.getX(), e.getY()) != cz.basili) { cz.basili = -1; el.removeCallbacks(uzunBas); }
                    break;
                case MotionEvent.ACTION_UP:
                    el.removeCallbacks(uzunBas);
                    int n = cz.basili;
                    cz.basili = -1;
                    float dx = e.getX() - ilkX;
                    if (!uzunOldu && Math.abs(dx) > getWidth() * .3f && Math.abs(e.getY() - ilkY) < getHeight() * .25f && e.getEventTime() - e.getDownTime() < 900) {
                        gorunumSec(sira((siradaki(gorunum(ayar)) + (dx < 0 ? 1 : GORUNUM - 1)) % GORUNUM));      // yana kaydırma: sıradaki tasarım
                        break;
                    }
                    if (n >= 0 && !uzunOldu) dokun(n);
                    break;
                default:
                    el.removeCallbacks(uzunBas);
                    cz.basili = -1;
            }
            invalidate();
            return true;
        }
    }
}
