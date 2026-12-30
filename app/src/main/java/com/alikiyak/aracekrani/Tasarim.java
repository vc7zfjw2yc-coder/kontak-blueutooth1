package com.alikiyak.aracekrani;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import java.util.ArrayList;
import java.util.List;

/**
 * Hazır ekran tasarımlarının ortak parçaları. Ölçüler 1024×600'e göredir.
 * Her tasarım iki kez çalışır: önce değişmeyen parçalar resme (dyn = false), sonra her karede değerler (dyn = true).
 */
abstract class Tasarim {
    final EkranCizici e;
    final KadranCizici kd;
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    final RectF t = new RectF(), gercek = new RectF();
    final Path yol = new Path();
    Canvas c;
    private boolean kare;                // her karede çizilen aşama
    boolean dyn;                         // o anki parça her karede mi çizilir
    private Bitmap zemin;
    private int zeminNo = -1;
    private String zeminAnahtar = "";
    float sx = 1, sy = 1, ox, oy;
    int no;

    // tema
    int fg, dim, acc, acc2, lpg, ben, card, line, red, ic;
    // düğme görünümü
    int bd, bs; double br, bg, bk, bz, bsw; int bsek;
    // değerler
    float v, rp;
    String hs, hb, r3, r1, su, su1, ak, suAk, saatS;
    int suR;
    boolean asti;
    final String[] yk = new String[2], yn = new String[2], ya = new String[2], yl = new String[2], al = new String[2],
            gi = new String[2], kis = new String[2],
            gid = new String[2], yt = new String[2], ad2 = new String[2], yk2 = new String[2];   // "giden 42 km", "%84 · 27 L · 26.12", "LPG kalan", "kalan 220 km"              // dar yerler: gün sayısı olmadan "26.12 · 42 km"
    final int[] yy = new int[2];
    final boolean[] az = new boolean[2];
    static final String[] AD = {"LPG", "Benzin"};
    static final String[] KA = {"Bu yolculuk", "Bugün", "Bu ay", "Gösterge", "LPG tüketimi", "LPG maliyeti"};
    final String[] kv = new String[6];
    private static final int[] BR = {0xFF3DDC84, 0xFFFF5A4E, 0xFFFFB84D, 0xFF4CD964, 0xFFFF5FA2};
    static final int[] HEPSI = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};

    private final List<Object[]> yerler = new ArrayList<>();

    Tasarim(EkranCizici e, KadranCizici kd) { this.e = e; this.kd = kd; }

    abstract void tasarim(int n);

    // ---- çerçeve ----
    void boyut(float w, float h) {
        sx = w / 1024; sy = h / 600; ox = oy = 0;
        if (Math.abs(sx / sy - 1) > .07f) {              // çok farklı oranlı ekranda ortala, yamultma
            float u = Math.min(sx, sy);
            ox = (w - 1024 * u) / 2; oy = (h - 600 * u) / 2;
            sx = sy = u;
        }
        zemin = null;
    }
    /** Ölçü değişmediyse hazır resmi atmaz */
    void boyut2(float w, float h) { if (zemin == null || zemin.getWidth() != (int) w || zemin.getHeight() != (int) h) boyut(w, h); }
    void birak() { zemin = null; }

    int bul(float x, float y) {
        for (int i = yerler.size() - 1; i >= 0; i--) if (((RectF) yerler.get(i)[0]).contains((x - ox) / sx, (y - oy) / sy)) return (Integer) yerler.get(i)[1];
        return -1;
    }
    void yer(int id, double a, double b, double w, double h) {
        if (!kare) yerler.add(new Object[]{new RectF((float) a, (float) b, (float) (a + w), (float) (b + h)), id});
    }

    void ciz(Canvas tuval, int w, int h) {
        hazirla();
        String k = e.ad[1] + "|" + e.ad[2] + "|" + System.identityHashCode(e.simge[1]) + "|" + System.identityHashCode(e.simge[2]) + "|" + (e.harita != null);
        if (zemin == null || zeminNo != no || !k.equals(zeminAnahtar)) {
            if (zemin == null || zemin.getWidth() != w || zemin.getHeight() != h) zemin = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            zeminNo = no; zeminAnahtar = k;
            yerler.clear();
            c = new Canvas(zemin);
            c.drawColor(0xFF000000);
            c.save(); c.translate(ox, oy); c.scale(sx, sy);
            kare = false; dyn = false;
            tema(); tasarim(no);
            c.restore();
        }
        c = tuval;
        t.set(0, 0, w, h);
        p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(-1);
        c.drawBitmap(zemin, null, t, p);
        c.save(); c.translate(ox, oy); c.scale(sx, sy);
        kare = true; dyn = false;
        tema(); tasarim(no);
        c.restore();
    }

    private void hazirla() {
        v = e.gps ? Math.max(0, Math.min(200, e.hiz)) : 0;
        hs = e.gps ? "" + Math.round(e.hiz) : "--";
        hb = e.gps ? "km/sa" : "konum yok";
        asti = e.gps && e.sinir > 0 && e.hiz > e.sinir;
        boolean o = e.obd != null;
        rp = o ? Math.max(0, Math.min(7, e.devir / 1000)) : 0;
        int d = Math.round(e.devir / 10) * 10;
        r3 = !o ? "--" : d < 1000 ? "" + d : d / 1000 + "." + ("" + (1000 + d % 1000)).substring(1);
        int on = Math.round(e.devir / 100);
        r1 = o ? on / 10 + "," + on % 10 : "--";
        su1 = o ? e.obd[1] : "–"; su = "Su " + su1;
        ak = o ? e.obd[2] : "–";
        suAk = !o ? "OBD bağlı değil" : (e.ariza ? "! Arıza · " : "") + su + " · " + ak;
        suR = !o ? 0 : e.ariza || e.obdRenk[1] == EkranCizici.KIRMIZI ? EkranCizici.KIRMIZI : e.obdRenk[1] != -1 ? e.obdRenk[1] : e.obdRenk[2] != -1 ? e.obdRenk[2] : 0;
        saatS = e.saat;
        for (int i = 0; i < 2; i++) {
            String[] k = i == 0 ? e.lpg : e.benzin;
            az[i] = k != null && (i == 0 ? e.lpgAz : e.benzinAz);
            al[i] = e.alim[i].replace("Alım ", "");
            gi[i] = e.yakitKm[i] == null || al[i].isEmpty() ? "" : e.yakitKm[i];
            kis[i] = e.giden(i);
            gid[i] = gi[i].isEmpty() ? "" : "giden " + gi[i] + " km";
            if (k == null) {
                boolean km = e.yakitKm[i] != null;
                yn[i] = km ? e.yakitKm[i] : "–"; yk[i] = km ? e.yakitKm[i] + " km" : "–";
                ya[i] = km ? "km önce alındı" : "Yakıt ekle"; yl[i] = km ? "önce alındı" : "yakıt ekle"; yy[i] = 0;
            } else {
                yk[i] = k[0].replace("~", ""); yn[i] = yk[i].replace(" km", "");
                ya[i] = !k[0].endsWith(" km") ? "" : k[3].startsWith("Son ölçüm") ? "son ölçüm" : "kalan km";
                yy[i] = KadranCizici.yuzde(k[1]); yl[i] = k[1] + " · " + k[2];
            }
            boolean say = k != null && !ya[i].isEmpty();
            ad2[i] = say ? AD[i] + " kalan" : AD[i]; yk2[i] = say ? "kalan " + yk[i] : yk[i];
            yt[i] = yl[i] + (al[i].isEmpty() ? "" : " · " + al[i].replaceFirst(" · .*", ""));
        }
        kv[0] = e.yolYazi(); kv[1] = e.gunYazi(); kv[2] = e.ayYazi(); kv[3] = e.toplam + " km";
        kv[4] = e.tuketim[0].isEmpty() ? "–" : e.tuketim[0]; kv[5] = e.tlKm[0].isEmpty() ? "–" : e.tlKm[0];
    }

    void tema() {
        fg = -1; dim = 0xFF9FB0C2; acc = 0xFF39C0FF; acc2 = 0xFF1F6BFF; lpg = 0xFF4BB8FF; ben = 0xFFFFC247; card = 0xFF121C29; line = 0xFF2A3746; red = 0xFFFF4438; ic = 0;
        bd = 0; bs = 0; br = 14; bg = 7; bk = 0; bz = 0; bsek = 0; bsw = 1.5;
    }
    int hue(int i) { return az[i] ? red : i == 0 ? lpg : ben; }
    int hr(int r) { return asti ? red : r; }
    /** Bu rengin üstünde okunacak yazı rengi */
    static int ters(int r) { return ((r >> 16 & 255) * 3 + (r >> 8 & 255) * 6 + (r & 255)) / 10 > 150 ? 0xFF111418 : -1; }

    // ---- temel çizim ----
    boolean yok() { return dyn != kare; }
    private void dol(int r) { p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(r); }
    private void dol(Shader s) { p.setStyle(Paint.Style.FILL); p.setColor(-1); p.setShader(s); }
    private void ciz(int r, double k, boolean yuv) { p.setShader(null); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth((float) k); p.setStrokeCap(yuv ? Paint.Cap.ROUND : Paint.Cap.BUTT); p.setColor(r); }
    private RectF kut(double a, double b, double w, double h) { t.set((float) a, (float) b, (float) (a + w), (float) (b + h)); return t; }

    static final int O = 0, S = -1, G = 1;                  // orta, sol, sağ
    double tx(String s, double a, double b, double z, int r, int h) { return yaz(s, a, b, z, r, h, true, 0); }
    double tx(String s, double a, double b, double z, int r) { return yaz(s, a, b, z, r, O, true, 0); }
    double ti(String s, double a, double b, double z, int r, int h) { return yaz(s, a, b, z, r, h, false, 0); }
    double ti(String s, double a, double b, double z, int r) { return yaz(s, a, b, z, r, O, false, 0); }
    double sig(String s, double a, double b, double z, double en, int r, int h) { return yaz(s, a, b, z, r, h, true, en); }
    double sii(String s, double a, double b, double z, double en, int r, int h) { return yaz(s, a, b, z, r, h, false, en); }
    /** Tutarların yeşili; açık zeminde koyusu */
    int para() { return ters(fg) == -1 ? 0xFF15803D : EkranCizici.PARA; }
    /** Km satırı: "903,6 km · 4.762 ₺" ise tutar rT renginde; dar yerde önce km'nin ondalığı atılır, sonra yazı küçülür */
    void deger(int j, double a, double b, double z, double en, int r, int rT, int h) {
        String s = kv[j];
        int n = s.indexOf(" · ");
        if (n < 0 || j > 3) { sig(s, a, b, z, en, j == 5 ? lpg : r, h); return; }
        p.setTypeface(e.kalin); p.setTextSize((float) z);
        if (j == 2 && p.measureText(s) > en) { s = s.replaceFirst(",\\d km", " km"); n = s.indexOf(" · "); }
        float w = p.measureText(s) + (float) z * .2f;
        if (w * .82 > en) { s = s.replaceFirst(" km", ""); n = s.indexOf(" · "); w = p.measureText(s) + (float) z * .2f; }   // çok dar: "903 · 4.762 ₺"
        if (w > en) { z *= en / w; w = (float) en; }
        double x = h == O ? a - w / 2 : h == G ? a - w : a;
        tx(s.substring(0, n + 2), x, b, z, r, S);
        tx(s.substring(n + 3), x + w, b, z, rT, G);
    }
    private double yaz(String s, double a, double b, double z, int r, int h, boolean k, double en) {
        p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(r); p.setTypeface(k ? e.kalin : e.ince); p.setTextSize((float) z);
        p.setTextAlign(h == O ? Paint.Align.CENTER : h == S ? Paint.Align.LEFT : Paint.Align.RIGHT);
        float w = p.measureText(s);
        if (en > 0 && w > en) p.setTextSize((float) (z * en / w));
        if (!yok()) c.drawText(s, (float) a, (float) b, p);
        return w;
    }
    void rr(double a, double b, double w, double h, double r, int d) { if (yok()) return; dol(d); c.drawRoundRect(kut(a, b, w, h), (float) r, (float) r, p); }
    void rr(double a, double b, double w, double h, double r, Shader d) { if (yok()) return; dol(d); c.drawRoundRect(kut(a, b, w, h), (float) r, (float) r, p); p.setShader(null); }
    void rs(double a, double b, double w, double h, double r, int s, double k) { if (yok()) return; ciz(s, k, false); c.drawRoundRect(kut(a, b, w, h), (float) r, (float) r, p); }
    void yay(double a, double b, double r, double s, double son, double w, int d, boolean yuv) {
        if (yok() || son - s < .2) return;
        ciz(d, w, yuv);
        c.drawArc(kut(a - r, b - r, 2 * r, 2 * r), (float) s, (float) (son - s), false, p);
    }
    void yay(double a, double b, double r, double s, double son, double w, int d) { yay(a, b, r, s, son, w, d, false); }
    void cz(double a, double b, double d, double f, double w, int r) { if (yok()) return; ciz(r, w, false); c.drawLine((float) a, (float) b, (float) d, (float) f, p); }
    void da(double a, double b, double r, int d) { if (yok()) return; dol(d); c.drawCircle((float) a, (float) b, (float) r, p); }
    void da(double a, double b, double r, Shader d) { if (yok()) return; dol(d); c.drawCircle((float) a, (float) b, (float) r, p); p.setShader(null); }
    void dh(double a, double b, double r, int s, double w) { if (yok()) return; ciz(s, w, false); c.drawCircle((float) a, (float) b, (float) r, p); }
    private void yolKur(double... n) { yol.reset(); for (int i = 0; i < n.length; i += 2) if (i == 0) yol.moveTo((float) n[0], (float) n[1]); else yol.lineTo((float) n[i], (float) n[i + 1]); yol.close(); }
    void pol(int d, double... n) { if (yok()) return; yolKur(n); dol(d); c.drawPath(yol, p); }
    void pol(Shader d, double... n) { if (yok()) return; yolKur(n); dol(d); c.drawPath(yol, p); p.setShader(null); }
    void pos(int s, double w, double... n) { if (yok()) return; yolKur(n); ciz(s, w, true); c.drawPath(yol, p); }
    static Shader lg(double a, double b, double d, double f, int... r) {
        float[] y = new float[r.length];
        for (int i = 0; i < y.length; i++) y[i] = (float) i / (y.length - 1);
        return new LinearGradient((float) a, (float) b, (float) d, (float) f, r, y, Shader.TileMode.CLAMP);
    }
    static Shader rg(double a, double b, double r, int[] renk, float... yer) { return new RadialGradient((float) a, (float) b, (float) r, renk, yer, Shader.TileMode.CLAMP); }
    static int[] rk(int... r) { return r; }
    static double ux(double a, double r, double g) { return a + Math.cos(Math.toRadians(g)) * r; }
    static double uy(double b, double r, double g) { return b + Math.sin(Math.toRadians(g)) * r; }
    void zem(int r) { if (yok()) return; dol(r); c.drawRect(kut(-1, -1, 1026, 602), p); }
    void zem(Shader r) { if (yok()) return; dol(r); c.drawRect(kut(-1, -1, 1026, 602), p); p.setShader(null); }
    /** Altıgen; doldur >= 0 ise alttan o oranda dolu */
    double[] alti(double a, double b, double r) { double[] n = new double[12]; for (int i = 0; i < 6; i++) { n[2 * i] = ux(a, r, i * 60 - 90); n[2 * i + 1] = uy(b, r, i * 60 - 90); } return n; }

    // ---- kadran ----
    static class Ko {
        double s = 135, n = 270, w = -1, sd = .2, sz = -1, i0 = -1, iw = 4.5, i1, gob, kir = -1;
        boolean iz = true, dolu = true, ciz = true, say = true, ib, yuv;
        int izR, renk, cr, sr, ir;
    }
    Ko ko() { return new Ko(); }
    void kad(double a, double b, double R, double mx, double ad, int kk, double d, Ko o) {
        boolean ilk = dyn;
        double w = o.w < 0 ? R * .06 : o.w, r = R - w / 2, son = o.s + o.n * Math.min(mx, d) / mx;
        if (o.iz) yay(a, b, r, Math.min(o.s, o.s + o.n), Math.max(o.s, o.s + o.n), w, o.izR == 0 ? line : o.izR, o.yuv);
        if (o.kir >= 0) yay(a, b, r, o.s + o.n * o.kir / mx, o.s + o.n, w, red);
        double r1 = R - w - R * .03;
        if (o.ciz) for (int i = 0; i <= Math.round(mx / ad * kk); i++) {
            boolean m = i % kk == 0;
            double g = o.s + o.n * i * ad / kk / mx, r2 = r1 - R * (m ? .09 : .05);
            cz(ux(a, r1, g), uy(b, r1, g), ux(a, r2, g), uy(b, r2, g), m ? 2.4 : 1.2, o.cr == 0 ? fg : o.cr);
        }
        double z = o.sz < 0 ? R * .1 : o.sz;
        if (o.say) for (double q = 0; q <= mx + .01; q += ad) {
            double g = o.s + o.n * q / mx, r2 = r1 - R * o.sd;
            tx("" + Math.round(q), ux(a, r2, g), uy(b, r2, g) + z * .36, z, o.sr == 0 ? fg : o.sr);
        }
        dyn = true;
        if (o.dolu) yay(a, b, r, Math.min(o.s, son), Math.max(o.s, son), w, o.renk == 0 ? acc : o.renk, o.yuv);
        if (o.ib && !yok()) {
            double i0 = o.i0 == -1 ? R * .12 : o.i0;
            ciz(o.ir == 0 ? red : o.ir, o.iw, true);
            c.drawLine((float) ux(a, i0, son), (float) uy(b, i0, son), (float) ux(a, r1 - o.i1, son), (float) uy(b, r1 - o.i1, son), p);
            if (o.gob > 0) da(a, b, o.gob, line);
        }
        dyn = ilk;
    }

    // ---- hazır parçalar: değerler her karede, kalanı çağıranla aynı aşamada ----
    void pompa(double a, double b, double k, int r) { if (!yok()) { p.setShader(null); kd.pompa(c, (float) a, (float) b, (float) k, r); } }
    void saat(double a, double b, double z, int h) { boolean i = dyn; dyn = true; tx(saatS, a, b, z, fg, h); dyn = i; }
    void saatT(double a, double b, double z, int h) {
        boolean i = dyn; dyn = true;
        p.setTypeface(e.kalin); p.setTextSize((float) z);
        double w = p.measureText(saatS), w2;
        p.setTypeface(e.ince); p.setTextSize((float) (z * .55)); w2 = p.measureText(e.tarih);
        double top = w + z * .4 + w2;
        if (h == O) a -= top / 2; else if (h == G) a -= top;
        tx(saatS, a, b, z, fg, S);
        ti(e.tarih, a + w + z * .4, b, z * .55, dim, S);
        dyn = i;
    }
    void sb(double a, double b, int h, double z) {
        boolean i = dyn; dyn = true;
        tx(e.ariza ? "! Arıza · " + su : su, a, b, z, suR != 0 ? suR : fg, h);
        ti("Akü " + ak, a, b + z * 1.35, z - 2, dim, h);
        dyn = i;
    }
    /** Su, akü ve arıza tek satırda */
    void sa(double a, double b, double z, int h, int r, double en) { boolean i = dyn; dyn = true; sig(suAk, a, b, z, en, suR != 0 ? suR : r, h); dyn = i; }

    void yHal(int i, double a, double b, double r, double z, double d1) {
        boolean ilk = dyn;
        double w = r * .2;
        yer(EkranCizici.YAKIT, a - r - 10, b - r - 10, 2 * r + 20, 2 * r + d1 + 24);
        yay(a, b, r, 135, 405, w, line, true);
        dyn = true;
        yay(a, b, r, 135, 135 + 270 * yy[i] / 100.0, w, hue(i), true);
        boolean say = !ya[i].isEmpty();
        sig(yn[i], a, b + r * .15, say ? r * .62 : r * .4, r * 1.45, az[i] ? red : fg, O);
        sii(ya[i], a, b + r * .42, Math.max(11, r * .21), r * 1.4, dim, O);
        pompa(a - r * .15, b + r * .92, r / 60, hue(i));
        if (z > 0) {
            sig(AD[i] + "  " + yl[i], a, b + r + d1, z, r * 2.6, fg, O);
            if (!al[i].isEmpty()) sig(kis[i], a, b + r + d1 + 18, z - 1, r * 2.5, fg, O);
        }
        dyn = ilk;
    }
    String yAlt(int i) { return yl[i] + (kis[i].isEmpty() ? "" : " · " + kis[i]); }
    /** Tek satır: giden km iri ve parlak, arkasından yüzde, litre, tarih */
    void yAlt2(int i, double a, double b, double z, double w) {
        double x = a;
        if (!gid[i].isEmpty()) { tx(gid[i], x, b, z + 2, fg, S); x += p.measureText(gid[i]); }
        sii((x > a ? " · " : "") + yt[i], x, b, z, a + w - x, dim, S);
    }
    /** dil > 0: dilimli çubuk */
    void yBar(int i, double a, double b, double w, double h, int dil) {
        boolean ilk = dyn;
        yer(EkranCizici.YAKIT, a - 6, b - 4, w + 12, h + 58);
        double y = b + 32, e1 = dil > 0 ? w / dil : 0;
        if (dil == 0) rr(a, y, w, h, h / 2, line); else for (int q = 0; q < dil; q++) rr(a + q * e1, y, e1 - 4, h, 3, line);
        dyn = true;
        boolean say = ya[i].equals("kalan km") || ya[i].equals("son ölçüm"), genis = say && w >= 250 && !gi[i].isEmpty();
        if (genis || w < 200) tx(AD[i], a, b + 19, 18, hue(i), S);       // iki km sığsın diye pompa simgesi yok
        else { pompa(a + 2, b + 18, 1.05, hue(i)); tx(AD[i], a + 32, b + 19, 18, fg, S); }
        double x = a + w;
        sig(yk[i], x, b + 20, genis ? 23 : 26, w * .5, az[i] ? red : fg, G); x -= p.measureText(yk[i]) + 5;
        if (say) { ti("kalan", x, b + 19, genis ? 13 : 14, dim, G); x -= p.measureText("kalan") + 9; }
        if (genis) { tx(gi[i], x, b + 20, 23, hue(i), G); x -= p.measureText(gi[i]) + 5; ti("giden", x, b + 19, 13, fg, G); }
        if (dil == 0) { if (yy[i] > 0) rr(a, y, Math.max(h, w * yy[i] / 100), h, h / 2, hue(i)); }
        else for (int q = 0; q < dil && q < dil * yy[i] / 100.0; q++) rr(a + q * e1, y, e1 - 4, h, 3, hue(i));
        if (genis) sii(yl[i] + " · " + al[i], a, y + h + 19, 14, w, dim, S); else yAlt2(i, a, y + h + 19, 14, w);
        dyn = ilk;
    }
    String ka(int i, boolean kisa) { return i == 0 ? e.yolAd(kisa) : KA[i]; }
    void kmS(double a, double b, double w, double h, int zem, double z, boolean ara, int... l) {
        boolean ilk = dyn;
        double e1 = w / l.length;
        if (zem != 0) rr(a, b, w, h, 14, zem);
        yer(EkranCizici.YOLCULUK, a, b, w, h);
        for (int j = 0; j < l.length; j++) {
            dyn = ilk || l[j] == 0;                                  // süre değişir
            sii(ka(l[j], e1 < 150), a + e1 * (j + .5), b + h * .38, 14, e1 - 8, dim, O);
            dyn = ilk;
            if (j > 0 && ara) cz(a + e1 * j, b + h * .2, a + e1 * j, b + h * .8, 1.2, line);
            if (l[j] > 3) yer(EkranCizici.YAKIT, a + e1 * j, b, e1, h);
        }
        dyn = true;
        for (int j = 0; j < l.length; j++) deger(l[j], a + e1 * (j + .5), b + h * .8, z, e1 - 8, fg, para(), O);
        dyn = ilk;
    }
    void kmL(double a, double b, double w, double h, double z, int... l) {
        boolean ilk = dyn;
        double e1 = h / l.length;
        yer(EkranCizici.YOLCULUK, a - 6, b, w + 12, h);
        for (int j = 0; j < l.length; j++) {
            dyn = ilk || l[j] == 0;
            ti(ka(l[j], w < 300), a, b + e1 * (j + .5) + 6, z, dim, S);
            dyn = ilk;
            if (j > 0) cz(a, b + e1 * j, a + w, b + e1 * j, 1, line);
            if (l[j] > 3) yer(EkranCizici.YAKIT, a - 6, b + e1 * j, w + 12, e1);
        }
        dyn = true;
        for (int j = 0; j < l.length; j++) {
            double y = b + e1 * (j + .5) + 6;
            deger(l[j], a + w, y, z + 3, w - sii(ka(l[j], w < 300), -999, y, z, 0, 0, S) - 8, fg, para(), G);
        }
        dyn = ilk;
    }

    // ---- düğmeler ----
    static final String[] BN = {"Harita", "YouTube", "YT Music", null, null, "", "", "", "Menü", "Ayarlar"};
    int renk(int i) { return ic != 0 ? ic : i < 5 ? BR[i] : fg; }
    String dad(int i) { if (BN[i] != null) return BN[i]; String s = e.ad[KadranCizici.DUGMELER[i] - EkranCizici.KUTU]; return s == null ? "Ekle" : s; }
    void sim(int i, double a, double b, double k, int r) {
        if (yok()) return;
        p.setShader(null);
        if (BN[i] == null) {
            Bitmap m = e.simge[KadranCizici.DUGMELER[i] - EkranCizici.KUTU];
            if (m != null) { p.setStyle(Paint.Style.FILL); p.setColor(-1); p.setFilterBitmap(true); c.drawBitmap(m, null, kut(a - 18 * k, b - 18 * k, 36 * k, 36 * k), p); }
            else { cz(a - 11 * k, b, a + 11 * k, b, 3.5 * k, r); cz(a, b - 11 * k, a, b + 11 * k, 3.5 * k, r); }
            return;
        }
        e.sekil(c, KadranCizici.DUGMELER[i], (float) a, (float) b, (float) (13 * k), r);
    }
    /** Yalnız dokunma yeri ve basılınca parlama */
    void basYer(int i, double a, double b, double w, double h, double r) {
        yer(KadranCizici.DUGMELER[i], a, b, w, h);
        boolean ilk = dyn; dyn = true;
        if (e.basili == KadranCizici.DUGMELER[i]) rr(a, b, w, h, r, 0x40FFFFFF);
        dyn = ilk;
    }
    void dug(int i, double a, double b, double w, double h) {
        int d = i == 0 && bs == 0 && bd == 0 ? card : bd == 0 ? card : bd;
        double[] n = bsek == 1 ? new double[]{a + 14, b, a + w + 6, b, a + w - 8, b + h, a, b + h}
                : bsek == 2 ? new double[]{a + w / 2, b, a + w, b + 18, a + w, b + h - 18, a + w / 2, b + h, a, b + h - 18, a, b + 18} : null;
        if (d != 1) { if (n != null) pol(d, n); else rr(a, b, w, h, br, d); }
        if (bs != 0) { if (n != null) pos(bs, bsw, n); else rs(a, b, w, h, br, bs, bsw); }
        String s = dad(i);
        boolean ad = !s.isEmpty();
        double k = bk > 0 ? bk : Math.min(1.15, h / 75);
        sim(i, a + w / 2, b + h / 2 - (ad ? h * .13 : 0), k, renk(i));
        if (ad) sii(s, a + w / 2, b + h * .84, bz > 0 ? bz : Math.min(15, h * .19), w - 8, fg, O);
        basYer(i, a, b, w, h, br);
    }
    void sira(double a, double b, double w, double h) { double en = (w - bg * 9) / 10; for (int i = 0; i < 10; i++) dug(i, a + i * (en + bg), b, en, h); }

    // ---- harita ve dönüş ----
    private void kirp(double a, double b, double w, double h, double r, double[] n) {
        yol.reset();
        if (n != null) yolKur(n); else yol.addRoundRect(kut(a, b, w, h), (float) r, (float) r, Path.Direction.CW);
        c.clipPath(yol);
    }
    /** n: köşeler (yoksa yuvarlak köşeli kutu); altı kırpılan biçimlerde kaynak yazısı ayrıca atif() ile yazılır */
    void harita(double a, double b, double w, double h, double r, double[] n, int cer, double cw) {
        boolean ilk = dyn; dyn = true;
        yer(e.harita == null ? EkranCizici.HARITA : EkranCizici.BUYUT, a, b, w, h);
        if (!yok()) {
            c.save();
            kirp(a, b, w, h, r, n);
            if (e.harita == null) {
                rr(a, b, w, h, 0, 0xFF0E1722);
                sii("Canlı harita kapalı", a + w / 2, b + h / 2, 15, w - 20, 0xFFA9B8C8, O);
            } else {
                c.scale(1 / sx, 1 / sy);
                gercek.set((float) (a * sx), (float) (b * sy), (float) ((a + w) * sx), (float) ((b + h) * sy));
                p.setShader(null);
                e.harita.kose = (float) r * Math.min(sx, sy); e.harita.kaynak = !kendi;
                e.harita.ciz(c, gercek, Math.min(sx, sy), e.simdi);
                e.harita.kose = -1; e.harita.kaynak = true;
            }
            c.restore();
            if (cer != 0) { if (n != null) pos(cer, cw, n); else rs(a, b, w, h, r, cer, cw); }
        }
        dyn = ilk;
        kendi = false;
    }
    void harita(double a, double b, double w, double h, double r) { harita(a, b, w, h, r, null, line, 1.5); }
    /** Kaynak yazısını tasarım atif() ile kendisi yazar */
    boolean kendi;
    void yuvHarita(double a, double b, double r, int cer, double cw) { kendi = true; harita(a - r, b - r, 2 * r, 2 * r, r, null, cer, cw); atif(a, b + r - 12); }
    void atif(double a, double b) {
        if (e.harita == null) return;
        boolean ilk = dyn; dyn = true;
        String s = e.harita.trafik != null ? "© OpenStreetMap, TomTom" : "© OpenStreetMap";
        p.setTypeface(e.ince); p.setTextSize(10);
        double w = p.measureText(s) + 10;
        rr(a - w / 2, b - 10, w, 14, 7, 0xB0070B11);
        ti(s, a, b, 10, 0xFFC3CEDB);
        dyn = ilk;
    }

    boolean yolVar() { return !"Nereye?".equals(e.hedef); }
    void okCiz(double a, double b, double k, int r) {
        if (yok() || e.donus == null) return;
        c.save(); c.translate((float) a, (float) b); c.scale((float) k, (float) k);
        kd.okRenkli(c, e.donus.tur, e.donus.cikis, r);
        c.restore();
    }
    String yolAd() { String s = e.donus == null ? "" : e.donus.ad; return s.isEmpty() || e.simdi / 4000 % 2 == 1 ? e.hedef : s; }
    /** Sıradaki dönüş; yol yoksa "Nereye?" düğmesi. Yaklaşık 236k × 68k yer kaplar; kutu != 0 ise arkasına o renkte kutu */
    void donus(double a, double b, double k, int r, int kutu) { donus(a, b, k, r, kutu, 236); }
    void donus(double a, double b, double k, int r, int kutu, double en) {
        boolean ilk = dyn; dyn = true;
        double w = en * k, h = 70 * k;
        yer(EkranCizici.HEDEF, a, b, w, h);
        boolean bas = e.basili == EkranCizici.HEDEF;
        if (!yolVar()) {
            rr(a + 2 * k, b + 10 * k, 158 * k, 48 * k, 24 * k, bas ? line : acc2);
            if (!yok()) e.sekil(c, EkranCizici.HARITA, (float) (a + 28 * k), (float) (b + 34 * k), (float) (11 * k), ters(acc2));
            tx("Nereye?", a + 46 * k, b + 41 * k, 21 * k, ters(acc2), S);
        } else {
            if (kutu != 0) rr(a, b, w, h, 16, kutu);
            if (bas) rr(a, b, w, h, 16, 0x30FFFFFF);
            double m = w - 92 * k - 8;
            int f = kutu != 0 ? -1 : fg, g = kutu != 0 ? 0xFFB9C7D6 : dim;
            if (e.donus != null) {
                okCiz(a + 42 * k, b + 35 * k, .5 * k, r);
                sig(e.donusYol, a + 86 * k, b + 36 * k, 34 * k, m, f, S);
                sii(yolAd(), a + 86 * k, b + 60 * k, 16 * k, m, g, S);
            } else {
                if (!yok()) e.sekil(c, EkranCizici.HARITA, (float) (a + 40 * k), (float) (b + 35 * k), (float) (18 * k), r);
                sig(e.hedef, a + 74 * k, b + 42 * k, 20 * k, w - 92 * k, f, S);
            }
        }
        dyn = ilk;
    }
    void obdYer(double a, double b, double w, double h) { yer(EkranCizici.OBD, a, b, w, h); }
}
