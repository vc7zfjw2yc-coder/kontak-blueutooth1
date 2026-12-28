package com.alikiyak.aracekrani;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** ELM327 cevaplarını çözer. Yalnızca okuma komutları (mod 01 ve 03) kullanılır, araca hiçbir şey yazılmaz. */
final class Obd {
    private Obd() { }
    private static final Locale TR = new Locale("tr", "TR");
    /** Denenen değerler: numara, ad */
    static final int[] NO = {0x0C, 0x0D, 0x05, 0x04, 0x11, 0x0F, 0x0B, 0x10, 0x2F, 0x42, 0x46, 0x5C, 0x5E, 0x51, 0x1F, 0x31, 0xA6};
    static final String[] AD = {"Devir", "Hız", "Motor suyu", "Motor yükü", "Gaz kelebeği", "Emme havası", "Emme basıncı", "Hava akışı",
            "Yakıt seviyesi", "Voltaj (beyin)", "Dış sıcaklık", "Yağ sıcaklığı", "Anlık yakıt", "Yakıt türü", "Çalışma süresi", "Kod silineli yol", "Araç km"};

    /** "010C" isteğinin cevabındaki veri baytları; cevap yoksa null */
    static int[] veri(String cevap, int mod, int pid) {
        if (cevap == null) return null;
        String bas = String.format(Locale.US, pid < 0 ? "%02X" : "%02X%02X", mod + 0x40, pid);
        for (String s : cevap.toUpperCase(Locale.US).split("[\\r\\n>]+")) {
            s = s.replace(" ", "");
            int i = s.indexOf(bas);
            if (i < 0 || !s.substring(i).matches("[0-9A-F]+")) continue;
            if (i > 0 && !s.substring(0, i).matches("SEARCHING\\.*|BUSINIT:?\\.*(OK)?")) continue;
            s = s.substring(i + bas.length());
            int[] v = new int[s.length() / 2];
            for (int n = 0; n < v.length; n++) v[n] = Integer.parseInt(s.substring(2 * n, 2 * n + 2), 16);
            return v;
        }
        return null;
    }

    /** 0100, 0120… cevabındaki 32 bitlik destek listesi */
    static boolean destek(int[] v, int bas, int pid) {
        int n = pid - bas - 1;
        return v != null && n >= 0 && n < 32 && v.length > n / 8 && (v[n / 8] >> (7 - n % 8) & 1) == 1;
    }

    /** Okunur değer; veri eksikse null */
    static String yazi(int pid, int[] v) {
        if (v == null || v.length < 1) return null;
        int a = v[0], ab = v.length > 1 ? a * 256 + v[1] : -1;
        switch (pid) {
            case 0x0C: return ab < 0 ? null : ab / 4 + " devir/dk";
            case 0x0D: return a + " km/sa";
            case 0x05: case 0x0F: case 0x46: case 0x5C: return a - 40 + " °C";
            case 0x04: case 0x11: case 0x2F: return "%" + Math.round(a * 100 / 255.0);
            case 0x0B: return a + " kPa";
            case 0x10: return ab < 0 ? null : String.format(TR, "%.1f g/sn", ab / 100.0);
            case 0x42: return ab < 0 ? null : String.format(TR, "%.1f V", ab / 1000.0);
            case 0x5E: return ab < 0 ? null : String.format(TR, "%.1f L/sa", ab / 20.0);
            case 0x51: return a == 1 ? "benzin" : a == 4 ? "dizel" : a == 5 ? "LPG" : a == 6 ? "CNG" : "kod " + a;
            case 0x1F: return ab < 0 ? null : ab / 60 + " dk";
            case 0x31: return ab < 0 ? null : ab + " km";
            case 0xA6: return v.length < 4 ? null : String.format(TR, "%,.1f km", ((long) a << 24 | v[1] << 16 | v[2] << 8 | v[3]) / 10.0);
            default: return null;
        }
    }

