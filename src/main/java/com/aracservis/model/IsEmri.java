package com.aracservis.model;

import com.aracservis.exception.IsKuraliException;
import com.aracservis.state.BekliyorState;
import com.aracservis.state.IsEmriState;
import com.aracservis.strategy.UcretStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * İş emri: bir randevu için serviste yapılacak bakım/onarım işlerinin kaydı.
 *
 * Bu sınıf iki tasarım deseninin CONTEXT (bağlam) sınıfıdır:
 *
 * 1) STATE: İş emrinin mevcut durumu "state" alanında bir durum nesnesi olarak tutulur.
 *    islemeAl(), bakimaBasla(), tamamla(), teslimEt(), iptalEt() çağrıları mevcut durum nesnesine
 *    devredilir. Hangi geçişin geçerli olduğuna durum sınıfının kendisi karar verir ve
 *    gerekirse setState(...) ile iş emrini yeni duruma geçirir.
 *
 * 2) STRATEGY: Tamamlanan iş emrinin ücreti, dışarıdan setUcretStrategy(...) ile verilen
 *    ücret hesaplama stratejisine göre hesaplanır (standart, acil, sadık müşteri, garanti).
 */
public class IsEmri {

    private int id;
    private int randevuId;
    private int personelId;
    private String aciklama;
    private double tahminiMaliyet;
    private Double toplamUcret;
    private String ucretTipi;
    private String olusturmaTarihi;
    private String tamamlanmaTarihi;
    private String teslimTarihi;
    private final List<IsEmriIslem> islemler = new ArrayList<>();

    // STATE deseni: mevcut durum nesnesi
    private IsEmriState state;

    // STRATEGY deseni: ücret hesaplama stratejisi (veritabanında saklanmaz)
    private UcretStrategy ucretStrategy;

    // Gösterim alanları (JOIN ile doldurulur)
    private int aracId;
    private String plaka;
    private String aracBilgisi;
    private int aracKilometre;
    private int musteriId;
    private String musteriAdSoyad;
    private String personelAdSoyad;
    private String servisTuruAdi;
    private String randevuTarihi;

    public IsEmri() {
        // Yeni oluşturulan her iş emri "Bekliyor" durumunda başlar.
        this.state = new BekliyorState(this);
    }

    // ------------------------------------------------------------------
    // STATE: Durum geçişleri mevcut durum nesnesine devredilir.
    // ------------------------------------------------------------------
    public void islemeAl() {
        state.islemeAl();
    }

    public void bakimaBasla() {
        state.bakimaBasla();
    }

    public void tamamla() {
        state.tamamla();
    }

    public void teslimEt() {
        state.teslimEt();
    }

    public void iptalEt() {
        state.iptalEt();
    }

    public void setState(IsEmriState state) {
        this.state = state;
    }

    public IsEmriState getState() {
        return state;
    }

    public String getDurumKodu() {
        return state.getKod();
    }

    public String getDurumAdi() {
        return state.getAd();
    }

    /** İşlem ekleme/çıkarma ve personel değiştirme yalnızca bazı durumlarda yapılabilir. */
    public boolean duzenlenebilirMi() {
        return state.duzenlenebilirMi();
    }

    // ------------------------------------------------------------------
    // STRATEGY: Ücret hesaplama
    // ------------------------------------------------------------------
    public void setUcretStrategy(UcretStrategy ucretStrategy) {
        this.ucretStrategy = ucretStrategy;
    }

    public UcretStrategy getUcretStrategy() {
        return ucretStrategy;
    }

    public double ucretHesapla() {
        if (ucretStrategy == null) {
            throw new IsKuraliException("Ücret hesaplama yöntemi seçilmedi.");
        }
        return ucretStrategy.hesapla(this);
    }

    /** İşlem kalemlerinin ücret toplamı (indirim/fark uygulanmamış tutar). */
    public double getIslemlerToplami() {
        double toplam = 0;
        for (IsEmriIslem islem : islemler) {
            toplam += islem.getUcret();
        }
        return toplam;
    }

    public List<IsEmriIslem> getIslemler() {
        return islemler;
    }

    public void islemEkle(IsEmriIslem islem) {
        islemler.add(islem);
    }

    // ------------------------------------------------------------------
    // Getter / Setter
    // ------------------------------------------------------------------
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getRandevuId() {
        return randevuId;
    }

    public void setRandevuId(int randevuId) {
        this.randevuId = randevuId;
    }

    public int getPersonelId() {
        return personelId;
    }

    public void setPersonelId(int personelId) {
        this.personelId = personelId;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public double getTahminiMaliyet() {
        return tahminiMaliyet;
    }

    public void setTahminiMaliyet(double tahminiMaliyet) {
        this.tahminiMaliyet = tahminiMaliyet;
    }

    public Double getToplamUcret() {
        return toplamUcret;
    }

    public void setToplamUcret(Double toplamUcret) {
        this.toplamUcret = toplamUcret;
    }

    public String getUcretTipi() {
        return ucretTipi;
    }

    public void setUcretTipi(String ucretTipi) {
        this.ucretTipi = ucretTipi;
    }

    public String getOlusturmaTarihi() {
        return olusturmaTarihi;
    }

    public void setOlusturmaTarihi(String olusturmaTarihi) {
        this.olusturmaTarihi = olusturmaTarihi;
    }

    public String getTamamlanmaTarihi() {
        return tamamlanmaTarihi;
    }

    public void setTamamlanmaTarihi(String tamamlanmaTarihi) {
        this.tamamlanmaTarihi = tamamlanmaTarihi;
    }

    public String getTeslimTarihi() {
        return teslimTarihi;
    }

    public void setTeslimTarihi(String teslimTarihi) {
        this.teslimTarihi = teslimTarihi;
    }

    public int getAracId() {
        return aracId;
    }

    public void setAracId(int aracId) {
        this.aracId = aracId;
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

    public int getAracKilometre() {
        return aracKilometre;
    }

    public void setAracKilometre(int aracKilometre) {
        this.aracKilometre = aracKilometre;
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

    public String getPersonelAdSoyad() {
        return personelAdSoyad;
    }

    public void setPersonelAdSoyad(String personelAdSoyad) {
        this.personelAdSoyad = personelAdSoyad;
    }

    public String getServisTuruAdi() {
        return servisTuruAdi;
    }

    public void setServisTuruAdi(String servisTuruAdi) {
        this.servisTuruAdi = servisTuruAdi;
    }

    public String getRandevuTarihi() {
        return randevuTarihi;
    }

    public void setRandevuTarihi(String randevuTarihi) {
        this.randevuTarihi = randevuTarihi;
    }
}
