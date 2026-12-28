package com.alikiyak.aracekrani;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

/** 30 hazır ekran. Her biri kendi kadranı ve yerleşimiyle; numaralar kullanıcıya gösterilen önizlemelerle aynı. */
final class Tasarimlar extends Tasarim {
    static final String[] ADLAR = {"Tek büyük kadran", "Kenarda yarım aylar", "Dev rakam", "Tam ekran harita", "Klasik otomobil", "Yarış",
            "Uçak kokpiti", "Radar", "Kutucuklar", "Kayan cetvel", "İç içe halkalar", "80'lerin dijitali",
            "Üçlü spor kadran", "Altıgen petek", "Önünde yol", "Kağıt gibi sade", "Yan menü", "Gün doğumu",
            "Dikey çubuklar", "Köşe kadranları", "Tambur sayaç", "Yeşil HUD", "Yörünge", "Kol saati",
            "İkiye bölünmüş", "Su küresi", "Kocaman düğmeler", "Çapraz kesik", "Pusula", "Nokta ekran"};
    private static final int BEY = -1, TUR = 0xFFFFB03A;

    Tasarimlar(EkranCizici e, KadranCizici kd) { super(e, kd); }

    @Override void tasarim(int n) {
        switch (n) {
            case 1: t1(); break; case 2: t2(); break; case 3: t3(); break; case 4: t4(); break; case 5: t5(); break;
            case 6: t6(); break; case 7: t7(); break; case 8: t8(); break; case 9: t9(); break; case 10: t10(); break;
            case 11: t11(); break; case 12: t12(); break; case 13: t13(); break; case 14: t14(); break; case 15: t15(); break;
            case 16: t16(); break; case 17: t17(); break; case 18: t18(); break; case 19: t19(); break; case 20: t20(); break;
            case 21: t21(); break; case 22: t22(); break; case 23: t23(); break; case 24: t24(); break; case 25: t25(); break;
            case 26: t26(); break; case 27: t27(); break; case 28: t28(); break; case 29: t29(); break; default: t30();
        }
    }

    /** Kısa yollar: her karede değişen yazı ve çubuk */
    private void hiz(double a, double b, double z, double en, int r) { boolean i = dyn; dyn = true; sig(hs, a, b, z, en, hr(r), O); dyn = i; }
    private void bir(double a, double b, double z, int r) { boolean i = dyn; dyn = true; ti(hb, a, b, z, r); dyn = i; }
    private void dy(String s, double a, double b, double z, int r, int h) { boolean i = dyn; dyn = true; tx(s, a, b, z, r, h); dyn = i; }
    private void dyi(String s, double a, double b, double z, int r, int h) { boolean i = dyn; dyn = true; ti(s, a, b, z, r, h); dyn = i; }
    private void cub(double a, double b, double w, double h, double o, int r, int iz) { rr(a, b, w, h, h / 2, iz); boolean i = dyn; dyn = true; if (o > .005) rr(a, b, Math.max(h, w * Math.min(1, o)), h, h / 2, r); dyn = i; }
    private int dr(int r) { return e.obd != null && e.obdRenk[0] == EkranCizici.KIRMIZI ? red : r; }

    private void t1() {
        acc = 0xFF36D1FF; acc2 = 0xFF2F7DFF;
        zem(rg(512, 250, 640, rk(0xFF14202E, 0xFF05080C), 0, 1));
        harita(16, 16, 280, 214, 20); donus(20, 240, .98, acc, 0);
        yBar(0, 24, 326, 264, 14, 0); yBar(1, 24, 404, 264, 14, 0);
        da(509, 244, 204, rg(509, 244, 204, rk(0xFF0A0F16, 0xFF0D1520, 0xFF22303F), 0, .6f, 1)); dh(509, 244, 204, 0xFF46586B, 3);
        Ko o = ko(); o.sz = 20; o.w = 11; o.sd = .17; o.i0 = 116; o.ib = true; o.iw = 6; o.renk = hr(acc);
        kad(509, 244, 204, 200, 20, 4, v, o);
        Ko d = ko(); d.w = 8; d.ciz = d.say = false; d.izR = 0xFF22303F; d.renk = dr(TUR);
        kad(509, 244, 112, 7, 1, 1, rp, d);
        obdYer(420, 284, 180, 60);
        bir(509, 190, 16, dim); hiz(509, 272, 90, 170, fg); dy(r3 + " devir", 509, 304, 17, dr(TUR), O);
        rr(722, 16, 286, 440, 20, card); saatT(742, 56, 32, S); kmL(742, 74, 246, 290, 16, 0, 1, 2, 3, 4, 5); sb(865, 398, O, 18);
        sira(14, 502, 996, 84);
    }

    private void t2() {
        acc = 0xFFFF7A3C; acc2 = 0xFFFF5A2A; card = 0xFF17130F; line = 0xFF3A2E26;
        zem(lg(0, 0, 1024, 0, 0xFF1C1410, 0xFF0A0808, 0xFF1C1410));
        Ko o = ko(); o.s = -72; o.n = 144; o.w = 16; o.sz = 22; o.ib = true; o.i0 = 150; o.iw = 6; o.renk = hr(acc);
        kad(-20, 240, 262, 200, 20, 2, v, o); hiz(86, 262, 80, 118, fg); bir(80, 292, 16, dim);
        Ko d = ko(); d.s = 252; d.n = -144; d.w = 16; d.sz = 24; d.ib = true; d.i0 = 150; d.iw = 6; d.renk = dr(acc);
        kad(1044, 240, 262, 7, 1, 5, rp, d); dy(r1, 946, 262, 64, dr(fg), O); ti("x1000 devir", 944, 290, 14, dim); obdYer(790, 0, 234, 480);
        saatT(512, 44, 30, O); harita(280, 64, 464, 236, 24); donus(290, 74, .92, acc, 0xD8100A08);
        yBar(0, 290, 312, 210, 14, 0); yBar(1, 526, 312, 210, 14, 0);
        kmS(280, 390, 464, 60, card, 19, true, 0, 1, 2, 3); sa(290, 480, 17, S, fg, 240);
        dy(kv[4] + " · " + kv[5], 734, 480, 17, lpg, G);
        bd = 0xFF241B15; sira(14, 502, 996, 84);
    }

    private void t3() {
        acc = 0xFF7CFF6B; acc2 = 0xFF33C24A; line = 0xFF232A25; card = 0xFF101511;
        zem(0xFF050806);
        for (int i = 0; i < 40; i++) rr(20 + i * 24.7, 18, 20, 26 + i * .25, 3, i > 33 ? 0xFF4A1A18 : 0xFF1A211B);
        dyn = true;
        for (int i = 0; i < 40 * rp / 7; i++) rr(20 + i * 24.7, 18, 20, 26 + i * .25, 3, i > 33 ? red : acc);
        dyn = false;
        obdYer(14, 10, 500, 76); dyi(r3 + " devir/dk", 24, 78, 17, dim, S); saatT(1004, 82, 30, G);
        hiz(240, 392, 330, 430, fg); bir(430, 440, 28, dim); cub(24, 428, 330, 12, v / 200, hr(acc), line);
        sa(24, 110, 17, S, fg, 400);
        harita(560, 100, 444, 196, 22); donus(570, 110, .92, acc, 0xDB050806);
        yBar(0, 566, 316, 206, 14, 0); yBar(1, 798, 316, 206, 14, 0); kmS(16, 454, 992, 46, 0, 17, true, 0, 1, 2, 3, 4, 5);
        sira(14, 508, 996, 80);
    }

    private void t4() {
        int C = 0xDB090E15, K = 0x20FFFFFF;
        dyn = true;
        kendi = true; harita(0, 0, 1024, 600, 0, null, 0, 0); atif(512, 488);
        rr(20, 20, 262, 90, 22, C); donus(26, 28, 1.06, acc, 0);
        rr(392, 20, 240, 54, 27, C); saatT(512, 57, 28, O);
        rr(20, 300, 196, 180, 30, C); rs(20, 300, 196, 180, 30, K, 1.5);
        hiz(118, 404, 104, 176, fg); bir(118, 432, 16, dim); cub(44, 448, 148, 10, rp / 7, dr(TUR), line); obdYer(30, 440, 176, 36);
        rr(764, 20, 240, 216, 24, C); yBar(0, 784, 34, 200, 14, 0); yBar(1, 784, 134, 200, 14, 0);
        rr(764, 246, 240, 234, 24, C); kmL(784, 252, 200, 188, 15, 0, 1, 2, 3, 4, 5); sa(884, 466, 15, O, fg, 210);
        rr(14, 494, 996, 94, 28, C); rs(14, 494, 996, 94, 28, K, 1.5); bd = 1; br = 20; sira(24, 500, 976, 82);
        dyn = false;
    }

