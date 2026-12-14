package com.aracservis.util;

import java.text.NumberFormat;
import java.util.Locale;

/** Tutarları "1.250,00 TL" biçiminde gösterir. */
public final class ParaFormat {

    private static final NumberFormat FORMAT = NumberFormat.getNumberInstance(Locale.forLanguageTag("tr-TR"));

    static {
        FORMAT.setMinimumFractionDigits(2);
        FORMAT.setMaximumFractionDigits(2);
    }

    private ParaFormat() {
    }

    public static String tl(Double tutar) {
        if (tutar == null) {
            return "-";
        }
        return FORMAT.format(tutar) + " TL";
    }

    /** Form alanına yazılacak sade sayı: 1500.0 -> "1500", 1250.5 -> "1250,5". */
    public static String sayi(double tutar) {
        if (tutar == Math.rint(tutar)) {
            return String.valueOf((long) tutar);
        }
        return String.valueOf(tutar).replace('.', ',');
    }
}
