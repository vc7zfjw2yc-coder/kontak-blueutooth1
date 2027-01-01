package com.alikiyak.aracekrani;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/** Yolculuklarım ekranı: solda günler, sağda seçili günün toplamı ve yolculukları. Ölçüler 1024×600'e göredir. */
final class YolcuCizici {
    static final int GERI = -2, BITIR = -3, YOK = -1;      // 0 ve üstü: gün sırası
    static final int TRAFIK = 0xFFFF7A59, AKICI = 0xFF4BB8FF, KART = 0xFF141D29, SOLUK = 0xFF9FB0C2;
    private static final Locale TR = new Locale("tr", "TR");
    private static final TimeZone DILIM = TimeZone.getTimeZone("Europe/Istanbul");
    private static final float SOL = 292, UST = 74, BAS = 200, GUN_BOY = 74, KART_BOY = 152;

    private static final class Satir { String saat, km, tl, sure, trafik, akici, ort; String[] bas, son; double oran; boolean suren; }
    private static final class Gun {
        String ad, tarih, alt, km, sure, trafik, akici, tl;
        final List<Satir> l = new ArrayList<>();
    }

    private final List<Gun> gunler = new ArrayList<>();
    private final Typeface ince = Typeface.create("sans-serif", Typeface.NORMAL), kalin = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF t = new RectF();
    private Canvas c;
    private float sx = 1, sy = 1, kayGun, kayYol;
    int secili;

    private static SimpleDateFormat bicim(String s) { SimpleDateFormat f = new SimpleDateFormat(s, TR); f.setTimeZone(DILIM); return f; }
    private static String tl(double t) { return t < .05 ? "" : String.format(TR, t < 100 ? "%.1f ₺" : "%,.0f ₺", t); }

    /** Ekrandaki dakikalar birbirini tutsun: toplamın dakikası eksi trafiğin dakikası */
    private static String kalan(long tum, long trafik) { return Bicim.sure(Math.max(0, tum / 60000 - trafik / 60000) * 60000); }

    void veri(KmHesap k, long simdi, YolYerleri yer) {
        gunler.clear();
        SimpleDateFormat s = bicim("HH:mm"), g = bicim("d MMMM"), a = bicim("EEEE");
        List<KmHesap.Yolculuk> l = new ArrayList<>(k.gecmis);
        if (k.simdi != null) l.add(0, k.simdi);
        String once = "", bugun = k.gun(simdi), dun = k.gun(simdi - 86400000L);
        Gun n = null;
        double m = 0, para = 0;
        long sure = 0, trafik = 0, bilinen = 0;
        for (int i = 0; i <= l.size(); i++) {
            KmHesap.Yolculuk y = i < l.size() ? l.get(i) : null;
            String gun = y == null ? "" : k.gun(y.bas);
            if (n != null && !gun.equals(once)) {
                Double tum = k.gunler.get(once);                  // 300 metreden kısa gidişler listede yok ama günün km'sinde var
                n.km = Bicim.km1(Math.max(m, tum == null ? 0 : tum)) + " km";
                n.alt = n.l.size() + " yolculuk · " + n.km;
                n.sure = Bicim.sure(sure);
                n.trafik = bilinen > 0 ? Bicim.sure(trafik) : "–";
                n.akici = bilinen > 0 ? kalan(bilinen, trafik) : "–";
                n.tl = para < .05 ? "–" : tl(para);
            }
            if (y == null) break;
            if (!gun.equals(once)) {
                once = gun;
                m = para = 0; sure = trafik = bilinen = 0;
                gunler.add(n = new Gun());
                Date d = new Date(y.bas);
                n.tarih = g.format(d) + " " + a.format(d);
                n.ad = gun.equals(bugun) ? "Bugün" : gun.equals(dun) ? "Dün" : n.tarih;
            }
            boolean suren = y == k.simdi;
            long sr = k.sure(y), tr = k.trafik(y);
            double pr = suren ? k.tutar(y) : y.tutar;
            Satir r = new Satir();
            r.suren = suren;
            r.bas = yer.bas(y, i + 1 < l.size() ? l.get(i + 1) : null);
            r.son = suren ? null : yer.son(y, i > 0 ? l.get(i - 1) : null);
            r.saat = s.format(new Date(y.bas)) + " – " + (suren ? "sürüyor" : s.format(new Date(y.son)));
            r.km = Bicim.km1(y.metre) + " km";
            r.tl = tl(pr);
            r.sure = Bicim.sure(sr);
            r.ort = sr < 60000 ? "" : "ort. " + Math.round(y.metre / sr * 3600) + " km/sa";
            r.oran = tr < 0 ? -1 : sr <= 0 ? 0 : Math.min(1, (double) tr / sr);
            r.trafik = Bicim.sure(Math.max(0, tr));
            r.akici = kalan(sr, Math.max(0, tr));
            n.l.add(r);
            m += y.metre; para += pr; sure += sr;
            if (tr >= 0) { trafik += tr; bilinen += sr; }
        }
        secili = Math.max(0, Math.min(secili, gunler.size() - 1));
        kaydir(0, 0, false);
    }

