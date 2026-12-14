package com.aracservis.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Tarihlerin veritabanı (ISO) ve ekran (gg.aa.yyyy) biçimleri arasında dönüştürülmesi. */
public final class TarihUtil {

    public static final DateTimeFormatter DB_TARIH = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DB_TARIH_SAAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final DateTimeFormatter EKRAN_TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    public static final DateTimeFormatter EKRAN_TARIH_SAAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private TarihUtil() {
    }

    public static String simdi() {
        return LocalDateTime.now().format(DB_TARIH_SAAT);
    }

    public static String bugun() {
        return LocalDate.now().format(DB_TARIH);
    }

    public static String dbTarih(LocalDate tarih) {
        return tarih.format(DB_TARIH);
    }

    public static LocalDate tarihOku(String dbTarih) {
        return LocalDate.parse(dbTarih, DB_TARIH);
    }

    /** "2026-12-14" -> "14.12.2026", "2026-12-14 10:30" -> "14.12.2026 10:30" */
    public static String ekranTarihi(String dbDeger) {
        if (dbDeger == null || dbDeger.isBlank()) {
            return "";
        }
        if (dbDeger.length() > 10) {
            return LocalDateTime.parse(dbDeger, DB_TARIH_SAAT).format(EKRAN_TARIH_SAAT);
        }
        return LocalDate.parse(dbDeger, DB_TARIH).format(EKRAN_TARIH);
    }
}
