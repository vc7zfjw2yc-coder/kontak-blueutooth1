package com.alikiyak.aracekrani;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

/**
 * Kadranlı görünüm: solda hız, sağda devir, ortada harita ya da dönüş oku, altında LPG ve benzin halkaları.
 * Ölçüler 1024×600'e göredir. Değişmeyen parçalar bir kez resme çizilir ki zayıf cihazda ekran kasmasın.
 */
final class KadranCizici {
    private static final float R = 164, IC = R * .62f, BAS = 135, ACI = 270;
    static final int SOLUK = 0xFFA9B8C8;
    private static final int CIZGI = 0xFF39C0FF, DUGME2 = 0xFF5B7088;
    private static final int[] METAL = {0xFF6C7F94, 0xFF33424F, 0xFF566779}, SERIT = {0xFF141C26, 0xFF0E141C, 0xFF0B1016},
            DUGME = {0xFF4A5B6E, 0xFF35434F, 0xFF222D39}, YESIL_DUGME = {0xFF2F8A57, 0xFF1D633C, 0xFF124228};
    static final int[][] YAKIT_RENK = {{0xFF5CC4FF, 0xFF1F6BFF}, {0xFFFFD05A, 0xFFF0A020}};
    private static final String[] DUGME_AD = {"Harita", "YouTube", "YT Music", null, null, null, null, null, "Menü", "Ayarlar"};
    /** Km şeridindeki bölmelerin yeri; ortadaki (bu ay) tam ortada, LPG bölmesi geniş */
    private static final float[] SERIT_YER = {0, .2f, .4f, .6f, .75f, 1};
    /** Dördüncü ve beşinci düğme, seçilen uygulamalardan telefon ve radyo */
    static final int[] DUGMELER = {EkranCizici.HARITA, EkranCizici.VIDEO, EkranCizici.MUZIK, EkranCizici.KUTU + 2, EkranCizici.KUTU + 1,
            EkranCizici.GERI, EkranCizici.OYNAT, EkranCizici.ILERI, EkranCizici.UYGULAMA, EkranCizici.AYAR};

