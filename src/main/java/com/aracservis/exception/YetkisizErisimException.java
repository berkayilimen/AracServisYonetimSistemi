package com.aracservis.exception;

/** Kullanıcının rolü bir işlem veya ekran için yetkili olmadığında fırlatılır. */
public class YetkisizErisimException extends RuntimeException {

    public YetkisizErisimException(String mesaj) {
        super(mesaj);
    }
}
