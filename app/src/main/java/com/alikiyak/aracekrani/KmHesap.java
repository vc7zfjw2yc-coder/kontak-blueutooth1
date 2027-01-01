package com.alikiyak.aracekrani;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.TreeMap;

/** GPS noktalarından km hesaplar. Android'e bağlı değildir, tek başına test edilebilir. */
public class KmHesap {
    private static final long ELLE_MS = 24 * 3600 * 1000L;
    public static final long MOLA_MS = 10 * 60 * 1000L;   // bu kadar durunca yolculuk biter
    static final double ORAN_ICIN_METRE = 50000;

    public static class Yolculuk {
        public long bas, son, hareketMs;
        public double metre, enYuksek;
        public double tutar;             // bittiğinde yakılan yakıtın yaklaşık tutarı (₺), bilinmiyorsa 0
        public long sureMs;              // yola çıkıştan son harekete kadar, beklemeler dahil
        public long trafikMs;            // bunun trafikte geçeni; -1: ölçülmedi (eski kayıt)
        long blokMs; double blokM;       // henüz sınıflanmamış son dilim
        long durMs; int durSay;          // o dilimde beklenen süre ve duruş sayısı
        long adayMs; boolean sikisik;    // önceki dilim: tek duruşlu yavaş dilim / trafik
        long bekMs; double bekM;         // trafik sayılacak ama ardından yeterince yol gidilmemiş süre (park ediyor olabilir)
        public double ortalama() { return hareketMs < 1000 ? 0 : metre / (hareketMs / 1000.0) * 3.6; }
    }

    public static class Yakit { public int tur; public long saat; public double metre; public boolean tel;
        public double litre;             // alınan miktar
        public boolean yarim;            // depo tam dolmadı
        public double eksik = -1;        // alımdan sonra dolmasına kalan litre (telefonun hesabı), bilinmiyorsa -1
        public double l100, tlKm; }      // telefonun hesabı: L/100 km ve ₺/km
    public static final int LPG = 0, BENZIN = 1;
    public final List<Yakit> yakitlar = new ArrayList<>();   // en yeni başta

    public double toplam;            // araç göstergesi (metre)
    public double oran = 1;          // gösterge / GPS düzeltmesi
    public double sonAyar = -1;      // en son elle girilen gösterge (metre)
    public double hamToplam;         // GPS'in saydığı bütün yol, düzeltmesiz (metre)
    public double hamBeri;           // o zamandan beri ham GPS metresi
    public Yolculuk simdi;           // süren yolculuk, yoksa null
    public final List<Yolculuk> gecmis = new ArrayList<>();
    public final TreeMap<String, Double> gunler = new TreeMap<>();
    public boolean gecmisDegisti;

    public double lat, lon;
    public boolean konumVar;         // kayıtlı son konum var mı
    private boolean canli;           // bu açılışta nokta geldi mi
    private long sonEl;
    private double sonHiz;
    private static final double EN_HIZLI = 55;   // m/s, yaklaşık 200 km/sa
    private double supheli = -1;
    private int supheSay;
    public double hiz;               // m/s

    private final SimpleDateFormat gunBicim = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    public KmHesap() { gunBicim.setTimeZone(TimeZone.getTimeZone("Europe/Istanbul")); }

