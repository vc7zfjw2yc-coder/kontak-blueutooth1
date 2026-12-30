package com.alikiyak.aracekrani;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

/** Ana ekranı çizer. Bütün ölçüler ekrana göre oranlanır. */
class EkranCizici {
    static final int HARITA = 0, YOLCULUK = 1, UYGULAMA = 2, AYAR = 3, GERI = 4, OYNAT = 5, ILERI = 6, KUTU = 7, YAKIT = 11, MUZIK = 12, VIDEO = 13, HEDEF = 14, OBD = 15, GECIS = 16, BUYUT = 17, ADET = 18;

    // gösterilecek değerler
    String gpsAd = "GPS";
    float hiz; int sinir = 120; boolean gps;
    String saat = "", tarih = "", bugun = "", ay = "", toplam = "";
    String yol = "", sure = "", ort = "", enYuksek = "", haritaAlt = "", ham = "";
    /** Haritanın köşesindeki "Nereye?" düğmesi; hedef varken kalan yol */
    String hedef = "Nereye?";
    /** OBD şeridi: devir, su, akü; bağlantı yoksa null ve şerit hiç çizilmez */
    String[] obd;
    final int[] obdRenk = new int[3];
    private boolean obdYer, yuvarlak;
    /** Doluysa arıza lambası yanıyor */
    boolean ariza;
    /** Hızın birimi; araçtan geliyorsa belirtilir */
    String hizAd = "km/sa";
    /** Depo OBD'den biliniyorsa benzin kartı kalan yolu gösterir: {kalan, yüzde, litre, alt yazı}; yoksa null */
    String[] benzin;
    boolean benzinAz;
    /** LPG kartında kalan yol: {kalan, yüzde, litre, alt yazı}; hesaplanamıyorsa null */
    String[] lpg;
    boolean lpgAz;
    String aracAd = "", plaka = "";
    Bitmap logo;
    final String[] ad = new String[4];
    final Bitmap[] simge = new Bitmap[4];
    /** Aracın kesilmiş fotoğrafları: 0 arkadan, 1 çapraz önden, 2 önden, 3 çapraz arkadan, 4 ve 5 yansımalı (siyah zemin); yoksa çizim ya da boşluk */
    final Bitmap[] araba = new Bitmap[6];
    /** Son yakıttan beri: LPG, benzin */
    final String[] yakitKm = new String[2], yakitAlt = {"", ""}, tuketim = {"", ""}, tlKm = {"", ""},
            /** Son alım: "Alım 26.12 · 2 günde 42 km"; kayıt yoksa boş */
            alim = {"", ""};
    /** Canlı harita açıksa çizici, kapalıysa null: o zaman büyük yuvarlak gösterge */
    HaritaCizici harita;
    long simdi;
    int basili = -1;

    final RectF[] alan = new RectF[ADET];
    private final RectF solKart = new RectF(), haritaYer = new RectF(), yarim = new RectF();
    private final RectF kadran = new RectF(), ozet = new RectF(), yolKart = new RectF(), muzik = new RectF(), t = new RectF();
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path yolu = new Path();
    final Typeface ince = Typeface.create("sans-serif", Typeface.NORMAL);
    final Typeface kalin = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private float u = 1, W, H, dok;
    private boolean dik;

    static final int ZEMIN = 0xFF05080C, KART = 0xFF141B25, KART2 = 0xFF263242, YAZI = 0xFFFFFFFF, SOLUK = 0xFFA9B7C6,
            MAVI = 0xFF35C2FF, YESIL = 0xFF3DDC84, KIRMIZI = 0xFFFF5252;

    EkranCizici() { for (int i = 0; i < ADET; i++) alan[i] = new RectF(); }

