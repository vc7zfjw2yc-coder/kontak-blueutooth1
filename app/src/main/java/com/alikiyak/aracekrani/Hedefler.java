package com.alikiyak.aracekrani;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** "Nereye?" pencereleri, son gidilen yerler ve iPhone ile alışveriş. Ana iş parçacığında çalışır. */
final class Hedefler {
    private Hedefler() { }
    private static final int SON = 8;
    private static final long SAKLA = 2 * 3600_000L;       // araç kapanıp açılınca hedef bu süre durur
    /** Pencere açıkken telefon sık konuşsun, sonuç beklemesin */
    static boolean acik;
    private static final Handler el = new Handler(Looper.getMainLooper());

    // ---- iPhone ----
    static JSONObject istek() throws JSONException {
        Rota r = Rota.ben;
        JSONObject o = new JSONObject();
        if (r.konumVar()) o.put("lat", r.lat()).put("lon", r.lon());
        if (r.aranan != null) return o.put("no", r.araNo).put("ara", r.aranan);
        if (!r.yolBekler || r.hedef == null || !r.konumVar()) return null;
        if (!Double.isNaN(r.yon())) o.put("yon", Math.round(r.yon()));
        return o.put("no", r.yolNo).put("hlat", r.hedef.lat).put("hlon", r.hedef.lon);
    }

    static void sonuc(JSONObject o) {
        int no = o.optInt("no");
        String h = o.has("hata") ? o.optString("hata") : null;
        if (o.has("p") || !o.optBoolean("arama")) {
            Rota.ben.yolGeldi(no, o.has("p") ? o.optString("p") : null, o.optDouble("m", 0), o.optDouble("sn", 0), h, SystemClock.elapsedRealtime(), trafik(o), o.optInt("g"), donusler(o), donusAd(o));
            MainActivity.yenile();
        } else Rota.ben.aramaGeldi(no, oku(o.optJSONArray("l")), h);
    }

    private static int[][] trafik(JSONObject o) {
        if (!o.optBoolean("trafik")) return null;
        JSONArray a = o.optJSONArray("t");
        List<int[]> l = new ArrayList<>();
        for (int i = 0; a != null && i < Math.min(a.length(), 300); i++) {
            JSONArray s = a.optJSONArray(i);
            if (s != null && s.length() == 3) l.add(new int[]{s.optInt(0), s.optInt(1), s.optInt(2)});
        }
        return l.toArray(new int[0][]);
    }

    /** d: [[enlem, boylam, tür, çıkış, yol adı]] */
    private static JSONArray donus(JSONObject o, int i) {
        JSONArray a = o.optJSONArray("d"), s = a == null ? null : a.optJSONArray(i);
        return s != null && s.length() == 5 && Math.abs(s.optInt(2)) <= 6 ? s : null;
    }
    private static int donusAdet(JSONObject o) { JSONArray a = o.optJSONArray("d"); return a == null ? 0 : Math.min(a.length(), 400); }
    private static double[][] donusler(JSONObject o) {
        List<double[]> l = new ArrayList<>();
        for (int i = 0; i < donusAdet(o); i++) {
            JSONArray s = donus(o, i);
            if (s != null) l.add(new double[]{s.optDouble(0, 0), s.optDouble(1, 0), s.optInt(2), s.optInt(3)});
        }
        return l.toArray(new double[0][]);
    }
    private static String[] donusAd(JSONObject o) {
        List<String> l = new ArrayList<>();
        for (int i = 0; i < donusAdet(o); i++) { JSONArray s = donus(o, i); if (s != null) l.add(s.optString(4)); }
        return l.toArray(new String[0]);
    }

