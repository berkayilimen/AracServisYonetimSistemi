package com.aracservis.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Müşteri, araç, randevu ve iş emri süreçlerini yöneten servis çalışanı. */
public class ServisPersoneli extends Kullanici {

    private static final Set<Yetki> YETKILER = Collections.unmodifiableSet(EnumSet.of(
            Yetki.PROFIL_YONETIMI,
            Yetki.MUSTERI_YONETIMI,
            Yetki.ARAC_YONETIMI,
            Yetki.RANDEVU_YONETIMI,
            Yetki.RANDEVU_LISTELEME,
            Yetki.IS_EMRI_YONETIMI,
            Yetki.IS_EMRI_LISTELEME,
            Yetki.SERVIS_GECMISI_GORUNTULEME));

    private String uzmanlik;

    @Override
    public Rol getRol() {
        return Rol.PERSONEL;
    }

    @Override
    protected Set<Yetki> getYetkiler() {
        return YETKILER;
    }

    public String getUzmanlik() {
        return uzmanlik;
    }

    public void setUzmanlik(String uzmanlik) {
        this.uzmanlik = uzmanlik;
    }
}