    /** hizMs &lt; 0: GPS hız vermedi. el: açılıştan beri ms, saat: gerçek saat ms */
    public void konum(double la, double lo, double hata, double hizMs, long el, long saat) {
        elSon = el;
        if (hata > 50) return;
        molaKontrol(saat);
        if (!canli) {
            // Kontak açılıp GPS bulunana kadar gidilen yol: son park yerine kuş uçuşu
            if (konumVar && !telTamam) {
                double d = mesafe(lat, lon, la, lo);
                double kalan = d - boslukM;                                          // OBD hızıyla sayılan bölüm bir daha eklenmez
                if (d > 150 && d < 5000 && kalan > (boslukM > 0 ? Math.max(100, d * .15) : 0)) ekle(kalan, (long) (kalan / 8.3 * 1000), 0, saat);   // süre bilinmiyor, 30 km/sa say
            }
            canli = true;
            telTamam = false;
            boslukM = telM = 0;
            yaz(la, lo, el, hizMs >= 1 && hizMs < 45 ? hizMs : 0);
            return;
        }
        double dt = (el - sonEl) / 1000.0;
        if (dt <= 0) return;
        double d = mesafe(gLat, gLon, la, lo), sayilan = boslukM + telM;   // telefon arada yerimizi değiştirmiş olabilir: son GPS noktasından ölç
        double v = hizMs >= 0 ? hizMs : d / dt;
        // GPS çipi bazen olmayacak bir hız verir (60'la giderken 247): araba bu kadar çabuk hızlanamaz, son hızı koru
        if (v > EN_HIZLI || v > sonHiz + 6 * dt + 2) {
            boolean ayni = Math.abs(v - supheli) < 5;
            supheli = v;
            supheSay = ayni ? supheSay + 1 : 1;
            if (v > EN_HIZLI || supheSay < 4) v = sonHiz;
        } else supheSay = 0;
        if (v < (hizMs >= 0 ? 1.5 : 2.5)) v = 0;
        double m;
        boolean obd = obdAktif(el);
        // Araç kendi hızını veriyorsa yolu yalnız o sayar; GPS yalnız onun saymadığı süreyi ekler
        if (dt <= 3) m = obd ? 0 : (sonHiz + v) / 2 * Math.max(0, el - Math.max(sayEl, sonEl - (sayEl > 0 && sonEl - sayEl < 4000 ? 4000 : 0))) / 1000;
        else {                                                      // tünel vb. boşluk
            // Dururken kopup gelen GPS'in kayması yol değildir: boşluktan önce ya da sonra araç gidiyor olmalı
            boolean gidiyordu = sonHiz >= 3 || (hizMs >= 3);
            m = gidiyordu && d > Math.max(30, hata) && d / dt < 60 ? Math.max(0, d - sayilan) : 0;
            if (sayilan > 0 && (obd && obdBas <= sonEl + 3000 || m < Math.max(60, d * .15))) m = 0;      // boşluğu OBD ya da telefon zaten saymış
            telTamam = false;
        }
        boslukM = telM = 0;
        if (!obd) sayEl = Math.max(sayEl, el);
        if (m > 0) { kay[0] += m; ekle(m, (long) (dt * 1000), v, saat); }
        yaz(la, lo, el, v);
    }

    private double boslukM, obdV;      // son GPS noktasından beri OBD hızıyla sayılan yol (m), son OBD hızı (m/sn)
    private final double[] kay = new double[3];   // yolculukta GPS, OBD ve telefonun saydığı yol (m); kayıtta görünür
    private double telM, gLat, gLon;   // son GPS noktasından beri telefonun eklediği yol; o nokta
    private long obdEl = -1, obdBas;   // OBD'nin son okunduğu ve kesintisiz okunmaya başladığı an
    private long sayEl = -1;           // yolun sayıldığı son an: aynı süre iki kaynaktan birden sayılmaz
    private boolean obdAktif(long el) { return obdEl >= 0 && el - obdEl <= 3000; }
    /** Yol, aracın kendi hızından sayılır; OBD bağlıyken saniyede bir çağrılır. OBD yoksa GPS, o da yoksa telefon sayar */
    public void obdHiz(double kmh, long el, long saat) {
        elSon = Math.max(elSon, el);
        double v = Math.max(0, kmh) / 3.6;
        long dt = el - obdEl;
        if (obdEl >= 0 && dt > 0 && dt <= 10000 && v < EN_HIZLI) {
            long sure = el - Math.max(obdEl, sayEl);
            double m = (v + obdV) / 2 * sure / 1000;
            if (sure > 0 && m > 0) { boslukM += m; kay[1] += m; ekle(m, sure, v, saat); }
        } else obdBas = el;
        obdEl = el; obdV = v; sayEl = Math.max(sayEl, el);
    }

