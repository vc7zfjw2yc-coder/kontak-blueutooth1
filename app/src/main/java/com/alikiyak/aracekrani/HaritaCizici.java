package com.alikiyak.aracekrani;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** Canlı harita: aracı ortada tutar, OpenStreetMap karolarını gidilen yöne çevirerek çizer. */
class HaritaCizici {
    static final int Z = 17, KARO = 256;
    interface Karolar { Bitmap al(int x, int y); String durum(); }

    Karolar karolar;
    boolean kuzey;                       // true: kuzey hep üstte
    private double hx, hy;               // son GPS noktası (dünya pikseli)
    private double gx, gy;               // ekranda gösterilen nokta
    private double yon, gosYon, hizPx;   // derece, derece, piksel/sn
    private long zaman;
    private boolean var, goster;
    private final double[] izX = new double[300], izY = new double[300];
    private int izBas, izAdet;

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Path kirp = new Path(), yol = new Path();
    private final RectF t = new RectF();

    static double dunyaX(double lon) { return (lon + 180) / 360 * KARO * (1 << Z); }
    static double dunyaY(double lat) {
        double s = Math.sin(Math.toRadians(lat));
        return (0.5 - Math.log((1 + s) / (1 - s)) / (4 * Math.PI)) * KARO * (1 << Z);
    }
    static double metrePiksel(double lat) { return 156543.03392 * Math.cos(Math.toRadians(lat)) / (1 << Z); }

    /** yonDerece NaN ise eski yön korunur */
    void konum(double lat, double lon, double hizMs, double yonDerece, long simdi) {
        hx = dunyaX(lon); hy = dunyaY(lat);
        hizPx = hizMs < 1 ? 0 : hizMs / metrePiksel(lat);
        if (!Double.isNaN(yonDerece) && hizMs > 1.5) yon = yonDerece;
        zaman = simdi;
        var = true;
        int son = (izBas + izAdet - 1 + izX.length) % izX.length;
        double d = izAdet == 0 ? 0 : Math.hypot(hx - izX[son], hy - izY[son]);
        if (d > 500) izAdet = 0;
        if (izAdet == 0 || d > 5) {
            int i = (izBas + izAdet) % izX.length;
            izX[i] = hx; izY[i] = hy;
            if (izAdet < izX.length) izAdet++; else izBas = (izBas + 1) % izX.length;
        }
    }

    double yon() { return yon; }

    boolean hareketli() { return var && (hizPx > 0 || Math.hypot(hx - gx, hy - gy) > 1); }

    private void ilerle(long simdi) {
        double dt = Math.max(0, Math.min(3, (simdi - zaman) / 1000.0)), a = Math.toRadians(yon);
        double x = hx + Math.sin(a) * hizPx * dt, y = hy - Math.cos(a) * hizPx * dt;
        if (!goster || Math.hypot(x - gx, y - gy) > 300) { gx = x; gy = y; gosYon = yon; goster = true; return; }
        gx += (x - gx) * .25; gy += (y - gy) * .25;
        double f = ((yon - gosYon) % 360 + 540) % 360 - 180;
        gosYon += f * .15;
    }

    void ciz(Canvas c, RectF r, float u, long simdi) {
        kirp.reset();
        kirp.addRoundRect(r, 22 * u, 22 * u, Path.Direction.CW);
        c.save();
        c.clipPath(kirp);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF18222E);
        c.drawRect(r, p);
        boolean eksik = false;
        if (var) {
            ilerle(simdi);
            float s = 1.3f * u, ox = r.centerX(), oy = r.top + r.height() * .64f;
            float don = kuzey ? 0 : (float) -gosYon;
            c.save();
            c.translate(ox, oy);
            c.rotate(don);
            c.scale(s, s);
            double cap = Math.hypot(r.width() / 2, r.height() * .64) / s;
            int x0 = (int) Math.floor((gx - cap) / KARO), x1 = (int) Math.floor((gx + cap) / KARO);
            int y0 = (int) Math.floor((gy - cap) / KARO), y1 = (int) Math.floor((gy + cap) / KARO);
            for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {
                Bitmap b = karolar == null ? null : karolar.al(x, y);
                if (b == null) { eksik = true; continue; }
                float px = (float) (x * (double) KARO - gx), py = (float) (y * (double) KARO - gy);
                t.set(px, py, px + KARO + .5f, py + KARO + .5f);
                c.drawBitmap(b, null, t, p);
            }
            if (hizPx > 0 && karolar != null) {        // gidilen yöndeki sıradaki karolar
                double a = Math.toRadians(gosYon);
                for (int n = 1; n <= 2; n++) {
                    double m = cap + n * 200;
                    karolar.al((int) Math.floor((gx + Math.sin(a) * m) / KARO), (int) Math.floor((gy - Math.cos(a) * m) / KARO));
                }
            }
            if (izAdet > 1) {
                yol.reset();
                for (int i = 0; i < izAdet; i++) {
                    int k = (izBas + i) % izX.length;
                    float px = (float) (izX[k] - gx), py = (float) (izY[k] - gy);
                    if (i == 0) yol.moveTo(px, py); else yol.lineTo(px, py);
                }
                yol.lineTo(0, 0);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5); p.setStrokeCap(Paint.Cap.ROUND);
                p.setColor(0xFF35C2FF);
                c.drawPath(yol, p);
            }
            c.restore();
            c.save();
            c.translate(ox, oy);
            c.rotate((float) gosYon + don);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0x4035C2FF);
            c.drawCircle(0, 0, 34 * u, p);
            yol.reset();
            yol.moveTo(0, -21 * u); yol.lineTo(16 * u, 17 * u); yol.lineTo(0, 9 * u); yol.lineTo(-16 * u, 17 * u); yol.close();
            p.setColor(0xFFFFFFFF);
            c.drawPath(yol, p);
            c.restore();
        }
        String m = !var ? "Konum bekleniyor" : eksik && karolar != null ? karolar.durum() : null;
        p.setStyle(Paint.Style.FILL);
        if (m != null) yazi(c, m, r.centerX(), r.top + 34 * u, 19 * u, 0xFFFFFFFF, Paint.Align.CENTER);
        yazi(c, "© OpenStreetMap", r.right - 14 * u, r.bottom - 10 * u, 13 * u, 0xFFC3CEDB, Paint.Align.RIGHT);
        c.restore();
    }

    private void yazi(Canvas c, String s, float x, float y, float boy, int renk, Paint.Align a) {
        p.setTextSize(boy);
        p.setTextAlign(a);
        float w = p.measureText(s), sol = a == Paint.Align.CENTER ? x - w / 2 : x - w;
        t.set(sol - boy * .5f, y - boy * 1.05f, sol + w + boy * .5f, y + boy * .4f);
        p.setColor(0xB010161F);
        c.drawRoundRect(t, boy * .5f, boy * .5f, p);
        p.setColor(renk);
        c.drawText(s, x, y, p);
    }
}
