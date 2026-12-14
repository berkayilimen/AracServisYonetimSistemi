package com.aracservis.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Personel ve servis türlerini yöneten, randevu/iş emirlerini ve özet bilgileri izleyen yönetici. */
public class Yonetici extends Kullanici {

    private static final Set<Yetki> YETKILER = Collections.unmodifiableSet(EnumSet.of(
            Yetki.PROFIL_YONETIMI,
            Yetki.PERSONEL_YONETIMI,
            Yetki.SERVIS_TURU_YONETIMI,
            Yetki.RANDEVU_LISTELEME,
            Yetki.IS_EMRI_LISTELEME,
            Yetki.OZET_RAPOR_GORUNTULEME));

    @Override
    public Rol getRol() {
        return Rol.YONETICI;
    }

    @Override
    protected Set<Yetki> getYetkiler() {
        return YETKILER;
    }
}
