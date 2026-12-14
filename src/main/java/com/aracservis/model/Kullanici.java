package com.aracservis.model;

import java.util.Set;

/**
 * ABSTRACT CLASS - 1
 *
 * Müşteri, servis personeli ve yöneticinin ortak özelliklerini (ad, soyad, e-posta, telefon,
 * şifre, aktiflik) ve ortak davranışlarını (yetki kontrolü, ad-soyad gösterimi) tanımlar.
 * Kullanici sınıfından doğrudan nesne oluşturulamaz; her rol kendi alt sınıfı ile temsil edilir.
 *
 * Alt sınıflar iki soyut metodu doldurmak zorundadır:
 *  - getRol()      : kullanıcının rolü
 *  - getYetkiler() : rolün sahip olduğu yetkiler (rol bazlı yetkilendirme)
 *
 * Böylece "bu kullanıcı bu işlemi yapabilir mi?" sorusu if-else zinciri yerine
 * çok biçimlilik (polymorphism) ile cevaplanır.
 */
public abstract class Kullanici {

    private int id;
    private String ad;
    private String soyad;
    private String email;
    private String telefon;
    private String sifreHash;
    private boolean aktif = true;
    private String kayitTarihi;

    public abstract Rol getRol();

    protected abstract Set<Yetki> getYetkiler();

    /** Ortak davranış: rolün yetki listesinde istenen yetki var mı? */
    public boolean yetkisiVarMi(Yetki yetki) {
        return getYetkiler().contains(yetki);
    }

    public String getAdSoyad() {
        return ad + " " + soyad;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getSifreHash() {
        return sifreHash;
    }

    public void setSifreHash(String sifreHash) {
        this.sifreHash = sifreHash;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public String getKayitTarihi() {
        return kayitTarihi;
    }

    public void setKayitTarihi(String kayitTarihi) {
        this.kayitTarihi = kayitTarihi;
    }

    @Override
    public String toString() {
        return getAdSoyad();
    }
}
