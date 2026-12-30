package com.alikiyak.aracekrani;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

/** CarPlay'in üstünde duranlar: küçük kutu (hız, km, kalan yakıt) ve sağdaki büyük panel. Değerler e'den okunur. */
final class UstteCizici {
    /** Kutunun ve panelin tasarım ölçüsü; gerçek boy ekranla orantılı */
    static final float KUTU_EN = 250, KUTU_BOY = 92, PANEL_EN = 300;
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
            String[] a = {"Bu yolculuk", "Bugün"};
            for (int i = 1; i < 2; i++) kd.yazi(z, a[i], 78 + i * 146, 290 + 2 * ek, 14, KadranCizici.SOLUK, false, 130);
        }
        t.set(0, 0, w, h);
        p.setStyle(Paint.Style.FILL); p.setColor(-1);
        c.drawBitmap(zemin, null, t, p);
        c.save();
        c.scale(u, u);
        kadran(c, ek, false);
        boolean o = e.obd != null;
        kd.yazi(c, o ? e.obd[0] + " devir" : "OBD yok", 78, 262 + 2 * ek, 17, o ? e.obdRenk[0] : KadranCizici.SOLUK, true, 138);
        kd.yazi(c, o ? "Su " + e.obd[1] : "Su –", 224, 262 + 2 * ek, 17, o ? e.obdRenk[1] : KadranCizici.SOLUK, true, 138);
        kd.yazi(c, e.yolAd(true), 78, 290 + 2 * ek, 14, KadranCizici.SOLUK, false, 130);
        kd.ikili(c, e.yolYazi(), 78, 313 + 2 * ek, 21, -1, EkranCizici.PARA, 138);
        kd.ikili(c, e.gunYazi(), 224, 313 + 2 * ek, 21, -1, EkranCizici.PARA, 138);
        kd.halkaCiz(c, 0, 78, 391 + 3 * ek, e.lpg, e.lpgAz);
        kd.halkaCiz(c, 1, 224, 391 + 3 * ek, e.benzin, e.benzinAz);
        for (int i = 0; i < 2; i++) {
            float x = 14 + i * 140, ust = H - 76;
            kd.kutu(c, x, ust, x + 132, H - 12, 14, e.basili == i + 1 ? 0xFF3C5A86 : i == 0 ? 0xFF1B2940 : 0xFF1F6BFF);
            kd.yazi(c, i == 0 ? "Gizle" : "Ana ekran", x + 66, ust + 39, 19, -1, true, 120);
        }
        c.restore();
    }

    private void kadran(Canvas c, float ek, boolean yuz) {
        c.save();
        c.translate(PANEL_EN / 2 + 1, 120 + ek);
        c.scale(.72f, .72f);
        kd.tekHiz(c, yuz);
        c.restore();
    }

    int bul(float x, float y, int w, int h) {
        float u = w / PANEL_EN;
        return y / u < h / u - 82 ? -1 : x < w / 2f ? GIZLE : ANA;
    }
}