    private void cerceve5(double a, double b, double R) {
        da(a, b, R + 13, lg(a - R, b - R, a + R, b + R, BEY, 0xFF8D8D8D, 0xFFF4F4F4, 0xFF6A6A6A)); da(a, b, R, 0xFFF6ECD6);
    }
    private void t5() {
        fg = 0xFF2B2016; dim = 0xFF7A6549; acc = acc2 = 0xFFB5451F; lpg = 0xFF2F6F9F; ben = 0xFFB87A10; line = 0xFFD3C19D; card = 0xFFF6ECD6; red = 0xFFB5301C;
        zem(lg(0, 0, 1024, 600, 0xFF4A2C18, 0xFF6B4226, 0xFF3A2010));
        for (int i = 0; i < 60; i++) rr(0, i * 10 + i % 4, 1024, 2, 0, (13 + 13 * (i % 3)) << 24);
        cerceve5(190, 226, 160); ti("km/sa", 190, 166, 15, dim); hiz(190, 320, 40, 110, fg);
        Ko o = ko(); o.iz = o.dolu = false; o.w = 4; o.sz = 18; o.ib = true; o.i0 = -22; o.iw = 6; kad(190, 226, 160, 200, 20, 2, v, o);
        dyn = true; da(190, 226, 14, fg); dyn = false;
        cerceve5(834, 226, 160); ti("x1000 devir", 834, 166, 14, dim); sb(834, 318, O, 18); obdYer(674, 66, 320, 320);
        Ko d = ko(); d.iz = d.dolu = false; d.w = 4; d.sz = 22; d.ib = true; d.i0 = -22; d.iw = 6; d.kir = 6; kad(834, 226, 160, 7, 1, 2, rp, d);
        dyn = true; da(834, 226, 14, fg); dyn = false;
        rr(376, 16, 272, 176, 14, card); rs(376, 16, 272, 176, 14, 0xFF8D6A3D, 4); harita(384, 24, 256, 100, 8); donus(390, 126, .92, acc, 0, 262);
        for (int i = 0; i < 2; i++) {
            double a = i == 0 ? 438 : 586;
            cerceve5(a, 278, 56); yer(EkranCizici.YAKIT, a - 70, 210, 140, 180);
            Ko f = ko(); f.iz = f.dolu = f.say = false; f.w = 3; f.ib = true; f.i0 = -8; f.iw = 4; kad(a, 278, 56, 100, 50, 5, yy[i], f);
            dyn = true; da(a, 278, 7, fg); sii(ya[i].isEmpty() || yy[i] == 0 ? "" : "kalan", a, 268, 11, 50, 0xFF6B5A42, O); sig(yk[i], a, 316, 15, 70, az[i] ? red : fg, O); sig(AD[i] + " · " + yt[i], a, 367, 13, 142, card, O); sig(gid[i], a, 386, 16, 130, card, O); dyn = false;
        }
        rr(14, 414, 996, 68, 10, card); rs(14, 414, 996, 68, 10, 0xFF8D6A3D, 3); kmS(14, 416, 996, 62, 0, 19, true, 0, 1, 2, 3, 4, 5);
        dy(saatS, 512, 406, 20, card, O);
        bd = card; bs = 0xFF8D6A3D; bsw = 3; br = 12; sira(14, 496, 996, 90);
    }

    private void egik(double a, double b, double w, double h, int d, int s) { double[] n = {a + 26, b, a + w, b, a + w - 26, b + h, a, b + h}; pol(d, n); if (s != 0) pos(s, 2, n); }
    private void t6() {
        acc = acc2 = 0xFFFF2D3D; card = 0xFF15161A; line = 0xFF2C2E35; int K = 0xFF3A3D46;
        zem(0xFF08090B);
        for (int i = 0; i < 18; i++) { da(150 + i * 47, 30, 13, 0xFF1B1D22); dyn = true; if (i < 18 * rp / 7) da(150 + i * 47, 30, 13, i < 9 ? 0xFF1FE06A : i < 14 ? 0xFFFFD23A : acc); dyn = false; }
        dy(saatS, 74, 40, 28, fg, O);
        egik(20, 66, 440, 250, card, K); hiz(240, 268, 220, 370, fg); dyi(hb, 60, 304, 20, acc, S);
        egik(446, 66, 270, 120, acc, 0); dy(r3, 580, 142, 64, BEY, O); tx("DEVİR", 580, 172, 18, BEY); obdYer(446, 66, 270, 120);
        egik(420, 196, 270, 120, card, K); dy(su1, 555, 256, 46, suR != 0 ? suR : fg, O); sa(555, 290, 18, O, dim, 200);
        egik(702, 66, 302, 250, card, K); harita(738, 160, 222, 142, 8); donus(730, 80, 1.02, acc, 0);
        for (int i = 0; i < 2; i++) {
            double a = i == 0 ? 20 : 506;
            egik(a, 328, 498, 76, card, K); yer(EkranCizici.YAKIT, a, 328, 498, 76); 
            dyn = true; tx(AD[i], a + 42, 356, 20, fg, S); if (ad2[i] != AD[i]) ti("kalan", a + 214, 350, 14, dim, G); sii(yt[i], a + 38, 376, 13, 90, dim, S); if (!gid[i].isEmpty()) sig(gid[i], a + 34, 396, 16, 112, fg, S); sig(yk[i], a + 214, 376, 26, 78, az[i] ? red : fg, G); dyn = false;
            for (int q = 0; q < 20; q++) {
                double X = a + 230 + q * 12.2; double[] n = {X + 7, 346, X + 16, 346, X + 4, 386, X - 5, 386};
                pol(line, n); dyn = true; if (q < yy[i] / 5.0) pol(hue(i), n); dyn = false;
            }
        }
        kmS(14, 414, 996, 62, 0, 19, true, 0, 1, 2, 3, 4, 5); bsek = 1; bg = 0; bs = K; bsw = 2; sira(20, 490, 980, 96);
    }

    private void serit7(double a, double w, double d, double ad, boolean sag) {
        rr(a, 20, w, 396, 6, 0xFF101B20); rs(a, 20, w, 396, 6, line, 1.5);
        dyn = true;
        for (int q = -5; q <= 5; q++) {
            double n = Math.round(d / ad) * ad + q * ad, y = 218 - (n - d) / ad * 44;
            if (n < -.01 || y < 34 || y > 402) continue;
            double X = sag ? a + 4 : a + w - 4;
            cz(X, y, X + (sag ? 18 : -18), y, 2, fg);
            if (Math.abs(y - 218) > 38) tx(ad < 1 ? ((int) Math.round(n * 2) / 2) + (Math.round(n * 2) % 2 == 0 ? ",0" : ",5") : "" + Math.round(n), sag ? a + w - 12 : a + 12, y + 7, 20, dim, sag ? G : S);
        }
        dyn = false;
    }
    private void t7() {
        acc = 0xFF29FF9A; acc2 = 0xFF1BA868; dim = 0xFF8AA0A8; card = 0xFF0D1417; line = 0xFF2B3A40;
        zem(0xFF050A0C);
        serit7(20, 120, v, 10, false); serit7(884, 120, rp, .5, true); obdYer(874, 20, 140, 430);
        dyn = true;
        double[] a = {20, 186, 126, 186, 150, 218, 126, 250, 20, 250}, b = {1004, 186, 898, 186, 874, 218, 898, 250, 1004, 250};
        pol(0xFF000000, a); pos(hr(acc), 2.5, a); pol(0xFF000000, b); pos(dr(TUR), 2.5, b);
        sig(hs, 74, 238, 54, 96, hr(acc), O); tx(r1, 950, 233, 44, dr(TUR));
        dyn = false;
        bir(80, 440, 16, dim); ti("x1000 devir", 944, 440, 16, dim);
        da(512, 226, 196, 0xFF0A1216); dh(512, 226, 196, line, 2);
        for (int g = 0; g < 360; g += 10) cz(ux(512, 194, g), uy(226, 194, g), ux(512, g % 30 == 0 ? 180 : 186, g), uy(226, g % 30 == 0 ? 180 : 186, g), 2, fg);
        yuvHarita(512, 226, 168, line, 1.5); pol(acc, 512, 26, 500, 8, 524, 8);
        donus(154, 20, .74, acc, 0); saatT(724, 48, 26, S); sb(796, 130, O, 18);
        for (int i = 0; i < 2; i++) {
            double q = i == 0 ? 176 : 724; yer(EkranCizici.YAKIT, q - 6, 290, 160, 124);
            rr(q, 300, 22, 110, 4, line); dyn = true; double h = 110 * yy[i] / 100.0; rr(q, 410 - h, 22, h, 4, hue(i));
            ti(ad2[i], q + 34, 318, 16, dim, S); sig(yk[i], q + 34, 348, 25, 112, hue(i), S); sig(gid[i], q + 34, 370, 16, 112, fg, S); sii(yt[i], q + 34, 390, 13, 112, dim, S); dyn = false;
        }
        kmS(160, 430, 704, 60, 0, 18, true, 0, 1, 2, 3, 4, 5); br = 4; bs = line; sira(14, 502, 996, 84);
    }