    void boyut(float w, float h) {
        W = w; H = h;
        tasarimYer = tasarimVar() ? tasarim : 0;
        if (tasarimYer > 0) { kd.birak(); ts.no = tasarimYer; ts.boyut(w, h); return; }
        ts.birak();
        kadranYer = kadranVar();
        if (kadranYer) { if (w > 0 && h > 0) kd.boyut(w, h); return; }
        kd.birak();
        dik = h > w;
        u = dik ? Math.min(w / 600f, h / 1024f) : Math.min(h / 600f, w / 1024f);
        float g = 14 * u;
        dok = 96 * u;
        float sx, sy, sw, sh;                       // sağdaki (dikse alttaki) kart bölgesi
        if (!dik) {
            for (int i = 0; i < 4; i++) {
                float ust = 128 * u, adim = (h - ust - g) / 4;
                alan[i].set(8 * u, ust + adim * i, dok - 8 * u, ust + adim * i + adim - 8 * u);
            }
            float orta = (w - dok) * .455f;
            float cap = Math.min(orta - 2 * g, h - (obdYer && harita == null ? 200 : 150) * u);
            float mx = dok + orta / 2;
            kadran.set(mx - cap / 2, g + 6 * u, mx + cap / 2, g + 6 * u + cap);
            ozet.set(dok + g, h - 112 * u, dok + orta - g / 2, h - g);
            // geniş ekranda kadranı boşluğa ortala
            float bos = ozet.top - kadran.bottom - g;
            if (bos > 0) kadran.offset(0, obdYer && harita == null ? Math.min(bos / 2, 4 * u) : bos / 2);
            solKart.set(ozet.left, g, ozet.right, ozet.top - g);
            float yari = solKart.top + solKart.height() * .48f;
            yarim.set(solKart.left, solKart.top, solKart.right, yari);
            float serit = obdYer ? 48 * u : 0;
            haritaYer.set(solKart.left, yari + serit, solKart.right, solKart.bottom);
            alan[OBD].set(solKart.left, yari, solKart.right, yari + serit);
            sx = dok + orta + g / 2; sy = g; sw = w - g - sx; sh = h - 2 * g;
        } else {
            for (int i = 0; i < 4; i++) {
                float sol = 150 * u, adim = (w - sol - g) / 4;
                alan[i].set(sol + adim * i, 8 * u, sol + adim * i + adim - 8 * u, dok - 8 * u);
            }
            float cap = Math.min(w - 120 * u, h * .28f);
            kadran.set(w / 2 - cap / 2, dok + g, w / 2 + cap / 2, dok + g + cap);
            ozet.set(g, kadran.bottom, w - g, kadran.bottom + 96 * u);
            solKart.set(g, dok, w - g, kadran.bottom - g);
            float orta = solKart.left + solKart.width() * .46f;
            yarim.set(solKart.left, solKart.top, orta, solKart.bottom);
            haritaYer.set(orta, solKart.top, solKart.right, solKart.bottom);
            if (obdYer) alan[OBD].set(yarim.left, yarim.bottom - 56 * u, yarim.right, yarim.bottom - 8 * u); else alan[OBD].setEmpty();
            sx = g; sy = ozet.bottom + g; sw = w - 2 * g; sh = h - g - sy;
        }
        float b = (sh - 4 * g) / 100f;
        float uc = (sw - 2 * g) * .29f;
        haritaKart.set(sx, sy, sx + sw - 2 * (uc + g), sy + b * 17);
        alan[MUZIK].set(haritaKart.right + g, sy, haritaKart.right + g + uc, haritaKart.bottom);
        alan[VIDEO].set(sx + sw - uc, sy, sx + sw, haritaKart.bottom);
        yolKart.set(sx, haritaKart.bottom + g, sx + sw, haritaKart.bottom + g + b * 23);
        alan[YAKIT].set(sx, yolKart.bottom + g, sx + sw, yolKart.bottom + g + b * 23);
        float ky = alan[YAKIT].bottom + g, kw = (sw - 3 * g) / 4;
        for (int i = 0; i < 4; i++) alan[KUTU + i].set(sx + i * (kw + g), ky, sx + i * (kw + g) + kw, ky + b * 21);
        muzik.set(sx, ky + b * 21 + g, sx + sw, sy + sh);
        for (int i = 0; i < 3; i++) alan[GERI + i].set(sx + sw * i / 3, muzik.top, sx + sw * (i + 1) / 3, muzik.bottom);
    }
    final RectF haritaKart = new RectF();

