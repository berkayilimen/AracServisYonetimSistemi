package com.aracservis.model;

/** Müşterinin bir aracı için oluşturduğu servis randevusu. */
public class Randevu {

    private int id;
    private int aracId;
    private int servisTuruId;
    private String tarih;   // yyyy-MM-dd
    private String saat;    // HH:mm
    private String aciklama;
    private RandevuDurumu durum = RandevuDurumu.BEKLIYOR;
    private String olusturmaTarihi;

    // Gösterim alanları (JOIN ile doldurulur)
    private String plaka;
    private String aracBilgisi;
    private int musteriId;
    private String musteriAdSoyad;
    private String musteriTelefon;
    private String servisTuruAdi;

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

    public int getServisTuruId() {
        return servisTuruId;
    }

    public void setServisTuruId(int servisTuruId) {
        this.servisTuruId = servisTuruId;
    }

    public String getTarih() {
        return tarih;
    }

    public void setTarih(String tarih) {
        this.tarih = tarih;
    }

    public String getSaat() {
        return saat;
    }

    public void setSaat(String saat) {
        this.saat = saat;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public RandevuDurumu getDurum() {
        return durum;
    }

    public void setDurum(RandevuDurumu durum) {
        this.durum = durum;
    }

    public String getOlusturmaTarihi() {
        return olusturmaTarihi;
    }

    public void setOlusturmaTarihi(String olusturmaTarihi) {
        this.olusturmaTarihi = olusturmaTarihi;
    }

    public String getPlaka() {
        return plaka;
    }

    public void setPlaka(String plaka) {
        this.plaka = plaka;
    }

    public String getAracBilgisi() {
        return aracBilgisi;
    }

    public void setAracBilgisi(String aracBilgisi) {
        this.aracBilgisi = aracBilgisi;
    }

    public int getMusteriId() {
        return musteriId;
    }

    public void setMusteriId(int musteriId) {
        this.musteriId = musteriId;
    }

    public String getMusteriAdSoyad() {
        return musteriAdSoyad;
    }

    public void setMusteriAdSoyad(String musteriAdSoyad) {
        this.musteriAdSoyad = musteriAdSoyad;
    }

    public String getMusteriTelefon() {
        return musteriTelefon;
    }

    public void setMusteriTelefon(String musteriTelefon) {
        this.musteriTelefon = musteriTelefon;
    }

    public String getServisTuruAdi() {
        return servisTuruAdi;
    }

    public void setServisTuruAdi(String servisTuruAdi) {
        this.servisTuruAdi = servisTuruAdi;
    }
}