    private void yaz(double la, double lo, long el, double v) {
        lat = gLat = la; lon = gLon = lo; konumVar = true; sonEl = el; sonHiz = v; hiz = v;
    }

    private void ekle(double ham, long ms, double v, long saat) {
        hamBeri += ham;
        hamToplam += ham;
        toplam += ham * oran;
        yolaEkle(ham * oran, ms, v, saat);
    }

    /** Yolculuğa ve güne işler (gösterge değişmez) */
    private void yolaEkle(double m, long ms, double v, long saat) {
        saatBak(m, saat);
        // Araç, OBD bağlanmadan yola çıkmış olabilir: durduğu sürede motor da çalışmıyorduysa bu yeni yolculuktur
        if (simdi != null && motorSaat >= simdi.bas && durmus(saat) && gecen(saat, motorSaat, elSon, motorEl) >= esik()) bitir("araç durmuştu, motor bilgisi yoktu");
        durdu = false;
        if (v >= 3) { motorSaat = saat; motorEl = elSon; }        // araç gidiyorsa motor çalışıyordur; OBD kopuk olsa da
        long gecti = ms;
        if (simdi == null) { simdi = new Yolculuk(); simdi.bas = saat - ms; saatYol = true; }
        else gecti = Math.max(0, Math.min(MOLA_MS, gecen(saat, simdi.son, elSon, yolEl)));      // aradaki bekleme de süredir
        yolEl = elSon;
        simdi.sureMs += gecti;
        simdi.blokMs += gecti; simdi.blokM += m;
        long dur = Math.max(0, gecti - ms);
        simdi.durMs += dur;
        if (dur >= 5000) simdi.durSay++;
        simdi.metre += m; simdi.hareketMs += ms; simdi.son = saat;
        if (simdi.blokMs >= DILIM_MS) dilimKapat(simdi);
        if (v * 3.6 > simdi.enYuksek) simdi.enYuksek = v * 3.6;
        String g = gun(saat);
        Double e = gunler.get(g);
        gunler.put(g, (e == null ? 0 : e) + m);
    }

    private long saatFarki = Long.MIN_VALUE; // gerçek saat - açılış sayacı; değişirse saat düzeltilmiştir
    private double saatM; private String saatGun = "";
    /** Açılışta saat yanlış olabilir: düzelince süren yolculuğun saati kaydırılır, o ana kadarki yol doğru güne taşınır */
    private void saatBak(double m, long saat) {
        if (elSon < 0) return;
        long f = saat - elSon, kay = f - saatFarki;
        if (saatFarki == Long.MIN_VALUE) { saatFarki = f; saatM = 0; }
        else if (Math.abs(kay) > 60_000) {
            saatFarki = f;
            if (simdi != null && saatYol) { simdi.bas += kay; simdi.son += kay; }
            motorSaat += motorSaat > 0 ? kay : 0;
            String g = gun(saat);
            Double e = gunler.get(saatGun), h = gunler.get(g);
            if (saatM > 0 && !g.equals(saatGun) && e != null) {
                if (e - saatM < 1) gunler.remove(saatGun); else gunler.put(saatGun, e - saatM);
                gunler.put(g, (h == null ? 0 : h) + saatM);
            }
        }
        String g = gun(saat);
        if (!g.equals(saatGun)) { if (Math.abs(kay) <= 60_000) saatM = 0; saatGun = g; }
        saatM += m;
    }
    private boolean saatYol;                 // süren yolculuk bu açılışta başladı

