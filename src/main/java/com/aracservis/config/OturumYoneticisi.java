package com.aracservis.config;

import com.aracservis.exception.YetkisizErisimException;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Yetki;

/**
 * SINGLETON TASARIM DESENİ (ikinci kullanım)
 *
 * Sisteme giriş yapan kullanıcının bilgisi uygulama boyunca tek bir yerde tutulur.
 * Tüm ekranlar ve servisler aynı oturum nesnesine getInstance() ile erişir ve
 * rol bazlı yetki kontrolünü buradan yapar.
 */
public class OturumYoneticisi {

    private static OturumYoneticisi instance;

    private Kullanici aktifKullanici;

    private OturumYoneticisi() {
    }

    public static synchronized OturumYoneticisi getInstance() {
        if (instance == null) {
            instance = new OturumYoneticisi();
        }
        return instance;
    }

    public void oturumAc(Kullanici kullanici) {
        this.aktifKullanici = kullanici;
    }

    public void oturumKapat() {
        this.aktifKullanici = null;
    }

    public boolean oturumAcikMi() {
        return aktifKullanici != null;
    }

    public Kullanici getAktifKullanici() {
        if (aktifKullanici == null) {
            throw new YetkisizErisimException("Bu işlem için önce sisteme giriş yapmalısınız.");
        }
        return aktifKullanici;
    }

    public int getAktifKullaniciId() {
        return getAktifKullanici().getId();
    }

    /** Aktif kullanıcının rolünde istenen yetki yoksa işlemi durdurur. */
    public void yetkiKontrol(Yetki yetki) {
        if (!getAktifKullanici().yetkisiVarMi(yetki)) {
            throw new YetkisizErisimException("Bu işlem için yetkiniz bulunmamaktadır ("
                    + aktifKullanici.getRol().getGorunenAd() + ").");
        }
    }
}
