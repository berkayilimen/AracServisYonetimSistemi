package com.aracservis.service;

import com.aracservis.config.OturumYoneticisi;
import com.aracservis.dao.KullaniciDao;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Musteri;
import com.aracservis.model.Rol;
import com.aracservis.util.Dogrulama;
import com.aracservis.util.SifreUtil;

import java.util.Locale;

/** Giriş, çıkış ve müşteri kayıt işlemleri. */
public class AuthService {

    private final KullaniciDao kullaniciDao = new KullaniciDao();
    private final KullaniciService kullaniciService = new KullaniciService();

    public Kullanici girisYap(String email, String sifre) {
        String temizEmail = Dogrulama.bosOlamaz(email, "E-posta").toLowerCase(Locale.ROOT);
        Dogrulama.bosOlamaz(sifre, "Şifre");

        Kullanici kullanici = kullaniciDao.emailIleBul(temizEmail);
        if (kullanici == null || !SifreUtil.dogrula(sifre, kullanici.getSifreHash())) {
            throw new IsKuraliException("E-posta veya şifre hatalı.");
        }
        if (!kullanici.isAktif()) {
            throw new IsKuraliException("Hesabınız pasif durumdadır. Lütfen servis yönetimi ile iletişime geçiniz.");
        }
        OturumYoneticisi.getInstance().oturumAc(kullanici);
        return kullanici;
    }

    /** Müşterinin kayıt ekranından kendi hesabını oluşturması. */
    public Musteri musteriKaydiOlustur(String ad, String soyad, String email, String telefon, String adres,
                                       String sifre, String sifreTekrar) {
        if (sifre == null || !sifre.equals(sifreTekrar)) {
            throw new IsKuraliException("Girilen şifreler birbiriyle aynı değil.");
        }
        return (Musteri) kullaniciService.kullaniciOlustur(Rol.MUSTERI, ad, soyad, email, telefon, adres, null, sifre);
    }

    public void cikisYap() {
        OturumYoneticisi.getInstance().oturumKapat();
    }
}