    /** Temalar: asıl renk, yerine gelen */
    private static final int[][] TEMA = {
            {0xFF0C131D, 0xFF0B0908, 0xFF111B29, 0xFF14100E, 0xFF070B11, 0xFF070605, 0xFF1B2531, 0xFF0D0B0A, 0xFF47586B, 0xFF1A1513, 0xFF5E7084, 0xFF241C19, 0xFF26323F, 0xFF2E2320, 0xFF10161E, 0xFF0E0C0B, 0xFF0B0E13, 0xFF0C0A09, 0xFF3A1013, 0xFF3A130A, 0xFF6C7F94, 0xFFB4513A, 0xFF33424F, 0xFF5A2A1E, 0xFF566779, 0xFF8A4030, 0xFF141C26, 0xFF17110F, 0xFF0E141C, 0xFF110D0B, 0xFF0B1016, 0xFF0C0908, 0xFF4A5B6E, 0xFF2C211D, 0xFF35434F, 0xFF201815, 0xFF222D39, 0xFF15100E, 0xFF2F8A57, 0xFF7A2E1C, 0xFF1D633C, 0xFF5A2214, 0xFF124228, 0xFF3A160D, 0xFF0D141C, 0xFF2A1712, 0xFF39C0FF, 0xFFFF5A2E, 0xFFE9F0F7, 0xFFFF9A7A, 0xFFFFFFFD, 0xFFFFB59C, 0xFF2A3542, 0xFFFF6A45, 0xFF7D2024, 0xFFFF6A45, 0xFF0E1722, 0xFF14100E, 0xFFA9B8C8, 0xFFD8A898, 0xFF48B4FF, 0xFFFF8A5C, 0xFF1F6BFF, 0xFFD8431F, 0xFF2A3746, 0xFF4A2A20, 0xFF9FB0C2, 0xFFD8A898, 0xFF93A5B8, 0xFFD8A898, 0xFF3DDC84, 0xFFFFB59C, 0xFF5B7088, 0xFF6A3A2A, 0xFF3AA468, 0xFFA8452C},
            {0xFF0C131D, 0xFFE9EEF3, 0xFF111B29, 0xFFDDE4EB, 0xFF070B11, 0xFFCFD8E1, 0xFF1B2531, 0xFFC3CDD7, 0xFF47586B, 0xFFF2F6F9, 0xFF5E7084, 0xFFFFFFFF, 0xFF26323F, 0xFFC2CDD7, 0xFF10161E, 0xFFFFFFFF, 0xFF0B0E13, 0xFFFAFCFD, 0xFF3A1013, 0xFFDCE4EB, 0xFF6C7F94, 0xFFFFFFFF, 0xFF33424F, 0xFFB9C5D0, 0xFF566779, 0xFFA3B1BE, 0xFF141C26, 0xFFFFFFFF, 0xFF0E141C, 0xFFF6F9FB, 0xFF0B1016, 0xFFECF1F5, 0xFF4A5B6E, 0xFFFFFFFF, 0xFF35434F, 0xFFF3F6F9, 0xFF222D39, 0xFFE1E8EE, 0xFF2F8A57, 0xFFBFEBD0, 0xFF1D633C, 0xFFA5DFBB, 0xFF124228, 0xFF8BD2A6, 0xFF0D141C, 0xFFC4CED8, 0xFF39C0FF, 0xFF1573E6, 0xFFE9F0F7, 0xFF3A4957, 0xFFFF8078, 0xFFD02A20, 0xFFFF9D97, 0xFFD02A20, 0xFFFFFFFD, 0xFF14202C, 0xFFFFFFFE, 0xFF14202C, 0xFF2A3542, 0xFFB4C0CC, 0xFF7D2024, 0xFF8FA0B0, 0xFF0E1722, 0xFFF6F9FB, 0xFFA9B8C8, 0xFF55677A, 0xFF2A3746, 0xFFC2CDD7, 0xFF9FB0C2, 0xFF55677A, 0xFF93A5B8, 0xFF55677A, 0xFFC3D0DD, 0xFF33424F, 0xFFD5DFE9, 0xFF24323F, 0xFFB9C7D6, 0xFF44566A, 0xCC070B11, 0xDDFFFFFF, 0xFF3DDC84, 0xFF0B7A3E, 0xFFFF5A4E, 0xFFE0352B, 0xFFFFB84D, 0xFFE08A00, 0xFF4CD964, 0xFF1FA845, 0xFF5CC4FF, 0xFF1573E6, 0xFFFFD05A, 0xFFE59A10, 0xFFF0A020, 0xFFC97C00, 0xFF5B7088, 0xFFC8D3DD, 0xFF3AA468, 0xFF7CC79A},
            {0xFF0C131D, 0xFF000000, 0xFF111B29, 0xFF000000, 0xFF070B11, 0xFF000000, 0xFF1B2531, 0xFF000000, 0xFF47586B, 0xFF000000, 0xFF5E7084, 0xFF000000, 0xFF26323F, 0xFF262C33, 0xFF10161E, 0xFF000000, 0xFF0B0E13, 0xFF000000, 0xFF3A1013, 0xFF000000, 0xFF6C7F94, 0xFF2A2E33, 0xFF33424F, 0xFF1C1F23, 0xFF566779, 0xFF1C1F23, 0xFF141C26, 0xFF0A0B0D, 0xFF0E141C, 0xFF0A0B0D, 0xFF0B1016, 0xFF000000, 0xFF4A5B6E, 0xFF16181B, 0xFF35434F, 0xFF16181B, 0xFF222D39, 0xFF16181B, 0xFF2F8A57, 0xFF12381F, 0xFF1D633C, 0xFF12381F, 0xFF124228, 0xFF12381F, 0xFF0D141C, 0xFF22262B, 0xFF39C0FF, 0xFFFFFFFF, 0xFFE9F0F7, 0xFF7C858F, 0xFFFFFFFD, 0xFF9AA3AD, 0xFF2A3542, 0xFF000000, 0xFF7D2024, 0xFF000000, 0xFF0E1722, 0xFF000000, 0xFF5B7088, 0xFF2E343B, 0xFF3AA468, 0xFF1E5C34},
            {0xFF0C131D, 0xFF0A0720, 0xFF111B29, 0xFF140A33, 0xFF070B11, 0xFF06041A, 0xFF1B2531, 0xFF0B0826, 0xFF47586B, 0xFF1A1150, 0xFF5E7084, 0xFF2B1A78, 0xFF26323F, 0xFF241A58, 0xFF10161E, 0xFF0C0828, 0xFF0B0E13, 0xFF0A0722, 0xFF3A1013, 0xFF3A0F6B, 0xFF6C7F94, 0xFF19C8F0, 0xFF33424F, 0xFF6B3BE0, 0xFF566779, 0xFFE23BE0, 0xFF141C26, 0xFF130C36, 0xFF0E141C, 0xFF0F092C, 0xFF0B1016, 0xFF0B0722, 0xFF4A5B6E, 0xFF241762, 0xFF35434F, 0xFF1A104A, 0xFF222D39, 0xFF120B36, 0xFF2F8A57, 0xFF0E6E6A, 0xFF1D633C, 0xFF0A4F55, 0xFF124228, 0xFF083A44, 0xFF0D141C, 0xFF1B1246, 0xFF39C0FF, 0xFF19E3FF, 0xFFE9F0F7, 0xFF8FE9FF, 0xFF2A3542, 0xFF6B3BE0, 0xFF7D2024, 0xFFE23BE0, 0xFF0E1722, 0xFF120B34, 0xFF48B4FF, 0xFF19E3FF, 0xFF1F6BFF, 0xFF7A2BE8, 0xFF2A3746, 0xFF3A2A80, 0xFFA9B8C8, 0xFFB9B0E8, 0xFF5B7088, 0xFF4A30A8, 0xFF3AA468, 0xFF18908A}};
    private static final java.util.Locale TR = new java.util.Locale("tr", "TR");
    private final EkranCizici e;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF t = new RectF(), orta = new RectF();
    private final RectF[] dugme = new RectF[DUGMELER.length];
    private final Path yol = new Path();
    private final LinearGradient[] halkaRenk = new LinearGradient[2];
    private LinearGradient okRenk;
    private Bitmap zemin;
    private float u = 1, W, H, sol, sag, cy, mx, seritY, dugmeY;

