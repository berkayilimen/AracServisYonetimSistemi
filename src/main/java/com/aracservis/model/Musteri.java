package com.aracservis.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Servise aracını getiren müşteri. Yalnızca kendi kayıtları üzerinde işlem yapabilir. */
public class Musteri extends Kullanici {

    private static final Set<Yetki> YETKILER = Collections.unmodifiableSet(EnumSet.of(
            Yetki.PROFIL_YONETIMI,
            Yetki.KENDI_ARAC_YONETIMI,
            Yetki.KENDI_RANDEVU_YONETIMI,
            Yetki.KENDI_IS_EMRI_TAKIBI,
            Yetki.KENDI_SERVIS_GECMISI,
            Yetki.BILDIRIM_GORUNTULEME));

    private String adres;

    @Override
    public Rol getRol() {
        return Rol.MUSTERI;
    }

    @Override
    protected Set<Yetki> getYetkiler() {
        return YETKILER;
    }

    public String getAdres() {
        return adres;
    }

    public void setAdres(String adres) {
        this.adres = adres;
    }
}
