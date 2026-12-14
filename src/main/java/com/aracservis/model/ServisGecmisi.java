package com.aracservis.model;

/** Aracın tamamlanmış bakım/onarım kaydı. */
public class ServisGecmisi {

    private int id;
    private int aracId;
    private int isEmriId;
    private String tarih;
    private String yapilanIslemler;
    private int kilometre;
    private double ucret;

    // Gösterim alanları
    private String plaka;
    private String musteriAdSoyad;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAracId() {
        return aracId;
    }

    public void setAracId(int aracId) {
        this.aracId = aracId;
    }

    public int getIsEmriId() {
        return isEmriId;
    }

    public void setIsEmriId(int isEmriId) {
        this.isEmriId = isEmriId;
    }

    public String getTarih() {
        return tarih;
    }

    public void setTarih(String tarih) {
        this.tarih = tarih;
    }

    public String getYapilanIslemler() {
        return yapilanIslemler;
    }

    public void setYapilanIslemler(String yapilanIslemler) {
        this.yapilanIslemler = yapilanIslemler;
    }

    public int getKilometre() {
        return kilometre;
    }

    public void setKilometre(int kilometre) {
        this.kilometre = kilometre;
    }

    public double getUcret() {
        return ucret;
    }

    public void setUcret(double ucret) {
        this.ucret = ucret;
    }

    public String getPlaka() {
        return plaka;
    }

    public void setPlaka(String plaka) {
        this.plaka = plaka;
    }

    public String getMusteriAdSoyad() {
        return musteriAdSoyad;
    }

    public void setMusteriAdSoyad(String musteriAdSoyad) {
        this.musteriAdSoyad = musteriAdSoyad;
    }
}