    private void t8() {
        fg = 0xFFC8FFD9; acc = 0xFF2BFF88; acc2 = 0xFF1FA85C; dim = 0xFF5FAE80; lpg = 0xFF2BFF88; ben = 0xFFD8FF3A; card = 0xFF06150D; line = 0xFF14402A; ic = acc;
        zem(rg(512, 240, 640, rk(0xFF06180F, 0xFF010503), 0, 1));
        yuvHarita(512, 236, 218, acc, 2);
        dyn = true;
        da(512, 236, 218, 0x382BFF88);
        double tar = e.simdi / 25 % 360;
        for (int i = 0; i < 10; i++) if (!yok()) { p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor((6 + i * 7) << 24 | 0x2BFF88); yol.reset(); double g = tar + i * 6;
            yol.moveTo(512, 236); yol.lineTo((float) ux(512, 217, g), (float) uy(236, 217, g)); yol.lineTo((float) ux(512, 219, g + 3), (float) uy(236, 219, g + 3)); yol.lineTo((float) ux(512, 217, g + 6), (float) uy(236, 217, g + 6)); yol.close(); c.drawPath(yol, p); }
        for (int r = 54; r < 218; r += 54) dh(512, 236, r, 0x902BFF88, 1.4);
        cz(294, 236, 730, 236, 1.2, 0x902BFF88); cz(512, 18, 512, 454, 1.2, 0x902BFF88);
        dyn = false;
        hiz(150, 170, 150, 250, acc); bir(150, 204, 18, dim); cub(34, 224, 232, 10, v / 200, hr(acc), line);
        dy(r3, 150, 296, 54, dr(fg), O); ti("devir/dk", 150, 322, 16, dim); obdYer(30, 245, 240, 120); sa(150, 362, 16, O, fg, 240);
        for (int i = 0; i < 2; i++) {
            double a = i == 0 ? 830 : 940; yer(EkranCizici.YAKIT, a - 52, 48, 104, 312);
            for (int q = 0; q < 16; q++) { rr(a - 36, 250 - q * 13, 72, 9, 1, line); dyn = true; if (q < 16 * yy[i] / 100.0) rr(a - 36, 250 - q * 13, 72, 9, 1, hue(i)); dyn = false; }
            dyn = true; sig(yk[i], a, 290, 24, 104, az[i] ? red : fg, O); ti(ad2[i], a, 311, 15, dim); sig(gid[i], a, 334, 16, 104, fg, O); sii(yt[i], a, 354, 13, 106, dim, O); dyn = false;
        }
        saatT(885, 36, 26, O); donus(24, 382 - 4, .8, acc, 0);
        kmL(28, 440, 250, 62, 15, 0, 1); kmL(746, 376, 250, 124, 15, 2, 3, 4, 5); br = 4; bs = line; sira(14, 508, 996, 80);
    }

    private void t9() {
        acc = 0xFF8B7BFF; acc2 = 0xFF6D5CFF; card = 0xFF1A1B22; line = 0xFF30323D;
        zem(0xFF0C0D11);
        rr(14, 14, 300, 230, 26, lg(14, 14, 314, 244, 0xFF6D5CFF, 0xFF3D2FC4));
        dyn = true; if (asti) rr(14, 14, 300, 230, 26, 0xFFC62828); sig(hs, 36, 170, 150, 216, BEY, S); ti(hb, 38, 214, 20, 0xFFD8D3FF, S); dyn = false;
        rr(268, 40, 20, 180, 10, 0x33FFFFFF); dyn = true; double y = 180 * v / 200; if (y > 1) rr(268, 220 - Math.max(20, y), 20, Math.max(20, y), 10, BEY); dyn = false;
        harita(326, 14, 372, 230, 26); donus(334, 22, .92, acc, 0xDC0C0D11);
        rr(710, 14, 144, 109, 26, card); dy(saatS, 782, 70, 36, fg, O); dyi(e.tarih, 782, 98, 15, dim, O);
        rr(866, 14, 144, 109, 26, card); dy(su1, 938, 70, 36, suR != 0 ? suR : TUR, O); sa(938, 98, 15, O, dim, 132);
        rr(710, 135, 300, 109, 26, card); dy(r3, 730, 206, 48, dr(fg), S); ti("devir", 990, 206, 16, dim, G); obdYer(710, 135, 300, 109);
        for (int i = 0; i < 14; i++) { rr(730 + i * 18.8, 222, 14, 8, 3, line); dyn = true; if (i < 14 * rp / 7) rr(730 + i * 18.8, 222, 14, 8, 3, dr(acc)); dyn = false; }
        rr(14, 256, 242, 226, 26, card); yHal(0, 135, 342, 60, 15, 26); rr(268, 256, 242, 226, 26, card); yHal(1, 389, 342, 60, 15, 26);
        rr(522, 256, 488, 226, 26, card); kmL(546, 266, 440, 206, 16, 0, 1, 2, 3, 4, 5); br = 26; sira(14, 496, 996, 92);
    }

    private void t10() {
        acc = 0xFFFFD23A; acc2 = 0xFFFF9A1F; card = 0xFF141414; line = 0xFF333333;
        zem(0xFF090909); rr(0, 0, 1024, 132, 0, 0xFF151515);
        dyn = true;
        int orta = Math.round(v);
        for (int q = -40; q <= 40; q++) {
            int n = orta + q; double X = 512 + (n - v) * 13; boolean m = n % 10 == 0;
            if (n < 0) continue;
            cz(X, 0, X, m ? 46 : n % 5 == 0 ? 32 : 20, m ? 3 : 1.5, m ? fg : 0xFF777777);
            if (m && Math.abs(X - 512) > 100) tx("" + n, X, 86, 30, 0xFFAAAAAA);
        }
        int kr = hr(acc); rr(432, -16, 160, 170, 22, kr); sig(hs, 512, 108, 96, 146, ters(kr), O); tx(hb, 512, 138, 17, ters(kr)); pol(kr, 496, 153, 528, 153, 512, 174);
        dyn = false;
        harita(262, 186, 500, 196, 20); donus(272, 194, .92, acc, 0xDB090909); dyi(e.tarih, 130, 160, 16, dim, O); dy(saatS, 512, 434, 26, fg, O);
        yHal(0, 130, 246, 66, 15, 26); yHal(1, 894, 246, 66, 15, 26);
        cub(262, 394, 500, 14, rp / 7, dr(acc), line); obdYer(262, 386, 200, 54); dy(r3 + " devir", 262, 432, 17, fg, S); sa(762, 432, 17, G, fg, 190);
        kmS(14, 440, 996, 58, 0, 19, true, 0, 1, 2, 3, 4, 5); br = 12; sira(14, 506, 996, 82);
    }

    private void t11() {
        acc = acc2 = 0xFFFF3B6B; lpg = 0xFF2EE6C5; ben = 0xFFFFD13A; line = 0xFF23232B; card = 0xFF141419; int M = 0xFFA06BFF;
        zem(0xFF060608);
        double[] R = {212, 176, 140, 104}, oran = {v / 200, rp / 7, yy[0] / 100.0, yy[1] / 100.0}; int[] K = {hr(acc), dr(M), hue(0), hue(1)};
        for (int i = 0; i < 4; i++) { dh(256, 240, R[i], 0xFF1A1A21, 28); dyn = true; if (oran[i] > .005) yay(256, 240, R[i], -90, -90 + 359.9 * oran[i], 28, K[i], true); dyn = false; }
        hiz(256, 268, 84, 160, fg); bir(256, 296, 16, dim); saatT(520, 58, 36, S);
        String[] A = {"Hız", "Devir", "LPG", "Benzin"}, B = {hs + " km/sa", r3 + " /dk", yk2[0] + " · " + yl[0], yk2[1] + " · " + yl[1]};
        for (int i = 0; i < 4; i++) { double y = 100 + i * 44; ti(A[i], 552, y, 19, dim, S); dyn = true; da(530, y - 6, 9, K[i]); sig(B[i], 1000, y, 21, 340, i > 1 && az[i - 2] ? red : fg, G); dyn = false; }
        obdYer(520, 118, 484, 40); yer(EkranCizici.YAKIT, 520, 162, 484, 90);
        dyn = true; sig("LPG " + kis[0], 520, 259, 15, 260, fg, S); sig("Benzin " + kis[1], 520, 277, 15, 260, fg, S); dyn = false; sa(1000, 268, 15, G, dim, 210);
        harita(520, 282, 484, 180, 22); donus(530, 290, .92, acc, 0xDB060608);
        kmS(14, 464, 996, 46, 0, 17, true, 0, 1, 2, 3, 4, 5); br = 37; bk = .95; bz = 12; sira(24, 516, 976, 74);
    }

