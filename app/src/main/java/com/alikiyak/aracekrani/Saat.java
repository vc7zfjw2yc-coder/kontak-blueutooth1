package com.alikiyak.aracekrani;

/** Araç ekranının saati sıfırlanabiliyor. Doğru saat iPhone'dan ya da GPS'ten öğrenilir, aradaki fark hep eklenir. */
final class Saat {
    private Saat() { }
    private static final long EN_AZ = 1704067200000L;      // 2024 öncesi olamaz
    private static volatile long fark;
    /** Saat bu açılışta GPS'ten, iPhone'dan ya da açılış sayacından doğrulandı */
    static volatile boolean dogrulandi;

    static long simdi() { return System.currentTimeMillis() + fark; }
    static boolean yanlis() { return fark != 0; }

    /** GPS ya da iPhone'un verdiği an; bir dakikadan küçük fark düzeltilmez */
    static void ogren(long dogru) { ogren(dogru, System.currentTimeMillis()); }
    static void ogren(long dogru, long sistem) {
        if (dogru < EN_AZ) return;
        long f = dogru - sistem;
        fark = Math.abs(f) < 60_000 ? 0 : f;
        dogrulandi = true;
    }

    private static final long COK_ILERI = 40L * 86400000L;
    /**
     * Açılışta: son doğrulanmış an (t) ve o andaki açılış sayacı (tEl) biliniyorsa saat telefonu beklemeden bulunur.
     * Sayaç uykuda da işler; cihaz yeniden açıldıysa sayaç küçülür, o zaman sistem saatine akla yakınsa güvenilir.
     */
    static void hatirla(long t, long tEl, long el, long sistem) {
        if (dogrulandi || t < EN_AZ) return;
        if (tEl >= 0 && el >= tEl && el - tEl < COK_ILERI) ogren(t + el - tEl, sistem);
        else fark = sistem < t - 60_000 || sistem > t + COK_ILERI ? t - sistem : 0;
    }

    /** Açılışta: saat son kaydedilenden gerideyse kesin yanlıştır, gerçeği öğrenene kadar oradan devam et */
    static void sonBilinen(long son, long sistem) { if (fark == 0 && son >= EN_AZ && sistem < son - 60_000) fark = son - sistem; }
}