    // ---- trafikte geçen süre ----
    /**
     * Yol iki dakikalık dilimlere bölünür. Trafik, dur-kalktır: dilimin ortalaması 15 km/sa'ten az, üçte biri bekleyerek geçmiş
     * ve arka arkaya en az iki duruş var. Yavaş ama durmadan gidilen dar sokak, tek kırmızı ışık ve birini beklemek trafik değildir.
     * Yolculuğun ilk ve son 300 metresi (sokaktan çıkış, park yeri arama) sayılmaz.
     */
    static final long DILIM_MS = 120000;
    static final double TRAFIK_KMH = 15, UC_METRE = 300;
    private static void dilimKapat(Yolculuk y) {
        boolean yavas = y.trafikMs >= 0 && y.blokMs >= 30000 && y.blokM / y.blokMs * 3600 < TRAFIK_KMH && y.durMs * 3 >= y.blokMs && y.metre >= UC_METRE;
        y.bekM = y.bekMs > 0 ? y.bekM + y.blokM : y.blokM;
        if (yavas && (y.sikisik || y.adayMs > 0 || y.durSay >= 2)) {
            y.bekMs += y.blokMs + y.adayMs;
            y.adayMs = 0; y.sikisik = true;
        } else { y.adayMs = yavas ? y.blokMs : 0; y.sikisik = false; }
        if (y.bekMs > 0 && y.bekM > UC_METRE) { y.trafikMs += y.bekMs; y.bekMs = 0; }
        y.blokMs = y.durMs = 0; y.blokM = 0; y.durSay = 0;
    }
    /** Süren yolculukta motor çalışırken beklenen an */
    private long bekleme(Yolculuk y) {
        return y != simdi || durdu || motorEl < 0 || yolEl < 0 || elSon - motorEl > 5000 || elSon < yolEl ? 0 : Math.min(MOLA_MS, elSon - yolEl);
    }
    public long sure(Yolculuk y) { return y == null ? 0 : y.sureMs + bekleme(y); }
    /** Trafikte geçen süre; ölçülmediyse -1 */
    public long trafik(Yolculuk y) {
        if (y == null) return 0;
        if (y.trafikMs < 0) return -1;
        Yolculuk g = yolOku(yolYaz(y));                       // son dilim ve bekleme eklenmiş geçici kopya
        long b = bekleme(y);
        g.blokMs += b; g.durMs += b;
        if (b >= 5000) g.durSay++;
        dilimKapat(g);
        return g.trafikMs + g.bekMs;
    }

    /** O günün yolculuklarının {süresi, trafikte geçeni}; trafiği ölçülmemiş yolculuklar sayılmaz */
    public long[] gunSure(String g) {
        long[] t = new long[2];
        for (int i = -1; i < gecmis.size(); i++) {
            Yolculuk y = i < 0 ? simdi : gecmis.get(i);
            if (y == null || y.trafikMs < 0 || !gun(y.bas).equals(g)) continue;
            t[0] += sure(y); t[1] += trafik(y);
        }
        return t;
    }

    // ---- motor durup yeniden çalışınca yeni yolculuk ----
    public static final long STOP_MS = 60 * 1000L;        // motorun durduğu biliniyorsa (devir 0 ya da kontakla birlikte uyku)
    public static final long KOPUK_MS = 3 * 60 * 1000L;   // yalnız OBD ya da uygulama kesilmişse: ışıkta beklerken bağlantı kopması yolculuğu bölmesin
    private boolean durdu;                                // son okunan devir 0
    public long motorSaat, motorEl = -1;                  // motorun çalıştığı son an
    public long yolEl = -1;                               // son yol eklenen an (açılıştan beri ms)
    private long elSon = -1;
    /** Geçen süre. Araç ekranının saati düzeltilince sıçrayabildiği için açılış sayacı esas, cihaz yeniden açıldıysa saat */
    private static long gecen(long saat, long once, long el, long onceEl) { return onceEl >= 0 && el >= onceEl ? el - onceEl : saat - once; }
    private long esik() { return durdu ? STOP_MS : KOPUK_MS; }
    private boolean durmus(long saat) { return simdi != null && gecen(saat, simdi.son, elSon, yolEl) >= STOP_MS; }

