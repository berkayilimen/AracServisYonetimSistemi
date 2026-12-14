package com.aracservis.strategy;

/** Tutarları kuruş hassasiyetine yuvarlar. */
final class ParaUtil {

    private ParaUtil() {
    }

    static double yuvarla(double tutar) {
        return Math.round(tutar * 100.0) / 100.0;
    }
}