    // yedi parçalı rakam
    private static final String[] PAR = {"abcdef", "bc", "abged", "abgcd", "fgbc", "afgcd", "afgedc", "abc", "abcdefg", "abcdfg"};
    private void parca(double p0, double q, boolean yatay, double w, double h, double k, int r) {
        double g = k * .12, x2 = p0 + w, a = q + h / 2;
        if (yatay) pol(r, p0 + g + k / 2, q, x2 - g - k / 2, q, x2 - g, q + k / 2, x2 - g - k / 2, q + k, p0 + g + k / 2, q + k, p0 + g, q + k / 2);
        else pol(r, p0, q + g + k / 2, p0 + k / 2, q + g, p0 + k, q + g + k / 2, p0 + k, a - g - k / 2, p0 + k / 2, a - g, p0, a - g - k / 2);
    }
    private void seg(String s, double a, double b, double h, int r, int iz) {
        boolean ilk = dyn; dyn = true;
        double w = h * .55, k = h * .11, x = a;
        for (int j = 0; j < s.length(); j++) {
            char ch = s.charAt(j);
            if (ch == ':') { rr(x + k * .2, b + h * .28, k, k, 0, r); rr(x + k * .2, b + h * .62, k, k, 0, r); x += k * 2.4; continue; }
            String m = ch >= '0' && ch <= '9' ? PAR[ch - '0'] : ch == '-' ? "g" : "";
            for (char q = 'a'; q <= 'g'; q++) {
                int d = m.indexOf(q) >= 0 ? r : iz;
                switch (q) {
                    case 'a': parca(x, b - k / 2, true, w, h, k, d); break;
                    case 'g': parca(x, b + h / 2 - k / 2, true, w, h, k, d); break;
                    case 'd': parca(x, b + h - k / 2, true, w, h, k, d); break;
                    case 'f': parca(x - k / 2, b, false, w, h, k, d); break;
                    case 'b': parca(x + w - k / 2, b, false, w, h, k, d); break;
                    case 'e': parca(x - k / 2, b + h / 2, false, w, h, k, d); break;
                    default: parca(x + w - k / 2, b + h / 2, false, w, h, k, d);
                }
            }
            x += w + k * 2;
        }
        dyn = ilk;
    }
    private void t12() {
        fg = acc = lpg = ic = 0xFF4DFFD2; acc2 = 0xFFFFB52E; dim = 0xFF2AA58A; ben = 0xFFFFB52E; card = 0xFF04120F; line = 0xFF0D3A31;
        zem(0xFF010605); rr(12, 12, 1000, 478, 18, 0xFF02100D); rs(12, 12, 1000, 478, 18, line, 3);
        for (int i = 0; i < 46; i++) {
            double h = 24 + Math.pow(i / 46.0, 1.7) * 130, X = 36 + i * 20.7;
            rr(X, 180 - h, 15, h, 0, 0xFF0A2A24); dyn = true; if (i < 46 * rp / 7) rr(X, 180 - h, 15, h, 0, i > 38 ? red : acc); dyn = false;
        }
        for (int i = 0; i < 8; i++) tx("" + i, 38 + i * 134, 202, 16, dim, S);
        tx("x1000 DEVİR", 44, 52, 17, dim, S); obdYer(20, 20, 984, 186); sa(44, 78, 16, S, dim, 300);
        seg(hs.length() < 3 ? "  ".substring(hs.length() - 1) + hs : hs, 44, 244, 126, hr(acc), 0xFF06211C); bir(358, 364, 17, dim);
        seg(saatS, 806, 232, 46, 0xFFFFB52E, 0xFF1A1204); dyi(e.tarih, 990, 306, 15, dim, G); donus(396, 222, 1.15, ben, 0);
        for (int i = 0; i < 2; i++) {
            double a = i == 0 ? 400 : 700; yer(EkranCizici.YAKIT, a - 6, 318, 282, 90); tx(i == 0 ? "LPG" : "BENZİN", a, 340, 17, dim, S);
            for (int q = 0; q < 18; q++) { rr(a + q * 15, 352, 11, 28, 1, line); dyn = true; if (q < 18 * yy[i] / 100.0) rr(a + q * 15, 352, 11, 28, 1, hue(i)); dyn = false; }
            dyn = true; sig(yk2[i], a + 270, 340, 22, 190, hue(i), G); yAlt2(i, a, 402, 15, 270); dyn = false;
        }
        kmS(24, 420, 976, 60, 0, 19, true, 0, 1, 2, 3, 4, 5); br = 4; bs = line; sira(14, 500, 996, 88);
    }

    private void t13() {
        acc = BEY; acc2 = 0xFFE0162B; card = 0xFF17181B; line = 0xFF33363C; red = 0xFFFF2A3C;
        zem(lg(0, 0, 0, 600, 0xFF1B1C20, 0xFF0A0A0C));
        double[][] m = {{168, 250, 146}, {856, 250, 146}, {512, 222, 186}};
        for (double[] q : m) { da(q[0], q[1], q[2] + 7, lg(q[0], q[1] - q[2], q[0], q[1] + q[2], 0xFF8B9099, 0xFF2A2D33, 0xFF666B73)); da(q[0], q[1], q[2], 0xFF101114); }
        Ko d = ko(); d.w = 6; d.kir = 6; d.sz = 21; d.ib = true; d.i0 = 62; d.iw = 5; d.dolu = false; kad(168, 250, 146, 7, 1, 2, rp, d); obdYer(22, 104, 280, 292);
        dy(r1, 168, 266, 44, dr(fg), O); ti("x1000 devir", 168, 290, 13, dim);
        yay(856, 250, 137, 150, 390, 12, line); yay(856, 250, 114, 150, 390, 12, line); yer(EkranCizici.YAKIT, 710, 104, 292, 292);
        dyn = true; yay(856, 250, 137, 150, 150 + 2.4 * yy[0], 12, hue(0)); yay(856, 250, 114, 150, 150 + 2.4 * yy[1], 12, hue(1));
        sig("LPG " + yk2[0], 856, 224, 19, 180, hue(0), O); sig(gid[0], 856, 245, 17, 180, fg, O); sii(yt[0], 856, 262, 13, 180, dim, O);
        sig("Benzin " + yk2[1], 856, 292, 19, 180, hue(1), O); sig(gid[1], 856, 313, 17, 180, fg, O); sii(yt[1], 856, 330, 13, 160, dim, O); dyn = false;
        da(512, 222, 186, rg(512, 222, 186, rk(0xFF0B0C0E, 0xFF15171A, 0xFF2A2D33), 0, .7f, 1));
        Ko o = ko(); o.w = 8; o.izR = 0xFFE0162B; o.dolu = false; o.sz = 21; o.ib = true; o.i0 = 92; o.iw = 7; kad(512, 222, 186, 200, 20, 4, v, o);
        hiz(512, 250, 92, 170, fg); bir(512, 164, 16, dim); donus(424, 292, .74, fg, 0, 206);
        saatT(24, 46, 28, S); sa(1000, 44, 17, G, fg, 260); kmS(14, 440, 996, 56, card, 19, true, 0, 1, 2, 3, 4, 5); sira(14, 506, 996, 82);
    }

    private void altiDolu(double a, double b, double R, double oran, int r) {
        dyn = true;
        if (!yok()) {
            c.save(); double[] n = alti(a, b, R); yol.reset();
            for (int i = 0; i < 12; i += 2) if (i == 0) yol.moveTo((float) n[0], (float) n[1]); else yol.lineTo((float) n[i], (float) n[i + 1]);
            yol.close(); c.clipPath(yol); rr(a - R, b + R - 2 * R * oran, 2 * R, 2 * R, 0, r); c.restore();
        }
        dyn = false;
    }
    private void t14() {
        acc = 0xFFFFB300; acc2 = 0xFFFF8A00; card = 0xFF1C1609; line = 0xFF4A3A12; lpg = 0xFF5CD0FF; int Z = 0xFF171208;
        zem(0xFF0B0903);
        pol(Z, alti(212, 214, 196)); altiDolu(212, 214, 184, v / 200, 0x24FFB300); pos(acc, 5, alti(212, 214, 196));
        hiz(212, 250, 150, 280, fg); bir(212, 292, 20, dim); dy(saatS, 212, 96, 28, acc, O); dyi(e.tarih, 212, 330, 16, dim, O);
        pol(Z, alti(480, 112, 98)); pos(line, 3, alti(480, 112, 98)); dy(r3, 480, 118, 38, dr(fg), O); ti("devir/dk", 480, 144, 15, dim); obdYer(396, 14, 168, 400);
        pol(Z, alti(480, 316, 98)); pos(line, 3, alti(480, 316, 98)); dy(su1, 480, 318, 40, suR != 0 ? suR : fg, O); sa(480, 344, 15, O, dim, 150);
        for (int i = 0; i < 2; i++) {
            double b = i == 0 ? 112 : 316;
            pol(Z, alti(656, b, 98)); altiDolu(656, b, 92, yy[i] / 100.0, (hue(i) & 0xFFFFFF) | 0x48000000); yer(EkranCizici.YAKIT, 572, b - 98, 168, 196);
            dyn = true; pos(hue(i), 4, alti(656, b, 98)); ti(ad2[i], 656, b - 38, 15, dim); sig(yk[i], 656, b + 4, 31, 140, az[i] ? red : fg, O); sig(gid[i], 656, b + 27, 16, 140, fg, O); sii(yt[i], 656, b + 47, 12, 116, dim, O); dyn = false;
        }
        kendi = true; harita(756, 20, 254, 280, 0, new double[]{778, 20, 988, 20, 1010, 42, 1010, 278, 988, 300, 778, 300, 756, 278, 756, 42}, line, 2);
        atif(883, 294); donus(758, 312, 1.04, acc, 0); kmS(14, 424, 996, 60, Z, 19, true, 0, 1, 2, 3, 4, 5); bsek = 2; bs = line; sira(14, 496, 996, 96);
    }