    KadranCizici(EkranCizici e) {
        this.e = e;
        for (int i = 0; i < dugme.length; i++) dugme[i] = new RectF();
        halkaKur();
    }

    private void halkaKur() {
        for (int i = 0; i < 2; i++) halkaRenk[i] = new LinearGradient(0, -56, 0, 56, r(YAKIT_RENK[i][0]), r(YAKIT_RENK[i][1]), Shader.TileMode.CLAMP);
    }

    /** Renk teması: 0 mavi-gri (asıl), 1 Fiorino, 2 gündüz, 3 sade siyah, 4 neon */
    int tema;
    static final String[] TEMA_AD = {"Fiorino renkleri", "Gündüz (beyaz)", "Sade siyah", "Neon"};
    void temaKoy(int n) { if (n == tema) return; tema = n; halkaKur(); birak(); }
    /** Asıl rengin temadaki karşılığı */
    private int r(int renk) {
        if (tema > 0) { int[] t = TEMA[tema - 1]; for (int i = 0; i < t.length; i += 2) if (t[i] == renk) return t[i + 1]; }
        return renk;
    }
    private int[] rd(int[] d) { if (tema == 0) return d; int[] y = new int[d.length]; for (int i = 0; i < y.length; i++) y[i] = r(d[i]); return y; }

    /** w ve h gerçek piksel; içeride her şey u ile büyütülür */
    void boyut(float w, float h) {
        u = Math.min(h / 600f, w / 1024f);
        float yw = w / u, yh = h / u;
        if (yw == W && yh == H && zemin != null && zemin.getWidth() == (int) w) return;
        W = yw; H = yh;
        float ek = (H - 600) / 2;
        cy = 232 + ek; mx = W / 2; sol = 170 + Math.min(60, (W - 1024) / 6); sag = W - sol;
        seritY = H - 176; dugmeY = H - 104;
        orta.set(sol + 178, 62 + ek, sag - 178, 232 + ek);
        float g = 7, en = (W - 28 - 9 * g) / 10;
        for (int i = 0; i < dugme.length; i++) dugme[i].set(14 + i * (en + g), dugmeY, 14 + i * (en + g) + en, dugmeY + 90);
        okRenk = new LinearGradient(0, -70, 0, 70, r(0xFF48B4FF), r(0xFF1F6BFF), Shader.TileMode.CLAMP);
        zemin = null;
        for (RectF r : e.alan) r.setEmpty();
        for (int i = 0; i < DUGMELER.length; i++) alan(DUGMELER[i], dugme[i].left, dugme[i].top, dugme[i].right, dugme[i].bottom);
        float bol = 14 + (W - 28) * SERIT_YER[4];
        alan(EkranCizici.YOLCULUK, 14, seritY, bol, seritY + 60);
        alan(EkranCizici.YAKIT, bol, seritY, W - 14, seritY + 60);
        alan(EkranCizici.OBD, sag - R, cy - R, sag + R, cy + R);
        halka.set(orta.left * u, (orta.bottom + 6) * u, orta.right * u, (seritY - 4) * u);
    }
    private final RectF halka = new RectF();
    private void alan(int i, float a, float b, float c, float d) { e.alan[i].set(a * u, b * u, c * u, d * u); }

    /** Eski görünüme dönülünce resim bellekte durmasın, alanlar yeniden kurulsun */
    void birak() { zemin = null; W = 0; }
    boolean bos() { return W == 0; }

    int bul(float x, float y) {
        if (e.alan[EkranCizici.HEDEF].contains(x, y)) return EkranCizici.HEDEF;
        if (halka.contains(x, y)) return EkranCizici.YAKIT;
        if (orta.contains(x / u, y / u)) {
            if (e.donus != null && (!e.okGizli || e.harita == null)) return EkranCizici.GECIS;      // ok -> harita -> büyük harita
            if (e.harita != null) return EkranCizici.BUYUT;
        }
        for (int i = 0; i < EkranCizici.HEDEF; i++) if (e.alan[i].contains(x, y)) return i;
        return e.obd != null && e.alan[EkranCizici.OBD].contains(x, y) ? EkranCizici.OBD : -1;
    }

