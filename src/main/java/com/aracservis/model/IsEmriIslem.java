package com.aracservis.model;

/** İş emrinde yapılacak tek bir işlem kalemi (ör. "Yağ Değişimi - 1200 TL"). */
public class IsEmriIslem {

    private int id;
    private int isEmriId;
    private Integer servisTuruId;
    private String islemAdi;
    private double ucret;

    public IsEmriIslem() {
    }

    public IsEmriIslem(Integer servisTuruId, String islemAdi, double ucret) {
        this.servisTuruId = servisTuruId;
        this.islemAdi = islemAdi;
        this.ucret = ucret;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIsEmriId() {
        return isEmriId;
    }

    public void setIsEmriId(int isEmriId) {
        this.isEmriId = isEmriId;
    }

    public Integer getServisTuruId() {
        return servisTuruId;
    }

    public void setServisTuruId(Integer servisTuruId) {
        this.servisTuruId = servisTuruId;
    }

    public String getIslemAdi() {
        return islemAdi;
    }

    public void setIslemAdi(String islemAdi) {
        this.islemAdi = islemAdi;
    }

    public double getUcret() {
        return ucret;
    }

    public void setUcret(double ucret) {
        this.ucret = ucret;
    }
}