    /** Yokuşta depo şamandırası oynar: seviye ancak gidilen yolun yakabileceği kadar düşer, eğim ortalansın diye 10 km'de oturur; 12 puan artış yakıt alımıdır. Yüzde, km */
    static double depoSuz(double eski, double eskiKm, int okunan, double km) {
        if (eski < 0 || okunan - eski >= 12) return okunan;
        double yol = Math.max(0, km - eskiKm), adim = (okunan - eski) * (1 - Math.exp(-yol / 10));
        return eski + Math.max(-yol * .25, Math.min(yol * .4, adim));
    }

    /** Yakıt çalkalandığı için son okumaların ortancası */
    static int ortanca(int[] son, int adet) {
        if (adet <= 0) return -1;
        int[] a = java.util.Arrays.copyOf(son, Math.min(adet, son.length));
        java.util.Arrays.sort(a);
        return a[a.length / 2];
    }

    /** Benzinle 100 km'de litre: girilmediyse LPG tüketiminden (LPG hacimce yaklaşık %20 fazla yakar), o da yoksa fabrika şehir içi değeri */
    static double benzinTuketim(double girilen, double lpg) { return girilen > 0 ? girilen : lpg >= 5 && lpg <= 25 ? lpg / 1.2 : 9.4; }

    /** Sayılmayan yedek yakıt (litre). 27.12.2026: depo %26-29 iken aracın menzili 63 km gösterdi, bununla 60-70 km çıkıyor */
    static final double YEDEK = 6;
    /** Yedeğe kadar kalan yol, 10 km'ye yuvarlı */
    static int kalanYol(int yuzde, double depo, double l100) { return (int) Math.round(Math.max(0, yuzde / 100.0 * depo - YEDEK) / l100 * 10) * 10; }

    /** Araçtaki menzil girildiyse o anki seviyeden bulunan yedek (litre) */
    static double yedekBul(double yuzde, double depo, double l100, double menzil) { return yuzde / 100 * depo - menzil * l100 / 100; }
    /** Araca eşitlenmiş kalan yol (km); benzin alınmadıkça girilen menzilden fazla çıkmaz */
    static int esitYol(double yuzde, double depo, double l100, double yedek, double menzil, double menzilYuzde, boolean alindi) {
        double yol = Math.max(0, (yuzde / 100 * depo - yedek) / l100 * 100);
        return (int) Math.round(alindi || yuzde - menzilYuzde >= 12 ? yol : Math.min(yol, menzil));
    }

    /** LPG tankında kalan litre */
    static double lpgLitre(double tank, double l100, double km) { return Math.max(0, tank - km * l100 / 100); }

    /** LPG: her alımda tam dolduğu varsayılır; km: son alımdan beri. 10 km'ye yuvarlı, bittiyse 0 */
    static int lpgYol(double tank, double l100, double km) { return (int) Math.max(0, Math.round((tank / l100 * 100 - km) / 10) * 10); }

    /** Saklanan depo ölçümü hâlâ geçerli mi: ölçümden sonra benzin alındıysa değil. telefon: alımın yalnızca günü bilinir */
    static boolean olcumGecerli(long olcum, long alim, boolean telefon) {
        return olcum > 0 && (alim <= olcum || (telefon && KmHesap.gunFarki(olcum, alim) <= 0));
    }

    /** Mod 03: kayıtlı arıza kodları. can: CAN'de ilk bayt kod sayısıdır */
    static List<String> kodlar(int[] v, boolean can) {
        List<String> l = new ArrayList<>();
        for (int i = can ? 1 : 0; v != null && i + 1 < v.length; i += 2) {
            if (v[i] == 0 && v[i + 1] == 0) continue;
            l.add("PCBU".charAt(v[i] >> 6) + String.format(Locale.US, "%d%X%02X", v[i] >> 4 & 3, v[i] & 15, v[i + 1]));
        }
        return l;
    }
}