    // ---- değişmeyen parçalar ----
    private Bitmap zeminCiz(int w, int h) {
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.scale(u, u);
        dolgu(new LinearGradient(0, 0, 0, H, new int[]{r(0xFF0C131D), r(0xFF111B29), r(0xFF070B11)}, new float[]{0, .6f, 1}, Shader.TileMode.CLAMP));
        t.set(0, 0, W + 1, H + 1); c.drawRect(t, p);
        kadranYuz(c, sag, 7, 1, 5, 6, 19);
        kadranYuz(c, sol, 200, 20, 4, 200, 15);
        cerceve(c, 14, seritY, W - 14, seritY + 60, 14, rd(SERIT));
        for (int i = 0; i < dugme.length; i++) cerceve(c, dugme[i].left, dugme[i].top, dugme[i].right, dugme[i].bottom, 16, i == 0 ? rd(YESIL_DUGME) : rd(DUGME));
        String[] a = {"", "Bugün", "Bu ay", "Gösterge", "LPG tüketimi"};
        for (int i = 0; i < 5; i++) {
            float x = 14 + (W - 28) * SERIT_YER[i], en = (W - 28) * (SERIT_YER[i + 1] - SERIT_YER[i]);
            yazi(c, a[i], x + en / 2, seritY + 23, 14, r(SOLUK), false, en - 10);
            if (i > 0) { p.setColor(r(0xFF2A3746)); t.set(x, seritY + 12, x + 1.5f, seritY + 48); c.drawRect(t, p); }
        }
        return b;
    }

    /** Kadran renginde kutu: ince metal çerçeve, içi yukarıdan aşağı koyulaşır */
    private void cerceve(Canvas c, float a, float b, float d, float f, float r, int[] ic) {
        float k = 1.5f;
        float[] yer = {0, .55f, 1};
        dolgu(new LinearGradient(0, b, 0, f, rd(METAL), yer, Shader.TileMode.CLAMP));
        t.set(a, b, d, f); c.drawRoundRect(t, r, r, p);
        dolgu(new LinearGradient(0, b + k, 0, f - k, ic, new float[]{0, .7f, 1}, Shader.TileMode.CLAMP));
        t.set(a + k, b + k, d - k, f - k); c.drawRoundRect(t, r - k, r - k, p);
        p.setShader(null);
    }

    /** ara: iki sayı arasındaki çizgi sayısı */
    private void kadranYuz(Canvas c, float cx, int son, int adim, int ara, int kirmizi, float boy) {
        p.setStyle(Paint.Style.FILL); p.setColor(r(0xFF0B1016));
        c.drawCircle(cx, cy, R, p);
        dolgu(new RadialGradient(cx, cy, R, new int[]{r(0xFF1B2531), r(0xFF1B2531), r(0xFF47586B), r(0xFF5E7084), r(0xFF26323F)}, new float[]{0, .62f, .753f, .924f, 1}, Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, R * .985f, p);
        p.setShader(null);
        yay(c, cx, 0, 1, r(0xFF0D141C));
        if (kirmizi < son) yay(c, cx, (float) kirmizi / son, 1, r(0xFFC8342B));
        for (int i = 0; i <= son / adim * ara; i++) {
            boolean ana = i % ara == 0;
            float v = (float) i * adim / ara;
            double a = Math.toRadians(BAS + ACI * v / son);
            float co = (float) Math.cos(a), si = (float) Math.sin(a), d1 = R * .925f, d2 = R * (ana ? .85f : .89f);
            boolean k = v >= kirmizi;
            p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.BUTT); p.setStrokeWidth(ana ? 2.4f : 1.2f); p.setColor(k ? r(0xFFFF8078) : r(0xFFE9F0F7));
            c.drawLine(cx + co * d1, cy + si * d1, cx + co * d2, cy + si * d2, p);
            if (ana) yazi(c, "" + Math.round(v), cx + co * R * .745f, cy + si * R * .745f + boy * .35f, boy, k ? r(0xFFFF9D97) : r(0xFFFFFFFD), true, 0);
        }
        dolgu(new RadialGradient(cx, cy, IC, new int[]{r(0xFF10161E), r(0xFF0B0E13), r(0xFF3A1013)}, new float[]{0, .72f, 1}, Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, IC, p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2);
        t.set(cx - IC, cy - IC, cx + IC, cy + IC);
        p.setColor(r(0xFF2A3542)); c.drawArc(t, 0, 360, false, p);
        p.setColor(r(0xFF7D2024)); c.drawArc(t, 11, 158, false, p);
        yazi(c, cx > mx ? "x1000 devir/dk" : "km/sa", cx, cy - IC * .5f, 14, r(0xFF9FB0C2), false, 0);
    }

    private void yay(Canvas c, float cx, float a, float b, int renk) {
        float r = R * .955f;
        t.set(cx - r, cy - r, cx + r, cy + r);
        p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.BUTT); p.setStrokeWidth(R * .05f); p.setColor(renk);
        c.drawArc(t, BAS + ACI * a, ACI * (b - a), false, p);
    }