    void boyut(float w, float h) { sx = w / 1024; sy = h / 600; }

    /** x: parmağın yeri, dy: kaç piksel yukarı kaydı */
    boolean kaydir(float x, float dy, boolean sol) {
        float g = kayGun, y = kayYol;
        if (sol) kayGun += dy / sy; else kayYol += dy / sy;
        kayGun = Math.max(0, Math.min(kayGun, gunler.size() * GUN_BOY - (600 - UST) + 10));
        kayYol = gunler.isEmpty() ? 0 : Math.max(0, Math.min(kayYol, gunler.get(secili).l.size() * KART_BOY - (600 - BAS) + 6));
        kayGun = Math.max(0, kayGun);
        return g != kayGun || y != kayYol;
    }
    boolean solda(float x) { return x / sx < SOL; }

    int bul(float x, float y) {
        x /= sx; y /= sy;
        if (y < UST) return x < SOL ? GERI : YOK;
        if (x < SOL) { int i = (int) ((y - UST + kayGun) / GUN_BOY); return i < gunler.size() ? i : YOK; }
        if (gunler.isEmpty() || y < BAS) return YOK;
        float b = y - BAS + kayYol;
        int i = (int) (b / KART_BOY);
        List<Satir> l = gunler.get(secili).l;
        return i < l.size() && l.get(i).suren && x > 880 && b - i * KART_BOY < 58 ? BITIR : YOK;
    }
    void sec(int i) { secili = i; kayYol = 0; }

    // ---- çizim ----
    private float yaz(String s, float a, float b, float z, int r, boolean k, int h, float en) {
        p.setStyle(Paint.Style.FILL); p.setColor(r); p.setTypeface(k ? kalin : ince); p.setTextSize(z);
        p.setTextAlign(h == 0 ? Paint.Align.CENTER : h < 0 ? Paint.Align.LEFT : Paint.Align.RIGHT);
        float w = p.measureText(s);
        if (en > 0 && w > en) { p.setTextSize(z * en / w); w = en; }
        c.drawText(s, a, b, p);
        return w;
    }
    private void kutu(float a, float b, float w, float h, float r, int d) {
        p.setStyle(Paint.Style.FILL); p.setColor(d);
        t.set(a, b, a + w, b + h);
        c.drawRoundRect(t, r, r, p);
    }

