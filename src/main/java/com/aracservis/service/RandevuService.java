package com.aracservis.service;

import com.aracservis.config.AppConfig;
import com.aracservis.config.OturumYoneticisi;
import com.aracservis.dao.BildirimDao;
import com.aracservis.dao.RandevuDao;
import com.aracservis.dao.ServisTuruDao;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.exception.YetkisizErisimException;
import com.aracservis.model.Arac;
import com.aracservis.model.Bildirim;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Randevu;
import com.aracservis.model.RandevuDurumu;
import com.aracservis.model.ServisTuru;
import com.aracservis.model.Yetki;
import com.aracservis.util.TarihUtil;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Servis randevusu işlemleri ve randevu iş kuralları:
 *  - Geçmiş tarihe, kapalı güne veya çalışma saatleri dışına randevu verilmez.
 *  - Bir araç için aynı gün birden fazla aktif randevu oluşturulamaz (çakışma).
 *  - Bir saat diliminde servis kapasitesinden fazla randevu oluşturulamaz.
 *  - Yalnızca "Onay Bekliyor" / "Onaylandı" durumundaki randevular iptal edilebilir veya güncellenebilir.
 */
public class RandevuService {

    private final RandevuDao randevuDao = new RandevuDao();
    private final ServisTuruDao servisTuruDao = new ServisTuruDao();
    private final BildirimDao bildirimDao = new BildirimDao();
    private final AracService aracService = new AracService();

    private OturumYoneticisi oturum() {
        return OturumYoneticisi.getInstance();
    }

    // ------------------------------------------------------------------
    // Müşteri işlemleri
    // ------------------------------------------------------------------

    public Randevu randevuOlustur(int aracId, Integer servisTuruId, LocalDate tarih, String saat, String aciklama) {
        oturum().yetkiKontrol(Yetki.KENDI_RANDEVU_YONETIMI);
        Arac arac = aracService.aracGetir(aracId); // sahiplik kontrolü burada yapılır
        Randevu randevu = new Randevu();
        randevu.setAracId(arac.getId());
        bilgileriAktar(randevu, servisTuruId, tarih, saat, aciklama);
        kurallariKontrolEt(randevu);
        randevu.setDurum(RandevuDurumu.BEKLIYOR);
        randevu.setOlusturmaTarihi(TarihUtil.simdi());
        randevuDao.ekle(randevu);
        return randevu;
    }

    public List<Randevu> kendiRandevularim() {
        oturum().yetkiKontrol(Yetki.KENDI_RANDEVU_YONETIMI);
        return randevuDao.musteriRandevulari(oturum().getAktifKullaniciId());
    }

    /** Müşterinin kendi randevusunu iptal etmesi. */
    public void musteriIptal(int randevuId) {
        oturum().yetkiKontrol(Yetki.KENDI_RANDEVU_YONETIMI);
        Randevu randevu = randevuGetir(randevuId);
        iptalKurallari(randevu);
        randevuDao.durumGuncelle(randevuId, RandevuDurumu.IPTAL_EDILDI);
    }

    // ------------------------------------------------------------------
    // Personel / yönetici işlemleri
    // ------------------------------------------------------------------

    public List<Randevu> filtrele(LocalDate tarih, String musteriAdi, String plaka, Integer servisTuruId,
                                  RandevuDurumu durum) {
        oturum().yetkiKontrol(Yetki.RANDEVU_LISTELEME);
        return randevuDao.filtrele(tarih == null ? null : TarihUtil.dbTarih(tarih), musteriAdi, plaka,
                servisTuruId, durum);
    }

    /** Personelin müşteri detayında müşterinin tüm randevularını görmesi. */
    public List<Randevu> musteriRandevulari(int musteriId) {
        oturum().yetkiKontrol(Yetki.RANDEVU_LISTELEME);
        return randevuDao.musteriRandevulari(musteriId);
    }

    public void onayla(int randevuId) {
        oturum().yetkiKontrol(Yetki.RANDEVU_YONETIMI);
        Randevu randevu = randevuGetir(randevuId);
        if (randevu.getDurum() != RandevuDurumu.BEKLIYOR) {
            throw new IsKuraliException("Yalnızca onay bekleyen randevular onaylanabilir. Mevcut durum: "
                    + randevu.getDurum().getGorunenAd());
        }
        randevuDao.durumGuncelle(randevuId, RandevuDurumu.ONAYLANDI);
        musteriyeBildir(randevu, TarihUtil.ekranTarihi(randevu.getTarih()) + " " + randevu.getSaat()
                + " tarihli " + randevu.getPlaka() + " plakalı aracınıza ait randevunuz onaylandı.");
    }

    public void personelIptal(int randevuId) {
        oturum().yetkiKontrol(Yetki.RANDEVU_YONETIMI);
        Randevu randevu = randevuGetir(randevuId);
        if (!randevu.getDurum().degistirilebilirMi()) {
            throw new IsKuraliException("'" + randevu.getDurum().getGorunenAd()
                    + "' durumundaki randevu iptal edilemez.");
        }
        randevuDao.durumGuncelle(randevuId, RandevuDurumu.IPTAL_EDILDI);
        musteriyeBildir(randevu, TarihUtil.ekranTarihi(randevu.getTarih()) + " " + randevu.getSaat()
                + " tarihli " + randevu.getPlaka() + " plakalı aracınıza ait randevunuz servis tarafından iptal edildi.");
    }