    int bul(float x, float y) {
        if (buyukVar()) return tb.bul(x, y);
        if (tasarimYer > 0) return ts.bul(x, y);
        if (kadranYer) return kd.bul(x, y);
        if (harita != null && alan[HEDEF].contains(x, y)) return HEDEF;
        if (obd != null && alan[OBD].contains(x, y)) return OBD;
        if (harita != null && haritaYer.contains(x, y)) return BUYUT;
        if (haritaKart.contains(x, y)) return HARITA;
        if (yolKart.contains(x, y)) return YOLCULUK;
        for (int i = 0; i < HEDEF; i++) if (alan[i].contains(x, y)) return i;
        return -1;
    }

    private void kart(Canvas c, RectF r, int renk) {
        p.setStyle(Paint.Style.FILL); p.setColor(renk);
        c.drawRoundRect(r, 22 * u, 22 * u, p);
    }
    private void yazi(Canvas c, String s, float x, float y, float boy, int renk, boolean k, Paint.Align a, float enFazla) {
        p.setStyle(Paint.Style.FILL); p.setColor(renk); p.setTypeface(k ? kalin : ince); p.setTextAlign(a);
        p.setTextSize(boy * u);
        float w = p.measureText(s);
        if (enFazla > 0 && w > enFazla) p.setTextSize(boy * u * enFazla / w);
        c.drawText(s, x, y, p);
    }

    /** Haritaya basınca harita bütün ekranı kaplar, yeniden basınca küçülür */
    boolean buyuk;
    boolean buyukVar() { return buyuk && harita != null; }
    void buyukDegis() {
        buyuk = !buyuk;
        if (!buyuk) { okGizli = false; tb.birak(); }
    }

