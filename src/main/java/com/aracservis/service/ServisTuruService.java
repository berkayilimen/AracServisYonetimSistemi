package com.aracservis.service;

import com.aracservis.config.OturumYoneticisi;
import com.aracservis.dao.ServisTuruDao;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.model.ServisTuru;
import com.aracservis.model.Yetki;
import com.aracservis.util.Dogrulama;

import java.util.List;

/** Servis türü tanımlama işlemleri (yönetici). */
public class ServisTuruService {

    private final ServisTuruDao servisTuruDao = new ServisTuruDao();

    private OturumYoneticisi oturum() {
        return OturumYoneticisi.getInstance();
    }

    public List<ServisTuru> tumunuListele() {
        oturum().yetkiKontrol(Yetki.SERVIS_TURU_YONETIMI);
        return servisTuruDao.tumunuListele();
    }

    /** Randevu ve iş emri ekranlarında seçilebilecek aktif servis türleri (giriş yapmış tüm kullanıcılar). */
    public List<ServisTuru> aktifleriListele() {
        oturum().getAktifKullanici();
        return servisTuruDao.aktifleriListele();
    }

    public ServisTuru ekle(String ad, String aciklama, double fiyat, boolean aktif) {
        oturum().yetkiKontrol(Yetki.SERVIS_TURU_YONETIMI);
        ServisTuru st = new ServisTuru();
        bilgileriAktar(st, ad, aciklama, fiyat, aktif);
        if (servisTuruDao.adKullaniliyorMu(st.getAd(), 0)) {
            throw new IsKuraliException("'" + st.getAd() + "' adında bir servis türü zaten var.");
        }
        servisTuruDao.ekle(st);
        return st;
    }

    public void guncelle(int id, String ad, String aciklama, double fiyat, boolean aktif) {
        oturum().yetkiKontrol(Yetki.SERVIS_TURU_YONETIMI);
        ServisTuru st = getir(id);
        bilgileriAktar(st, ad, aciklama, fiyat, aktif);
        if (servisTuruDao.adKullaniliyorMu(st.getAd(), id)) {
            throw new IsKuraliException("'" + st.getAd() + "' adında başka bir servis türü var.");
        }
        servisTuruDao.guncelle(st);
    }

    public void sil(int id) {
        oturum().yetkiKontrol(Yetki.SERVIS_TURU_YONETIMI);
        getir(id);
        if (servisTuruDao.kullanimSayisi(id) > 0) {
            throw new IsKuraliException("Bu servis türü randevu veya iş emirlerinde kullanıldığı için silinemez. "
                    + "Yeni randevularda görünmemesi için pasif yapabilirsiniz.");
        }
        servisTuruDao.sil(id);
    }

    private ServisTuru getir(int id) {
        ServisTuru st = servisTuruDao.idIleBul(id);
        if (st == null) {
            throw new IsKuraliException("Servis türü bulunamadı.");
        }
        return st;
    }

    private void bilgileriAktar(ServisTuru st, String ad, String aciklama, double fiyat, boolean aktif) {
        st.setAd(Dogrulama.bosOlamaz(ad, "Servis türü adı"));
        st.setAciklama(aciklama == null ? "" : aciklama.trim());
        st.setFiyat(Dogrulama.tutar(fiyat, "Fiyat"));
        st.setAktif(aktif);
    }
}
