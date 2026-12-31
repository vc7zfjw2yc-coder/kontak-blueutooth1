package com.alikiyak.aracekrani;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

/** CarPlay'in üstünde duranlar: küçük kutu (hız, km, kalan yakıt) ve sağdaki büyük panel. Değerler e'den okunur. */
final class UstteCizici {
    /** Kutunun ve panelin tasarım ölçüsü; gerçek boy ekranla orantılı */
    static final float KUTU_EN = 250, KUTU_BOY = 92, PANEL_EN = 442;       // panel, CarPlay'de haritanın bittiği yere kadar gelir
    /** Panelin iki sütununun ortası */
    private static final float[] ST = {114, 330};
    /** Yolculuk, bugün, bu ay */
    private static final float[] UC = {PANEL_EN / 6, PANEL_EN / 2, PANEL_EN * 5 / 6};
    static final int GIZLE = 1, ANA = 2;
    final EkranCizici e = new EkranCizici();
    private final KadranCizici kd = new KadranCizici(e);
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF t = new RectF();
    private Bitmap zemin;

    void kutu(Canvas c, float w, float h) {
        boolean asti = e.sinir > 0 && e.hiz > e.sinir;
        c.save();
        c.scale(w / KUTU_EN, h / KUTU_BOY);
        kd.kutu(c, 0, 0, KUTU_EN, KUTU_BOY, 24, 0xE610161F);
        if (asti) kd.kutu(c, 0, 0, 112, KUTU_BOY, 24, 0xFFC62828);
        kd.yazi(c, e.gps ? "" + Math.round(e.hiz) : "--", 56, 50, 48, -1, true, 96);
        kd.yazi(c, e.yol + " km", 56, 77, 20, asti ? -1 : 0xFFC3CEDB, true, 98);
        p.setStyle(Paint.Style.FILL); p.setColor(0xFF2A3746);
        t.set(116, 16, 117.5f, KUTU_BOY - 16); c.drawRect(t, p);
        satir(c, 0, 38, e.lpg, e.lpgAz);
        satir(c, 1, 74, e.benzin, e.benzinAz);
        c.restore();
    }

    private void satir(Canvas c, int i, float y, String[] k, boolean az) {
        kd.pompa(c, 129, y - 2, .95f, az && k != null ? EkranCizici.KIRMIZI : KadranCizici.YAKIT_RENK[i][0]);
        String s = k != null ? k[0].replace("~", "") : "–";
        kd.solYazi(c, s, 158, y, 23, az && k != null ? EkranCizici.KIRMIZI : -1, true, 84);
    }

    /** w, h: panelin gerçek boyu */
    void panel(Canvas c, int w, int h) {
        if (w <= 0 || h <= 0) return;
        float u = w / PANEL_EN, H = h / u, ek = Math.max(0, H - 600) / 5;
        if (zemin == null || zemin.getWidth() != w || zemin.getHeight() != h) {
            zemin = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas z = new Canvas(zemin);
            z.scale(u, u);
            kd.kutu(z, 0, 0, PANEL_EN + 1, H + 1, 0, 0xFF0B121B);
            kd.kutu(z, 0, 0, 2, H + 1, 0, 0xFF2A3746);
            kadran(z, ek, true);
            String[] a = {"", "Bugün", "Bu ay"};
            for (int i = 1; i < 3; i++) kd.yazi(z, a[i], UC[i], 268 + 2 * ek, 16, KadranCizici.SOLUK, false, 140);
            for (int i = 1; i < 3; i++) kd.kutu(z, PANEL_EN / 3 * i, 256 + 2 * ek, PANEL_EN / 3 * i + 1.5f, 320 + 2 * ek, 0, 0xFF2A3746);
        }
        t.set(0, 0, w, h);
        p.setStyle(Paint.Style.FILL); p.setColor(-1);
        c.drawBitmap(zemin, null, t, p);
        c.save();
        c.scale(u, u);
        kadran(c, ek, false);
        // Aracın toplam km'si, göstergenin altındaki boş kuşakta
        if (!e.toplam.isEmpty()) kd.yazi(c, e.toplam + " km", PANEL_EN / 2 + 1, 220 + ek, 18, -1, true, 130);
        kd.yazi(c, e.yolAd(true), UC[0], 268 + 2 * ek, 16, KadranCizici.SOLUK, false, 140);
        String[] km = {e.yol, e.bugun, e.ay}, tl = {e.yolTl, e.gunTl, e.ayTl};
        for (int i = 0; i < 3; i++) {
            kd.yazi(c, km[i] + " km", UC[i], 295 + 2 * ek, 25, -1, true, 138);
            kd.yazi(c, tl[i], UC[i], 320 + 2 * ek, 22, EkranCizici.PARA, true, 138);
        }
        for (int i = 0; i < 2; i++) {
            c.save();
            c.translate(ST[i], 403 + 3 * ek);
            c.scale(1.05f, 1.05f);
            kd.halkaCiz(c, i, 0, 0, i == 0 ? e.lpg : e.benzin, i == 0 ? e.lpgAz : e.benzinAz);
            c.restore();
        }
        for (int i = 0; i < 2; i++) {
            float x = 14 + i * 211, ust = H - 72;
            kd.kutu(c, x, ust, x + 203, H - 12, 14, e.basili == i + 1 ? 0xFF3C5A86 : i == 0 ? 0xFF1B2940 : 0xFF1F6BFF);
            kd.yazi(c, i == 0 ? "Gizle" : "Ana ekran", x + 101.5f, ust + 38, 21, -1, true, 190);
        }
        c.restore();
    }

    private void kadran(Canvas c, float ek, boolean yuz) {
        c.save();
        c.translate(PANEL_EN / 2 + 1, 120 + ek);
        c.scale(.73f, .73f);
        kd.tekHiz(c, yuz);
        c.restore();
    }

    int bul(float x, float y, int w, int h) {
        float u = w / PANEL_EN;
        return y / u < h / u - 82 ? -1 : x < w / 2f ? GIZLE : ANA;
    }
}