    private void t15() {
        acc = acc2 = 0xFF35C2FF; line = 0xFF29394A; int C = 0xD9060B12;
        zem(lg(0, 0, 0, 600, 0xFF1A2430, 0xFF1A2430, 0xFF0C1219)); rr(0, 0, 1024, 250, 0, lg(0, 0, 0, 250, 0xFF0A1424, 0xFF35506E, 0xFFC98A5A));
        pol(0xFF18222F, 0, 250, 140, 170, 260, 232, 420, 150, 600, 240, 760, 160, 900, 226, 1024, 180, 1024, 260, 0, 260);
        pol(0xFF2A333D, 470, 250, 554, 250, 930, 600, 94, 600); cz(470, 250, 94, 600, 4, 0xFFFFD23A); cz(554, 250, 930, 600, 4, 0xFFFFD23A);
        dyn = true;
        double kay = e.hiz > 1 ? e.simdi % 1000 / 1000.0 : 0;
        for (int i = 0; i < 7; i++) {
            double k1 = Math.pow(Math.min(1, (i + kay) / 7), 1.9), k2 = Math.pow(Math.min(1, (i + kay + .5) / 7), 1.9), y1 = 250 + 350 * k1, y2 = 250 + 350 * k2, w1 = 1.5 + 9 * k1, w2 = 1.5 + 9 * k2;
            if (y2 > 490) break;
            pol(BEY, 512 - w1, y1, 512 + w1, y1, 512 + w2, y2, 512 - w2, y2);
        }
        if (e.donus != null) {
            da(512, 372, 72, 0xC0060B12); okCiz(512, 372, .9, acc); rr(372, 180, 280, 104, 20, 0xB0060B12);
            sig(e.donusYol, 512, 230, 46, 260, BEY, O); sii(e.donus.yazi() + (e.donus.ad.isEmpty() ? "" : " · " + e.donus.ad), 512, 254, 18, 264, 0xFFE6EDF4, O); sii(e.hedef, 512, 275, 16, 264, 0xFFB9C7D6, O);
            yer(EkranCizici.HEDEF, 372, 180, 280, 270);
        } else donus(yolVar() ? 370 : 402, 190, 1.2, acc, 0xB0060B12);
        dyn = false;
        rr(18, 18, 270, 190, 24, C); hiz(150, 138, 122, 240, fg); bir(150, 168, 16, dim); cub(40, 182, 226, 10, rp / 7, dr(TUR), line); obdYer(30, 172, 246, 32);
        rr(18, 220, 270, 254, 24, C); kmL(38, 228, 230, 236, 15, 0, 1, 2, 3, 4, 5);
        rr(736, 18, 270, 56, 24, C); saatT(871, 57, 28, O); rr(736, 86, 270, 214, 24, C); yBar(0, 756, 98, 230, 14, 0); yBar(1, 756, 194, 230, 14, 0);
        rr(736, 312, 270, 162, 20, C); harita(744, 320, 254, 118, 14); sa(871, 462, 16, O, fg, 240); rr(14, 492, 996, 98, 24, C); bd = 1; sira(22, 498, 980, 86);
    }

    private void t16() {
        fg = 0xFF15171A; dim = 0xFF6E747C; acc = fg; acc2 = 0xFFE0442B; lpg = 0xFF1C6FD6; ben = 0xFFD28A00; line = 0xFFDFE1E4; card = BEY; ic = fg; red = 0xFFD02A20;
        zem(0xFFFAFAFA);
        dyn = true; sig(hs, 24, 250, 260, 340, hr(fg), S); ti(hb, 36, 292, 22, dim, S); dyn = false;
        rr(36, 314, 300, 3, 0, line); dyn = true; rr(36, 313, 300 * v / 200, 5, 0, hr(fg)); dyn = false;
        dy(r3 + " devir", 36, 356, 22, dr(fg), S); sa(36, 388, 18, S, fg, 310); obdYer(30, 330, 320, 70);
        cz(380, 30, 380, 460, 1.5, line); saatT(410, 72, 42, S); donus(404, 96, 1.16, acc2, 0); harita(410, 188, 280, 262, 12);
        cz(716, 30, 716, 460, 1.5, line);
        for (int i = 0; i < 2; i++) {
            double b = i == 0 ? 60 : 170; yer(EkranCizici.YAKIT, 738, b - 20, 264, 100); rr(744, b + 50, 252, 4, 0, line);
            dyn = true; ti(ad2[i], 744, b, 17, dim, S); sig(yk[i], 744, b + 36, 34, 150, az[i] ? red : fg, S); sii(yl[i], 996, b + 34, 16, 100, dim, G); rr(744, b + 49, 252 * yy[i] / 100.0, 6, 0, hue(i)); if (!gid[i].isEmpty()) { tx(gid[i], 744, b + 76, 18, fg, S); ti(al[i], 996, b + 75, 14, dim, G); } dyn = false;
        }
        kmL(744, 266, 252, 200, 15, 0, 1, 2, 3, 4, 5); cz(20, 484, 1004, 484, 1.5, line); bd = 1; bk = 1.1; sira(14, 492, 996, 96);
    }

    private void t17() {
        acc = acc2 = 0xFF4F8CFF; card = 0xFF171B26; line = 0xFF2C3345;
        zem(0xFF0D1018); rr(0, 0, 214, 600, 0, 0xFF141826); int[] L = {0, 1, 2, 3, 4, 8, 9};
        for (int i = 0; i < 7; i++) { double y = 84 + i * 62; if (i == 0) rr(12, y, 190, 54, 14, acc2); sim(L[i], 44, y + 27, .95, i == 0 ? BEY : renk(L[i])); sig(dad(L[i]), 76, y + 34, 19, 118, BEY, S); basYer(L[i], 12, y, 190, 54, 14); }
        saatT(107, 54, 32, O);
        for (int i = 0; i < 3; i++) { rr(12 + i * 65, 530, 60, 56, 14, card); sim(5 + i, 42 + i * 65, 558, 1, BEY); basYer(5 + i, 12 + i * 65, 530, 60, 56, 14); }
        Ko o = ko(); o.w = 22; o.izR = 0xFF1D2333; o.yuv = true; o.ciz = false; o.sz = 16; o.sd = .13; o.renk = hr(acc); kad(400, 214, 180, 200, 20, 2, v, o);
        hiz(400, 240, 110, 210, fg); bir(400, 270, 17, dim); dy(r3 + " devir", 400, 352, 20, dr(fg), O); sa(400, 380, 16, O, dim, 200); obdYer(300, 326, 200, 64);
        harita(604, 16, 404, 220, 22); donus(612, 24, .92, acc, 0xDB0D1018); rr(604, 248, 196, 170, 22, card); yHal(0, 702, 312, 46, 14, 22); rr(812, 248, 196, 170, 22, card); yHal(1, 910, 312, 46, 14, 22);
        rr(230, 430, 778, 156, 22, card); kmS(230, 436, 778, 70, 0, 24, false, 0, 1, 2); kmS(230, 508, 778, 70, 0, 24, false, 3, 4, 5);
    }

    private void t18() {
        acc = 0xFFFFCF5A; acc2 = 0xFFFF7A5A; card = 0xC01E0E28; line = 0xFF5A3A5E; dim = 0xFFD5B7C8; lpg = 0xFF7FD4FF;
        zem(lg(0, 0, 0, 600, 0xFF1D1038, 0xFF5B2456, 0xFFD9593F)); da(512, 430, 300, rg(512, 430, 300, rk(0x59FFDC82, 0x00FF8C50), 0, 1));
        Ko o = ko(); o.s = 180; o.n = 180; o.w = 26; o.izR = 0x8C14081E; o.sz = 23; o.sd = .15; o.ib = true; o.i0 = 225; o.iw = 7; o.ir = BEY; o.renk = hr(0xFFFFB45A); kad(512, 416, 330, 200, 20, 4, v, o);
        for (int i = 0; i < 28; i++) { double a = ux(512, 190, 180 + i * 6.6), b = uy(416, 190, 180 + i * 6.6); da(a, b, 4, 0x38FFFFFF); dyn = true; if (i < 4 * rp) da(a, b, 4, i > 23 ? red : BEY); dyn = false; }
        hiz(512, 340, 140, 280, BEY); bir(512, 372, 20, dim); dy(r3 + " devir", 512, 402, 18, BEY, O); obdYer(400, 380, 224, 32);
        rr(16, 16, 224, 170, 22, card); donus(18, 20, .92, acc, 0); harita(26, 92, 204, 86, 12); rr(784, 16, 224, 150, 22, card); saatT(896, 58, 30, O); sb(896, 96, O, 18);
        rr(16, 300, 150, 186, 22, card); yHal(0, 91, 366, 46, 13, 22); rr(858, 300, 150, 186, 22, card); yHal(1, 933, 366, 46, 13, 22);
        kmS(176, 426, 672, 60, card, 17, true, 0, 1, 2, 3, 4, 5); br = 22; bd = 0xCC1E0E28; sira(14, 498, 996, 90);
    }

    private void t19() {
        acc = 0xFF00E0A4; acc2 = 0xFF0095D8; card = 0xFF10161B; line = 0xFF1F2A32;
        zem(0xFF070B0E);
        float s = 0; try { s = e.obd == null ? 0 : Float.parseFloat(e.obd[1].replace("°", "")) / 130; } catch (NumberFormatException ignored) { }
        String[] A = {"Hız", "Devir", "LPG", "Benzin", "Su"}, B = {hs, r1, yn[0], yn[1], su1}, C = {hb, "x1000", ya[0], ya[1], ""};
        double[] D = {v / 200, rp / 7, yy[0] / 100.0, yy[1] / 100.0, Math.max(0, Math.min(1, s))}; int[] R = {hr(acc), dr(TUR), hue(0), hue(1), suR != 0 ? suR : 0xFFFF6A5A};
        for (int i = 0; i < 5; i++) {
            double X = 20 + i * 112, h = 330 * D[i];
            rr(X, 20, 96, 330, 20, card); dyn = true; if (h > 1) rr(X, 350 - Math.max(h, 40), 96, Math.max(h, 40), 20, lg(0, 350 - h, 0, 350, R[i], (R[i] & 0xFFFFFF) | 0x66000000)); dyn = false;
            for (int q = 1; q < 10; q++) cz(X + 82, 20 + q * 33, X + 92, 20 + q * 33, 1.5, 0x66FFFFFF);
            dyn = true; sig(B[i], X + 48, 204, i == 0 ? 52 : 38, 84, BEY, O); sii(C[i], X + 48, 228, 15, 88, BEY, O); dyn = false; tx(A[i], X + 48, 376, 18, fg);
        }
        for (int i = 0; i < 2; i++) { dyn = true; sig(gid[i], 292 + i * 112, 399, 16, 106, fg, O); sii(yt[i], 292 + i * 112, 418, 13, 108, dim, O); dyn = false; }
        dyi(ak, 516, 398, 14, dim, O); if (e.ariza) dy("! Arıza", 516, 418, 15, red, O);
        yer(EkranCizici.YAKIT, 240, 20, 216, 400); obdYer(132, 20, 96, 370); obdYer(468, 20, 96, 400);
        saatT(600, 56, 34, S); harita(596, 76, 412, 220, 22); donus(604, 84, .92, acc, 0xDB070B0E); rr(596, 308, 412, 124, 22, card); kmL(612, 312, 180, 116, 14, 0, 1, 2); kmL(816, 312, 180, 116, 14, 3, 4, 5);
        cz(20, 452, 1004, 452, 1.5, line); br = 20; bk = 1.25; sira(14, 472, 996, 114);
    }

