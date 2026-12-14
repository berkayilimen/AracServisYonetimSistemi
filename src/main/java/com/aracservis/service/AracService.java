package com.aracservis.service;

import com.aracservis.config.OturumYoneticisi;
import com.aracservis.dao.AracDao;
import com.aracservis.dao.KullaniciDao;
import com.aracservis.dao.RandevuDao;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.exception.YetkisizErisimException;
import com.aracservis.model.Arac;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Rol;
import com.aracservis.model.Yetki;
import com.aracservis.util.Dogrulama;

import java.util.List;

/**
 * Araç işlemleri. Müşteri yalnızca kendi araçlarını, servis personeli tüm araçları yönetebilir.
 */
public class AracService {

    private final AracDao aracDao = new AracDao();
    private final KullaniciDao kullaniciDao = new KullaniciDao();
    private final RandevuDao randevuDao = new RandevuDao();

    private OturumYoneticisi oturum() {
        return OturumYoneticisi.getInstance();
    }

    private boolean musteriMi() {
        return oturum().getAktifKullanici().yetkisiVarMi(Yetki.KENDI_ARAC_YONETIMI);
    }

    public List<Arac> kendiAraclarim() {
        oturum().yetkiKontrol(Yetki.KENDI_ARAC_YONETIMI);
        return aracDao.musteriAraclari(oturum().getAktifKullaniciId());
    }

    public List<Arac> musteriAraclari(int musteriId) {
        oturum().yetkiKontrol(Yetki.ARAC_YONETIMI);
        return aracDao.musteriAraclari(musteriId);
    }

    public List<Arac> tumAraclar() {
        oturum().yetkiKontrol(Yetki.ARAC_YONETIMI);
        return aracDao.tumunuListele();
    }

    public List<Arac> aracAra(String aranan) {
        oturum().yetkiKontrol(Yetki.ARAC_YONETIMI);
        if (aranan == null || aranan.isBlank()) {
            return aracDao.tumunuListele();
        }
        return aracDao.ara(aranan);
    }

    /** Aracı getirir; müşteri başkasına ait bir araca erişmeye çalışırsa engellenir. */
    public Arac aracGetir(int aracId) {
        Arac arac = aracDao.idIleBul(aracId);
        if (arac == null) {
            throw new IsKuraliException("Araç kaydı bulunamadı.");
        }
        erisimKontrol(arac);
        return arac;
    }

    /**
     * Araç ekler. Müşteri için araç sahibi her zaman müşterinin kendisidir;
     * personel ise aracı seçtiği müşteri adına ekler.
     */
    public Arac aracEkle(Integer musteriId, String plaka, String marka, String model, int modelYili, int kilometre) {
        int sahipId;
        if (musteriMi()) {
            sahipId = oturum().getAktifKullaniciId();
        } else {
            oturum().yetkiKontrol(Yetki.ARAC_YONETIMI);
            if (musteriId == null) {
                throw new IsKuraliException("Aracın sahibi olan müşteriyi seçiniz.");
            }
            musteriKontrol(musteriId);
            sahipId = musteriId;
        }
        Arac arac = new Arac();
        arac.setMusteriId(sahipId);
        bilgileriAktar(arac, plaka, marka, model, modelYili, kilometre);
        if (aracDao.plakaKullaniliyorMu(arac.getPlaka(), 0)) {
            throw new IsKuraliException(arac.getPlaka() + " plakalı araç sistemde zaten kayıtlı.");
        }
        aracDao.ekle(arac);
        return arac;
    }

    public void aracGuncelle(int aracId, Integer yeniMusteriId, String plaka, String marka, String model,
                             int modelYili, int kilometre) {
        Arac arac = aracGetir(aracId);
        if (!musteriMi() && yeniMusteriId != null) {
            musteriKontrol(yeniMusteriId);
            arac.setMusteriId(yeniMusteriId);
        }
        if (kilometre < arac.getKilometre()) {
            throw new IsKuraliException("Kilometre bilgisi mevcut değerden (" + arac.getKilometre()
                    + " km) düşük olamaz.");
        }
        bilgileriAktar(arac, plaka, marka, model, modelYili, kilometre);
        if (aracDao.plakaKullaniliyorMu(arac.getPlaka(), arac.getId())) {
            throw new IsKuraliException(arac.getPlaka() + " plakalı başka bir araç sistemde kayıtlı.");
        }
        aracDao.guncelle(arac);
    }

    public void aracSil(int aracId) {
        Arac arac = aracGetir(aracId);
        if (randevuDao.aracinToplamRandevuSayisi(arac.getId()) > 0) {
            throw new IsKuraliException("Bu araca ait randevu veya servis kaydı bulunduğu için araç silinemez.");
        }
        aracDao.sil(aracId);
    }

    private void bilgileriAktar(Arac arac, String plaka, String marka, String model, int modelYili, int kilometre) {
        arac.setPlaka(Dogrulama.plaka(plaka));
        arac.setMarka(Dogrulama.bosOlamaz(marka, "Marka"));
        arac.setModel(Dogrulama.bosOlamaz(model, "Model"));
        arac.setModelYili(Dogrulama.modelYili(modelYili));
        arac.setKilometre(Dogrulama.kilometre(kilometre));
    }

    private void musteriKontrol(int musteriId) {
        Kullanici k = kullaniciDao.idIleBul(musteriId);
        if (k == null || k.getRol() != Rol.MUSTERI) {
            throw new IsKuraliException("Seçilen müşteri bulunamadı.");
        }
    }

    /** Müşteriler yalnızca kendi araçlarına erişebilir. */
    void erisimKontrol(Arac arac) {
        Kullanici aktif = oturum().getAktifKullanici();
        if (aktif.yetkisiVarMi(Yetki.KENDI_ARAC_YONETIMI)) {
            if (arac.getMusteriId() != aktif.getId()) {
                throw new YetkisizErisimException("Bu araç size ait değil.");
            }
        } else if (!aktif.yetkisiVarMi(Yetki.ARAC_YONETIMI)
                && !aktif.yetkisiVarMi(Yetki.SERVIS_GECMISI_GORUNTULEME)) {
            throw new YetkisizErisimException("Araç kayıtlarına erişim yetkiniz yok.");
        }
    }
}