    // ---- her karede ----
    void ciz(Canvas c, int gw, int gh) {
        if (zemin == null) zemin = zeminCiz(gw, gh);
        t.set(0, 0, gw, gh);
        p.setStyle(Paint.Style.FILL); p.setColor(r(0xFFFFFFFF));
        c.drawBitmap(zemin, null, t, p);
        c.save();
        c.scale(u, u);
        p.setTypeface(e.kalin); p.setTextSize(30);
        float s1 = p.measureText(e.saat);
        p.setTextSize(17);
        float bas = mx - (s1 + 16 + p.measureText(e.tarih)) / 2;
        solYazi(c, e.saat, bas, orta.top - 20, 30, r(0xFFFFFFFE), true, 0);
        solYazi(c, e.tarih, bas + s1 + 16, orta.top - 21, 17, r(SOLUK), false, 0);
        ortaCiz(c);
        hizCiz(c, sol);
        // devir
        boolean obd = e.obd != null;
        if (obd) ibre(c, sag, Math.min(1, e.devir / 7000f), e.obdRenk[0] == EkranCizici.KIRMIZI);
        yazi(c, obd ? String.format(TR, "%.1f", e.devir / 1000) : "--", sag, cy + 15, 54, obd ? (e.obdRenk[0] == EkranCizici.YAZI ? r(0xFFFFFFFE) : e.obdRenk[0]) : r(SOLUK), true, IC * 1.7f);
        if (obd) {
            yazi(c, "Su " + e.obd[1], sag, cy + 43, 17, e.obdRenk[1] == EkranCizici.YAZI ? r(0xFFC3D0DD) : e.obdRenk[1], false, 0);
            yazi(c, "Akü " + e.obd[2], sag, cy + 64, 15, e.obdRenk[2] == EkranCizici.YAZI ? r(0xFF93A5B8) : e.obdRenk[2], false, 0);
            if (e.ariza) yazi(c, "! Arıza", sag, cy + 85, 16, EkranCizici.KIRMIZI, true, 0);
        } else yazi(c, "OBD bağlı değil", sag, cy + 43, 15, r(0xFF93A5B8), false, 0);
        // yakıt halkaları
        float ry = orta.bottom + 68, ra = Math.min(100, orta.width() / 4);
        halkaCiz(c, 0, mx - ra, ry, e.lpg, e.lpgAz);
        halkaCiz(c, 1, mx + ra, ry, e.benzin, e.benzinAz);
        // km şeridi
        yazi(c, e.yolAd(false), 14 + (W - 28) * SERIT_YER[1] / 2, seritY + 23, 15, r(SOLUK), false, (W - 28) * SERIT_YER[1] - 12);
        String[] d = {e.yolYazi(), e.gunYazi(), e.ayYazi(), e.toplam + " km", e.tuketim[0].isEmpty() ? "–" : e.tuketim[0]};
        for (int i = 0; i < 5; i++) {
            float x = 14 + (W - 28) * SERIT_YER[i], en = (W - 28) * (SERIT_YER[i + 1] - SERIT_YER[i]);
            if (i < 4 || e.tlKm[0].isEmpty()) { ikili(c, d[i], x + en / 2, seritY + 48, 20, r(0xFFFFFFFE), Tasarim.ters(r(0xFFFFFFFE)) == -1 ? 0xFF15803D : EkranCizici.PARA, en - 12); continue; }
            yazi(c, d[i], x + en * .27f, seritY + 48, 20, r(0xFFFFFFFE), true, en * .46f);      // LPG: tüketim ve km başına TL yan yana
            yazi(c, e.tlKm[0], x + en * .74f, seritY + 48, 20, r(YAKIT_RENK[0][0]), true, en * .46f);
        }
        dugmeCiz(c);
        c.restore();
    }

    private void hizCiz(Canvas c, float sol) {
        boolean asti = e.sinir > 0 && e.hiz > e.sinir;
        if (e.gps) ibre(c, sol, Math.max(0, Math.min(1, e.hiz / 200f)), asti);
        yazi(c, e.gps ? "" + Math.round(e.hiz) : "--", sol, cy + 22, 70, asti ? EkranCizici.KIRMIZI : r(0xFFFFFFFE), true, IC * 1.7f);
        if (W == 0 && e.gps && e.obd != null) {                 // CarPlay paneli: su sıcaklığı ve akü kadranın içinde
            for (int i = 1; i < 3; i++) {
                float x = sol + (i == 1 ? -37 : 37);
                yazi(c, e.obd[i], x, cy + 55, 23, e.obdRenk[i], true, 68);
                yazi(c, i == 1 ? "su" : "akü", x * .9f, cy + 73, 15, r(SOLUK), false, 0);
            }
        } else yazi(c, !e.gps ? "konum yok" : e.hizAd.contains("araçtan") ? "araçtan" : e.gpsAd, sol, cy + 50, 14, r(0xFF93A5B8), false, 0);
    }

    /** Yalnız hız kadranı, ortası (0, 0); yuz: değişmeyen kısmı */
    void tekHiz(Canvas c, boolean yuz) {
        cy = 0; mx = 1;
        if (yuz) kadranYuz(c, 0, 200, 20, 4, 200, 15); else hizCiz(c, 0);
    }

    private void ibre(Canvas c, float cx, float o, boolean kirmizi) {
        if (o > .002f) yay(c, cx, 0, o, kirmizi ? EkranCizici.KIRMIZI : r(CIZGI));
        double a = Math.toRadians(BAS + ACI * o);
        float co = (float) Math.cos(a), si = (float) Math.sin(a);
        p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(4.5f); p.setColor(r(0xFFFF4438));
        c.drawLine(cx + co * IC * 1.04f, cy + si * IC * 1.04f, cx + co * R * .9f, cy + si * R * .9f, p);
    }

