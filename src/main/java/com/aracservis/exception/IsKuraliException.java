package com.aracservis.exception;

/**
 * İş kuralı ihlallerinde (geçersiz/çelişkili kayıt denemelerinde) fırlatılır.
 * Mesajı doğrudan kullanıcıya gösterilir.
 */
public class IsKuraliException extends RuntimeException {

    public IsKuraliException(String mesaj) {
        super(mesaj);
    }
}
