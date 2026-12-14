package com.aracservis.util;

import com.aracservis.config.AppConfig;
import com.aracservis.exception.IsKuraliException;

import java.time.Year;
import java.util.regex.Pattern;

/**
 * Kullanıcı girdilerinin doğrulanması. Geçersiz girdide kullanıcıya gösterilecek
 * açıklayıcı bir mesajla IsKuraliException fırlatılır.
 */
public final class Dogrulama {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$");
    private static final Pattern TELEFON = Pattern.compile("^0?5\\d{9}$|^0?[2-4]\\d{9}$");
    // Türk plakası: il kodu (01-81) + 1-3 harf + 2-4 rakam
    private static final Pattern PLAKA = Pattern.compile("^(0[1-9]|[1-7][0-9]|8[01])[A-Z]{1,3}\\d{2,4}$");

    private Dogrulama() {
    }

    public static String bosOlamaz(String deger, String alanAdi) {
        if (deger == null || deger.isBlank()) {
            throw new IsKuraliException(alanAdi + " alanı boş bırakılamaz.");
        }
        return deger.trim();
    }

    public static String email(String email) {
        String temiz = bosOlamaz(email, "E-posta").toLowerCase(java.util.Locale.ROOT);
        if (!EMAIL.matcher(temiz).matches()) {
            throw new IsKuraliException("Geçerli bir e-posta adresi giriniz (ör. ad@ornek.com).");
        }
        return temiz;
    }

    public static String telefon(String telefon) {
        String temiz = bosOlamaz(telefon, "Telefon").replaceAll("[\\s()-]", "");
        if (!TELEFON.matcher(temiz).matches()) {
            throw new IsKuraliException("Geçerli bir telefon numarası giriniz (ör. 05321234567).");
        }
        return temiz.startsWith("0") ? temiz : "0" + temiz;
    }

    /** Plakayı büyük harfe çevirir, boşlukları kaldırır ve biçimini kontrol eder. */
    public static String plaka(String plaka) {
        String temiz = bosOlamaz(plaka, "Plaka").replaceAll("\\s", "").toUpperCase(java.util.Locale.ROOT);
        if (!PLAKA.matcher(temiz).matches()) {
            throw new IsKuraliException("Geçerli bir plaka giriniz (ör. 39 ABC 123).");
        }
        return temiz;
    }

    public static int modelYili(int yil) {
        int enFazla = Year.now().getValue() + 1;
        if (yil < 1950 || yil > enFazla) {
            throw new IsKuraliException("Model yılı 1950 ile " + enFazla + " arasında olmalıdır.");
        }
        return yil;
    }

    public static int kilometre(int km) {
        if (km < 0) {
            throw new IsKuraliException("Kilometre negatif olamaz.");
        }
        return km;
    }

    public static String sifre(String sifre) {
        if (sifre == null || sifre.length() < AppConfig.MIN_SIFRE_UZUNLUGU) {
            throw new IsKuraliException("Şifre en az " + AppConfig.MIN_SIFRE_UZUNLUGU + " karakter olmalıdır.");
        }
        return sifre;
    }

    public static double tutar(double tutar, String alanAdi) {
        if (tutar < 0) {
            throw new IsKuraliException(alanAdi + " negatif olamaz.");
        }
        return tutar;
    }

    public static int tamSayiOku(String metin, String alanAdi) {
        String temiz = bosOlamaz(metin, alanAdi).replace(".", "").replace(" ", "");
        try {
            return Integer.parseInt(temiz);
        } catch (NumberFormatException e) {
            throw new IsKuraliException(alanAdi + " alanına geçerli bir tam sayı giriniz.");
        }
    }

    public static double ondalikOku(String metin, String alanAdi) {
        String temiz = bosOlamaz(metin, alanAdi).replace(" ", "").replace(",", ".");
        try {
            return Double.parseDouble(temiz);
        } catch (NumberFormatException e) {
            throw new IsKuraliException(alanAdi + " alanına geçerli bir sayı giriniz.");
        }
    }
}
