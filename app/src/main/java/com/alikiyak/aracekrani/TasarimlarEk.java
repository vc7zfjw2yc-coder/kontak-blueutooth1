package com.alikiyak.aracekrani;

import android.graphics.Paint;
import android.graphics.Shader;

/** 31-43 arası hazır ekranlar ve bütün tasarımların kısa yolları */
abstract class TasarimlarEk extends Tasarim {
    static final String[] EK_ADLAR = {"Cam kartlar", "Beyaz, yolda araban", "Siyah, büyük harita", "Siyah, araban ortada",
            "Açık gri, araban önde", "En sade", "Füme, yolda araban", "Vitrin", "Gece stüdyosu", "Araç durumu", "Halkanın içinde araban", "Haritada araban", "Gün batımı",
            "Düzenli yan menü", "Düzenli, büyük harita"};

    TasarimlarEk(EkranCizici e, KadranCizici kd) { super(e, kd); }

    // her karede değişen yazı ve çubuk
    void hiz(double a, double b, double z, double en, int r) { boolean i = dyn; dyn = true; sig(hs, a, b, z, en, hr(r), O); dyn = i; }
    void bir(double a, double b, double z, int r) { boolean i = dyn; dyn = true; ti(hb, a, b, z, r); dyn = i; }
    void dy(String s, double a, double b, double z, int r, int h) { boolean i = dyn; dyn = true; tx(s, a, b, z, r, h); dyn = i; }
    void dyi(String s, double a, double b, double z, int r, int h) { boolean i = dyn; dyn = true; ti(s, a, b, z, r, h); dyn = i; }
    void cub(double a, double b, double w, double h, double o, int r, int iz) { rr(a, b, w, h, h / 2, iz); boolean i = dyn; dyn = true; if (o > .005) rr(a, b, Math.max(h, w * Math.min(1, o)), h, h / 2, r); dyn = i; }
    int dr(int r) { return e.obd != null && e.obdRenk[0] == EkranCizici.KIRMIZI ? red : r; }

    void ek(int n) {
        switch (n) {
            case 31: t31(); break; case 32: t32(); break; case 33: t33(); break; case 34: t34(); break;
            case 35: t35(); break; case 36: t36(); break; case 37: t37(); break; case 38: t38(); break;
            case 39: t39(); break; case 40: t40(); break; case 41: t41(); break; case 42: t42(); break; case 43: t43(); break; case 44: t44(); break; default: t45();
        }
    }
    static final int ADET = 45;
    /** Ekranın kullandığı araç fotoğrafı (EkranCizici.araba sırası), yoksa -1 */
    static int arabaNo(int n) { return n == 32 || n == 34 || n == 37 || n == 42 ? 0 : n == 35 || n == 40 ? 1 : n == 41 ? 2 : n == 43 ? 3 : n == 38 ? 4 : n == 39 ? 5 : -1; }
    /** Yolu akan ekranlar */
    static boolean yollu(int n) { return n == 32 || n == 34 || n == 37; }
    static String ad(int n) { return n <= 30 ? Tasarimlar.ADLAR[n - 1] : EK_ADLAR[n - 31]; }










    private int camD = 0x52101430, camC = 0x55FFFFFF;
    private void cam(double a, double b, double w, double h) { rr(a, b, w, h, 26, camD); rs(a, b, w, h, 26, camC, 1.5); }
    // Cam kartlar
    private void t31() {
        camD = 0x52101430; camC = 0x55FFFFFF;
        acc = 0xFFFFFFFF; acc2 = 0xFF6C4DFF; line = 0x38FFFFFF; dim = 0xFFE0DCF5; lpg = 0xFF8FE3FF; ben = 0xFFFFD98A; red = 0xFFFF5A6E;
        zem(lg(0, 0, 1024, 600, 0xFF3A2C9C, 0xFF7A3BB5, 0xFFB5447F));
        da(150, 520, 380, rg(150, 520, 380, rk(0xC018A5B8, 0x0018A5B8), 0, 1)); da(900, 60, 360, rg(900, 60, 360, rk(0xB0FF8A5C, 0x00FF8A5C), 0, 1)); da(470, 80, 300, rg(470, 80, 300, rk(0x903D6BFF, 0x003D6BFF), 0, 1));
        cam(14, 14, 290, 338); cam(318, 14, 388, 338); cam(720, 14, 290, 338); cam(14, 364, 490, 128); cam(520, 364, 490, 128);
        harita(26, 26, 266, 230, 18, null, 0x55FFFFFF, 1.5); donus(26, 264, 1.1, acc, 0);
        Ko o = ko(); o.w = 24; o.ciz = o.say = false; o.yuv = true; o.renk = hr(acc); kad(512, 194, 158, 200, 20, 1, v, o);
        Ko d = ko(); d.w = 9; d.ciz = d.say = false; d.yuv = true; d.renk = dr(0xFFFFD98A); kad(512, 194, 124, 7, 1, 1, rp, d);
        hiz(512, 222, 104, 196, fg); bir(512, 250, 17, dim); sig("0", 398, 330, 15, 40, dim, O); tx("200", 626, 330, 15, dim); dy(r3 + " devir", 512, 312, 18, dr(0xFFFFD98A), O); obdYer(430, 290, 164, 40);
        saatT(738, 54, 32, S); kmL(738, 68, 254, 234, 16, 0, 1, 2, 3, 4, 5); sa(865, 332, 16, O, fg, 262);
        yBar(0, 40, 380, 438, 20, 0); yBar(1, 546, 380, 438, 20, 0);
        bd = 0x52101430; bs = 0x55FFFFFF; br = 24; ic = -1; sira(14, 502, 996, 84);
    }



