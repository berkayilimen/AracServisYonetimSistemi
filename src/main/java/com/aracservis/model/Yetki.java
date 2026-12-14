package com.aracservis.model;

/**
 * Rol bazlı yetkilendirmede kullanılan yetkiler.
 * Her kullanıcı alt sınıfı (Musteri, ServisPersoneli, Yonetici) sahip olduğu yetkileri kendisi tanımlar.
 */
public enum Yetki {
    // Ortak
    PROFIL_YONETIMI,

    // Müşteri yetkileri (yalnızca kendi kayıtları)
    KENDI_ARAC_YONETIMI,
    KENDI_RANDEVU_YONETIMI,
    KENDI_IS_EMRI_TAKIBI,
    KENDI_SERVIS_GECMISI,
    BILDIRIM_GORUNTULEME,

    // Servis personeli yetkileri
    MUSTERI_YONETIMI,
    ARAC_YONETIMI,
    RANDEVU_YONETIMI,
    IS_EMRI_YONETIMI,
    SERVIS_GECMISI_GORUNTULEME,

    // Personel ve yönetici ortak listeleme yetkileri
    RANDEVU_LISTELEME,
    IS_EMRI_LISTELEME,

    // Yönetici yetkileri
    PERSONEL_YONETIMI,
    SERVIS_TURU_YONETIMI,
    OZET_RAPOR_GORUNTULEME
}
