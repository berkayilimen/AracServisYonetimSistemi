package com.aracservis.service;

import com.aracservis.config.OturumYoneticisi;
import com.aracservis.dao.AracDao;
import com.aracservis.dao.IsEmriDao;
import com.aracservis.dao.KullaniciDao;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.factory.KullaniciFactory;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Musteri;
import com.aracservis.model.Rol;
import com.aracservis.model.ServisPersoneli;
import com.aracservis.model.Yetki;
import com.aracservis.util.Dogrulama;
import com.aracservis.util.SifreUtil;
import com.aracservis.util.TarihUtil;

import java.util.List;

/**
 * Kullanıcı işlemleri: profil güncelleme, şifre değiştirme,
 * personelin müşteri yönetimi ve yöneticinin personel yönetimi.
 */
public class KullaniciService {

    private final KullaniciDao kullaniciDao = new KullaniciDao();
    private final AracDao aracDao = new AracDao();
    private final IsEmriDao isEmriDao = new IsEmriDao();
    private final KullaniciFactory kullaniciFactory = new KullaniciFactory();

    private OturumYoneticisi oturum() {
        return OturumYoneticisi.getInstance();
    }

    /**
     * Yeni kullanıcı oluşturmanın ortak adımı. Hangi alt sınıfın oluşturulacağına
     * KullaniciFactory karar verir (FACTORY deseni).
     */
    Kullanici kullaniciOlustur(Rol rol, String ad, String soyad, String email, String telefon,
                               String adres, String uzmanlik, String sifre) {
        Kullanici kullanici = kullaniciFactory.createKullanici(rol.name());
        bilgileriAktar(kullanici, ad, soyad, email, telefon, adres, uzmanlik);
        if (kullaniciDao.emailKullaniliyorMu(kullanici.getEmail(), 0)) {
            throw new IsKuraliException("Bu e-posta adresi ile kayıtlı bir kullanıcı zaten var.");
        }
        kullanici.setSifreHash(SifreUtil.hashle(Dogrulama.sifre(sifre)));
        kullanici.setAktif(true);
        kullanici.setKayitTarihi(TarihUtil.simdi());
        kullaniciDao.ekle(kullanici);
        return kullanici;
    }

    private void bilgileriAktar(Kullanici k, String ad, String soyad, String email, String telefon,
                                String adres, String uzmanlik) {
        k.setAd(Dogrulama.bosOlamaz(ad, "Ad"));
        k.setSoyad(Dogrulama.bosOlamaz(soyad, "Soyad"));
        k.setEmail(Dogrulama.email(email));
        k.setTelefon(Dogrulama.telefon(telefon));
        if (k instanceof Musteri) {
            ((Musteri) k).setAdres(adres == null ? "" : adres.trim());
        } else if (k instanceof ServisPersoneli) {
            ((ServisPersoneli) k).setUzmanlik(uzmanlik == null ? "" : uzmanlik.trim());
        }
    }

    private void guncelleVeKaydet(Kullanici k, String ad, String soyad, String email, String telefon,
                                  String adres, String uzmanlik, String yeniSifre) {
        bilgileriAktar(k, ad, soyad, email, telefon, adres, uzmanlik);
        if (kullaniciDao.emailKullaniliyorMu(k.getEmail(), k.getId())) {
            throw new IsKuraliException("Bu e-posta adresi başka bir kullanıcı tarafından kullanılıyor.");
        }
        kullaniciDao.guncelle(k);
        if (yeniSifre != null && !yeniSifre.isBlank()) {
            kullaniciDao.sifreGuncelle(k.getId(), SifreUtil.hashle(Dogrulama.sifre(yeniSifre)));
        }
    }

    // ------------------------------------------------------------------
    // Profil (tüm roller)
    // ------------------------------------------------------------------

    /** Giriş yapan kullanıcının güncel bilgilerini veritabanından getirir. */
    public Kullanici profilGetir() {
        oturum().yetkiKontrol(Yetki.PROFIL_YONETIMI);
        return kullaniciDao.idIleBul(oturum().getAktifKullaniciId());
    }

    public void profilGuncelle(String ad, String soyad, String email, String telefon, String adres) {
        oturum().yetkiKontrol(Yetki.PROFIL_YONETIMI);
        Kullanici k = kullaniciDao.idIleBul(oturum().getAktifKullaniciId());
        String uzmanlik = (k instanceof ServisPersoneli) ? ((ServisPersoneli) k).getUzmanlik() : null;
        guncelleVeKaydet(k, ad, soyad, email, telefon, adres, uzmanlik, null);
        oturum().oturumAc(k); // oturumdaki bilgileri tazele
    }

