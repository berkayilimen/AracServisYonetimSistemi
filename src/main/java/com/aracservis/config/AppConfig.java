package com.aracservis.config;

import java.time.DayOfWeek;
import java.util.List;

/**
 * Uygulama genelinde kullanılan sabit ayarlar ve iş kuralı parametreleri.
 */
public final class AppConfig {

    public static final String UYGULAMA_ADI = "Araç Servis ve Bakım Yönetim Sistemi";

    /** Testlerde farklı bir veritabanı dosyası kullanabilmek için sistem özelliği ile değiştirilebilir. */
    public static final String VARSAYILAN_DB_DOSYASI = "arac_servis.db";

    /** Aynı tarih ve saat dilimine alınabilecek en fazla randevu sayısı (servisteki lift sayısı). */
    public static final int SAAT_DILIMI_KAPASITESI = 3;

    /** Randevu alınabilecek saat dilimleri (servis çalışma saatleri 09:00 - 17:00). */
    public static final List<String> CALISMA_SAATLERI = List.of(
            "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00");

    /** Servisin kapalı olduğu gün; bu güne randevu verilmez. */
    public static final DayOfWeek KAPALI_GUN = DayOfWeek.SUNDAY;

    public static final double ACIL_SERVIS_FARK_ORANI = 0.25;
    public static final double SADIK_MUSTERI_INDIRIM_ORANI = 0.10;
    public static final int MIN_SIFRE_UZUNLUGU = 6;

    private AppConfig() {
    }

    public static String getDbUrl() {
        return "jdbc:sqlite:" + System.getProperty("aracservis.db", VARSAYILAN_DB_DOSYASI);
    }
}
