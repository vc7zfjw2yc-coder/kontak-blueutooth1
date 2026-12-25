package com.alikiyak.aracekrani;

import android.app.Notification;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

import java.util.ArrayList;
import java.util.List;

/**
 * Çalan şarkının adı, sanatçısı ve kapağı. Android bunu yalnızca bildirim erişimi verilen uygulamaya gösterir;
 * bildirimlerin kendisi kaydedilmez ve hiçbir yere gönderilmez.
 */
public class Calan extends NotificationListenerService {
    static String sarki = "", sanatci = "";
    static Bitmap kapak;
    private static Calan ben;
    private static String yayin = "";
    private MediaSessionManager yonetici;
    private final List<MediaController> liste = new ArrayList<>();
    private final MediaController.Callback degisti = new MediaController.Callback() {
        @Override public void onMetadataChanged(MediaMetadata m) { sec(); }
        @Override public void onPlaybackStateChanged(PlaybackState s) { sec(); }
    };
    private final MediaSessionManager.OnActiveSessionsChangedListener oturumlar = this::yenile;
    private final BroadcastReceiver zlink = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { yayin = kisa(i.getExtras()); }
    };
    private boolean kayitli;

    static boolean izin(Context c) {
        String s = Settings.Secure.getString(c.getContentResolver(), "enabled_notification_listeners");
        return s != null && s.contains(new ComponentName(c, Calan.class).flattenToString());
    }

    @Override public void onListenerConnected() {
        ben = this;
        try {
            yonetici = (MediaSessionManager) getSystemService(MEDIA_SESSION_SERVICE);
            ComponentName k = new ComponentName(this, Calan.class);
            yonetici.addOnActiveSessionsChangedListener(oturumlar, k);
            yenile(yonetici.getActiveSessions(k));
        } catch (RuntimeException ignored) { }
        if (!kayitli) { registerReceiver(zlink, new IntentFilter("com.zjinnova.zlink")); kayitli = true; }
    }

    @Override public void onListenerDisconnected() { birak(); }
    @Override public void onDestroy() { birak(); super.onDestroy(); }

    private void birak() {
        if (yonetici != null) try { yonetici.removeOnActiveSessionsChangedListener(oturumlar); } catch (RuntimeException ignored) { }
        yenile(null);
        if (kayitli) { unregisterReceiver(zlink); kayitli = false; }
        if (ben == this) ben = null;
    }

    private void yenile(List<MediaController> l) {
        for (MediaController m : liste) m.unregisterCallback(degisti);
        liste.clear();
        if (l != null) for (MediaController m : l) { liste.add(m); m.registerCallback(degisti); }
        sec();
    }

    /** Önce çalan, sonra adı bilinen oturum */
    private void sec() {
        MediaMetadata en = null;
        boolean enCalan = false;
        for (MediaController m : liste) {
            MediaMetadata d = m.getMetadata();
            PlaybackState s = m.getPlaybackState();
            boolean calan = s != null && s.getState() == PlaybackState.STATE_PLAYING;
            if (ad(d).isEmpty() || (en != null && (enCalan || !calan))) continue;
            en = d;
            enCalan = calan;
        }
        sarki = ad(en);
        sanatci = en == null ? "" : ilk(en, MediaMetadata.METADATA_KEY_ARTIST, MediaMetadata.METADATA_KEY_ALBUM_ARTIST, MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE);
        Bitmap b = null;
        if (en != null) {
            b = en.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
            if (b == null) b = en.getBitmap(MediaMetadata.METADATA_KEY_ART);
            if (b == null) b = en.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);
        }
        kapak = b == null || b.isRecycled() || b.getWidth() < 1 ? null : Bitmap.createScaledBitmap(b, 160, 160, true);
    }

    private static String ad(MediaMetadata d) { return d == null ? "" : ilk(d, MediaMetadata.METADATA_KEY_TITLE, MediaMetadata.METADATA_KEY_DISPLAY_TITLE); }
    private static String ilk(MediaMetadata d, String... k) {
        for (String a : k) { CharSequence s = d.getText(a); if (s != null && s.toString().trim().length() > 0) return s.toString().trim(); }
        return "";
    }

    /** Kontrol ekranı: araçtaki uygulamalar şarkı bilgisi veriyor mu */
    static String rapor(Context c) {
        Calan b = ben;
        if (b == null) return "Bildirim erişimi açık ama servis henüz başlamadı. 10 saniye sonra yeniden bak; olmazsa araç ekranını kapatıp aç.";
        StringBuilder s = new StringBuilder(sarki.isEmpty() ? "Şu an hiçbir uygulama şarkı adı vermiyor.\n" : "Bulunan şarkı: " + sarki + (sanatci.isEmpty() ? "" : " · " + sanatci) + (kapak == null ? " (kapak yok)" : " (kapak var)") + "\n");
        s.append("\nMüzik oturumları (").append(b.liste.size()).append("):\n");
        for (MediaController m : b.liste) {
            MediaMetadata d = m.getMetadata();
            PlaybackState p = m.getPlaybackState();
            s.append("• ").append(isim(c, m.getPackageName())).append(" [").append(m.getPackageName()).append("] durum ").append(p == null ? "yok" : "" + p.getState())
                    .append(", bilgi ").append(d == null ? "yok" : d.keySet().isEmpty() ? "boş" : d.keySet().toString().replace("android.media.metadata.", "")).append('\n');
        }
        String z = "";
        try {
            for (StatusBarNotification n : b.getActiveNotifications())
                if (n.getPackageName().contains("zlink")) z += kisa(n.getNotification().extras) + "\n";
        } catch (RuntimeException ignored) { }
        s.append("\nZLINK bildirimi: ").append(z.isEmpty() ? "yok" : z).append("\nZLINK yayını: ").append(yayin.isEmpty() ? "yok" : yayin);
        return s.toString();
    }

    private static String kisa(Bundle b) {
        if (b == null) return "boş";
        StringBuilder s = new StringBuilder();
        try {
            for (String k : b.keySet()) {
                Object v = b.get(k);
                if (v instanceof CharSequence || v instanceof Number || v instanceof Boolean) {
                    String t = v.toString();
                    s.append(k.replace(Notification.EXTRA_TITLE, "title")).append('=').append(t.length() > 40 ? t.substring(0, 40) + "…" : t).append("; ");
                }
            }
        } catch (RuntimeException ignored) { }
        return s.length() > 600 ? s.substring(0, 600) : s.toString();
    }

    private static String isim(Context c, String p) {
        try { PackageManager m = c.getPackageManager(); return m.getApplicationLabel(m.getApplicationInfo(p, 0)).toString(); } catch (PackageManager.NameNotFoundException e) { return p; }
    }
}