    /** Motor şu an çalışıyor (OBD devri) */
    public void motor(long saat, long el) {
        elSon = Math.max(elSon, el);
        if (motorSaat > 0 && gecen(saat, motorSaat, el, motorEl) >= esik() && durmus(saat)) bitir(durdu ? "motor durup çalıştı" : "motor bilgisi 3 dk kesildi, araç duruyordu");
        motorSaat = saat; motorEl = el; durdu = false;
    }
    /** Kontak açık, motor çalışmıyor (devir 0) */
    public void motorDurdu() { durdu = true; }
    /** Uygulama sure kadar çalışmamış; uyku: bunun ne kadarında cihaz (kontakla birlikte) uyumuş */
    public void uyandi(long sure, long uyku, long saat, long el) {
        elSon = el;
        if (sure >= (uyku > 15000 ? STOP_MS : KOPUK_MS) && durmus(saat)) bitir("kontak " + sure / 1000 + " sn kapalı kaldı");
    }
    /** Yakılan yakıtın km başına ücreti: son LPG dolumundan, yoksa benzinden; bilinmiyorsa 0 */
    public double kmTl() {
        for (int i = 0; i < 2; i++) { double t = tlKm(i); if (t > 0 && tuketim(i) > 0) return t; }
        return 0;
    }
    public double tutar(Yolculuk y) { return y == null ? 0 : y.metre / 1000 * kmTl(); }

    public void molaKontrol(long saat) {
        if (simdi != null && (yolEl >= 0 && elSon >= yolEl ? elSon - yolEl : Math.abs(saat - simdi.son)) > MOLA_MS) bitir("10 dk durdu");
    }

    /** GPS beklemeden biten yolculuğu kapatır; saat geri kalmışsa (açılışta tarih yanlış olabilir) dokunmaz */
    public void bostaKontrol(long saat) {
        if (simdi != null && gecen(saat, simdi.son, elSon, yolEl) > MOLA_MS) bitir("10 dk durdu");
    }

    /** Cihaz kapanıp yeniden açılmış: açılış sayacı sıfırlandı, eski yolculuk sürmüyordur */
    public void yenidenAcildi() { bitir("ekran kapanıp açıldı"); yolEl = motorEl = -1; }
    /** Son yolculuğun neden bittiği; okuyan siler */
    public String bitisNeden;
    private void bitir(String neden) {
        if (simdi != null) bitisNeden = String.format(java.util.Locale.US, "yolculuk bitti %.1f km (GPS %.1f, OBD %.1f, telefon %.1f): %s", simdi.metre / 1000, kay[0] / 1000, kay[1] / 1000, kay[2] / 1000, neden);
        bitir();
    }
    public void bitir() {
        if (simdi == null) return;
        if (simdi.metre >= 300) {
            simdi.tutar = tutar(simdi);
            dilimKapat(simdi);
            simdi.bekMs = 0;
            gecmis.add(0, simdi);
            while (gecmis.size() > 500) gecmis.remove(gecmis.size() - 1);
            gecmisDegisti = true;
        }
        simdi = null;
        kay[0] = kay[1] = kay[2] = 0;
    }

    public String gun(long saat) { return gunBicim.format(new Date(saat)); }
    public double bugun(long saat) { Double d = gunler.get(gun(saat)); return d == null ? 0 : d; }
    public double ayBas;             // telefona göre ay başındaki gösterge (metre)
    public String ayAd = "";         // hangi ay, "2026-12"

    /** Geçen aydan kayıt var mı; saat bozukken yazılmış daha eski günler sayılmaz */
    private boolean oncekiAyVar(String a) {
        int y = Integer.parseInt(a.substring(0, 4)), m = Integer.parseInt(a.substring(5)) - 1;
        if (m == 0) { m = 12; y--; }
        String o = String.format(java.util.Locale.US, "%04d-%02d", y, m), k = gunler.lowerKey(a);
        return k != null && k.compareTo(o) >= 0;
    }

    public double ay(long saat) {
        String a = gun(saat).substring(0, 7);
        // Uygulama bu ayın ortasında kurulduysa öncesini telefon bilir
        if (a.equals(ayAd) && ayBas > 0 && toplam > ayBas && !oncekiAyVar(a)) return toplam - ayBas;
        double t = 0;
        for (Map.Entry<String, Double> e : gunler.entrySet()) if (e.getKey().startsWith(a)) t += e.getValue();
        return t;
    }