    private void t20() {
        acc = 0xFF00C2FF; acc2 = 0xFF0077FF; card = 0xFF0F1722; line = 0xFF25364A;
        zem(lg(0, 0, 0, 600, 0xFF0C1420, 0xFF04070B));
        Ko o = ko(); o.s = 270; o.n = 87; o.w = 22; o.sz = 22; o.sd = .15; o.ib = true; o.i0 = 210; o.iw = 7; o.renk = hr(acc); kad(6, 490, 392, 200, 20, 4, v, o); hiz(118, 450, 116, 206, fg); bir(112, 482, 18, dim);
        Ko d = ko(); d.s = 270; d.n = -87; d.w = 22; d.sz = 24; d.sd = .15; d.ib = true; d.i0 = 210; d.iw = 7; d.renk = dr(TUR); kad(1018, 490, 392, 7, 1, 5, rp, d); dy(r1, 914, 450, 92, dr(fg), O); ti("x1000 devir", 914, 482, 16, dim); obdYer(740, 220, 284, 280);
        saatT(512, 50, 36, O); harita(362, 66, 300, 154, 20); donus(388, 226, 1.04, acc, 0); yHal(0, 448, 356, 46, 13, 22); yHal(1, 576, 356, 46, 13, 22);
        kmL(24, 8, 230, 80, 15, 0, 1, 2); kmL(770, 8, 230, 80, 15, 3, 4, 5); sa(512, 480, 16, O, fg, 220); sira(14, 508, 996, 82);
    }

    private void tambur(String s, int hane, double a, double b, double w, double h, double z) {
        while (s.length() < hane) s = "0" + s;
        for (int i = 0; i < hane; i++) {
            double X = a + i * (w + 6);
            rr(X, b, w, h, 8, lg(0, b, 0, b + h, 0xFF050505, 0xFF33302B, 0xFF474239, 0xFF33302B, 0xFF050505)); rs(X, b, w, h, 8, 0xFF000000, 1.5);
            dyn = true; tx(s.substring(i, i + 1), X + w / 2, b + h / 2 + z * .36, z, 0xFFF7ECD8); dyn = false;
        }
    }
    private void t21() {
        acc = acc2 = 0xFFE8B04A; card = 0xFF1D1A17; line = 0xFF3B352D; dim = 0xFFA99A84; int K = 0xFF5A5040;
        zem(lg(0, 0, 0, 600, 0xFF2A2622, 0xFF12100E));
        double[][] q = {{20, 20, 420, 300}, {20, 332, 420, 144}, {454, 20, 270, 216}, {738, 20, 266, 104}, {738, 136, 266, 100}, {454, 248, 268, 110}, {736, 248, 268, 110}, {454, 370, 550, 106}};
        for (double[] n : q) { rr(n[0], n[1], n[2], n[3], 24, card); rs(n[0], n[1], n[2], n[3], 24, K, 2); }
        tambur(e.gps ? hs : "---", 3, 46, 52, 116, 190, 140); bir(230, 284, 20, hr(dim)); cub(46, 296, 368, 8, v / 200, hr(acc), line);
        tambur(e.toplam.replace(".", "").replaceAll(",.*", ""), 6, 46, 352, 54, 62, 42); ti("Gösterge (km)", 226, 456, 17, dim); yer(EkranCizici.YOLCULUK, 20, 332, 420, 144);
        harita(464, 30, 250, 124, 16); donus(462, 158, 1, acc, 0, 250); tambur(e.obd == null ? "----" : r3.replace(".", ""), 4, 762, 34, 50, 56, 36); ti("devir/dk", 871, 113, 15, dim); obdYer(738, 20, 266, 104);
        saatT(871, 178, 30, O); sa(871, 214, 18, O, fg, 240); yBar(0, 474, 262, 228, 12, 0); yBar(1, 756, 262, 228, 12, 0);
        kmS(454, 374, 550, 50, 0, 19, false, 0, 1, 2); kmS(454, 422, 550, 50, 0, 19, false, 4, 5); br = 18; bs = K; sira(14, 490, 996, 98);
    }

    private void t22() {
        fg = acc = lpg = ben = ic = 0xFF8DFFB0; acc2 = 0xFF2F8F55; dim = 0xFF4FBF78; card = 0xFF000000; line = 0xFF1C5A34;
        zem(0xFF000000);
        hiz(512, 246, 240, 420, fg); bir(512, 286, 22, dim); saatT(512, 40, 28, O);
        yay(512, 210, 290, 160, 215, 4, line); yay(512, 210, 290, -35, 20, 4, line);
        dyn = true; yay(512, 210, 290, 160, 160 + 55 * v / 200, 8, hr(fg)); yay(512, 210, 290, 20 - 55 * rp / 7, 20, 8, dr(fg)); dyn = false;
        dy(r3, 900, 204, 40, dr(fg), O); ti("devir/dk", 900, 230, 16, dim); obdYer(810, 160, 190, 170); sb(900, 284, O, 18);
        if (e.donus != null) {
            dyn = true; okCiz(112, 170, 1, fg); sig(e.donusYol, 112, 276, 36, 200, fg, O); sii(yolAd(), 112, 302, 16, 200, dim, O); yer(EkranCizici.HEDEF, 10, 90, 205, 225); dyn = false;
        } else donus(20, 160, .86, fg, 0, 222);
        for (int i = 0; i < 2; i++) {
            double a = i == 0 ? 250 : 540; yer(EkranCizici.YAKIT, a - 6, 326, 248, 76); ti(AD[i], a, 350, 18, dim, S);
            dyn = true; sig(yk2[i], a + 234, 350, 22, 170, az[i] ? red : fg, G); yAlt2(i, a, 396, 14, 234); dyn = false;
            for (int q = 0; q < 20; q++) { rs(a + q * 11.8, 360, 8, 14, 0, line, 1); dyn = true; if (q < yy[i] / 5.0) rr(a + q * 11.8, 360, 8, 14, 0, hue(i)); dyn = false; }
        }
        kmS(20, 416, 984, 62, 0, 19, true, 0, 1, 2, 3, 4, 5); br = 6; bs = line; sira(14, 494, 996, 92);
    }

    private void t23() {
        acc = 0xFF5EE1FF; acc2 = 0xFF5E7BFF; card = 0xFF141A30; line = 0xFF2A3358;
        zem(rg(512, 300, 660, rk(0xFF141B36, 0xFF04060F), 0, 1)); for (int i = 0; i < 90; i++) da(i * 197 % 1024, i * 331 % 600, .6 + i % 3 * .5, 0x80FFFFFF);
        dh(512, 300, 262, line, 1.5); kendi = true; harita(362, 150, 300, 300, 150, null, acc, 3);
        yay(512, 300, 176, 150, 390, 14, line); yay(512, 300, 196, 150, 390, 8, line);
        dyn = true; if (v > .5) yay(512, 300, 176, 150, 150 + 240 * v / 200, 14, hr(acc), true); if (rp > .02) yay(512, 300, 196, 150, 150 + 240 * rp / 7, 8, dr(TUR), true); rr(424, 366, 176, 88, 26, 0xDC04060F); dyn = false;
        hiz(512, 428, 66, 160, fg); bir(512, 447, 13, dim); atif(512, 470); dy(r3 + " devir", 512, 520, 18, dr(TUR), O); obdYer(430, 498, 164, 34);
        double[] G1 = {128, 154, 180, 206, 232, -52, -26, 0, 26, 52};
        for (int i = 0; i < 10; i++) { double a = ux(512, 262, G1[i]), b = uy(300, 262, G1[i]); String s = dad(i); da(a, b, 38, card); dh(a, b, 38, 0xFF4A5A94, 2); sim(i, a, b - (s.isEmpty() ? 0 : 7), .85, renk(i)); if (!s.isEmpty()) sii(s, a, b + 23, 12, 58, fg, O); basYer(i, a - 38, b - 38, 76, 76, 38); }
        donus(14, 22, 1, acc, 0); saatT(1004, 60, 34, G); sb(1000, 96, G, 17); yHal(0, 100, 206, 56, 15, 26); yHal(1, 924, 206, 56, 15, 26);
        kmL(20, 340, 176, 200, 14, 0, 1, 2); kmL(828, 340, 176, 200, 14, 3, 4, 5);
    }

