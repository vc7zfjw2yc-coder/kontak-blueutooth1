package com.alikiyak.aracekrani;

import java.util.ArrayList;
import java.util.List;

/** Yolculukların başlangıç ve bitiş yerinin adı. Adları iPhone bulur; burada araçtaki yolculuklarla saatine göre eşlenir. */
final class YolYerleri {
    private static final long DK = 60000;
    private static final class Yol { long bas, son; String[] a, b; }     // {semt, sokak}
    private final List<Yol> l = new ArrayList<>();                      // eskiden yeniye

    void ekle(long bas, long son, String semt1, String sokak1, String semt2, String sokak2) {
        Yol y = new Yol();
        y.bas = bas; y.son = son;
        y.a = new String[]{semt1.trim(), sokak1.trim()};
        y.b = new String[]{semt2.trim(), sokak2.trim()};
        int i = l.size();
        while (i > 0 && l.get(i - 1).bas > bas) i--;
        l.add(i, y);
    }
    private static String[] dolu(String[] s) { return s[0].isEmpty() && s[1].isEmpty() ? null : s; }

    /** Telefon yolculuğu CarPlay bağlanınca başlatır, araç ise hareket edince: birkaç dakika fark olur. Bilinmiyorsa null.
     *  onceki: araçtaki bir önceki yolculuk. Telefon onu kaçırdıysa eldeki son yer eskidir, yazılmaz. */
    String[] bas(KmHesap.Yolculuk y, KmHesap.Yolculuk onceki) {
        Yol once = null, en = null;
        for (Yol p : l) {
            if (p.bas > y.bas - 10 * DK && p.bas < y.bas + 4 * DK && p.son > y.bas && p.bas < y.son) {
                if (en == null || Math.abs(p.bas - y.bas) < Math.abs(en.bas - y.bas)) en = p;
            } else if (p.bas < y.bas) once = p;
        }
        if (en != null) return dolu(en.a);
        return once != null && once.son <= y.bas + DK && (onceki == null || onceki.son < once.son + 10 * DK) ? dolu(once.b) : null;       // araç en son nerede durduysa oradan kalkar
    }
    String[] son(KmHesap.Yolculuk y, KmHesap.Yolculuk sonraki) {
        Yol sonra = null, en = null;
        for (int i = l.size() - 1; i >= 0; i--) {
            Yol p = l.get(i);
            if (p.son > y.son - 4 * DK && p.son < y.son + 10 * DK && p.bas < y.son && p.son > y.bas) {
                if (en == null || Math.abs(p.son - y.son) < Math.abs(en.son - y.son)) en = p;
            } else if (p.son > y.son) sonra = p;
        }
        if (en != null) return dolu(en.b);
        return sonra != null && sonra.bas >= y.son - DK && (sonraki == null || sonraki.bas > sonra.bas - 10 * DK) ? dolu(sonra.a) : null;
    }
    /** "Tuzluçayır, Mamak" + "645. Sokak" -> uzun: "Tuzluçayır · 645. Sokak", kısa: "Tuzluçayır" */
    static String yazi(String[] a, boolean uzun) {
        if (a == null) return "";
        String s = a[0].replaceFirst(",.*", "").trim();
        return s.isEmpty() ? a[1] : uzun && !a[1].isEmpty() ? s + " · " + a[1] : s;
    }
}