    // ---- iPhone (Araçlarım) ile eşleşme ----
    public double telEl = -1;        // telefonda elle girilmiş son gösterge km'si
    public boolean bosluk = true;    // son eşleşmeden beri araç GPS'i kesildi mi
    private boolean telTamam;        // GPS'siz yolu telefon ekledi: GPS gelince bir daha ekleme
    public double elleFark;          // elle girişte gösterge kaç metre geri alındı
    public long elleSaat;            // ne zaman
    public boolean elleGirildi;      // araçta elle girildi, telefona henüz gitmedi

    /**
     * Telefonun km'si gelince göstergeyi eşitler; telefona yazılacak km toplam'dadır.
     * Yol giderken aracın sayımı esastır. Telefon öndeyse (araç ekranı kapalıyken gidilen yol),
     * telefonda km elle değiştiyse ya da araçta km hiç yoksa telefonunki alınır.
     */
    public void telefonEsle(double telKm, double telOran, double el, double telHam,
                             boolean gpsVar, double hizKmh, long gecenMs, long saat) {
        if (telOran > 0.85 && telOran < 1.2) oran = telOran;
        if (telKm > 0) {
            double fark = telKm - toplam / 1000;
            boolean telElle = telEl >= 0 && Math.abs(el - telEl) > 0.01;
            // Elle girildikten sonra yol gidildiyse (GPS geç açılmış olabilir) telefon öndeyse o esas
            boolean aracElle = elleGirildi && !telElle && Math.abs(fark) <= 1000 && hamBeri < 1000;
            // Telefon düzeltmeyi henüz öğrenmemiş olabilir: eski, yüksek km'yi yeniden yollarsa alma
            boolean eskiKm = !telElle && elleFark > 50 && Math.abs(saat - elleSaat) < ELLE_MS
                    && Math.abs(fark * 1000 - elleFark) < Math.min(300, elleFark / 2);
            if (!aracElle && !eskiKm && (toplam < 1e6 || telElle || fark > 0.5 || fark < -1000
                    // Telefonun konumu birkaç saniye geriden gelir: yolu araç sayarken onun küçük farkı aynı yolun tekrarıdır
                    || (bosluk && !obdAktif(elSon) && fark > (gpsVar ? 0.1 : 0)))) {
                if (toplam >= 1e6 && !telElle && fark > 0 && fark <= 30) {
                    molaKontrol(saat);
                    double m = fark * 1000;
                    telM += m; kay[2] += m;
                    yolaEkle(m, Math.min(gecenMs, (long) (m / 2 * 1000)), hizKmh / 3.6, saat);
                }
                if (!gpsVar) telTamam = true;
                toplam = telKm * 1000;
                sonAyar = -1; hamBeri = 0;
            }
        }
        if (telHam > 0 && telKm > 0) hamToplam = Math.max(0, telHam * 1000 + (toplam - telKm * 1000) / oran);
        telEl = el;
        elleGirildi = false;
        bosluk = !gpsVar;
    }

    /** Araç GPS'i yokken telefonun konumu: park yeri buna göre bilinir */
    public void telefonKonum(double la, double lo) { lat = la; lon = lo; konumVar = true; telTamam = true; }   // bu boşluğun yolunu telefon sayıyor

    /** Telefondan gelen yakıtlar eskilerinin yerine geçer, araçta girilenler kalır. */
    public void telefonYakit(List<Yakit> gelen) {
        for (int i = yakitlar.size() - 1; i >= 0; i--) if (yakitlar.get(i).tel) yakitlar.remove(i);
        for (Yakit y : gelen) {
            Yakit e = yakitEkle(y.tur, y.saat, y.metre / 1000);
            e.tel = true; e.l100 = y.l100; e.tlKm = y.tlKm; e.litre = y.litre; e.yarim = y.yarim; e.eksik = y.eksik;
        }
    }