    // ---- Düz ve sade ekranlar: çerçevesiz, büyük harita, yolda araba ----
    private void bas(double x, double y) { yol.reset(); yol.moveTo((float) x, (float) y); }
    private void eg(double... n) { yol.cubicTo((float) n[0], (float) n[1], (float) n[2], (float) n[3], (float) n[4], (float) n[5]); }
    private void du(double x, double y) { yol.lineTo((float) x, (float) y); }
    private void dolYol(Shader r) { yol.close(); p.setStyle(Paint.Style.FILL); p.setColor(-1); p.setShader(r); c.drawPath(yol, p); p.setShader(null); }
    private void dolYol(int r) { dolYol(lg(0, -200, 0, 0, r, r)); }
    /** Yumuşak yer gölgesi */
    private void golge(double a, double b, double w, double h, int r) {
        if (yok()) return;
        c.save(); c.translate((float) a, (float) b); c.scale((float) (w / 200), (float) (h / 200));
        da(0, 0, 100, rg(0, 0, 100, rk(r, r, r & 0xFFFFFF), 0, .45f, 1)); c.restore();
    }
    /** Aracın fotoğrafı; (a, b) alt orta nokta */
    private void foto(int n, double a, double b, double w) {
        if (yok() || e.araba[n] == null) return;
        android.graphics.Bitmap m = e.araba[n];
        double h = w * m.getHeight() / m.getWidth();
        t.set((float) (a - w / 2), (float) (b - h), (float) (a + w / 2), (float) b);
        p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(-1); p.setFilterBitmap(true);
        c.drawBitmap(m, null, t, p);
    }
    /** Arkadan hafif ticari araç; (a, b) tekerlerin yere değdiği orta nokta, k = 1 iken 150 × 162 */
    private void arkadan(double a, double b, double k, int acik, int koyu) {
        if (yok()) return;
        if (e.araba[0] != null) { golge(a, b - 3 * k, 200 * k, 26 * k, 0x90000000); foto(0, a, b + 3 * k, 164 * k); return; }
        c.save(); c.translate((float) a, (float) b); c.scale((float) k, (float) k);
        rr(-84, -9, 168, 16, 8, 0x38000000);
        rr(-68, -30, 24, 32, 6, 0xFF15171A); rr(44, -30, 24, 32, 6, 0xFF15171A);
        bas(-76, -22); eg(-79, -60, -76, -84, -72, -104); eg(-68, -130, -62, -160, -42, -161); du(42, -161); eg(62, -160, 68, -130, 72, -104); eg(76, -84, 79, -60, 76, -22); eg(70, -14, -70, -14, -76, -22);
        dolYol(lg(0, -161, 0, -14, acik, acik, koyu));
        bas(-56, -104); eg(-54, -126, -50, -148, -42, -149); du(42, -149); eg(50, -148, 54, -126, 56, -104); du(-56, -104); dolYol(lg(0, -149, 0, -104, 0xFF3A424C, 0xFF1C2127));
        cz(0, -150, 0, -46, 1.6, 0x60000000); rr(-6, -92, 4, 12, 2, 0x90000000);
        rr(-75, -98, 13, 42, 5, 0xFFD3202A); rr(62, -98, 13, 42, 5, 0xFFD3202A); rr(-73, -72, 9, 9, 3, 0xFFFFE3D8); rr(64, -72, 9, 9, 3, 0xFFFFE3D8);
        rr(-28, -72, 56, 15, 2, 0xFFFFFFFF); rs(-28, -72, 56, 15, 2, 0x50000000, 1);
        rr(-77, -44, 154, 22, 8, koyu); rr(-60, -24, 120, 8, 4, 0xFF22262B);
        c.restore();
    }
    /** Yandan, sola bakan; k = 1 iken 376 × 176 */
    private void yandan(double a, double b, double k, int acik, int koyu) {
        if (yok()) return;
        if (e.araba[1] != null) { golge(a - 6 * k, b - 16 * k, 372 * k, 44 * k, 0x70000000); foto(1, a, b + 6 * k, 346 * k); return; }
        c.save(); c.translate((float) a, (float) b); c.scale((float) k, (float) k);
        rr(-190, -8, 380, 16, 8, 0x28000000);
        bas(-184, -26); eg(-192, -50, -188, -76, -172, -88); eg(-150, -100, -128, -104, -112, -108); eg(-88, -132, -70, -158, -44, -166); eg(20, -176, 100, -176, 158, -168); eg(178, -164, 184, -120, 186, -84); eg(188, -60, 188, -40, 184, -26); du(-184, -26);
        dolYol(lg(0, -174, 0, -26, acik, acik, koyu)); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2); p.setColor(0xFF8D96A0); c.drawPath(yol, p);
        bas(-94, -108); eg(-78, -128, -62, -150, -42, -154); du(-6, -157); du(-6, -106); du(-94, -108); dolYol(lg(0, -156, 0, -106, 0xFF49535E, 0xFF23292F));
        bas(6, -157); eg(40, -159, 70, -159, 92, -157); du(92, -106); du(6, -106); du(6, -157); dolYol(lg(0, -156, 0, -106, 0xFF49535E, 0xFF23292F));
        bas(106, -156); eg(126, -156, 146, -155, 156, -153); eg(166, -140, 170, -122, 171, -106); du(106, -106); du(106, -156); dolYol(lg(0, -156, 0, -106, 0xFF49535E, 0xFF23292F));
        cz(0, -158, 0, -34, 1.5, 0x48000000); cz(98, -160, 98, -34, 1.5, 0x48000000); cz(-98, -106, -92, -34, 1.5, 0x30000000); cz(4, -84, 180, -84, 1.2, 0x30000000);
        rr(-22, -98, 16, 5, 2, 0x70000000); rr(76, -98, 16, 5, 2, 0x70000000);
        bas(-184, -72); eg(-180, -84, -164, -90, -150, -92); eg(-156, -78, -168, -70, -184, -66); dolYol(0xFFF7FBFF); rr(178, -112, 8, 38, 3, 0xFFD3202A);
        rr(-186, -38, 372, 14, 6, 0xFF2A2F35);
        for (int i = 0; i < 2; i++) { double x = i == 0 ? -116 : 120; da(x, -30, 40, 0xFF2A2F35); da(x, -28, 31, 0xFF14161A); da(x, -28, 20, 0xFFB9C0C8); da(x, -28, 7, 0xFF5A626B); for (int q = 0; q < 5; q++) cz(x, -28, ux(x, 19, q * 72 - 90), uy(-28, 19, q * 72 - 90), 3.5, 0xFF5A626B); }
        c.restore();
    }
    /** Ufka giden yol, akan şeritler, önünde renkli gidiş çizgisi ve araba */
    private void yolSahne(double cx, double ust, double alt, double enU, double enA, int yolR, int cizR, int gidis, double k, int acik, int koyu) {
        pol(lg(0, ust, 0, alt, yolR & 0xFFFFFF, yolR, yolR), cx - enU, ust, cx + enU, ust, cx + enA, alt, cx - enA, alt);
        pol(lg(0, ust, 0, alt, cizR & 0xFFFFFF, cizR), cx - enU, ust, cx - enU + 1, ust, cx - enA + 5, alt, cx - enA, alt); pol(lg(0, ust, 0, alt, cizR & 0xFFFFFF, cizR), cx + enU - 1, ust, cx + enU, ust, cx + enA, alt, cx + enA - 5, alt);
        boolean ilk = dyn; dyn = true;
        double kay = e.hiz > 1 && e.gps ? e.simdi % 1000 / 1000.0 : 0;
        for (int y = -1; y < 2; y += 2) for (int i = 0; i < 6; i++) {
            double k1 = Math.pow(Math.min(1, (i + kay) / 6), 1.9), k2 = Math.pow(Math.min(1, (i + kay + .45) / 6), 1.9), y1 = ust + (alt - ust) * k1, y2 = ust + (alt - ust) * k2;
            double x1 = cx + y * .36 * (enU + (enA - enU) * k1), x2 = cx + y * .36 * (enU + (enA - enU) * k2), w1 = .8 + 2.6 * k1, w2 = .8 + 2.6 * k2;
            pol(cizR, x1 - w1, y1, x1 + w1, y1, x2 + w2, y2, x2 - w2, y2);
        }
        double g = .24, o = alt - (alt - ust) * .2;
        pol(lg(0, ust, 0, o, gidis & 0xFFFFFF, gidis & 0xFFFFFF | 0xB0000000), cx - enU * g, ust, cx + enU * g, ust, cx + (enU + (enA - enU) * .8) * g, o, cx - (enU + (enA - enU) * .8) * g, o);
        dyn = ilk;
        boolean d = dyn; dyn = true; arkadan(cx, alt - 10, k, acik, koyu); dyn = d;
    }
    private void altSerit(int r) { rr(0, 502, 1024, 99, 0, r); fg = -1; bd = 1; bs = 0; br = 14; sira(14, 508, 996, 84); }
    private void sadeTema(boolean koyu) {
        acc = 0xFF3E6AE1; acc2 = 0xFF3E6AE1; red = koyu ? 0xFFFF4B4B : 0xFFD8232F;
        fg = koyu ? 0xFFF2F3F5 : 0xFF171A20; dim = koyu ? 0xFF8E939B : 0xFF6B7078; line = koyu ? 0xFF2C2F34 : 0xFFDDDFE2; card = koyu ? 0xFF1B1D21 : -1; lpg = koyu ? 0xFF5C9DFF : 0xFF2F6BE0; ben = koyu ? 0xFFF2B33D : 0xFFC98500;
    }

    // Sade 1: beyaz, solda araba, sağda büyük harita
    private void t32() {
        sadeTema(false); zem(0xFFF7F8F9);
        kendi = true; harita(424, 0, 600, 502, 0, null, 0, 0); atif(944, 492);
        hiz(116, 108, 112, 196, fg); bir(116, 134, 17, dim); saat(402, 54, 36, G); dyi(e.tarih, 402, 78, 16, dim, G); sa(402, 106, 15, G, fg, 172); dyi(r3 + " devir", 402, 130, 15, dr(dim), G); obdYer(240, 88, 170, 50);
        yolSahne(212, 146, 330, 26, 180, 0xFFE6E9EC, 0xFFB4BAC2, 0xFF3E6AE1, .78, 0xFFFFFFFF, 0xFFC9CED5);
        yBar(0, 18, 336, 186, 7, 0); yBar(1, 220, 336, 186, 7, 0);
        cz(18, 402, 406, 402, 1, line); kmS(8, 404, 408, 48, 0, 17, false, 0, 1, 2); kmS(8, 450, 408, 48, 0, 17, false, 3, 4, 5);
        donus(440, 16, 1.16, -1, 0xFF171A20);
        altSerit(0xFF000000);
    }

    // Sade 2: siyah, solda harita, sağda iri hız
    private void t33() {
        sadeTema(true); zem(0xFF0E0F11);
        kendi = true; harita(0, 0, 620, 502, 0, null, 0, 0); atif(540, 492); donus(16, 16, 1.16, -1, 0xFF1B1D21);
        saatT(646, 46, 28, S); sa(1000, 44, 16, G, fg, 170);
        hiz(822, 202, 170, 350, fg); bir(822, 236, 19, dim); cub(646, 258, 354, 6, rp / 7, dr(fg), line); dyi(r3 + " devir", 822, 288, 17, dr(dim), O); obdYer(646, 248, 354, 46);
        yBar(0, 646, 302, 354, 7, 0); yBar(1, 646, 374, 354, 7, 0); kmS(634, 440, 380, 56, 0, 17, false, 0, 1, 2, 5);
        altSerit(0xFF000000);
    }

    // Sade 3: ortada yol ve araba
    private void t34() {
        sadeTema(true); zem(0xFF0E0F11);
        yolSahne(512, 194, 502, 34, 206, 0xFF1C1E22, 0xFF6A7078, 0xFF3E6AE1, 1.18, 0xFFF4F6F8, 0xFFA9B0B9);
        hiz(512, 124, 136, 300, fg); bir(512, 154, 18, dim); dyi(r3 + " devir", 512, 182, 17, dr(dim), O); obdYer(430, 164, 164, 28);
        donus(16, 14, 1.2, acc, 0); harita(20, 112, 270, 376, 12, null, 0, 0);
        saatT(1000, 50, 32, G); yBar(0, 738, 72, 262, 7, 0); yBar(1, 738, 148, 262, 7, 0); kmL(738, 228, 262, 226, 16, 0, 1, 2, 3, 4, 5); sa(869, 482, 16, O, fg, 262);
        altSerit(0xFF000000);
    }

    // Sade 4: açık gri, araba yandan
    private void t35() {
        sadeTema(false); zem(0xFFECEEF0);
        rr(14, 14, 996, 264, 14, -1); rr(494, 290, 246, 202, 14, -1); rr(752, 290, 258, 202, 14, -1);
        yandan(512, 246, 1.1, 0xFFF1F4F6, 0xFFB9C0C8);
        hiz(154, 146, 136, 250, fg); bir(154, 180, 19, dim); cub(40, 208, 228, 6, rp / 7, dr(acc), line); dyi(r3 + " devir", 154, 240, 17, dr(dim), O); obdYer(40, 196, 228, 54);
        yBar(0, 744, 32, 250, 7, 0); yBar(1, 744, 118, 250, 7, 0); sa(869, 246, 17, O, fg, 250);
        harita(14, 290, 468, 202, 14, null, 0, 0); donus(500, 298, 1.0, acc, 0); cz(514, 376, 720, 376, 1, line); saat(617, 434, 48, O); dyi(e.tarih, 617, 464, 17, dim, O);
        kmL(770, 294, 222, 194, 15, 0, 1, 2, 3, 4, 5);
        altSerit(0xFF171A20);
    }

    // Sade 5: en sade, dev rakam
    private void t36() {
        sadeTema(false); zem(0xFFFFFFFF);
        kendi = true; harita(600, 0, 424, 502, 0, null, 0, 0); atif(944, 492); donus(616, 16, 1.16, -1, 0xFF171A20);
        saatT(28, 52, 34, S); sa(572, 50, 17, G, fg, 240);
        hiz(300, 290, 290, 520, fg); bir(300, 330, 24, dim); cub(28, 352, 544, 5, rp / 7, dr(fg), line); obdYer(28, 340, 544, 24);
        yBar(0, 28, 366, 260, 7, 0); yBar(1, 312, 366, 260, 7, 0); kmS(20, 440, 560, 56, 0, 18, false, 0, 1, 2, 5);
        altSerit(0xFF000000);
    }

    // Sade 6: füme, üstte geniş harita, solda yol
    private void t37() {
        sadeTema(true); zem(0xFF17181B);
        kendi = true; harita(340, 0, 684, 334, 0, null, 0, 0); atif(944, 324); donus(356, 14, 1.16, -1, 0xFF17181B);
        dyn = true; rr(840, 14, 170, 68, 14, 0xFF17181B); dyn = false; saat(925, 50, 32, O); sa(925, 72, 14, O, fg, 154);
        hiz(170, 112, 118, 290, fg); bir(170, 140, 17, dim); dyi(r3 + " devir", 170, 164, 15, dr(dim), O); obdYer(90, 148, 160, 24);
        yolSahne(170, 172, 424, 30, 166, 0xFF232529, 0xFF6A7078, 0xFF3E6AE1, 1.0, 0xFFE9ECEF, 0xFF9AA2AC);
        yBar(0, 364, 346, 306, 7, 0); yBar(1, 698, 346, 306, 7, 0);
        rr(0, 432, 1024, 70, 0, 0xFF1F2125); kmS(6, 434, 1012, 62, 0, 20, false, 0, 1, 2, 3, 4, 5);
        altSerit(0xFF000000);
    }

    // Vitrin: araban önden, yansımasıyla
    private void t38() {
        sadeTema(true); zem(0xFF000000);
        foto(4, 512, 492, 344);
        hiz(168, 148, 156, 300, fg); bir(168, 182, 19, dim); cub(24, 202, 290, 6, rp / 7, dr(fg), line); dyi(r3 + " devir", 168, 230, 17, dr(dim), O); obdYer(24, 192, 290, 46);
        harita(16, 250, 310, 238, 12, null, 0, 0);
        saatT(1004, 46, 30, G); donus(716, 58, 1.1, acc, 0); yBar(0, 716, 142, 288, 7, 0); yBar(1, 716, 216, 288, 7, 0); kmL(716, 290, 288, 176, 15, 0, 1, 2, 3, 4, 5); sa(860, 490, 15, O, fg, 288);
        altSerit(0xFF101114);
    }

    // Gece stüdyosu: çapraz önden, büyük
    private void t39() {
        sadeTema(true); zem(0xFF000000);
        foto(5, 224, 500, 382);
        saatT(24, 44, 28, S); sa(420, 42, 15, G, fg, 200);
        hiz(588, 154, 156, 270, fg); bir(588, 188, 19, dim); dyi(r3 + " devir", 588, 214, 17, dr(dim), O); obdYer(500, 196, 176, 26);
        harita(738, 14, 272, 268, 12, null, 0, 0); donus(462, 222, 1.0, acc, 0);
        yBar(0, 462, 306, 262, 7, 0); yBar(1, 748, 306, 262, 7, 0); kmS(452, 386, 566, 54, 0, 18, false, 0, 1, 2); kmS(452, 442, 566, 54, 0, 18, false, 3, 4, 5);
        altSerit(0xFF101114);
    }

    private void isaret(double a, double b, double x, double y, double u, int r) { cz(a, b, x, y, 1.5, r); cz(x, y, u, y, 1.5, r); da(a, b, 5, r); dh(a, b, 9, r, 1.5); }
    // Araç durumu: bilgiler arabanın üstünden çizgiyle gösterilir
    private void t40() {
        sadeTema(false); zem(0xFFF4F5F7);
        golge(506, 268, 440, 46, 0x70000000); foto(1, 512, 284, 400);
        isaret(338, 160, 306, 128, 286, lpg); isaret(640, 128, 690, 84, 738, 0xFF3E6AE1);
        yBar(0, 24, 20, 258, 7, 0); yBar(1, 24, 100, 258, 7, 0);
        rr(742, 14, 268, 160, 12, -1); String[] ad = {"Motor suyu", "Akü", "Devir"}; for (int i = 0; i < 3; i++) { ti(ad[i], 760, 50 + i * 48, 17, dim, S); if (i > 0) cz(760, 18 + i * 48, 992, 18 + i * 48, 1, line); }
        dy(su1, 992, 51, 21, e.obd != null && e.obdRenk[1] == EkranCizici.KIRMIZI ? red : fg, G); dy(ak, 992, 99, 21, fg, G); dy(r3, 992, 147, 21, dr(fg), G); obdYer(742, 14, 268, 160);
        dyn = true; if (e.ariza) sig("! Arıza kaydı var", 512, 32, 18, 240, red, O); dyn = false;
        hiz(152, 372, 160, 250, fg); bir(152, 408, 19, dim); saatT(152, 462, 30, O);
        harita(296, 300, 432, 190, 12, null, 0, 0); donus(742, 186, 1.1, acc, 0); kmL(752, 270, 248, 222, 16, 0, 1, 2, 3, 4, 5);
        altSerit(0xFF171A20);
    }

    // Halkanın içinde araban
    private void t41() {
        sadeTema(true); zem(rg(512, 260, 560, rk(0xFF20242B, 0xFF0A0B0D), 0, 1));
        Ko o = ko(); o.w = 12; o.sz = 16; o.sd = .16; o.renk = hr(acc); o.cr = 0xFF6A7078; o.sr = dim; kad(512, 254, 240, 200, 20, 2, v, o);
        golge(512, 400, 300, 40, 0xC0000000); foto(2, 512, 408, 226);
        hiz(512, 172, 84, 170, fg); bir(512, 196, 16, dim); dyi(r3 + " devir", 512, 440, 18, dr(dim), O); cub(432, 454, 160, 6, rp / 7, dr(fg), line); obdYer(420, 420, 184, 50);
        saatT(16, 46, 30, S); harita(16, 62, 256, 256, 12, null, 0, 0); donus(12, 330, 1.05, acc, 0); sa(20, 440, 16, S, fg, 250);
        yBar(0, 770, 20, 238, 7, 0); yBar(1, 770, 100, 238, 7, 0); kmL(770, 184, 238, 300, 16, 0, 1, 2, 3, 4, 5);
        altSerit(0xFF000000);
    }

    // Haritada araban: konum okunun yerinde araba
    private void t42() {
        sadeTema(true); int K = 0xF0121316;
        kendi = true; harita(0, 0, 1024, 502, 0, null, 0, 0); atif(512, 492);
        dyn = true;
        if (e.harita == null || !e.harita.kuzey) { golge(512, 372, 150, 34, 0xB0000000); foto(0, 512, 378, 118); }
        rr(14, 98, 224, 170, 14, K); hiz(126, 200, 112, 200, fg); bir(126, 226, 16, dim); dyi(r3 + " devir", 126, 252, 16, dr(dim), O); obdYer(40, 236, 172, 28); donus(14, 14, 1.06, -1, K);
        rr(14, 280, 224, 208, 14, K); kmL(28, 284, 196, 200, 14, 0, 1, 2, 3, 4, 5);
        rr(746, 14, 264, 76, 14, K); saatT(878, 50, 28, O); sa(878, 76, 15, O, fg, 240); rr(746, 102, 264, 172, 14, K); yBar(0, 760, 110, 236, 7, 0); yBar(1, 760, 190, 236, 7, 0);
        dyn = false;
        altSerit(0xFF000000);
    }

    // Gün batımı: araban çapraz arkadan, ufka bakıyor
    private void t43() {
        sadeTema(true); zem(0xFF0E0F11);
        rr(0, 0, 1024, 300, 0, lg(0, 0, 0, 300, 0xFF1B2140, 0xFF5A3560, 0xFFD9694A, 0xFFFFC27A)); da(150, 262, 210, rg(150, 262, 210, rk(0xC0FFE9B8, 0x00FFC27A), 0, 1)); da(150, 262, 30, 0xFFFFF3D6);
        pol(0xFF2C2238, 0, 268, 90, 236, 190, 262, 300, 214, 430, 258, 560, 226, 700, 262, 860, 220, 1024, 256, 1024, 302, 0, 302);
        rr(0, 298, 1024, 206, 0, lg(0, 298, 0, 504, 0xFF4A3A42, 0xFF26242A, 0xFF17171A)); pol(0x38FFE0B0, 0, 372, 190, 299, 196, 299, 0, 384);
        golge(306, 462, 520, 58, 0xD0000000); foto(3, 306, 484, 436);
        hiz(484, 98, 108, 180, fg); bir(484, 123, 17, 0xFFF3DDD0); int esk = dim; dim = 0xFFF3DDD0; donus(12, 12, 1.1, 0xFFFFD79A, 0); dim = esk;
        dy(r3 + " devir", 484, 146, 16, dr(0xFFF3DDD0), O); obdYer(400, 142, 160, 24);
        rr(598, 14, 412, 476, 16, 0xE8121316); saatT(616, 50, 28, S); sa(992, 48, 16, G, fg, 190);
        harita(612, 64, 384, 164, 10, null, 0, 0); yBar(0, 616, 236, 376, 7, 0); yBar(1, 616, 304, 376, 7, 0); kmS(604, 374, 400, 54, 0, 17, false, 0, 1, 2); kmS(604, 430, 400, 54, 0, 17, false, 3, 4, 5);
        altSerit(0xFF000000);
    }

    // ---- Düzenli ekranlar: km'ler alt alta, tek hizada; yüzde, litre, tarih ve devir yok ----
    private static final String[] YOL_AD = {"Bu yolculuk", "Bugün", "Bu ay", "Gösterge"};
    /** Km sütunu ve yanında yeşil tutar sütunu; km'lerin sağı aynı hizada */
    private void yolListe(double a, double b, double w, double h, double z) {
        double sat = h / 4, tl = z * 4.1, x = a + w - tl;
        String[] km = {e.yol, e.bugun, e.ay, e.toplam}, t = {e.yolTl, e.gunTl, e.ayTl, ""};
        yer(EkranCizici.YOLCULUK, a - 8, b, w + 16, h);
        boolean ilk = dyn;
        for (int i = 0; i < 4; i++) {
            double y = b + sat * (i + .5) + z * .36;
            if (i > 0) cz(a, b + sat * i, a + w, b + sat * i, 1, line);
            ti(YOL_AD[i], a, y, z * .74, dim, S);
            ti("km", i == 3 ? a + w : x, y, z * .66, dim, G);
            dyn = true;
            sig(km[i], (i == 3 ? a + w : x) - z * 1.2, y, z, w * .5, fg, G);
            if (!t[i].isEmpty()) tx(t[i], a + w, y, z * .86, para(), G);
            dyn = ilk;
        }
    }
    private boolean kalanVar(int i) { return ya[i].equals("kalan km") || ya[i].equals("son ölçüm") || az[i]; }
    private String yuzde(int i) { return yl[i].startsWith("%") || yl[i].startsWith("~%") ? yl[i].replaceFirst(" .*", "") : ""; }
    /** Yakıtın alındığı gün ve o günkü gösterge: "Alım 26.12 · 216.376 km" */
    private String alim(int i) {
        String a = e.yakitAlt[i];
        if (a == null || a.isEmpty()) return "";
        String[] k = a.split(" · ");
        return "Alım " + k[0] + (k.length > 1 ? " · " + k[1] : "");
    }
    private static int saydam(int r, int a) { return r & 0xFFFFFF | a << 24; }
    /** Yüzde halkanın ortasında, altında hizalı kalan ve giden */
    private void yakitHalka(int i, double a, double b, double r, double w) {
        yer(EkranCizici.YAKIT, a - w / 2 - 8, b - r - 14, w + 16, r * 2 + 134);
        double k = r * .2, x1 = a - w / 2, x2 = a + w / 2, y1 = b + r + 40, y2 = y1 + 32;
        dh(a, b, r, line, k);
        ti("Kalan", x1, y1, 19, dim, S); ti("Giden", x1, y2, 19, dim, S);
        boolean ilk = dyn; dyn = true;
        double son = -90 + 360 * Math.min(100, yy[i]) / 100.0;
        if (yy[i] > 0) { yay(a, b, r, -90, son, k * 1.9, saydam(hue(i), 0x30), true); yay(a, b, r, -90, son, k, hue(i), true); }
        String s = yuzde(i);
        sig(s.isEmpty() ? "–" : s, a, b + r * .16, r * .62, r * 1.4, az[i] ? red : fg, O);
        tx(AD[i], a, b + r * .5, r * .29, hue(i));
        sig(kalanVar(i) ? yk[i] : "–", x2, y1, 26, w - 58, az[i] ? red : fg, G);
        sig(gi[i].isEmpty() ? "–" : gi[i] + " km", x2, y2, 23, w - 58, fg, G);
        sii(alim(i), a, y2 + 31, 16.5, w + 4, 0xFFC3CEDB, O);
        dyn = ilk;
    }
    /** Kalın depo çubuğu: içinde yüzde, üstünde giden ve kalan */
    private void yakitDepo(int i, double a, double b, double w, double h) {
        yer(EkranCizici.YAKIT, a - 8, b, w + 16, h);
        double u = b + 33, r = 13.5;
        rr(a, u, w, 2 * r, r, line);
        boolean ilk = dyn; dyn = true;
        tx(AD[i], a, b + 26, 21, hue(i), S);
        double x = a + w;
        sig(kalanVar(i) ? yk[i] : "–", x, b + 26, 26, w * .4, az[i] ? red : fg, G); x -= p.measureText(kalanVar(i) ? yk[i] : "–") + 6;
        ti("kalan", x, b + 26, 16, dim, G); x = a + w * .5;
        if (!gi[i].isEmpty()) { ti("giden", x - 26, b + 26, 16, dim, G); tx(gi[i], x - 20, b + 26, 22, fg, S); }
        ti(alim(i), a, u + 2 * r + 19, 16, 0xFFC3CEDB, S);
        double en = w * Math.min(100, yy[i]) / 100;
        if (yy[i] > 0) rr(a, u, Math.max(2 * r, en), 2 * r, r, lg(a, u, a, u + 2 * r, hue(i), kis(hue(i))));
        String s = yuzde(i);
        if (!s.isEmpty()) {
            double z = r * 1.35, ty = u + r + z * .36;
            if (en > w * .24) tx(s, a + en - r * .8, ty, z, 0xFF0A1018, G); else tx(s, a + Math.max(2 * r, en) + 10, ty, z, fg, S);
        }
        dyn = ilk;
    }
    private static int kis(int r) { return 0xFF000000 | (r >> 16 & 255) * 4 / 5 << 16 | (r >> 8 & 255) * 4 / 5 << 8 | (r & 255) * 4 / 5; }
    /** Yalnız sorun varsa: su sıcak, akü zayıf ya da arıza lambası */
    private void uyari(double a, double b, double z, double en) {
        if (suR == EkranCizici.KIRMIZI || e.ariza) { boolean i = dyn; dyn = true; sig(suAk, a, b, z, en, red, O); dyn = i; }
    }

    // Yan menülü ekranın düzenlisi
    private void t44() {
        acc = acc2 = 0xFF4F8CFF; card = 0xFF171B26; line = 0xFF2C3345;
        zem(0xFF0D1018); rr(0, 0, 214, 600, 0, 0xFF141826); int[] L = {0, 1, 2, 3, 4, 8, 9};
        for (int i = 0; i < 7; i++) { double y = 84 + i * 62; if (i == 0) rr(12, y, 190, 54, 14, acc2); sim(L[i], 44, y + 27, .95, i == 0 ? -1 : renk(L[i])); sig(dad(L[i]), 76, y + 34, 19, 118, -1, S); basYer(L[i], 12, y, 190, 54, 14); }
        saatT(107, 54, 32, O);
        for (int i = 0; i < 3; i++) { rr(12 + i * 65, 530, 60, 56, 14, card); sim(5 + i, 42 + i * 65, 558, 1, -1); basYer(5 + i, 12 + i * 65, 530, 60, 56, 14); }
        Ko o = ko(); o.w = 22; o.izR = 0xFF1D2333; o.yuv = true; o.ciz = o.say = false; o.renk = hr(acc); kad(400, 186, 160, 200, 20, 2, v, o);
        hiz(400, 222, 132, 236, fg); bir(400, 256, 20, dim); uyari(400, 322, 17, 250); obdYer(260, 40, 280, 290);
        harita(586, 16, 422, 308, 22); donus(596, 26, 1.0, acc, 0xF00D1018);
        rr(230, 338, 388, 248, 22, card); yolListe(248, 348, 352, 228, 28);
        rr(630, 338, 378, 248, 22, card); yakitHalka(0, 726, 413, 56, 164); yakitHalka(1, 912, 413, 56, 164); cz(819, 360, 819, 566, 1, line);
    }

    // Solda hız ve iki liste, sağda büyük harita
    private void t45() {
        sadeTema(true); zem(0xFF000000);
        kendi = true; harita(400, 0, 624, 502, 0, null, 0, 0); atif(954, 492); donus(416, 14, 1.2, -1, 0xF0121316);
        dyn = true; rr(884, 14, 126, 54, 16, 0xF0121316); dyn = false; saat(947, 52, 30, O);
        hiz(170, 110, 120, 250, fg); bir(342, 108, 20, dim); uyari(200, 138, 16, 360); obdYer(20, 10, 360, 134);
        yolListe(24, 148, 352, 164, 25); cz(24, 314, 376, 314, 1, line); yakitDepo(0, 24, 316, 352, 88); yakitDepo(1, 24, 408, 352, 88);
        altSerit(0xFF101114);
    }
}