    void ciz(Canvas tuval) {
        c = tuval;
        c.drawColor(0xFF070B11);
        c.save();
        c.scale(sx, sy);
        if (gunler.isEmpty()) {
            yaz("Henüz yolculuk yok", 658, 290, 28, -1, true, 0, 0);
            yaz("Araç yola çıkınca burada görünür.", 658, 326, 19, SOLUK, false, 0, 0);
        } else {
            Gun n = gunler.get(secili);
            for (int i = 0; i < n.l.size(); i++) {
                float b = BAS + i * KART_BOY - kayYol;
                if (b < 600 && b + KART_BOY > BAS) kart(n.l.get(i), SOL + 14, b);
            }
            kutu(SOL, 0, 1024 - SOL, BAS - 6, 0, 0xFF070B11);
            ozet(n);
        }
        // günler
        kutu(0, 0, SOL, 600, 0, 0xFF0D141E);
        for (int i = 0; i < gunler.size(); i++) {
            float b = UST + i * GUN_BOY - kayGun;
            if (b > 600 || b + GUN_BOY < UST) continue;
            boolean s = i == secili;
            if (s) kutu(10, b + 3, SOL - 20, GUN_BOY - 6, 14, 0xFF2563EB);
            yaz(gunler.get(i).ad, 26, b + 33, 20, -1, true, -1, SOL - 50);
            yaz(gunler.get(i).alt, 26, b + 57, 16, s ? 0xFFDCE8FF : SOLUK, false, -1, SOL - 50);
        }
        kutu(0, 0, SOL, UST, 0, 0xFF0D141E);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4); p.setStrokeCap(Paint.Cap.ROUND); p.setColor(-1);
        c.drawLine(38, 26, 26, 38, p); c.drawLine(26, 38, 38, 50, p);
        yaz("Yolculuklarım", 58, 46, 25, -1, true, -1, SOL - 70);
        c.restore();
    }

    private void ozet(Gun n) {
        yaz(n.tarih, SOL + 20, 46, 25, -1, true, -1, 420);
        yaz("Tutar ve trafik süresi yaklaşıktır", 1008, 44, 15, SOLUK, false, 1, 0);
        String[] a = {"Yol", "Süre", "Trafikte", "Trafiksiz", "Yakıt"}, d = {n.km, n.sure, n.trafik, n.akici, n.tl};
        int[] r = {-1, -1, TRAFIK, AKICI, EkranCizici.PARA};
        float w = (1024 - SOL - 28 - 4 * 8) / 5;
        for (int i = 0; i < 5; i++) {
            float x = SOL + 14 + i * (w + 8);
            kutu(x, 78, w, 100, 14, KART);
            yaz(a[i], x + w / 2, 110, 17, SOLUK, false, 0, w - 12);
            yaz(d[i], x + w / 2, 149, 25, r[i], true, 0, w - 14);
        }
    }

    private void kart(Satir r, float a, float b) {
        float w = 1010 - a;
        kutu(a, b, w, KART_BOY - 10, 14, r.suren ? 0xFF16283F : KART);
        float s = yaz(r.saat, a + 18, b + 35, 23, -1, true, -1, 0), sag = a + w - 18;
        if (r.suren) {
            kutu(sag - 84, b + 10, 92, 38, 10, 0xFF2563EB);
            yaz("Bitir", sag - 38, b + 36, 19, -1, true, 0, 0);
            sag -= 104;
        }
        if (!r.tl.isEmpty()) sag -= yaz(r.tl, sag, b + 35, 23, EkranCizici.PARA, true, 1, 0) + 22;
        yaz(r.km, sag, b + 35, 23, -1, true, 1, 0);
        // nereden nereye
        float yer = b + 67, orta = a + w / 2;
        if (r.bas == null && r.son == null) yaz(r.suren ? "Başlangıç yeri iPhone'dan gelince yazılır" : "Yer adı iPhone'dan gelince yazılır", a + 18, yer, 16, 0xFF6F7F91, false, -1, w - 36);
        else {
            p.setTypeface(kalin); p.setTextSize(18);
            boolean ayni = r.bas != null && r.son != null && r.bas[0].equals(r.son[0]);
            float yari = w / 2 - 134;
            String s1 = YolYerleri.yazi(r.bas, true), s2 = YolYerleri.yazi(r.son, true);
            if (!ayni && p.measureText(s1) > yari * 1.2f) s1 = YolYerleri.yazi(r.bas, false);
            if (!ayni && p.measureText(s2) > yari * 1.2f) s2 = YolYerleri.yazi(r.son, false);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFF22C55E); c.drawCircle(a + 24, yer - 6, 6, p);
            yaz("Başlangıç:", a + 36, yer, 16, SOLUK, false, -1, 0);
            yaz(s1.isEmpty() ? "Bilinmiyor" : s1, a + 116, yer, 18, s1.isEmpty() ? SOLUK : -1, true, -1, yari);
            p.setColor(0xFFEF4444); c.drawCircle(orta + 10, yer - 6, 6, p);
            yaz("Bitiş:", orta + 22, yer, 16, SOLUK, false, -1, 0);
            yaz(r.suren ? "yolda" : s2.isEmpty() ? "Bilinmiyor" : s2, orta + 68, yer, 18, s2.isEmpty() ? SOLUK : -1, true, -1, yari + 34);
        }
        // çubuk: trafikte geçen pay turuncu, akıcı pay mavi
        float x = a + 18, en = w - 36, y = b + 84;
        if (r.oran < 0) kutu(x, y, en, 10, 5, 0xFF2A3746);
        else {
            kutu(x, y, en, 10, 5, r.oran >= .995 ? TRAFIK : AKICI);
            if (r.oran > .005 && r.oran < .995) { float o = Math.max(12, (float) (en * r.oran)); kutu(x, y, o, 10, 5, TRAFIK); kutu(x + o - 5, y, 5, 10, 0, TRAFIK); }
        }
        float yy = b + 124;
        x += yaz(r.sure, x, yy, 20, -1, true, -1, 0) + 26;
        if (r.oran < 0) yaz("trafik süresi bu yolculukta ölçülmedi", x, yy, 17, SOLUK, false, -1, 0);
        else {
            x += yaz("Trafikte " + r.trafik, x, yy, 19, TRAFIK, true, -1, 0) + 26;
            yaz("Trafiksiz " + r.akici, x, yy, 19, AKICI, true, -1, 0);
        }
        yaz(r.ort, a + w - 18, yy, 17, SOLUK, false, 1, 0);
    }
}