    /** Göstergeyi ayarlar. Yeterli yol varsa önerilen yeni oranı, yoksa 0 döndürür. */
    public double gostergeGir(double km) {
        double m = km * 1000, oneri = 0;
        if (sonAyar >= 0 && hamBeri >= ORAN_ICIN_METRE) {
            double r = (m - sonAyar) / hamBeri;
            if (r > 0.9 && r < 1.1) oneri = r;
        }
        elleFark = toplam - m; elleSaat = Saat.simdi();
        fazlaDus(elleFark, elleSaat);
        toplam = m; sonAyar = m; hamBeri = 0; elleGirildi = true;
        return oneri;
    }

    /** Gösterge geri alındı: fazla yol bugün yazıldıysa bugünden ve bugünkü yolculuklardan da düşülür */
    private void fazlaDus(double f, long saat) {
        String g = gun(saat);
        double b = bugun(saat);
        if (f < 200 || f > b * .6) return;                  // fark bugüne ait değil
        double k = (b - f) / b;
        gunler.put(g, b - f);
        for (int i = -1; i < gecmis.size(); i++) {
            Yolculuk y = i < 0 ? simdi : gecmis.get(i);
            if (y == null || !gun(y.bas).equals(g)) continue;
            y.metre *= k; y.blokM *= k; y.tutar *= k;
            gecmisDegisti |= i >= 0;
        }
    }

    // ---- yakıt ----
    public Yakit yakitEkle(int tur, long saat, double km) {
        Yakit y = new Yakit();
        y.tur = tur; y.saat = saat; y.metre = km * 1000;
        int i = 0;
        while (i < yakitlar.size() && yakitlar.get(i).metre > y.metre) i++;
        yakitlar.add(i, y);
        while (yakitlar.size() > 300) yakitlar.remove(yakitlar.size() - 1);
        return y;
    }
    public Yakit sonYakit(int tur) {
        for (Yakit y : yakitlar) if (y.tur == tur) return y;
        return null;
    }
    /** Telefonun hesapladığı son ₺/km; bilinmiyorsa 0 */
    public double tlKm(int tur) {
        for (Yakit y : yakitlar) if (y.tur == tur && y.tlKm > 0) return y.tlKm;
        return 0;
    }
    /**
     * Son tam dolumun 100 km'deki tüketimi: bir önceki tam dolumdan beri alınan litre (aradaki yarım alımlar dahil) / gidilen km.
     * Telefon hesaplayıp yolladıysa onunki. Hesaplanamıyorsa 0.
     */
    public double tuketim(int tur) {
        Yakit son = null;
        double litre = 0;
        for (Yakit y : yakitlar) {                                  // en yeni başta
            if (y.tur != tur) continue;
            if (son == null) {
                if (y.l100 > 0) return y.l100;                      // telefonun hesabı son tam dolumundur, yarım alımda da geçerli
                if (y.yarim) continue;
                if (y.litre <= 0) return 0;
                son = y; litre = y.litre;
            } else if (son.metre - y.metre >= 1000) {
                if (!y.yarim) return y.metre > 0 ? litre / ((son.metre - y.metre) / 100000) : 0;
                if (y.litre <= 0) return y.l100;
                litre += y.litre;
            }
        }
        return 0;
    }
    /** Son alımdan hemen sonra deponun dolmasına kaç litre kalmıştı; tam dolduysa 0 */
    public double eksik(int tur, double tank, double l100) {
        double e = 0, once = -1;
        for (int i = yakitlar.size() - 1; i >= 0; i--) {            // eskiden yeniye
            Yakit y = yakitlar.get(i);
            if (y.tur != tur) continue;
            if (y.eksik >= 0) e = Math.min(tank, y.eksik);
            else if (!y.yarim) e = 0;
            else if (once >= 0) e = Math.max(0, Math.min(tank, e + (y.metre - once) / 100000 * l100) - y.litre);
            once = y.metre;
        }
        return e;
    }

