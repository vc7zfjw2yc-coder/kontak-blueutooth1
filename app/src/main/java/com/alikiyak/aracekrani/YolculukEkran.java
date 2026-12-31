package com.alikiyak.aracekrani;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.OverScroller;

/** Yolculuklar gün gün: yol, süre, trafikte ve akıcı geçen süre, yakıt tutarı. */
public class YolculukEkran extends Activity {
    private Gorunum g;
    private final Runnable yenile = new Runnable() {
        @Override public void run() { g.doldur(); g.postDelayed(this, 5000); }
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(g = new Gorunum(this));
    }
    @Override protected void onResume() { super.onResume(); SurusServisi.onde(true); yenile.run(); }
    @Override protected void onPause() { g.removeCallbacks(yenile); SurusServisi.onde(false); super.onPause(); }
    @Override public void onWindowFocusChanged(boolean o) {
        super.onWindowFocusChanged(o);
        if (o) getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    private final class Gorunum extends View {
        private final YolcuCizici cz = new YolcuCizici();
        private final OverScroller at;
        private boolean sol;
        private int sonY;
        private final GestureDetector el;

        Gorunum(Context c) {
            super(c);
            at = new OverScroller(c);
            el = new GestureDetector(c, new GestureDetector.SimpleOnGestureListener() {
                @Override public boolean onDown(MotionEvent e) { at.forceFinished(true); sol = cz.solda(e.getX()); return true; }
                @Override public boolean onScroll(MotionEvent a, MotionEvent b, float dx, float dy) {
                    if (cz.kaydir(b.getX(), dy, sol)) invalidate();
                    return true;
                }
                @Override public boolean onFling(MotionEvent a, MotionEvent b, float vx, float vy) {
                    sonY = 0;
                    at.fling(0, 0, 0, (int) -vy, 0, 0, -100000, 100000);
                    postInvalidateOnAnimation();
                    return true;
                }
                @Override public boolean onSingleTapUp(MotionEvent e) {
                    int n = cz.bul(e.getX(), e.getY());
                    if (n == YolcuCizici.GERI) finish();
                    else if (n == YolcuCizici.BITIR) { Depo.km(YolculukEkran.this).bitir(); Depo.kaydet(YolculukEkran.this); doldur(); }
                    else if (n >= 0) { cz.sec(n); invalidate(); }
                    return true;
                }
            });
        }
        void doldur() { cz.veri(Depo.km(YolculukEkran.this), Saat.simdi(), Depo.yolYerleri(YolculukEkran.this)); invalidate(); }
        @Override public void computeScroll() {
            if (!at.computeScrollOffset()) return;
            int y = at.getCurrY();
            if (cz.kaydir(0, y - sonY, sol)) postInvalidateOnAnimation(); else at.forceFinished(true);
            sonY = y;
        }
        @Override protected void onSizeChanged(int w, int h, int a, int b) { cz.boyut(w, h); }
        @Override protected void onDraw(Canvas c) { cz.ciz(c); }
        @Override public boolean onTouchEvent(MotionEvent e) { return el.onTouchEvent(e); }
    }
}
