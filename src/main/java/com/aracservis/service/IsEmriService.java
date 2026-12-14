package com.aracservis.service;

import com.aracservis.builder.IsEmriDirector;
import com.aracservis.builder.StandartIsEmriBuilder;
import com.aracservis.config.DatabaseConnection;
import com.aracservis.config.OturumYoneticisi;
import com.aracservis.dao.AracDao;
import com.aracservis.dao.IsEmriDao;
import com.aracservis.dao.KullaniciDao;
import com.aracservis.dao.RandevuDao;
import com.aracservis.dao.ServisTuruDao;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.exception.YetkisizErisimException;
import com.aracservis.model.IsEmri;
import com.aracservis.model.IsEmriIslem;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Randevu;
import com.aracservis.model.ServisPersoneli;
import com.aracservis.model.ServisTuru;
import com.aracservis.model.Yetki;
import com.aracservis.observer.IsEmriObserver;
import com.aracservis.observer.IsEmriSubject;
import com.aracservis.observer.MusteriBildirimObserver;
import com.aracservis.observer.RandevuDurumObserver;
import com.aracservis.observer.ServisGecmisiObserver;
import com.aracservis.strategy.AcilServisUcretStrategy;
import com.aracservis.strategy.GarantiKapsamiUcretStrategy;
import com.aracservis.strategy.SadikMusteriUcretStrategy;
import com.aracservis.strategy.StandartUcretStrategy;
import com.aracservis.strategy.UcretStrategy;
import com.aracservis.util.Dogrulama;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * İş emri işlemleri. Projedeki desenlerin birlikte çalıştığı merkez sınıftır:
 *  - BUILDER  : iş emri IsEmriDirector + StandartIsEmriBuilder ile oluşturulur.
 *  - STATE    : durum geçişleri iş emrinin mevcut durum nesnesine devredilir.
 *  - STRATEGY : tamamlama sırasında seçilen ücret stratejisi iş emrine verilir.
 *  - OBSERVER : bu sınıf SUBJECT'tir; oluşturma ve her durum değişikliğinde
 *               kayıtlı gözlemciler (bildirim, servis geçmişi, randevu) bilgilendirilir.
 *  - SINGLETON: tüm adımlar DatabaseConnection üzerinden tek transaction içinde yürütülür.
 */
public class IsEmriService implements IsEmriSubject {

    private final List<IsEmriObserver> observers = new ArrayList<>();

    private final IsEmriDao isEmriDao = new IsEmriDao();
    private final RandevuDao randevuDao = new RandevuDao();
    private final ServisTuruDao servisTuruDao = new ServisTuruDao();
    private final KullaniciDao kullaniciDao = new KullaniciDao();
    private final AracDao aracDao = new AracDao();

    public IsEmriService() {
        // İş emri olaylarıyla ilgilenen gözlemciler kaydediliyor.
        observerEkle(new MusteriBildirimObserver());
        observerEkle(new ServisGecmisiObserver());
        observerEkle(new RandevuDurumObserver());
    }

    // ------------------------------------------------------------------
    // OBSERVER - Subject metotları
    // ------------------------------------------------------------------
    @Override
    public void observerEkle(IsEmriObserver observer) {
        observers.add(observer);
    }