    /** k: {"~220 km", "%84", "27 L", alt yazı}; bilinmiyorsa son alımdan beri gidilen km */
    void halkaCiz(Canvas c, int i, float cx, float y, String[] k, boolean az) {
        float r = 56, bas = 135, aci = 270;
        String ad = i == 0 ? "LPG" : "Benzin";
        t.set(-r, -r, r, r);
        c.save();
        c.translate(cx, y);
        p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(12); p.setColor(r(0xFF26323F));
        c.drawArc(t, bas, aci, false, p);
        if (k != null) {
            float o = yuzde(k[1]) / 100f;
            if (o > .01f) {
                if (az) p.setColor(EkranCizici.KIRMIZI); else { p.setColor(r(0xFFFFFFFF)); p.setShader(halkaRenk[i]); }
                c.drawArc(t, bas, aci * o, false, p);
                p.setShader(null);
            }
            boolean km = k[0].endsWith(" km");
            yazi(c, km ? k[0].replace("~", "").replace(" km", "") : k[0], 0, 8, km ? 36 : 20, az ? EkranCizici.KIRMIZI : r(0xFFFFFFFE), true, 84);
            if (km) yazi(c, k[3].startsWith("Son ölçüm") ? "son ölçüm" : "kalan km", 0, 25, 13, r(SOLUK), false, 0);
            yazi(c, ad + "  " + k[1] + " · " + k[2], 0, 78, 15, r(0xFFFFFFFE), true, 142);
        } else {
            boolean km = e.yakitKm[i] != null;
            yazi(c, km ? e.yakitKm[i] : "–", 0, 8, 32, r(0xFFFFFFFE), true, 84);
            yazi(c, km ? "km önce alındı" : "Yakıt ekle", 0, 25, 13, r(SOLUK), false, 88);
            yazi(c, ad, 0, 78, 15, r(0xFFFFFFFE), true, 0);
        }
        if (!e.alim[i].isEmpty()) yazi(c, e.giden(i), 0, 97, 16, r(0xFFFFFFFE), true, 154);
        // LPG'ninki ana ekranda şeritte yazar; W yalnız CarPlay panelinde 0'dır, orada halkanın altında kalır
        if (!e.tlKm[i].isEmpty() && (i > 0 || W == 0)) yazi(c, e.tlKm[i], 0, e.alim[i].isEmpty() ? 98 : 114, 16, r(YAKIT_RENK[i][0]), true, 142);
        pompa(c, -9, 52, .95f, az && k != null ? EkranCizici.KIRMIZI : r(YAKIT_RENK[i][0]));
        c.restore();
    }

    static int yuzde(String s) {
        try { return Math.max(0, Math.min(100, Integer.parseInt(s.replace("%", "").trim()))); } catch (NumberFormatException x) { return 0; }
    }