    // ---- saklama ----
    private static List<Rota.Yer> oku(JSONArray a) { return oku(a, 12); }
    private static List<Rota.Yer> oku(JSONArray a, int en) {
        List<Rota.Yer> l = new ArrayList<>();
        for (int i = 0; a != null && i < Math.min(a.length(), en); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null || !o.has("lat") || !o.has("lon")) continue;
            double la = o.optDouble("lat"), lo = o.optDouble("lon");
            if (Math.abs(la) <= 85 && Math.abs(lo) <= 180) l.add(new Rota.Yer(o.optString("ad"), o.optString("alt"), la, lo));
        }
        return l;
    }
    private static JSONObject yaz(Rota.Yer y) throws JSONException { return new JSONObject().put("ad", y.ad).put("alt", y.alt).put("lat", y.lat).put("lon", y.lon); }

    private static List<Rota.Yer> sonlar(Context c) {
        try { return oku(new JSONArray(Depo.ayar(c).getString("sonYerler", "[]"))); } catch (JSONException e) { return new ArrayList<>(); }
    }

    // Kayıtlı yerler: asıl liste iPhone'da durur (telYerler); araçta eklenenler telefon alana kadar yeniYerler'de bekler
    private static List<Rota.Yer> liste(Context c, String ad) {
        try { return oku(new JSONArray(Depo.ayar(c).getString(ad, "[]")), 40); } catch (JSONException e) { return new ArrayList<>(); }
    }
    private static boolean var(List<Rota.Yer> l, Rota.Yer y) {
        for (Rota.Yer x : l) if (Rota.uzaklik(x.lat, x.lon, y.lat, y.lon) < 15) return true;
        return false;
    }
    private static List<Rota.Yer> kayitlilar(Context c) {
        List<Rota.Yer> l = liste(c, "telYerler");
        for (Rota.Yer y : liste(c, "yeniYerler")) if (!var(l, y)) l.add(y);
        return l;
    }
    private static void yazListe(Context c, String ad, List<Rota.Yer> l) {
        JSONArray j = new JSONArray();
        try { for (Rota.Yer y : l) j.put(yaz(y)); } catch (JSONException ignored) { }
        String s = j.toString();
        if (!s.equals(Depo.ayar(c).getString(ad, ""))) Depo.ayar(c).edit().putString(ad, s).apply();
    }
    /** iPhone'un listesi geldi; ona ulaşmış olanlar bekleyenlerden düşer */
    static void yerlerGeldi(Context c, JSONArray a) {
        if (a == null) return;
        List<Rota.Yer> t = oku(a, 40), k = new ArrayList<>();
        yazListe(c, "telYerler", t);
        for (Rota.Yer y : liste(c, "yeniYerler")) if (!var(t, y)) k.add(y);
        yazListe(c, "yeniYerler", k);
    }
    /** Telefonun henüz almadığı kayıtlar; yoksa null */
    static JSONArray yeniYerler(Context c) {
        JSONArray j = new JSONArray();
        try { for (Rota.Yer y : liste(c, "yeniYerler")) j.put(yaz(y)); } catch (JSONException ignored) { }
        return j.length() == 0 ? null : j;
    }
    private static void yerKaydet(Activity a, Rota.Yer y, Runnable sonra) {
        final EditText e = new EditText(a);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        e.setText(y.ad);
        e.setSelectAllOnFocus(true);
        AlertDialog d = new AlertDialog.Builder(a).setTitle("Yeri kaydet, adı ne olsun?").setView(e).setNegativeButton("Vazgeç", null)
                .setPositiveButton("Kaydet", (x, w) -> {
                    String s = e.getText().toString().trim();
                    List<Rota.Yer> l = liste(a, "yeniYerler");
                    if (l.size() < 40) l.add(new Rota.Yer(s.isEmpty() ? y.ad : s.substring(0, Math.min(40, s.length())), y.alt.isEmpty() ? y.ad : y.alt, y.lat, y.lon));
                    yazListe(a, "yeniYerler", l);
                    Toast.makeText(a, "Kaydedildi.", Toast.LENGTH_SHORT).show();
                    if (sonra != null) sonra.run();
                }).create();
        d.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        d.show();
    }

    static void kaydet(Context c) {
        try {
            Rota.Yer h = Rota.ben.hedef;
            Depo.ayar(c).edit().putString("hedef", h == null ? "" : yaz(h).toString()).putLong("hedefT", Saat.simdi()).apply();
        } catch (JSONException ignored) { }
    }

    static void yukle(Context c) {
        SharedPreferences a = Depo.ayar(c);
        String s = a.getString("hedef", "");
        long gecen = Saat.simdi() - a.getLong("hedefT", 0);
        if (s.isEmpty() || Rota.ben.hedef != null || gecen < 0 || gecen > SAKLA) return;
        try {
            List<Rota.Yer> l = oku(new JSONArray().put(new JSONObject(s)));
            if (!l.isEmpty()) Rota.ben.hedefKoy(l.get(0), SystemClock.elapsedRealtime());
        } catch (JSONException ignored) { }
    }

    /** iPhone'dan gelen hedef; açık "Nereye?" penceresi kapanır. Cevap: hata yazısı ya da null */
    static String telefondan(Context c, JSONObject o) {
        List<Rota.Yer> l = o == null ? new ArrayList<>() : oku(new JSONArray().put(o));
        if (l.isEmpty()) return "Yer okunamadı.";
        if (pencere != null) { try { if (pencere.isShowing()) pencere.dismiss(); } catch (RuntimeException ignored) { } pencere = null; }
        sec(c, l.get(0));
        Toast.makeText(c, "Telefondan hedef geldi: " + l.get(0).ad, Toast.LENGTH_LONG).show();
        return null;
    }
    private static AlertDialog pencere;

    private static void sec(Context a, Rota.Yer y) {
        Rota.ben.hedefKoy(y, SystemClock.elapsedRealtime());
        kaydet(a);
        List<Rota.Yer> l = sonlar(a);
        l.add(0, y);
        JSONArray j = new JSONArray();
        try {
            for (int i = 0; i < l.size() && j.length() < SON; i++)
                if (i == 0 || Rota.uzaklik(y.lat, y.lon, l.get(i).lat, l.get(i).lon) > 30) j.put(yaz(l.get(i)));
        } catch (JSONException ignored) { }
        Depo.ayar(a).edit().putString("sonYerler", j.toString()).apply();
        MainActivity.yenile();
        if (!Rota.ben.konumVar()) Toast.makeText(a, "Aracın konumu gelince yol çizilecek.", Toast.LENGTH_LONG).show();
    }

    // ---- pencereler ----
    static void ac(Activity a) {
        Rota.Yer h = Rota.ben.hedef;
        if (h != null) {
            AlertDialog.Builder b = new AlertDialog.Builder(a).setTitle(h.ad.isEmpty() ? "Hedef" : h.ad).setMessage(h.alt + (Rota.ben.x == null ? "" : "\n\n" + Rota.ben.trafikYazi()))
                    .setPositiveButton("Kapat", null)
                    .setNegativeButton("Yolu bitir", (d, w) -> { Rota.ben.bitir(); kaydet(a); MainActivity.yenile(); });
            if (!gidiyor(a)) b.setNeutralButton("Başka yer", (d, w) -> sor(a, ""));
            b.show();
        } else if (gidiyor(a)) Toast.makeText(a, "Gideceğin yeri araç dururken yaz.", Toast.LENGTH_LONG).show();
        else sor(a, "");
    }
    private static boolean gidiyor(Context c) { return SurusServisi.hareketKmh(c) > 8; }

    private static ArrayAdapter<String> liste(Activity a, List<Rota.Yer> l) { return liste(a, l, kayitlilar(a)); }
    /** Kayıtlı yerlerin başında yıldız */
    private static ArrayAdapter<String> liste(Activity a, List<Rota.Yer> l, List<Rota.Yer> kayitli) {
        List<String> s = new ArrayList<>();
        Rota r = Rota.ben;
        for (Rota.Yer y : l) {
            String u = r.konumVar() ? Rota.mesafe(Rota.uzaklik(r.lat(), r.lon(), y.lat, y.lon)) : "";
            s.add((var(kayitli, y) ? "★ " : "") + y.ad + "\n" + y.alt + (y.alt.isEmpty() || u.isEmpty() ? "" : " · ") + u);
        }
        return new ArrayAdapter<>(a, android.R.layout.simple_list_item_1, s);
    }

    private static void sor(Activity a, String yazilan) {
        final EditText e = new EditText(a);
        e.setHint("Yer, cadde ya da mahalle (iPhone'dan da gönderebilirsin)");
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        e.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        e.setText(yazilan);
        e.setSelectAllOnFocus(true);
        final List<Rota.Yer> l = kayitlilar(a);
        for (Rota.Yer y : sonlar(a)) if (!var(l, y)) l.add(y);
        android.widget.LinearLayout k = new android.widget.LinearLayout(a);
        k.setOrientation(android.widget.LinearLayout.VERTICAL);
        int b = (int) (20 * a.getResources().getDisplayMetrics().density);
        k.setPadding(b, b / 2, b, 0);
        k.addView(e);
        final AlertDialog[] d = new AlertDialog[1];
        if (!l.isEmpty()) {
            android.widget.ListView v = new android.widget.ListView(a);
            v.setAdapter(liste(a, l));
            v.setOnItemClickListener((p, w, n, id) -> { d[0].dismiss(); sec(a, l.get(n)); });
            v.setOnItemLongClickListener((p, w, n, id) -> {
                Rota.Yer y = l.get(n);
                if (var(kayitlilar(a), y)) Toast.makeText(a, "Bu yer kayıtlı. Silmek için iPhone'da Araçlarım'ı kullan.", Toast.LENGTH_LONG).show();
                else { d[0].dismiss(); yerKaydet(a, y, () -> sor(a, "")); }
                return true;
            });
            android.widget.TextView t = new android.widget.TextView(a);
            t.setText("Kaydetmek için yere uzun bas");
            t.setTextSize(14);
            t.setPadding(b / 4, b / 4, 0, b / 4);
            k.addView(t);
            k.addView(v);
        }
        d[0] = new AlertDialog.Builder(a).setTitle("Nereye?").setView(k)
                .setPositiveButton("Ara", (x, w) -> ara(a, e.getText().toString().trim()))
                .setNegativeButton("Vazgeç", null).create();
        d[0].setOnDismissListener(x -> { if (pencere == d[0]) pencere = null; if (Rota.ben.aranan == null) acik = false; });
        e.setOnEditorActionListener((v, n, o) -> {
            if (n != EditorInfo.IME_ACTION_SEARCH && n != EditorInfo.IME_NULL) return false;
            if (d[0].isShowing()) { d[0].dismiss(); ara(a, e.getText().toString().trim()); }
            return true;
        });
        d[0].getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE | (l.isEmpty() ? WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE : WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN));
        acik = true;
        pencere = d[0];
        d[0].show();
    }

    private static void ara(Activity a, String metin) {
        if (metin.length() < 2) { acik = false; return; }
        if (metin.length() > 100) metin = metin.substring(0, 100);
        final String m = metin;
        if (!TelefonEs.yakinda()) { acik = false; hata(a, m, "iPhone bağlı değil. CarPlay bağlanınca yeniden dene."); return; }
        final AlertDialog b = new AlertDialog.Builder(a).setTitle(m).setMessage("Aranıyor…").setNegativeButton("Vazgeç", null).create();
        final Runnable sure = () -> { Rota.ben.aramaBirak(); kapat(a, b); hata(a, m, "iPhone cevap vermedi. Araçlarım güncel olmalı ve yolculuk başlamış olmalı."); };
        b.setOnDismissListener(x -> { el.removeCallbacks(sure); acik = false; if (m.equals(Rota.ben.aranan)) Rota.ben.aramaBirak(); });
        acik = true;
        b.show();
        el.postDelayed(sure, 35_000);
        Rota.ben.ara(m, (l, h) -> {
            kapat(a, b);
            if (a.isFinishing() || a.isDestroyed()) return;
            if (h != null || l.isEmpty()) { hata(a, m, h != null ? h : "Bulunamadı. Daha kısa ya da başka bir adla dene."); return; }
            AlertDialog s = new AlertDialog.Builder(a).setTitle("Hangisi? (kaydetmek için uzun bas)").setAdapter(liste(a, l), (d, n) -> sec(a, l.get(n)))
                    .setNeutralButton("Yeniden yaz", (d, w) -> sor(a, m)).setNegativeButton("Vazgeç", null).create();
            s.getListView().setOnItemLongClickListener((p, w, n, id) -> {
                Rota.Yer y = l.get(n);
                if (var(kayitlilar(a), y)) Toast.makeText(a, "Bu yer zaten kayıtlı.", Toast.LENGTH_SHORT).show();
                else yerKaydet(a, y, null);
                return true;
            });
            s.show();
        });
    }

    private static void kapat(Activity a, AlertDialog b) { if (!a.isFinishing() && !a.isDestroyed() && b.isShowing()) b.dismiss(); }

    private static void hata(Activity a, String metin, String m) {
        if (a.isFinishing() || a.isDestroyed()) return;
        new AlertDialog.Builder(a).setMessage(m).setPositiveButton("Yeniden dene", (d, w) -> sor(a, metin)).setNegativeButton("Kapat", null).show();
    }
}