    /** İki an arasındaki takvim günü (Türkiye saati, UTC+3) */
    public static long gunFarki(long once, long sonra) {
        long g = 86400000L, k = 3 * 3600000L;
        return Math.max(0, (sonra + k) / g - (once + k) / g);
    }
    public String yakitYaz() {
        StringBuilder b = new StringBuilder();
        for (Yakit y : yakitlar) b.append(y.tur).append(';').append(y.saat).append(';').append(y.metre / 1000).append(y.tel ? ";t;" : ";e;")
                .append(y.litre).append(';').append(y.l100).append(';').append(y.tlKm).append(';').append(y.yarim ? 1 : 0).append(';').append(y.eksik).append('\n');
        return b.toString();
    }
    public void yakitOku(String s) {
        for (String l : s.split("\n")) {
            String[] p = l.split(";");
            if (p.length >= 3) try {
                Yakit y = yakitEkle(Integer.parseInt(p[0]), Long.parseLong(p[1]), Double.parseDouble(p[2]));
                y.tel = p.length > 3 && p[3].equals("t");
                if (p.length > 6) { y.litre = Double.parseDouble(p[4]); y.l100 = Double.parseDouble(p[5]); y.tlKm = Double.parseDouble(p[6]); }
                if (p.length > 8) { y.yarim = p[7].equals("1"); y.eksik = Double.parseDouble(p[8]); }
            } catch (RuntimeException ignored) { }
        }
    }

    // ---- kayıt ----
    static String yolYaz(Yolculuk y) {
        return y.bas + ";" + y.son + ";" + y.hareketMs + ";" + y.metre + ";" + y.enYuksek + ";" + y.tutar
                + ";" + y.sureMs + ";" + y.trafikMs + ";" + y.blokMs + ";" + y.blokM
                + ";" + y.durMs + ";" + y.durSay + ";" + y.adayMs + ";" + (y.sikisik ? 1 : 0) + ";" + y.bekMs + ";" + y.bekM;
    }
    static Yolculuk yolOku(String s) {
        try {
            String[] p = s.split(";");
            Yolculuk y = new Yolculuk();
            y.bas = Long.parseLong(p[0]); y.son = Long.parseLong(p[1]); y.hareketMs = Long.parseLong(p[2]);
            y.metre = Double.parseDouble(p[3]); y.enYuksek = Double.parseDouble(p[4]);
            if (p.length > 5) y.tutar = Double.parseDouble(p[5]);
            if (p.length > 9) { y.sureMs = Long.parseLong(p[6]); y.trafikMs = Long.parseLong(p[7]); y.blokMs = Long.parseLong(p[8]); y.blokM = Double.parseDouble(p[9]); }
            if (p.length > 15) { y.durMs = Long.parseLong(p[10]); y.durSay = Integer.parseInt(p[11]); y.adayMs = Long.parseLong(p[12]); y.sikisik = p[13].equals("1"); y.bekMs = Long.parseLong(p[14]); y.bekM = Double.parseDouble(p[15]); }
            if (p.length <= 9) { y.sureMs = Math.max(0, y.son - y.bas); y.trafikMs = -1; }
            return y;
        } catch (RuntimeException e) { return null; }
    }
    public String gecmisYaz() {
        StringBuilder b = new StringBuilder();
        for (Yolculuk y : gecmis) b.append(yolYaz(y)).append('\n');
        return b.toString();
    }
    public void gecmisOku(String s) {
        for (String l : s.split("\n")) { Yolculuk y = yolOku(l); if (y != null) gecmis.add(y); }
    }
    public String gunYaz() {
        StringBuilder b = new StringBuilder();
        for (Map.Entry<String, Double> e : gunler.entrySet()) b.append(e.getKey()).append(';').append(e.getValue()).append('\n');
        return b.toString();
    }
    public void gunOku(String s) {
        for (String l : s.split("\n")) {
            String[] p = l.split(";");
            if (p.length == 2) try { gunler.put(p[0], Double.parseDouble(p[1])); } catch (RuntimeException ignored) { }
        }
    }

    static double mesafe(double a1, double o1, double a2, double o2) {
        double r = Math.PI / 180, x = (o2 - o1) * r * Math.cos((a1 + a2) / 2 * r), y = (a2 - a1) * r;
        return Math.sqrt(x * x + y * y) * 6371008.8;
    }
}
