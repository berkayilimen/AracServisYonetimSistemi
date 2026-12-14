package com.aracservis.exception;

/** Veritabanı işlemlerinde oluşan teknik hataları taşır. */
public class VeriErisimException extends RuntimeException {

    public VeriErisimException(String mesaj, Throwable sebep) {
        super(mesaj, sebep);
    }
}
