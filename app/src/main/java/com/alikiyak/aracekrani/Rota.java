package com.alikiyak.aracekrani;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * "Nereye?" hedefi ve haritaya çizilen yol. Aramayı ve yol hesabını iPhone yapar (OpenStreetMap verisi);
 * burada yalnızca istek beklenir, kalan yol sayılır, yoldan çıkınca yenisi istenir. Ana iş parçacığında çalışır.
 */
class Rota {
    static final Rota ben = new Rota();
    static class Yer {
        final String ad, alt; final double lat, lon;
        Yer(String ad, String alt, double lat, double lon) { this.ad = ad; this.alt = alt; this.lat = lat; this.lon = lon; }
    }
    interface AramaSonu { void geldi(List<Yer> l, String hata); }

    private static final Locale TR = new Locale("tr", "TR");
    private static final double SAPMA = 60, VARIS = 40;

    // ---- iPhone'dan beklenen iş ----
    private int no = (int) (System.nanoTime() & 0xFFFFFF);
    /** Bekleyen aramanın metni ya da null */
    String aranan;
    int araNo, yolNo;
    boolean yolBekler;
    private AramaSonu arama;

    // ---- hedef ve yol ----
    Yer hedef;
    String hata;                    // son yol isteği neden olmadı
    double[] x, y, kum;             // dünya pikseli; kum: başlangıçtan o noktaya metre
    /** Her parça için trafik: 0 açık, 1 az, 2 çok, 3 kapalı; trafik bilinmiyorsa null */
    byte[] yogun;
    int gecikme;                    // trafik yüzünden kaybedilen süre, saniye
    /** Yoldaki dönüşler, sırayla; iPhone eskiyse boş */
    Donus[] donusler = {};
    static final class Donus {
        final int nokta, tur, cikis; final String ad;
        Donus(int nokta, int tur, int cikis, String ad) { this.nokta = nokta; this.tur = tur; this.cikis = cikis; this.ad = ad; }
        String yazi() {
            String y = tur > 0 ? "sağa" : "sola";
            switch (Math.abs(tur)) {
                case 1: return "Hafif " + y;
                case 2: return tur > 0 ? "Sağa" : "Sola";
                case 3: return "Keskin " + y;
                case 4: return "Geri dön";
                case 5: return cikis > 0 ? cikis + ". çıkış" : "Dönel kavşak";
                case 6: return "Hedef";
                default: return "Düz";
            }
        }
    }
    int yer;                        // aracın bulunduğu parça
    double px, py;                  // aracın yol üstündeki yeri
    double kalan, sure;             // metre, saniye
    private double toplamSn, mp = 1;
    private double lat, lon, yon = Double.NaN;
    private boolean konumVar;
    private int disarida;
    private long sonIstek = -1000000, yenidenT = -1;
    /** Yalnızca varınca bir kez çağrılır */
    Runnable vardi;

    void ara(String metin, AramaSonu s) { aranan = metin; araNo = ++no; arama = s; }
    void aramaBirak() { aranan = null; arama = null; }

    void aramaGeldi(int n, List<Yer> l, String h) {
        if (n != araNo || aranan == null) return;
        AramaSonu s = arama;
        aramaBirak();
        if (s != null) s.geldi(l, h);
    }

    void hedefKoy(Yer h, long simdi) { hedef = h; x = null; yogun = null; donusler = new Donus[0]; gecikme = 0; hata = null; disarida = 0; yenidenT = -1; iste(simdi); }

    void bitir() { hedef = null; x = null; hata = null; yolBekler = false; yenidenT = -1; }

    private void iste(long simdi) { yolNo = ++no; yolBekler = true; sonIstek = simdi; }

    boolean konumVar() { return konumVar; }
    double lat() { return lat; }
    double lon() { return lon; }
    /** Gidilen yön; dururken bilinmediği için NaN */
    double yon() { return yon; }

    /** poly: Google biçimi, 5 basamak */
    void yolGeldi(int n, String poly, double metre, double sn, String h, long simdi) { yolGeldi(n, poly, metre, sn, h, simdi, null, 0); }

    /** trafik: {başlangıç, bitiş, yoğunluk 1-4} listesi; trafik bilgisi yoksa null */
    void yolGeldi(int n, String poly, double metre, double sn, String h, long simdi, int[][] trafik, int gec) { yolGeldi(n, poly, metre, sn, h, simdi, trafik, gec, null, null); }