    void pompa(Canvas c, float x, float y, float k, int renk) {
        c.save();
        c.translate(x, y);
        c.scale(k, k);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2); p.setStrokeCap(Paint.Cap.ROUND); p.setColor(renk);
        t.set(0, -15, 12, 3); c.drawRoundRect(t, 2, 2, p);
        t.set(3, -12, 9, -7); c.drawRect(t, p);
        c.drawLine(-2, 4, 14, 4, p);
        yol.reset();
        yol.moveTo(12, -6); yol.cubicTo(15.5f, -6, 16.7f, -4, 16.5f, -1); yol.cubicTo(17.5f, 2, 19, 2, 20, -1);
        yol.lineTo(20, -9); yol.lineTo(16, -13);
        c.drawPath(yol, p);
        c.restore();
    }

    // ---- orta: harita ya da dönüş oku ----
    private void ortaCiz(Canvas c) {
        boolean ok = e.donus != null && !e.okGizli;
        t.set(orta.left, orta.top, orta.right, orta.bottom);
        if (!ok && e.harita != null) {
            c.save();
            c.scale(1 / u, 1 / u);                              // harita kendi ölçeğini kullanır
            gercek.set(orta.left * u, orta.top * u, orta.right * u, orta.bottom * u);
            e.harita.ciz(c, gercek, u, e.simdi);
            c.restore();
        } else {
            p.setStyle(Paint.Style.FILL); p.setColor(r(0xFF0E1722));
            c.drawRoundRect(t, 16, 16, p);
            if (ok) okCiz(c);
            else yazi(c, "Canlı harita kapalı", mx, orta.centerY() - 10, 17, r(SOLUK), false, orta.width() - 20);
        }
        // GPS
        String s = e.gps ? e.gpsAd : "GPS yok";
        p.setTypeface(e.ince); p.setTextSize(14);
        float w = p.measureText(s) + 34, x = orta.right - 10 - w;
        kutu(c, x, orta.top + 10, x + w, orta.top + 36, 13, r(0xCC070B11));
        p.setColor(e.gps ? r(EkranCizici.YESIL) : EkranCizici.KIRMIZI);
        c.drawCircle(x + 14, orta.top + 23, 4, p);
        solYazi(c, s, x + 23, orta.top + 28, 14, e.gps ? r(EkranCizici.YESIL) : EkranCizici.KIRMIZI, false, 0);
        // nereye
        float boy = e.hedef.length() > 10 ? 16 : 17, enc = ok ? orta.width() - 24 : orta.width() - 140;
        p.setTypeface(e.kalin); p.setTextSize(boy);
        float n = Math.min(enc, p.measureText(e.hedef) + 50), sx = orta.left + 12, sy = orta.bottom - 48;
        alan(EkranCizici.HEDEF, sx, sy - 4, sx + n, sy + 42);
        kutu(c, sx, sy, sx + n, sy + 38, 19, e.basili == EkranCizici.HEDEF ? r(0xFF3C82FF) : r(0xFF1F6BFF));
        e.sekil(c, EkranCizici.HARITA, sx + 21, sy + 19, 9, r(0xFFFFFFFF));
        solYazi(c, e.hedef, sx + 36, sy + 25, boy, r(0xFFFFFFFF), true, n - 48);
    }
    private final RectF gercek = new RectF();

    private void okCiz(Canvas c) {
        Rota.Donus d = e.donus;
        float ox = orta.left + 76, oy = orta.top + 63;
        c.save();
        c.translate(ox, oy);
        c.scale(.84f, .84f);
        p.setStyle(Paint.Style.FILL); p.setColor(r(0xFFFFFFFF)); p.setShader(okRenk);
        ok(c, d.tur, d.cikis);
        p.setShader(null);
        c.restore();
        float x = orta.left + 148, en = orta.right - x - 12;
        solYazi(c, e.donusYol, x, orta.top + 68, 36, r(0xFFFFFFFE), true, en);
        solYazi(c, d.yazi(), x, orta.top + 92, 18, r(0xFFFFFFFE), true, en);
        if (!d.ad.isEmpty()) solYazi(c, kisalt(d.ad, 16, en), x, orta.top + 113, 16, r(0xFFB9C7D6), false, 0);
    }

    private String kisalt(String s, float boy, float en) {
        p.setTypeface(e.ince); p.setTextSize(boy);
        if (p.measureText(s) <= en) return s;
        int n = s.length();
        while (n > 1 && p.measureText(s.substring(0, n).trim() + "…") > en) n--;
        return s.substring(0, n).trim() + "…";
    }

    /** Dönüş oku istenen renkte, (0, 0) çevresinde */
    void okRenkli(Canvas c, int tur, int cikis, int renk) {
        p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(renk);
        ok(c, tur, cikis);
    }

    /** tur: 0 düz, ±1 hafif, ±2 tam, ±3 keskin (artı sağ), 4 geri, 5 dönel kavşak, 6 varış */
    private void ok(Canvas c, int tur, int cikis) {
        float k = 20;
        p.setStrokeWidth(k); p.setStrokeCap(Paint.Cap.BUTT);
        yol.reset();
        if (tur == 6) {                                         // varış: iğne
            c.drawCircle(0, -14, 34, p);
            yol.moveTo(-29, 4); yol.lineTo(29, 4); yol.lineTo(0, 56); yol.close();
            c.drawPath(yol, p);
            p.setShader(null); p.setColor(r(0xFF0E1722)); c.drawCircle(0, -14, 14, p);
            return;
        }
        if (tur == 5) {                                         // dönel kavşak: çember ve çıkış numarası
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(13);
            t.set(-34, -46, 34, 22);
            c.drawArc(t, 90, -230, false, p);
            c.drawLine(0, 16, 0, 60, p);
            double a = Math.toRadians(-140);
            uc(c, 34 * (float) Math.cos(a), -12 + 34 * (float) Math.sin(a), -140 - 90, 21);
            p.setShader(null);
            if (cikis > 0) yazi(c, "" + cikis, 0, 0, 34, r(0xFFFFFFFF), true, 0);
            return;
        }
        if (tur < 0) c.scale(-1, 1);
        int b = Math.abs(tur);
        p.setStyle(Paint.Style.STROKE);
        if (b == 4) {
            yol.moveTo(24, 58); yol.lineTo(24, -18); yol.cubicTo(24, -50, -24, -50, -24, -18); yol.lineTo(-24, 10);
            c.drawPath(yol, p);
            uc(c, -24, 8, 90, 32);
        } else if (b == 0) {
            yol.moveTo(0, 58); yol.lineTo(0, -20);
            c.drawPath(yol, p);
            uc(c, 0, -18, -90, 34);
        } else if (b == 1) {
            yol.moveTo(-16, 58); yol.lineTo(-16, 18); yol.cubicTo(-16, 2, -12, -4, -4, -12); yol.lineTo(12, -28);
            c.drawPath(yol, p);
            uc(c, 11, -27, -45, 34);
        } else if (b == 2) {
            yol.moveTo(-26, 58); yol.lineTo(-26, -2); yol.cubicTo(-26, -16, -18, -24, -4, -24); yol.lineTo(14, -24);
            c.drawPath(yol, p);
            uc(c, 12, -24, 0, 34);
        } else {
            yol.moveTo(-26, 58); yol.lineTo(-26, -20); yol.cubicTo(-26, -40, -12, -42, -2, -30); yol.lineTo(16, -8);
            c.drawPath(yol, p);
            uc(c, 14, -10, 50, 32);
        }
    }

    /** Ok ucu: (x, y) dibinin ortası, aci gittiği yön (derece, 0 sağ, 90 aşağı) */
    private void uc(Canvas c, float x, float y, float aci, float b) {
        double a = Math.toRadians(aci);
        float co = (float) Math.cos(a), si = (float) Math.sin(a);
        yol.reset();
        yol.moveTo(x - si * b * .95f, y + co * b * .95f);
        yol.lineTo(x + co * b * 1.15f, y + si * b * 1.15f);
        yol.lineTo(x + si * b * .95f, y - co * b * .95f);
        yol.close();
        p.setStyle(Paint.Style.FILL);
        c.drawPath(yol, p);
    }

    // ---- düğmeler ----
    private void dugmeCiz(Canvas c) {
        int[] renk = {r(EkranCizici.YESIL), r(0xFFFF5A4E), r(0xFFFFB84D), r(0xFF4CD964), r(0xFFFF5FA2), r(0xFFFFFFFE), r(0xFFFFFFFE), r(0xFFFFFFFE), r(0xFFFFFFFE), r(0xFFFFFFFE)};
        for (int i = 0; i < DUGMELER.length; i++) {
            RectF r = dugme[i];
            int n = DUGMELER[i];
            if (e.basili == n) kutu(c, r.left, r.top, r.right, r.bottom, 16, i == 0 ? r(0xFF3AA468) : r(DUGME2));
            float x = r.centerX(), y = r.top + 34;
            if (n >= EkranCizici.GERI && n <= EkranCizici.ILERI) { e.sekil(c, n, x, r.centerY(), 15, r(0xFFFFFFFE)); continue; }
            String ad = DUGME_AD[i];
            if (ad == null) {
                int q = n - EkranCizici.KUTU;
                ad = e.ad[q] == null ? "Ekle" : e.ad[q];
                if (e.simge[q] != null) {
                    t.set(x - 20, y - 20, x + 20, y + 20);
                    p.setColor(r(0xFFFFFFFF)); p.setFilterBitmap(true);
                    c.drawBitmap(e.simge[q], null, t, p);
                } else {
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4); p.setStrokeCap(Paint.Cap.ROUND); p.setColor(r(SOLUK));
                    c.drawLine(x - 12, y, x + 12, y, p); c.drawLine(x, y - 12, x, y + 12, p);
                }
            } else e.sekil(c, n, x, y, n == EkranCizici.HARITA ? 17 : 16, renk[i]);
            yazi(c, ad, x, r.top + 75, 15, r(0xFFD5DFE9), false, r.width() - 8);
        }
    }

    // ---- yardımcılar ----
    private void dolgu(Shader s) { p.setStyle(Paint.Style.FILL); p.setColor(r(0xFFFFFFFF)); p.setShader(s); }
    void kutu(Canvas c, float a, float b, float d, float f, float r, int renk) {
        p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(renk);
        t.set(a, b, d, f);
        c.drawRoundRect(t, r, r, p);
    }
    void yazi(Canvas c, String s, float x, float y, float boy, int renk, boolean k, float en) { yaz(c, s, x, y, boy, renk, k, en, Paint.Align.CENTER); }
    void solYazi(Canvas c, String s, float x, float y, float boy, int renk, boolean k, float en) { yaz(c, s, x, y, boy, renk, k, en, Paint.Align.LEFT); }
    /** "5,4 km · 28,5 ₺": tutar ayrı renkte, ortalı */
    void ikili(Canvas c, String s, float x, float y, float boy, int renk, int renkT, float en) {
        int n = s.indexOf(" · ");
        if (n < 0) { yazi(c, s, x, y, boy, renk, true, en); return; }
        p.setTypeface(e.kalin); p.setTextSize(boy);
        float w = p.measureText(s) + boy * .2f;
        if (w > en) { boy *= en / w; w = en; p.setTextSize(boy); }
        solYazi(c, s.substring(0, n + 2), x - w / 2, y, boy, renk, true, 0);
        yaz(c, s.substring(n + 3), x + w / 2, y, boy, renkT, true, 0, Paint.Align.RIGHT);
    }
    private void yaz(Canvas c, String s, float x, float y, float boy, int renk, boolean k, float en, Paint.Align a) {
        p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(renk); p.setTypeface(k ? e.kalin : e.ince); p.setTextAlign(a); p.setTextSize(boy);
        float w = p.measureText(s);
        if (en > 0 && w > en) p.setTextSize(boy * en / w);
        c.drawText(s, x, y, p);
    }
}
