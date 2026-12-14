package com.aracservis.model;

/** Kullanıcıya gösterilen bildirim (ör. iş emri durum değişikliği). */
public class Bildirim {

    private int id;
    private int kullaniciId;
    private String mesaj;
    private String tarih;
    private boolean okundu;

    public Bildirim() {
    }

    public Bildirim(int kullaniciId, String mesaj, String tarih) {
        this.kullaniciId = kullaniciId;
        this.mesaj = mesaj;
        this.tarih = tarih;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getKullaniciId() {
        return kullaniciId;
    }

    public void setKullaniciId(int kullaniciId) {
        this.kullaniciId = kullaniciId;
    }

    public String getMesaj() {
        return mesaj;
    }

    public void setMesaj(String mesaj) {
        this.mesaj = mesaj;
    }

    public String getTarih() {
        return tarih;
    }

    public void setTarih(String tarih) {
        this.tarih = tarih;
    }

    public boolean isOkundu() {
        return okundu;
    }

    public void setOkundu(boolean okundu) {
        this.okundu = okundu;
    }
}