    /** Personelin randevunun tarih/saat/servis türü bilgisini güncellemesi. */
    public void guncelle(int randevuId, Integer servisTuruId, LocalDate tarih, String saat, String aciklama) {
        oturum().yetkiKontrol(Yetki.RANDEVU_YONETIMI);
        Randevu randevu = randevuGetir(randevuId);
        if (!randevu.getDurum().degistirilebilirMi()) {
            throw new IsKuraliException("'" + randevu.getDurum().getGorunenAd()
                    + "' durumundaki randevu güncellenemez.");
        }
        bilgileriAktar(randevu, servisTuruId, tarih, saat, aciklama);
        kurallariKontrolEt(randevu);
        randevuDao.guncelle(randevu);
        musteriyeBildir(randevu, randevu.getPlaka() + " plakalı aracınıza ait randevunuz "
                + TarihUtil.ekranTarihi(randevu.getTarih()) + " " + randevu.getSaat() + " olarak güncellendi.");
    }

    // ------------------------------------------------------------------
    // Ortak
    // ------------------------------------------------------------------

    /** Randevuyu getirir; müşteri yalnızca kendi randevusuna erişebilir. */
    public Randevu randevuGetir(int randevuId) {
        Randevu randevu = randevuDao.idIleBul(randevuId);
        if (randevu == null) {
            throw new IsKuraliException("Randevu bulunamadı.");
        }
        Kullanici aktif = oturum().getAktifKullanici();
        if (aktif.yetkisiVarMi(Yetki.KENDI_RANDEVU_YONETIMI)) {
            if (randevu.getMusteriId() != aktif.getId()) {
                throw new YetkisizErisimException("Bu randevu size ait değil.");
            }
        } else if (!aktif.yetkisiVarMi(Yetki.RANDEVU_LISTELEME)) {
            throw new YetkisizErisimException("Randevulara erişim yetkiniz yok.");
        }
        return randevu;
    }

    /** Seçilen gün için her saat dilimindeki boş kontenjan (randevu ekranında gösterilir). */
    public Map<String, Integer> bosKontenjanlar(LocalDate tarih, int haricRandevuId) {
        Map<String, Integer> sonuc = new LinkedHashMap<>();
        String dbTarih = TarihUtil.dbTarih(tarih);
        for (String saat : AppConfig.CALISMA_SAATLERI) {
            int dolu = randevuDao.saatDilimiDolulugu(dbTarih, saat, haricRandevuId);
            sonuc.put(saat, Math.max(0, AppConfig.SAAT_DILIMI_KAPASITESI - dolu));
        }
        return sonuc;
    }

    private void bilgileriAktar(Randevu randevu, Integer servisTuruId, LocalDate tarih, String saat,
                                String aciklama) {
        if (servisTuruId == null) {
            throw new IsKuraliException("Servis türünü seçiniz.");
        }
        if (tarih == null) {
            throw new IsKuraliException("Randevu tarihini seçiniz.");
        }
        if (saat == null || saat.isBlank()) {
            throw new IsKuraliException("Randevu saatini seçiniz.");
        }
        ServisTuru servisTuru = servisTuruDao.idIleBul(servisTuruId);
        if (servisTuru == null || !servisTuru.isAktif()) {
            throw new IsKuraliException("Seçilen servis türü şu anda hizmet vermemektedir.");
        }
        randevu.setServisTuruId(servisTuruId);
        randevu.setTarih(TarihUtil.dbTarih(tarih));
        randevu.setSaat(saat);
        randevu.setAciklama(aciklama == null ? "" : aciklama.trim());
    }

    private void kurallariKontrolEt(Randevu randevu) {
        LocalDate tarih = TarihUtil.tarihOku(randevu.getTarih());
        if (tarih.isBefore(LocalDate.now())) {
            throw new IsKuraliException("Geçmiş bir tarihe randevu oluşturulamaz.");
        }
        if (tarih.getDayOfWeek() == AppConfig.KAPALI_GUN) {
            throw new IsKuraliException("Servisimiz pazar günleri kapalıdır. Lütfen başka bir gün seçiniz.");
        }
        if (!AppConfig.CALISMA_SAATLERI.contains(randevu.getSaat())) {
            throw new IsKuraliException("Randevu saati servis çalışma saatleri içinde olmalıdır.");
        }
        if (tarih.equals(LocalDate.now()) && !LocalTime.parse(randevu.getSaat()).isAfter(LocalTime.now())) {
            throw new IsKuraliException("Bugün için geçmiş bir saate randevu oluşturulamaz.");
        }
        if (randevuDao.aracinGunlukAktifRandevuSayisi(randevu.getAracId(), randevu.getTarih(), randevu.getId()) > 0) {
            throw new IsKuraliException("Bu aracın seçilen gün için zaten aktif bir servis randevusu var.");
        }
        int dolu = randevuDao.saatDilimiDolulugu(randevu.getTarih(), randevu.getSaat(), randevu.getId());
        if (dolu >= AppConfig.SAAT_DILIMI_KAPASITESI) {
            throw new IsKuraliException("Seçilen saat dilimi dolu (kapasite: " + AppConfig.SAAT_DILIMI_KAPASITESI
                    + " araç). Lütfen başka bir saat seçiniz.");
        }
    }

    private void iptalKurallari(Randevu randevu) {
        if (!randevu.getDurum().degistirilebilirMi()) {
            throw new IsKuraliException("'" + randevu.getDurum().getGorunenAd()
                    + "' durumundaki randevu iptal edilemez.");
        }
        if (TarihUtil.tarihOku(randevu.getTarih()).isBefore(LocalDate.now())) {
            throw new IsKuraliException("Tarihi geçmiş randevu iptal edilemez.");
        }
    }

    private void musteriyeBildir(Randevu randevu, String mesaj) {
        bildirimDao.ekle(new Bildirim(randevu.getMusteriId(), mesaj, TarihUtil.simdi()));
    }
}