    @Override
    public void observerCikar(IsEmriObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void observerlariBilgilendir(IsEmri isEmri, String eskiDurumKodu) {
        for (IsEmriObserver observer : observers) {
            observer.guncelle(isEmri, eskiDurumKodu);
        }
    }

    // ------------------------------------------------------------------
    // Oluşturma (BUILDER)
    // ------------------------------------------------------------------

    /**
     * Onaylanmış bir randevu için iş emri oluşturur.
     *
     * @param kapsamliBakim true ise Director, ücretsiz kontrol paketini de iş emrine ekler
     */
    public IsEmri isEmriOlustur(int randevuId, Integer personelId, String aciklama, Double tahminiMaliyet,
                                boolean kapsamliBakim) {
        oturum().yetkiKontrol(Yetki.IS_EMRI_YONETIMI);
        Randevu randevu = randevuDao.idIleBul(randevuId);
        if (randevu == null) {
            throw new IsKuraliException("Randevu bulunamadı.");
        }
        ServisTuru servisTuru = servisTuruDao.idIleBul(randevu.getServisTuruId());
        ServisPersoneli personel = aktifPersonelGetir(personelId);

        IsEmriDirector director = new IsEmriDirector(new StandartIsEmriBuilder());
        IsEmri isEmri = kapsamliBakim
                ? director.kapsamliBakimIsEmriOlustur(randevu, servisTuru, personel, aciklama, tahminiMaliyet)
                : director.randevudanIsEmriOlustur(randevu, servisTuru, personel, aciklama, tahminiMaliyet);

        DatabaseConnection.getInstance().transactionIcindeCalistir(() -> {
            isEmriDao.ekle(isEmri);
            observerlariBilgilendir(isEmri, null);
        });
        return isEmri;
    }

    // ------------------------------------------------------------------
    // Listeleme
    // ------------------------------------------------------------------

    public List<IsEmri> filtrele(String durumKodu, String plaka, String musteriAdi) {
        oturum().yetkiKontrol(Yetki.IS_EMRI_LISTELEME);
        return isEmriDao.filtrele(durumKodu, plaka, musteriAdi);
    }

    public List<IsEmri> kendiIsEmirlerim() {
        oturum().yetkiKontrol(Yetki.KENDI_IS_EMRI_TAKIBI);
        return isEmriDao.musteriIsEmirleri(oturum().getAktifKullaniciId());
    }

    /** İş emrini işlem kalemleriyle getirir; müşteri yalnızca kendi iş emrini görebilir. */
    public IsEmri isEmriGetir(int isEmriId) {
        IsEmri isEmri = isEmriDao.idIleBul(isEmriId);
        if (isEmri == null) {
            throw new IsKuraliException("İş emri bulunamadı.");
        }
        Kullanici aktif = oturum().getAktifKullanici();
        if (aktif.yetkisiVarMi(Yetki.KENDI_IS_EMRI_TAKIBI)) {
            if (isEmri.getMusteriId() != aktif.getId()) {
                throw new YetkisizErisimException("Bu iş emri size ait değil.");
            }
        } else if (!aktif.yetkisiVarMi(Yetki.IS_EMRI_LISTELEME)) {
            throw new YetkisizErisimException("İş emirlerine erişim yetkiniz yok.");
        }
        return isEmri;
    }

    // ------------------------------------------------------------------
    // Düzenleme (yalnızca durum izin veriyorsa - STATE)
    // ------------------------------------------------------------------

    public void bilgileriGuncelle(int isEmriId, Integer personelId, String aciklama, double tahminiMaliyet) {
        IsEmri isEmri = duzenlenebilirIsEmriGetir(isEmriId);
        ServisPersoneli personel = aktifPersonelGetir(personelId);
        isEmriDao.bilgileriGuncelle(isEmri.getId(), personel.getId(), aciklama == null ? "" : aciklama.trim(),
                Dogrulama.tutar(tahminiMaliyet, "Tahmini maliyet"));
    }

    public void islemEkle(int isEmriId, Integer servisTuruId, String islemAdi, double ucret) {
        IsEmri isEmri = duzenlenebilirIsEmriGetir(isEmriId);
        String ad = islemAdi;
        if (servisTuruId != null && (ad == null || ad.isBlank())) {
            ServisTuru st = servisTuruDao.idIleBul(servisTuruId);
            ad = st == null ? null : st.getAd();
        }
        IsEmriIslem islem = new IsEmriIslem(servisTuruId, Dogrulama.bosOlamaz(ad, "İşlem adı"),
                Dogrulama.tutar(ucret, "İşlem ücreti"));
        isEmriDao.islemEkle(isEmri.getId(), islem);
    }

    public void islemSil(int isEmriId, int islemId) {
        IsEmri isEmri = duzenlenebilirIsEmriGetir(isEmriId);
        if (isEmri.getIslemler().size() <= 1) {
            throw new IsKuraliException("İş emrinde en az bir işlem kalmalıdır.");
        }
        boolean buIsEmrineAit = isEmri.getIslemler().stream().anyMatch(i -> i.getId() == islemId);
        if (!buIsEmrineAit) {
            throw new IsKuraliException("Seçilen işlem bu iş emrine ait değil.");
        }
        isEmriDao.islemSil(islemId);
    }

    private IsEmri duzenlenebilirIsEmriGetir(int isEmriId) {
        oturum().yetkiKontrol(Yetki.IS_EMRI_YONETIMI);
        IsEmri isEmri = isEmriGetir(isEmriId);
        if (!isEmri.duzenlenebilirMi()) {
            throw new IsKuraliException("'" + isEmri.getDurumAdi() + "' durumundaki iş emri düzenlenemez.");
        }
        return isEmri;
    }

    // ------------------------------------------------------------------
    // Durum geçişleri (STATE + OBSERVER)
    // ------------------------------------------------------------------

    public void islemeAl(int isEmriId) {
        durumDegistir(isEmriId, IsEmri::islemeAl);
    }

    public void bakimaBasla(int isEmriId) {
        durumDegistir(isEmriId, IsEmri::bakimaBasla);
    }

    /**
     * İş emrini tamamlar. Ücret, seçilen stratejiye göre hesaplanır (STRATEGY);
     * aracın güncel kilometresi kaydedilir ve gözlemciler servis geçmişini oluşturur (OBSERVER).
     */
    public void tamamla(int isEmriId, UcretStrategy ucretStrategy, int guncelKilometre) {
        if (ucretStrategy == null) {
            throw new IsKuraliException("Ücret hesaplama yöntemini seçiniz.");
        }
        durumDegistir(isEmriId, isEmri -> {
            if (guncelKilometre < isEmri.getAracKilometre()) {
                throw new IsKuraliException("Teslim kilometresi aracın kayıtlı kilometresinden ("
                        + isEmri.getAracKilometre() + " km) düşük olamaz.");
            }
            isEmri.setUcretStrategy(ucretStrategy);
            isEmri.tamamla();
            aracDao.kilometreGuncelle(isEmri.getAracId(), guncelKilometre);
        });
    }

    public void teslimEt(int isEmriId) {
        durumDegistir(isEmriId, IsEmri::teslimEt);
    }

    public void iptalEt(int isEmriId) {
        durumDegistir(isEmriId, IsEmri::iptalEt);
    }

    /**
     * Tüm durum geçişlerinin ortak akışı:
     * 1) iş emrini yükle  2) geçişi mevcut duruma devret  3) kaydet  4) gözlemcileri bilgilendir.
     * Adımların hepsi tek transaction içindedir; biri başarısız olursa hiçbiri kaydedilmez.
     */
    private void durumDegistir(int isEmriId, Consumer<IsEmri> gecis) {
        oturum().yetkiKontrol(Yetki.IS_EMRI_YONETIMI);
        IsEmri isEmri = isEmriGetir(isEmriId);
        String eskiDurumKodu = isEmri.getDurumKodu();
        DatabaseConnection.getInstance().transactionIcindeCalistir(() -> {
            gecis.accept(isEmri);
            isEmriDao.durumKaydet(isEmri);
            observerlariBilgilendir(isEmri, eskiDurumKodu);
        });
    }

    // ------------------------------------------------------------------
    // Ücret (STRATEGY)
    // ------------------------------------------------------------------

    /** Ekranda seçilebilecek ücret hesaplama stratejileri. */
    public List<UcretStrategy> ucretStratejileri() {
        return List.of(new StandartUcretStrategy(), new AcilServisUcretStrategy(),
                new SadikMusteriUcretStrategy(), new GarantiKapsamiUcretStrategy());
    }

    /** Tamamlamadan önce seçilen stratejiyle oluşacak ücreti gösterir. */
    public double ucretOnizle(int isEmriId, UcretStrategy ucretStrategy) {
        IsEmri isEmri = isEmriGetir(isEmriId);
        isEmri.setUcretStrategy(ucretStrategy);
        return isEmri.ucretHesapla();
    }

    // ------------------------------------------------------------------

    private ServisPersoneli aktifPersonelGetir(Integer personelId) {
        if (personelId == null) {
            throw new IsKuraliException("İş emrine atanacak personeli seçiniz.");
        }
        Kullanici k = kullaniciDao.idIleBul(personelId);
        if (!(k instanceof ServisPersoneli) || !k.isAktif()) {
            throw new IsKuraliException("Seçilen personel bulunamadı veya aktif değil.");
        }
        return (ServisPersoneli) k;
    }

    private OturumYoneticisi oturum() {
        return OturumYoneticisi.getInstance();
    }
}
