package com.aracservis.model;

/** Servis randevusunun durumları. */
public enum RandevuDurumu {
    BEKLIYOR("Onay Bekliyor"),
    ONAYLANDI("Onaylandı"),
    IS_EMRI_ACILDI("İş Emri Açıldı"),
    TAMAMLANDI("Tamamlandı"),
    IPTAL_EDILDI("İptal Edildi");

    private final String gorunenAd;

    RandevuDurumu(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    public String getGorunenAd() {
        return gorunenAd;
    }

    /** Aktif randevular kapasite ve çakışma kontrolünde dikkate alınır. */
    public boolean aktifMi() {
        return this == BEKLIYOR || this == ONAYLANDI || this == IS_EMRI_ACILDI;
    }

    /** Yalnızca henüz işleme alınmamış randevular iptal edilebilir veya güncellenebilir. */
    public boolean degistirilebilirMi() {
        return this == BEKLIYOR || this == ONAYLANDI;
    }

    @Override
    public String toString() {
        return gorunenAd;
    }
}