    private void kucuk24(double a, double b, double mx, double ad, double d, String s, String n, int r) {
        da(a, b, 56, 0xFF171C24); dh(a, b, 56, 0xFF5A5040, 2); ti(s, a, b + 34, 14, dim); dy(n, a, b - 16, 17, r, O);
        Ko o = ko(); o.w = 2; o.iz = o.dolu = o.say = false; o.ib = true; o.i0 = -6; o.iw = 3; o.ir = acc; kad(a, b, 54, mx, ad, 2, d, o); dyn = true; da(a, b, 5, acc); dyn = false;
    }
    private void t24() {
        acc = acc2 = 0xFFD9B26A; card = 0xFF15181D; line = 0xFF363C46; red = 0xFFE25545; int K = 0xFF5A5040;
        zem(rg(300, 240, 760, rk(0xFF20252D, 0xFF07090C), 0, 1)); da(300, 244, 236, lg(80, 20, 520, 470, 0xFFF2E3BD, 0xFF8D6F35, 0xFFEAD39B, 0xFF6E5528)); da(300, 244, 222, 0xFF0B0E13);
        Ko o = ko(); o.w = 3; o.iz = o.dolu = false; o.sz = 21; o.sd = .17; kad(300, 244, 220, 200, 20, 5, v, o);
        kucuk24(206, 206, 7, 1, rp, "devir", r1, dr(fg)); kucuk24(394, 206, 100, 25, yy[0], "LPG", yn[0], az[0] ? red : fg); kucuk24(300, 350, 100, 25, yy[1], "Benzin", yn[1], az[1] ? red : fg);
        obdYer(150, 150, 112, 112); yer(EkranCizici.YAKIT, 338, 150, 112, 112); yer(EkranCizici.YAKIT, 244, 294, 112, 112);
        dyn = true; double g = 135 + 270 * v / 200; if (!yok()) { p.setShader(null); p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(6); p.setColor(red); c.drawLine((float) ux(300, -36, g), (float) uy(244, -36, g), (float) ux(300, 176, g), (float) uy(244, 176, g), p); }
        da(300, 244, 11, acc); rr(256, 116, 88, 50, 8, 0xFF0B0E13); rs(256, 116, 88, 50, 8, K, 2); sig(hs, 300, 155, 38, 78, hr(fg), O); dyn = false; bir(300, 262 + 18, 13, dim);
        saatT(570, 58, 36, S); sa(1002, 56, 17, G, fg, 200); harita(566, 78, 438, 176, 20, null, K, 2); donus(574, 86, .92, acc, 0xE007090C);
        yBar(0, 570, 266, 204, 14, 0); yBar(1, 800, 266, 204, 14, 0); kmL(570, 366, 204, 122, 15, 0, 1, 2); kmL(800, 366, 204, 122, 15, 3, 4, 5); bs = K; sira(14, 500, 996, 88);
    }

    private void t25() {
        acc = BEY; acc2 = 0xFFFF5A1F; card = 0xFF1A1D22; line = 0xFF343942;
        zem(0xFF111418); rr(0, 0, 440, 490, 0, lg(0, 0, 440, 490, 0xFFFF7A2E, 0xFFE8361F));
        dyn = true; double y = 490 * (1 - v / 200); if (asti) rr(0, 0, 440, 490, 0, 0xFFB01010); rr(0, y, 440, 490 - y, 0, 0x1EFFFFFF); cz(0, y, 440, y, 3, BEY); sig(hs, 220, 300, 280, 400, BEY, O); dyn = false;
        bir(220, 344, 26, 0xFFFFE3D6); dy(r3 + " devir", 30, 46, 22, BEY, S);
        dyn = true; sig(suAk, 410, 46, 18, 200, 0xFFFFE3D6, G); dyn = false; cub(30, 60, 380, 8, rp / 7, BEY, 0x40000000); obdYer(0, 0, 440, 90);
        dyn = true; for (int i = 0; i < 3; i++) { ti(KA[i], 76 + i * 144, 430, 15, 0xFFFFE3D6); sig(kv[i], 76 + i * 144, 458, 21, 136, BEY, O); } dyn = false; yer(EkranCizici.YOLCULUK, 0, 400, 440, 90);
        harita(440, 0, 584, 250, 0, null, 0, 0); donus(450, 10, 1, acc, 0xE0111418); dyn = true; rr(780, 14, 230, 50, 25, 0xE0111418); dyn = false; saatT(895, 49, 28, O);
        yHal(0, 538, 330, 58, 14, 26); yHal(1, 700, 330, 58, 14, 26); kmL(800, 266, 204, 204, 16, 3, 4, 5); rr(0, 490, 1024, 110, 0, 0xFF0B0D10); br = 0; bg = 3; sira(14, 500, 996, 88);
    }

    private void kure(double a, double b, double R, double oran, int r1, int r2) {
        da(a, b, R, 0xFF041019);
        dyn = true;
        if (!yok() && oran > .005) {
            c.save(); yol.reset(); yol.addRoundRect(kutu(a, b, R), (float) R, (float) R, Path.Direction.CW); c.clipPath(yol);
            double y = b + R - 2 * R * oran, d = R * .06;
            p.setStyle(Paint.Style.FILL); p.setColor(-1); p.setShader(lg(0, y, 0, b + R, r1, r2));
            yol.reset(); yol.moveTo((float) (a - R), (float) (b + R)); yol.lineTo((float) (a - R), (float) y);
            yol.cubicTo((float) (a - R * .5), (float) (y - 2 * d), (float) (a - R * .3), (float) (y + 2 * d), (float) (a + R * .1), (float) y);
            yol.cubicTo((float) (a + R * .5), (float) (y - 2 * d), (float) (a + R * .7), (float) (y + 2 * d), (float) (a + R), (float) y);
            yol.lineTo((float) (a + R), (float) (b + R)); yol.close(); c.drawPath(yol, p); p.setShader(null); c.restore();
        }
        da(a - R * .3, b - R * .42, R * .45, rg(a - R * .3, b - R * .42, R * .45, rk(0x40FFFFFF, 0x00FFFFFF), 0, 1)); dh(a, b, R, 0x59FFFFFF, 3);
        dyn = false;
    }
    private android.graphics.RectF kutu(double a, double b, double R) { t.set((float) (a - R), (float) (b - R), (float) (a + R), (float) (b + R)); return t; }
    private void t26() {
        acc = 0xFF2FD6FF; acc2 = 0xFF1A8DFF; card = 0xCC0A2234; line = 0xFF1D4C69; dim = 0xFF9CC6DC;
        zem(lg(0, 0, 0, 600, 0xFF04141F, 0xFF062A40));
        kure(220, 212, 196, v / 200, asti ? 0xFFFF6A5A : 0xFF3FE0FF, asti ? 0xFFB01010 : 0xFF0A5FD0); boolean es = asti; asti = false; hiz(220, 250, 146, 340, BEY); asti = es; bir(220, 290, 20, BEY);     // sıvı zaten kızarıyor, sayı beyaz kalsın
        kure(516, 104, 84, rp / 7, 0xFFFFC45A, 0xFFE06A10); dy(r3, 516, 112, 38, BEY, O); dyi("devir", 516, 136, 15, BEY, O); obdYer(432, 20, 168, 168);
        kure(488, 308, 90, yy[0] / 100.0, az[0] ? 0xFFFF6A5A : 0xFF5CC8FF, az[0] ? 0xFFB01010 : 0xFF1F5FE0); kure(678, 282, 80, yy[1] / 100.0, az[1] ? 0xFFFF6A5A : 0xFFFFD96A, az[1] ? 0xFFB01010 : 0xFFE09010);
        dyn = true; for (int i = 0; i < 2; i++) { double a = i == 0 ? 488 : 678, b = i == 0 ? 304 : 272; sig(ad2[i], a, b - 32, 14, 110, BEY, O); sig(yk[i], a, b, 32, 140, BEY, O); sig(gid[i], a, b + 23, 17, 142, BEY, O); sii(yt[i], a, b + 41, 13, 124, BEY, O); } dyn = false;
        yer(EkranCizici.YAKIT, 398, 218, 360, 180);
        harita(780, 16, 228, 196, 28); donus(774, 222, 1, acc, 0); saatT(894, 334, 28, O); sb(894, 370, O, 17); kmS(14, 420, 996, 64, card, 19, true, 0, 1, 2, 3, 4, 5); br = 46; sira(14, 496, 996, 92);
    }

    private void t27() {
        acc = 0xFF3DDC84; acc2 = 0xFF2F8CFF; card = 0xFF1B222B; line = 0xFF33404E;
        zem(0xFF0A0E13); int[] L = {0, 1, 2, 3, 4, 8}, R = {0xFF1F7A49, 0xFF8C2420, 0xFF8A5A12, 0xFF1F7A3A, 0xFF8A2C58, 0xFF2B3A4C};
        for (int j = 0; j < 6; j++) { double a = 16 + j % 3 * 196, b = 232 + j / 3 * 180; rr(a, b, 186, 170, 28, R[j]); sim(L[j], a + 93, b + 70, 2.4, BEY); sig(dad(L[j]), a + 93, b + 142, 24, 170, BEY, O); basYer(L[j], a, b, 186, 170, 28); }
        rr(16, 16, 578, 204, 28, card); dyn = true; sig(hs, 30, 166, 160, 250, hr(fg), S); dyn = false; dyi(hb, 34, 34 + 10, 18, dim, S); cub(36, 192, 536, 12, rp / 7, dr(TUR), line);
        saatT(572, 56, 32, G); donus(300, 70, 1.14, acc, 0); dyi(r3 + " devir", 572, 178, 16, dim, G); sa(300, 178, 15, S, dim, 170); obdYer(30, 184, 550, 32);
        harita(608, 16, 400, 172, 28); rr(608, 198, 400, 210, 28, card); yBar(0, 628, 208, 360, 14, 0); yBar(1, 628, 306, 360, 14, 0); rr(608, 416, 400, 98, 24, card);
        kmS(608, 418, 400, 46, 0, 17, false, 0, 1, 2); kmS(608, 464, 400, 46, 0, 17, false, 3, 4, 5); int[] A = {5, 6, 7, 9};
        for (int j = 0; j < 4; j++) { rr(608 + j * 101.5, 522, 95, 68, 20, 0xFF2B3A4C); sim(A[j], 655 + j * 101.5, 556, 1.3, BEY); basYer(A[j], 608 + j * 101.5, 522, 95, 68, 20); }
    }

