package com.aracservis.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Şifreler veritabanında açık metin olarak değil, SHA-256 özeti olarak saklanır. */
public final class SifreUtil {

    private SifreUtil() {
    }

    public static String hashle(String sifre) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] ozet = digest.digest(sifre.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : ozet) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algoritması bulunamadı.", e);
        }
    }

    public static boolean dogrula(String sifre, String hash) {
        return hashle(sifre).equals(hash);
    }
}