    public void sifreDegistir(String mevcutSifre, String yeniSifre, String yeniSifreTekrar) {
        oturum().yetkiKontrol(Yetki.PROFIL_YONETIMI);
        Kullanici k = kullaniciDao.idIleBul(oturum().getAktifKullaniciId());
        if (mevcutSifre == null || !SifreUtil.dogrula(mevcutSifre, k.getSifreHash())) {
            throw new IsKuraliException("Mevcut şifreniz hatalı.");
        }
        if (yeniSifre == null || !yeniSifre.equals(yeniSifreTekrar)) {
            throw new IsKuraliException("Yeni şifreler birbiriyle aynı değil.");
        }
        kullaniciDao.sifreGuncelle(k.getId(), SifreUtil.hashle(Dogrulama.sifre(yeniSifre)));
    }

    // ------------------------------------------------------------------
    // Müşteri yönetimi (servis personeli)
    // ------------------------------------------------------------------

    public List<Kullanici> musteriListele() {
        oturum().yetkiKontrol(Yetki.MUSTERI_YONETIMI);
        return kullaniciDao.rolIleListele(Rol.MUSTERI);
    }

    public List<Kullanici> musteriAra(String aranan) {
        oturum().yetkiKontrol(Yetki.MUSTERI_YONETIMI);
        if (aranan == null || aranan.isBlank()) {
            return musteriListele();
        }
        return kullaniciDao.musteriAra(aranan);
    }

    public Musteri musteriOlustur(String ad, String soyad, String email, String telefon, String adres, String sifre) {
        oturum().yetkiKontrol(Yetki.MUSTERI_YONETIMI);
        return (Musteri) kullaniciOlustur(Rol.MUSTERI, ad, soyad, email, telefon, adres, null, sifre);
    }

    public void musteriGuncelle(int musteriId, String ad, String soyad, String email, String telefon, String adres,
                                String yeniSifre) {
        oturum().yetkiKontrol(Yetki.MUSTERI_YONETIMI);
        Kullanici k = rolKontrolluGetir(musteriId, Rol.MUSTERI);
        guncelleVeKaydet(k, ad, soyad, email, telefon, adres, null, yeniSifre);
    }

    public void musteriSil(int musteriId) {
        oturum().yetkiKontrol(Yetki.MUSTERI_YONETIMI);
        rolKontrolluGetir(musteriId, Rol.MUSTERI);
        if (aracDao.musteriAracSayisi(musteriId) > 0) {
            throw new IsKuraliException("Müşteriye kayıtlı araç bulunduğu için müşteri silinemez. "
                    + "Önce araç kayıtlarını kaldırınız.");
        }
        kullaniciDao.sil(musteriId);
    }

    // ------------------------------------------------------------------
    // Personel yönetimi (yönetici)
    // ------------------------------------------------------------------

    public List<Kullanici> personelListele() {
        oturum().yetkiKontrol(Yetki.PERSONEL_YONETIMI);
        return kullaniciDao.rolIleListele(Rol.PERSONEL);
    }

    /** İş emrine atanabilecek aktif personeller. */
    public List<Kullanici> aktifPersonelListele() {
        oturum().yetkiKontrol(Yetki.IS_EMRI_LISTELEME);
        return kullaniciDao.aktifPersonelListele();
    }

    public ServisPersoneli personelOlustur(String ad, String soyad, String email, String telefon, String uzmanlik,
                                          String sifre) {
        oturum().yetkiKontrol(Yetki.PERSONEL_YONETIMI);
        return (ServisPersoneli) kullaniciOlustur(Rol.PERSONEL, ad, soyad, email, telefon, null, uzmanlik, sifre);
    }

    public void personelGuncelle(int personelId, String ad, String soyad, String email, String telefon,
                                 String uzmanlik, String yeniSifre) {
        oturum().yetkiKontrol(Yetki.PERSONEL_YONETIMI);
        Kullanici k = rolKontrolluGetir(personelId, Rol.PERSONEL);
        guncelleVeKaydet(k, ad, soyad, email, telefon, null, uzmanlik, yeniSifre);
    }

    /** Personel silinmek yerine pasif yapılabilir; pasif personel sisteme giriş yapamaz. */
    public void personelAktiflikDegistir(int personelId, boolean aktif) {
        oturum().yetkiKontrol(Yetki.PERSONEL_YONETIMI);
        rolKontrolluGetir(personelId, Rol.PERSONEL);
        kullaniciDao.aktiflikGuncelle(personelId, aktif);
    }

    public void personelSil(int personelId) {
        oturum().yetkiKontrol(Yetki.PERSONEL_YONETIMI);
        rolKontrolluGetir(personelId, Rol.PERSONEL);
        if (isEmriDao.personelIsEmriSayisi(personelId) > 0) {
            throw new IsKuraliException("Bu personele atanmış iş emirleri bulunduğu için silinemez. "
                    + "Bunun yerine personeli pasif yapabilirsiniz.");
        }
        kullaniciDao.sil(personelId);
    }

    private Kullanici rolKontrolluGetir(int kullaniciId, Rol beklenenRol) {
        Kullanici k = kullaniciDao.idIleBul(kullaniciId);
        if (k == null || k.getRol() != beklenenRol) {
            throw new IsKuraliException(beklenenRol.getGorunenAd() + " kaydı bulunamadı.");
        }
        return k;
    }
}