    private void t28() {
        acc = acc2 = 0xFFC8FF2E; card = 0xFF14171A; line = 0xFF2D3338; lpg = 0xFF5CD0FF;
        zem(0xFF0B0D0F); pol(lg(0, 0, 460, 490, 0xFF20262B, 0xFF11151A), 0, 0, 470, 0, 330, 490, 0, 490); pol(lg(1024, 0, 560, 490, 0xFF20262B, 0xFF11151A), 1024, 0, 700, 0, 560, 490, 1024, 490);
        kendi = true; harita(340, 0, 360, 490, 0, new double[]{478, 0, 692, 0, 552, 490, 338, 490}, 0, 0); cz(474, 0, 334, 490, 5, acc); cz(696, 0, 556, 490, 5, acc); atif(436, 482);
        hiz(196, 230, 210, 350, fg); bir(190, 270, 22, dim);
        for (int i = 0; i < 20; i++) { double X = 26 + i * 14.6; double[] n = {X + 9, 290, X + 18, 290, X + 9, 326, X, 326}; pol(line, n); dyn = true; if (i < 20 * rp / 7) pol(i > 16 ? red : acc, n); dyn = false; }
        dy(r3 + " devir", 30, 354, 18, dr(fg), S); sa(30, 380, 16, S, fg, 290); obdYer(20, 284, 320, 100); kmL(30, 392, 284, 88, 16, 0, 1);
        saatT(1000, 52, 34, G); yBar(0, 730, 72, 270, 14, 18); yBar(1, 706, 160, 294, 14, 20); donus(672, 246, 1.24, acc, 0, 260); kmL(650, 336, 350, 148, 17, 2, 3, 4, 5);
        bsek = 1; bg = 0; bs = line; sira(14, 500, 984, 90);
    }

    private void t29() {
        acc = acc2 = 0xFFFF9F43; card = 0xFF1A1F1C; line = 0xFF38443C; dim = 0xFFA5B5A9; lpg = 0xFF6FD3FF;
        zem(rg(512, 230, 680, rk(0xFF26302A, 0xFF0A0E0B), 0, 1)); da(512, 226, 212, 0xFF111613); dh(512, 226, 212, 0xFF55655A, 3);
        yuvHarita(512, 226, 150, line, 2);
        dyn = true; double yn1 = e.harita == null ? 0 : -e.harita.ustYon();
        for (int g = 0; g < 360; g += 10) { double q = g + yn1; cz(ux(512, 208, q), uy(226, 208, q), ux(512, g % 30 == 0 ? 194 : 200, q), uy(226, g % 30 == 0 ? 194 : 200, q), g % 30 == 0 ? 2.6 : 1.2, g % 30 == 0 ? fg : dim); }
        String[] Y = {"K", "D", "G", "B"}; for (int i = 0; i < 4; i++) { double q = i * 90 - 90 + yn1; tx(Y[i], ux(512, 172, q), uy(226, 172, q) + 9, 26, i == 0 ? red : fg); }
        dyn = false; pol(acc, 512, 24, 500, 4, 524, 4);
        yay(512, 226, 262, 142, 235, 14, line); yay(512, 226, 262, -55, 38, 14, line); dyn = true; yay(512, 226, 262, 142, 142 + 93 * v / 200, 14, hr(acc)); yay(512, 226, 262, 38 - 93 * rp / 7, 38, 14, dr(lpg)); dyn = false;
        hiz(126, 226, 122, 220, fg); bir(126, 258, 18, dim); dy(r1, 900, 226, 92, dr(fg), O); ti("x1000 devir", 900, 258, 16, dim); obdYer(800, 130, 210, 140); donus(8, 18, .98, acc, 0); saatT(1004, 54, 30, G); sb(1000, 88, G, 17);
        yBar(0, 24, 300, 212, 14, 0); yBar(1, 790, 300, 212, 14, 0); kmS(14, 442, 996, 54, card, 18, true, 0, 1, 2, 3, 4, 5); br = 20; sira(14, 504, 996, 86);
    }

    // nokta ekran: yazı küçük resme çizilir, noktalar ona göre yanar; yalnız yazı değişince yeniden kurulur
    private final Bitmap[] nokta = new Bitmap[3];
    private final String[] noktaS = new String[3];
    private void nk(int no, String s, double a, double b, int sut, int sat, double ar, int r) {
        for (int i = 0; i < sut * sat; i++) da(a + i % sut * ar, b + i / sut * ar, ar * .4, 0xFF1F1407);
        dyn = true;
        if (!yok()) {
            String an = s + r + sx;
            if (!an.equals(noktaS[no])) {
                int kw = sut * 4, kh = sat * 4;
                Bitmap k = Bitmap.createBitmap(kw, kh, Bitmap.Config.ARGB_8888);
                Paint q = new Paint(Paint.ANTI_ALIAS_FLAG); q.setTypeface(e.kalin); q.setTextAlign(Paint.Align.CENTER); q.setColor(-1); q.setTextSize(sat * 5.1f);
                float w = q.measureText(s); if (w > kw) q.setTextSize(sat * 5.1f * kw / w);
                new Canvas(k).drawText(s, kw / 2f, sat * 3.85f, q);
                int[] px = new int[kw * kh]; k.getPixels(px, 0, kw, 0, 0, kw, kh);
                Bitmap m = Bitmap.createBitmap((int) Math.ceil(sut * ar * sx), (int) Math.ceil(sat * ar * sy), Bitmap.Config.ARGB_8888);
                Canvas o = new Canvas(m); o.scale(sx, sy); q.setColor(r);
                for (int i = 0; i < sut; i++) for (int j = 0; j < sat; j++) {
                    int n = 0; for (int f = 0; f < 16; f++) n += px[(j * 4 + f / 4) * kw + i * 4 + f % 4] >>> 24;
                    if (n > 1900) o.drawCircle((float) ((i + .5) * ar), (float) ((j + .5) * ar), (float) (ar * .4), q);
                }
                nokta[no] = m; noktaS[no] = an;
            }
            p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(-1); t.set((float) (a - ar / 2), (float) (b - ar / 2), (float) (a - ar / 2 + nokta[no].getWidth() / sx), (float) (b - ar / 2 + nokta[no].getHeight() / sy)); c.drawBitmap(nokta[no], null, t, p);
        }
        dyn = false;
    }
    private void t30() {
        fg = acc = lpg = ic = 0xFFFFB648; acc2 = 0xFFFFB648; dim = 0xFFA8712A; ben = 0xFFFF7A3A; card = 0xFF140C04; line = 0xFF3A260E;
        zem(0xFF070402); rr(12, 12, 1000, 476, 16, 0xFF0C0703); rs(12, 12, 1000, 476, 16, line, 3);
        nk(0, hs, 34, 38, 42, 26, 9.6, hr(fg)); bir(232, 314, 20, dim); nk(1, saatS, 480, 38, 42, 13, 6.2, 0xFFFF7A3A); nk(2, r3.replace(".", ""), 480, 136, 42, 13, 6.2, dr(fg));
        sa(608, 240, 16, O, dim, 250); obdYer(470, 128, 270, 120); dyi(e.tarih, 608, 270, 16, dim, O);
        if (e.donus != null) {
            dyn = true; okCiz(872, 108, 1.1, fg); sig(e.donusYol, 872, 220, 36, 230, fg, O); sii(yolAd(), 872, 248, 16, 230, dim, O); yer(EkranCizici.HEDEF, 750, 30, 250, 230); dyn = false;
        } else donus(754, 90, 1, fg, 0, 244);
        for (int i = 0; i < 2; i++) {
            double a = i == 0 ? 36 : 528; yer(EkranCizici.YAKIT, a - 6, 328, 470, 84); 
            dyn = true; ti(ad2[i], a, 356, 18, dim, S); sig(yk[i], a + 218, 358, 28, 108, hue(i), G); if (!gid[i].isEmpty()) sig(gid[i], a + 344, 357, 18, 120, fg, G); sii(yt[i], a + 456, 356, 13, 108, dim, G); dyn = false;
            for (int q = 0; q < 38; q++) for (int j = 0; j < 3; j++) { da(a + 6 + q * 12, 374 + j * 12, 4.6, 0xFF1F1407); dyn = true; if (q < 38 * yy[i] / 100.0) da(a + 6 + q * 12, 374 + j * 12, 4.6, hue(i)); dyn = false; }
        }
        kmS(20, 414, 984, 66, 0, 19, true, 0, 1, 2, 3, 4, 5); br = 8; bs = line; sira(14, 500, 996, 88);
    }
}
