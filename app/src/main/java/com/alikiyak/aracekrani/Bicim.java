package com.alikiyak.aracekrani;

import java.util.Locale;

final class Bicim {
    private static final Locale TR = new Locale("tr", "TR");
    private Bicim() { }
    static String km1(double m) { return String.format(TR, "%,.1f", Math.floor(m / 100) / 10); }
    static String km0(double m) { return String.format(TR, "%,d", (long) Math.floor(m / 1000)); }
    static String sure(long ms) {
        long d = ms / 60000;
        return d < 60 ? d + " dk" : (d / 60) + " sa " + (d % 60) + " dk";
    }
}
