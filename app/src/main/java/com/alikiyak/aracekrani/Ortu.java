package com.alikiyak.aracekrani;

/** YouTube görüntüsünün ne zaman kapanacağına karar verir. Saniyede bir çağrılır. */
class Ortu {
    static final double KAPA = 8, DUR = 3;   // km/sa
    static final int BEKLE = 10;             // görüntü, araç bu kadar saniye durunca geri gelir
    boolean kapali;
    private int durma;

    /** hizBilinir: araç ya da telefon GPS'i var mı. Hız bilinmiyorken kapalı görüntü açılmaz. */
    boolean adim(double hiz, boolean hizBilinir) {
        if (hiz > KAPA) { kapali = true; durma = 0; }
        else if (kapali) {
            durma = hizBilinir && hiz <= DUR ? durma + 1 : 0;
            if (durma >= BEKLE) { kapali = false; durma = 0; }
        }
        return kapali;
    }
}
