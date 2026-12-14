package com.aracservis.model;

/** Sistemdeki kullanıcı rolleri. Veritabanında enum adı (MUSTERI, PERSONEL, YONETICI) saklanır. */
public enum Rol {
    MUSTERI("Müşteri"),
    PERSONEL("Servis Personeli"),
    YONETICI("Yönetici");

    private final String gorunenAd;

    Rol(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    public String getGorunenAd() {
        return gorunenAd;
    }
}