    /** don: {enlem, boylam, tür, çıkış} sırayla, adlar: girilecek yol */
    void yolGeldi(int n, String poly, double metre, double sn, String h, long simdi, int[][] trafik, int gec, double[][] don, String[] adlar) {
        if (n != yolNo || !yolBekler || hedef == null) return;
        yolBekler = false;
        double[][] p = h == null && poly != null ? coz(poly) : null;
        if (p == null || p[0].length < 2 || !(sn > 0)) {
            if (x == null) hata = h == null ? "Yol bulunamadı" : h;
            yenidenT = simdi + 30000;
            return;
        }
        hata = null;
        yenidenT = -1;
        int k = p[0].length;
        double[] a = new double[k], b = new double[k], m = new double[k];
        for (int i = 0; i < k; i++) {
            a[i] = HaritaCizici.dunyaX(p[1][i]);
            b[i] = HaritaCizici.dunyaY(p[0][i]);
            if (i > 0) m[i] = m[i - 1] + Math.hypot(a[i] - a[i - 1], b[i] - b[i - 1]) * HaritaCizici.metrePiksel((p[0][i] + p[0][i - 1]) / 2);
        }
        x = a; y = b; kum = m;
        toplamSn = sn;
        donusKur(don, adlar);
        gecikme = trafik == null ? 0 : Math.max(0, gec);
        yogun = trafik == null ? null : new byte[k];
        if (trafik != null) for (int[] t : trafik)
            for (int i = Math.max(0, t[0]); i < Math.min(k - 1, t[1]); i++) yogun[i] = (byte) Math.max(yogun[i], t[2] >= 4 ? 3 : t[2] >= 2 ? 2 : 1);
        yer = 0; disarida = 0;
        px = a[0]; py = b[0];
        kalan = m[k - 1]; sure = sn;
        if (konumVar) izle();
    }

    /** Dönüş noktası çizginin bir köşesidir: sıradaki ilk yakın köşe, yoksa en yakını */
    private void donusKur(double[][] don, String[] adlar) {
        List<Donus> l = new ArrayList<>();
        int bas = 0;
        for (int i = 0; don != null && i < don.length; i++) {
            double ax = HaritaCizici.dunyaX(don[i][1]), ay = HaritaCizici.dunyaY(don[i][0]), k = HaritaCizici.metrePiksel(don[i][0]), en = 40;
            int b = -1;
            for (int j = bas; j < x.length; j++) {
                double d = Math.hypot(x[j] - ax, y[j] - ay) * k;
                if (d < en) { en = d; b = j; }
                if (en < 4 && d > en + 20) break;
            }
            if (b < 0) continue;
            bas = b;
            l.add(new Donus(b, (int) don[i][2], (int) don[i][3], adlar[i] == null ? "" : adlar[i]));
        }
        donusler = l.toArray(new Donus[0]);
    }

    /** Sıradaki dönüş; bilinmiyorsa null */
    Donus donus() {
        if (hedef == null || x == null) return null;
        for (Donus d : donusler) if (donusUzak(d) > 3) return d;
        return null;
    }
    double donusUzak(Donus d) { return kum[d.nokta] - (kum[x.length - 1] - kalan); }

    static double[][] coz(String s) {
        List<double[]> l = new ArrayList<>();
        int i = 0, la = 0, lo = 0;
        while (i < s.length()) {
            int[] d = new int[2];
            for (int j = 0; j < 2; j++) {
                int k = 0, r = 0, c;
                do {
                    if (i >= s.length() || k > 30) return null;
                    c = s.charAt(i++) - 63;
                    if (c < 0 || c > 63) return null;
                    r |= (c & 31) << k; k += 5;
                } while (c >= 32);
                d[j] = (r & 1) != 0 ? ~(r >> 1) : r >> 1;
            }
            la += d[0]; lo += d[1];
            l.add(new double[]{la / 1e5, lo / 1e5});
        }
        double[][] p = new double[2][l.size()];
        for (int n = 0; n < l.size(); n++) { p[0][n] = l.get(n)[0]; p[1][n] = l.get(n)[1]; }
        return p;
    }