    void ciz(Canvas c) {
        if (buyukVar()) { tb.no = Tasarimlar.BUYUK; tb.boyut2(W, H); tb.ciz(c, (int) W, (int) H); return; }
        if (kadranYer && kd.bos()) boyut(W, H);
        if ((tasarimVar() ? tasarim : 0) != tasarimYer || kadranVar() != kadranYer && tasarimYer == 0) boyut(W, H);
        if (tasarimYer > 0) { ts.ciz(c, (int) W, (int) H); return; }
        if (kadranYer) { kd.ciz(c, (int) W, (int) H); return; }
        if ((obd != null) != obdYer || (harita == null) != yuvarlak) { obdYer = obd != null; yuvarlak = harita == null; boyut(W, H); }
        c.drawColor(ZEMIN);
        Paint.Align O = Paint.Align.CENTER, S = Paint.Align.LEFT;
        // üst / sol şerit
        if (!dik) {
            yazi(c, saat, dok / 2, 48 * u, 31, YAZI, true, O, dok - 10 * u);
            yazi(c, tarih, dok / 2, 74 * u, 17, SOLUK, false, O, dok - 8 * u);
            gpsYaz(c, dok / 2, 102 * u);
        } else {
            yazi(c, saat, 75 * u, 42 * u, 32, YAZI, true, O, 130 * u);
            yazi(c, tarih, 75 * u, 64 * u, 16, SOLUK, false, O, 130 * u);
            gpsYaz(c, 75 * u, 86 * u);
        }
        String[] d = {"Harita", "Yollar", "Menü", "Ayarlar"};
        for (int i = 0; i < 4; i++) {
            RectF r = alan[i];
            if (basili == i) kart(c, r, KART2);
            float b = 21 * u;
            sekil(c, i, r.centerX(), r.centerY() - 11 * u, b, i == 0 ? YESIL : YAZI);
            yazi(c, d[i], r.centerX(), r.centerY() + 31 * u, 17, SOLUK, false, O, r.width());
        }
        if (harita == null) gosterge(c);
        else {
            kart(c, solKart, KART);
            yarimGosterge(c);
            harita.ciz(c, haritaYer, u, simdi);
            hedefDugme(c);
        }
        arac(c, harita == null ? solKart : yarim);
        if (obd != null) obdSerit(c);
        // bugün / bu ay / gösterge km
        kart(c, ozet, KART);
        float w = ozet.width(), oy = ozet.centerY();
        String[] b1 = {"Bugün", "Bu ay", "Gösterge"}, b2 = {bugun, ay, toplam};
        float[] mx = {.16f, .47f, .81f}, en = {.27f, .27f, .33f};
        for (int i = 0; i < 3; i++) {
            yazi(c, b1[i], ozet.left + w * mx[i], oy - 15 * u, 17, SOLUK, false, O, w * en[i]);
            yazi(c, b2[i] + " km", ozet.left + w * mx[i], oy + 20 * u, 25, YAZI, true, O, w * en[i]);
        }
        // telefon haritası
        RectF h = haritaKart;
        kart(c, h, basili == HARITA ? 0xFF1F6B45 : 0xFF14492F);
        float ik = Math.min(38 * u, h.height() * .28f);
        sekil(c, HARITA, h.left + 38 * u, h.centerY(), ik, YESIL);
        float yx = h.left + 72 * u;
        yazi(c, "Harita", yx, h.centerY() + 1 * u, 30, YAZI, true, S, h.right - yx - 12 * u);
        yazi(c, haritaAlt, yx, h.centerY() + 26 * u, 17, 0xFFC4E8D4, false, S, h.right - yx - 12 * u);
        for (int i = MUZIK; i <= VIDEO; i++) {
            RectF r = alan[i];
            kart(c, r, basili == i ? KART2 : KART);
            sekil(c, i, r.centerX(), r.centerY() - 12 * u, 21 * u, i == MUZIK ? 0xFFFFB74D : 0xFFFF8A80);
            yazi(c, i == MUZIK ? "YouTube Music" : "YouTube", r.centerX(), r.centerY() + 32 * u, 17, YAZI, false, O, r.width() - 12 * u);
        }
        // yolculuk
        RectF y = yolKart;
        kart(c, y, basili == YOLCULUK ? KART2 : KART);
        yazi(c, "Bu yolculuk" + (yolTl.isEmpty() ? "" : " · " + yolTl), y.left + 24 * u, y.centerY() - 32 * u, 19, SOLUK, false, S, 0);
        yazi(c, yol + " km", y.left + 24 * u, y.centerY() + 15 * u, 44, YAZI, true, S, y.width() * .42f);
        yazi(c, ham, y.left + 24 * u, y.centerY() + 42 * u, 17, SOLUK, false, S, y.width() * .44f);
        float ex = y.left + y.width() * .52f, dx = y.right - 24 * u;
        String[] e1 = {"Süre", "Ortalama", "En yüksek"}, e2 = {sure, ort, enYuksek};
        for (int i = 0; i < 3; i++) {
            float yy = y.centerY() + (i - 1) * 36 * u + 7 * u;
            yazi(c, e1[i], ex, yy, 19, SOLUK, false, S, 0);
            yazi(c, e2[i], dx, yy, 21, YAZI, true, Paint.Align.RIGHT, y.width() * .27f);
        }
        // son yakıttan beri
        RectF f = alan[YAKIT];
        kart(c, f, basili == YAKIT ? KART2 : KART);
        String[] f1 = {"LPG, son yakıttan beri", "Benzin, son yakıttan beri"};
        for (int i = 0; i < 2; i++) {
            float fx = f.left + 24 * u + i * f.width() / 2, fw = f.width() / 2 - 40 * u, fy = f.centerY();
            p.setStyle(Paint.Style.FILL); p.setColor(i == 0 ? MAVI : KIRMIZI);
            c.drawCircle(fx + 6 * u, fy - 34 * u, 6 * u, p);
            String[] k = i == 0 ? lpg : benzin;
            if (k != null) {
                int r = (i == 0 ? lpgAz : benzinAz) ? KIRMIZI : YAZI;
                yazi(c, i == 0 ? "LPG, kalan yol" : "Benzin, kalan yol", fx + 20 * u, fy - 28 * u, 17, SOLUK, false, S, fw - 20 * u);
                yazi(c, k[0], fx, fy + 12 * u, 36, r, true, S, fw * .62f);
                yazi(c, k[1], fx + fw, fy - 3 * u, 20, r, true, Paint.Align.RIGHT, fw * .34f);
                yazi(c, k[2], fx + fw, fy + 17 * u, 16, SOLUK, false, Paint.Align.RIGHT, fw * .34f);
                yazi(c, k[3], fx, fy + 38 * u, 17, SOLUK, false, S, fw);
                continue;
            }
            yazi(c, f1[i], fx + 20 * u, fy - 28 * u, 17, SOLUK, false, S, fw - 20 * u);
            yazi(c, yakitKm[i] == null ? "Yakıt ekle" : yakitKm[i] + " km", fx, fy + 12 * u, yakitKm[i] == null ? 26 : 36, YAZI, true, S, tuketim[i].isEmpty() ? fw : fw * .54f);
            yazi(c, tuketim[i], fx + fw, tlKm[i].isEmpty() ? fy + 9 * u : fy - 3 * u, 20, YAZI, true, Paint.Align.RIGHT, fw * .42f);
            yazi(c, tlKm[i], fx + fw, fy + 17 * u, 16, SOLUK, false, Paint.Align.RIGHT, fw * .42f);
            yazi(c, yakitAlt[i], fx, fy + 38 * u, 17, SOLUK, false, S, fw);
        }
        // seçilen uygulamalar
        for (int i = 0; i < 4; i++) {
            RectF r = alan[KUTU + i];
            kart(c, r, basili == KUTU + i ? KART2 : KART);
            float s = Math.min(r.width(), r.height()) * .25f, cy = r.centerY() - 14 * u;
            if (simge[i] != null) {
                t.set(r.centerX() - s, cy - s, r.centerX() + s, cy + s);
                c.drawBitmap(simge[i], null, t, p);
            } else {
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4 * u); p.setStrokeCap(Paint.Cap.ROUND); p.setColor(SOLUK);
                c.drawLine(r.centerX() - s / 2, cy, r.centerX() + s / 2, cy, p);
                c.drawLine(r.centerX(), cy - s / 2, r.centerX(), cy + s / 2, p);
            }
            yazi(c, ad[i] == null ? "Ekle" : ad[i], r.centerX(), r.bottom - 14 * u, 17, SOLUK, false, O, r.width() - 12 * u);
        }
        kart(c, muzik, KART);
        for (int i = GERI; i <= ILERI; i++) {
            if (basili == i) kart(c, alan[i], KART2);
            sekil(c, i, alan[i].centerX(), alan[i].centerY(), Math.min(20 * u, alan[i].height() * .28f), YAZI);
        }
    }

    private void gpsYaz(Canvas c, float x, float y) {
        yazi(c, gps ? gpsAd : "GPS yok", x + 7 * u, y, 15, gps ? YESIL : KIRMIZI, false, Paint.Align.CENTER, 0);
        float w = p.measureText(gps ? gpsAd : "GPS yok");
        c.drawCircle(x - w / 2 - 3 * u, y - 5 * u, 4 * u, p);
    }

    private void obdSerit(Canvas c) {
        RectF r = alan[OBD];
        if (harita == null) {
            if (dik) { r.setEmpty(); return; }
            r.set(ozet.left, ozet.top - 56 * u, ozet.right, ozet.top - 8 * u);
        }
        if (basili == OBD) { p.setStyle(Paint.Style.FILL); p.setColor(KART2); c.drawRoundRect(r, 14 * u, 14 * u, p); }
        String[] a = {"Devir", "Su", "Akü"};
        int n = ariza ? 4 : 3;
        float w = r.width() / n;
        for (int i = 0; i < n; i++) {
            float x = r.left + w * (i + .5f);
            yazi(c, i == 3 ? "!" : obd[i], x, r.centerY() + 2 * u, 21, i == 3 ? KIRMIZI : obdRenk[i], true, Paint.Align.CENTER, w - 8 * u);
            yazi(c, i == 3 ? "Arıza" : a[i], x, r.centerY() + 19 * u, 14, i == 3 ? KIRMIZI : SOLUK, false, Paint.Align.CENTER, w - 8 * u);
        }
    }

    private void hedefDugme(Canvas c) {
        p.setTypeface(kalin); p.setTextSize(20 * u);
        float en = Math.min(haritaYer.width() - (dik ? 20 : 150) * u, p.measureText(hedef) + 62 * u);
        float alt = haritaYer.bottom - (dik ? 36 : 10) * u;
        RectF r = alan[HEDEF];
        r.set(haritaYer.left + 10 * u, alt - 48 * u, haritaYer.left + 10 * u + en, alt);
        p.setStyle(Paint.Style.FILL); p.setColor(basili == HEDEF ? 0xFF3C82FF : 0xFF1F6BFF);
        c.drawRoundRect(r, 24 * u, 24 * u, p);
        sekil(c, HARITA, r.left + 26 * u, r.centerY(), 11 * u, YAZI);
        yazi(c, hedef, r.left + 45 * u, r.centerY() + 7 * u, 20, YAZI, true, Paint.Align.LEFT, en - 60 * u);
    }

    /** Kadranlı görünüm; dik ve çok dar ekranda eskisi kalır */
    boolean kadranli;
    private boolean kadranYer;
    private final KadranCizici kd = new KadranCizici(this);
    /** Devir ibresi için; yolda sıradaki dönüş ve uzaklığı (yoksa null) */
    float devir;
    Rota.Donus donus;
    String donusYol = "";
    boolean okGizli;                     // dönüş oku yerine harita gösterilsin
    /** 0: kadranlı ya da kartlı ekran, 1-30: hazır tasarım (Tasarimlar.ADLAR) */
    int tasarim;
    private final Tasarimlar ts = new Tasarimlar(this, kd), tb = new Tasarimlar(this, kd);
    private int tasarimYer;
    /** Yakıtın altı: "giden 42 km · 26.12"; kayıt yoksa boş */
    String giden(int i) {
        String a = alim[i].replace("Alım ", "");
        return a.isEmpty() || yakitKm[i] == null ? a : "giden " + yakitKm[i] + " km · " + a.replaceFirst(" · .*", "");
    }
    /** Bu yolculukta yakılanın yaklaşık tutarı, "28,5 ₺"; bilinmiyorsa boş */
    String yolTl = "";
    /** Bu ayki yolun yaklaşık yakıt tutarı */
    String ayTl = "";
    /** Bugünkü yolun yaklaşık yakıt tutarı */
    String gunTl = "";
    String gunYazi() { return bugun + " km" + (gunTl.isEmpty() ? "" : " · " + gunTl); }
    String ayYazi() { return ay + " km" + (ayTl.isEmpty() ? "" : " · " + ayTl); }
    static final int PARA = 0xFF4ADE80;                      // tutarların rengi
    /** Yolculuk etiketi: yoldayken süresiyle */
    String yolAd(boolean kisa) { return yol.equals("0,0") || sure.isEmpty() || sure.equals("0 dk") ? "Bu yolculuk" : (kisa ? "Yolculuk " : "Bu yolculuk · ") + sure; }
    String yolYazi() { return yol + " km" + (yolTl.isEmpty() ? "" : " · " + yolTl); }
    void temaKoy(int n) { kd.temaKoy(n); }
    boolean tasarimVar() { return tasarim > 0 && W >= H * 1.25f; }
    boolean kadranVar() { return kadranli && W >= H * 1.25f; }

    /** Göstergenin boş köşeleri: solda marka logosu, sağda araç adı ve plaka */
    private void arac(Canvas c, RectF r) {
        if (logo != null) {
            float w = logo.getWidth(), h = logo.getHeight(), k = Math.min(66 * u / w, 54 * u / h);
            t.set(r.left + 12 * u, r.top + 10 * u, r.left + 12 * u + w * k, r.top + 10 * u + h * k);
            p.setColor(YAZI); p.setFilterBitmap(true);
            c.drawBitmap(logo, null, t, p);
        }
        Paint.Align G = Paint.Align.RIGHT;
        if (!aracAd.isEmpty()) yazi(c, aracAd, r.right - 14 * u, r.top + 27 * u, 17, YAZI, true, G, 98 * u);
        if (!plaka.isEmpty()) yazi(c, plaka, r.right - 14 * u, r.top + (aracAd.isEmpty() ? 27 : 49) * u, 16, SOLUK, false, G, 92 * u);
    }

    private void yarimGosterge(Canvas c) {
        float r = Math.min(yarim.width() * .394f, yarim.height() * .71f), k = r * .09f;
        float mx = yarim.centerX(), my = yarim.centerY() + r * .46f;
        boolean asti = sinir > 0 && hiz > sinir;
        t.set(mx - r, my - r, mx + r, my + r);
        p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(k);
        p.setColor(KART2);
        c.drawArc(t, 180, 180, false, p);
        float o = Math.max(0, Math.min(1, hiz / 180f));
        if (o > .004f) {
            p.setColor(asti ? KIRMIZI : MAVI);
            c.drawArc(t, 180, 180 * o, false, p);
        }
        for (int v = 0; v <= 180; v += 20) {
            double a = Math.toRadians(180 + v);
            float co = (float) Math.cos(a), si = (float) Math.sin(a), d1 = r - k * .95f, d2 = d1 - r * .06f;
            p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(2.5f * u);
            p.setColor(sinir > 0 && v >= sinir ? KIRMIZI : YAZI);
            c.drawLine(mx + co * d1, my + si * d1, mx + co * d2, my + si * d2, p);
            if (v % 40 == 0) yazi(c, "" + v, mx + co * r * .7f, my + si * r * .7f + r * .04f, r * .11f / u, SOLUK, false, Paint.Align.CENTER, 0);
        }
        yazi(c, gps ? "" + Math.round(hiz) : "--", mx, my - r * .09f, r * .53f / u, asti ? KIRMIZI : YAZI, true, Paint.Align.CENTER, r * .92f);
        yazi(c, hizAd, mx, my + r * .09f, r * .125f / u, SOLUK, false, Paint.Align.CENTER, 0);
    }

    private void gosterge(Canvas c) {
        float r = kadran.width() / 2, mx = kadran.centerX(), my = kadran.centerY(), k = r * .085f;
        boolean asti = sinir > 0 && hiz > sinir;
        t.set(mx - r + k, my - r + k, mx + r - k, my + r - k);
        p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(k);
        p.setColor(0xFF1C2633);
        c.drawArc(t, 135, 270, false, p);
        float o = Math.max(0, Math.min(1, hiz / 180f));
        if (o > .004f) {
            p.setColor(asti ? KIRMIZI : MAVI);
            c.drawArc(t, 135, 270 * o, false, p);
        }
        for (int v = 0; v <= 180; v += 10) {
            double a = Math.toRadians(135 + 270.0 * v / 180);
            float co = (float) Math.cos(a), si = (float) Math.sin(a);
            boolean ana = v % 20 == 0;
            float d1 = r - k * 2.1f, d2 = d1 - r * (ana ? .07f : .04f);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth((ana ? 3 : 2) * u);
            p.setColor(sinir > 0 && v >= sinir ? KIRMIZI : ana ? YAZI : SOLUK);
            c.drawLine(mx + co * d1, my + si * d1, mx + co * d2, my + si * d2, p);
            if (ana) {
                float d3 = r * .635f;
                yazi(c, "" + v, mx + co * d3, my + si * d3 + r * .035f, r * .1f / u, SOLUK, false, Paint.Align.CENTER, 0);
                p.setStrokeCap(Paint.Cap.ROUND);
            }
        }
        yazi(c, gps ? "" + Math.round(hiz) : "--", mx, my + r * .16f, r * .5f / u, asti ? KIRMIZI : YAZI, true, Paint.Align.CENTER, r * .92f);
        yazi(c, hizAd, mx, my + r * .35f, r * .115f / u, SOLUK, false, Paint.Align.CENTER, 0);
        if (sinir > 0) yazi(c, "Uyarı " + sinir, mx, my + r * .82f, r * .09f / u, asti ? KIRMIZI : SOLUK, false, Paint.Align.CENTER, 0);
    }

    void sekil(Canvas c, int s, float x, float y, float b, int renk) {
        p.setColor(renk); p.setStyle(Paint.Style.FILL);
        yolu.reset();
        switch (s) {
            case HARITA:                                  // yön oku
                yolu.moveTo(x, y - b); yolu.lineTo(x + b * .8f, y + b * .9f);
                yolu.lineTo(x, y + b * .45f); yolu.lineTo(x - b * .8f, y + b * .9f); yolu.close();
                c.drawPath(yolu, p); break;
            case YOLCULUK:                                // iki nokta arası yol
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(b * .2f); p.setStrokeCap(Paint.Cap.ROUND);
                yolu.moveTo(x - b * .7f, y + b * .7f);
                yolu.cubicTo(x + b * 1.3f, y + b * .7f, x - b * 1.3f, y - b * .7f, x + b * .7f, y - b * .7f);
                c.drawPath(yolu, p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(x - b * .7f, y + b * .7f, b * .27f, p);
                c.drawCircle(x + b * .7f, y - b * .7f, b * .27f, p); break;
            case MUZIK:                                   // nota
                c.drawCircle(x - b * .3f, y + b * .6f, b * .36f, p);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(b * .2f); p.setStrokeCap(Paint.Cap.ROUND);
                c.drawLine(x - b * .04f, y + b * .55f, x - b * .04f, y - b * .8f, p);
                c.drawLine(x - b * .04f, y - b * .8f, x + b * .6f, y - b * .4f, p); break;
            case VIDEO:                                   // ekran ve oynat
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(b * .16f); p.setStrokeCap(Paint.Cap.ROUND);
                t.set(x - b * 1.05f, y - b * .8f, x + b * 1.05f, y + b * .55f); c.drawRoundRect(t, b * .15f, b * .15f, p);
                c.drawLine(x - b * .5f, y + b * .9f, x + b * .5f, y + b * .9f, p);
                p.setStyle(Paint.Style.FILL);
                yolu.moveTo(x - b * .25f, y - b * .47f); yolu.lineTo(x + b * .4f, y - b * .12f); yolu.lineTo(x - b * .25f, y + b * .23f); yolu.close();
                c.drawPath(yolu, p); break;
            case UYGULAMA:
                for (int i = 0; i < 9; i++) c.drawCircle(x + (i % 3 - 1) * b * .72f, y + (i / 3 - 1) * b * .72f, b * .22f, p);
                break;
            case AYAR:                                    // sürgüler
                p.setStrokeWidth(b * .17f); p.setStrokeCap(Paint.Cap.ROUND);
                for (int i = -1; i <= 1; i++) {
                    c.drawLine(x - b * .9f, y + i * b * .68f, x + b * .9f, y + i * b * .68f, p);
                    c.drawCircle(x + (i == 0 ? -.35f : .35f) * b, y + i * b * .68f, b * .25f, p);
                }
                break;
            case OYNAT:                                   // oynat / duraklat
                yolu.moveTo(x - b * 1.1f, y - b); yolu.lineTo(x + b * .25f, y); yolu.lineTo(x - b * 1.1f, y + b); yolu.close();
                c.drawPath(yolu, p);
                t.set(x + b * .5f, y - b, x + b * .8f, y + b); c.drawRoundRect(t, b * .1f, b * .1f, p);
                t.set(x + b * 1.05f, y - b, x + b * 1.35f, y + b); c.drawRoundRect(t, b * .1f, b * .1f, p); break;
            default:
                float n = s == ILERI ? 1 : -1;
                for (int i = 0; i < 2; i++) {
                    float x0 = x + n * b * (i - 1);
                    yolu.moveTo(x0, y - b * .8f); yolu.lineTo(x0 + n * b, y); yolu.lineTo(x0, y + b * .8f); yolu.close();
                }
                c.drawPath(yolu, p);
                t.set(Math.min(x + n * b, x + n * b * 1.22f), y - b * .8f, Math.max(x + n * b, x + n * b * 1.22f), y + b * .8f);
                c.drawRect(t, p);
        }
    }
}