    /** Yola uzaklık (metre); yer, px, py ve kalan güncellenir */
    private double izle() {
        double ax = HaritaCizici.dunyaX(lon), ay = HaritaCizici.dunyaY(lat);
        mp = HaritaCizici.metrePiksel(lat);
        // Önce ilerideki yakın parçalar: aynı yoldan geri dönülüyorsa yanlış yere atlamasın
        int son = yer;
        while (son < x.length - 2 && kum[son] < kum[yer] + 600) son++;
        double d = enYakin(ax, ay, Math.max(0, yer - 3), son);
        if (d > SAPMA) d = Math.min(d, enYakin(ax, ay, 0, x.length - 2));
        kalan = Math.max(0, kum[x.length - 1] - (kum[yer] + Math.hypot(px - x[yer], py - y[yer]) * mp));
        sure = toplamSn * kalan / Math.max(1, kum[x.length - 1]);
        return d;
    }

    private double enYakin(double ax, double ay, int bas, int son) {
        double en = Double.MAX_VALUE;
        for (int i = bas; i <= son; i++) {
            double dx = x[i + 1] - x[i], dy = y[i + 1] - y[i], u = dx * dx + dy * dy;
            double t = u == 0 ? 0 : Math.max(0, Math.min(1, ((ax - x[i]) * dx + (ay - y[i]) * dy) / u));
            double qx = x[i] + dx * t, qy = y[i] + dy * t, d = Math.hypot(ax - qx, ay - qy);
            if (d < en) { en = d; yer = i; px = qx; py = qy; }
        }
        return en * mp;
    }

    void konum(double la, double lo, double hizMs, double yonDerece, long simdi) {
        lat = la; lon = lo; konumVar = true;
        yon = hizMs > 2 && !Double.isNaN(yonDerece) ? (yonDerece % 360 + 360) % 360 : Double.NaN;
        if (hedef == null) return;
        double hd = Math.hypot(HaritaCizici.dunyaX(lo) - HaritaCizici.dunyaX(hedef.lon), HaritaCizici.dunyaY(la) - HaritaCizici.dunyaY(hedef.lat)) * HaritaCizici.metrePiksel(la);
        if (x == null) {
            if (hd < VARIS) { varildi(); return; }
        } else {
            double d = izle();
            if (hd < VARIS || (kalan < VARIS && d < VARIS)) { varildi(); return; }
            if (d <= SAPMA) {
                disarida = 0;
                if (yogun != null && !yolBekler && simdi - sonIstek > 240000) iste(simdi);      // trafik değişmiş olabilir
            }
            else if (hizMs > 2 && ++disarida >= 4 && !yolBekler && simdi - sonIstek > 15000) { disarida = 0; iste(simdi); }
        }
        if (yenidenT >= 0 && simdi >= yenidenT && !yolBekler) { yenidenT = -1; iste(simdi); }
    }

    private void varildi() {
        bitir();
        if (vardi != null) vardi.run();
    }

    /** Haritanın köşesindeki düğmenin yazısı */
    String yazi(boolean telefon, long saat) {
        if (hedef == null) return "Nereye?";
        if (x == null) return !telefon ? "iPhone bekleniyor" : yolBekler ? "Yol aranıyor…" : hata != null ? hata : "Yol aranıyor…";
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("HH:mm", TR);
        return mesafe(kalan) + " · " + Bicim.sure(Math.max(60000, Math.round(sure * 1000))) + " · " + f.format(new java.util.Date(saat + Math.round(sure * 1000)));
    }

    String trafikYazi() {
        return yogun == null ? "Süre trafiği hesaba katmaz." : gecikme < 60 ? "Yolda trafik gecikmesi yok." : "Trafik gecikmesi: " + Bicim.sure(gecikme * 1000L);
    }

    static String mesafe(double m) { return m < 950 ? Math.max(10, Math.round(m / 10) * 10) + " m" : m < 99500 ? String.format(TR, "%.1f km", m / 1000) : Math.round(m / 1000) + " km"; }

    static double uzaklik(double la, double lo, double lb, double lc) {
        double dy = Math.toRadians(lb - la), dx = Math.toRadians(lc - lo) * Math.cos(Math.toRadians((la + lb) / 2));
        return 6371000 * Math.hypot(dx, dy);
    }
}
