package com.aracservis.service;

import com.aracservis.config.OturumYoneticisi;
import com.aracservis.dao.BildirimDao;
import com.aracservis.model.Bildirim;
import com.aracservis.model.Yetki;

import java.util.List;

/** Müşteri bildirimleri. */
public class BildirimService {

    private final BildirimDao bildirimDao = new BildirimDao();

    private OturumYoneticisi oturum() {
        return OturumYoneticisi.getInstance();
    }

    public List<Bildirim> kendiBildirimlerim() {
        oturum().yetkiKontrol(Yetki.BILDIRIM_GORUNTULEME);
        return bildirimDao.kullaniciBildirimleri(oturum().getAktifKullaniciId());
    }

    public void tumunuOkunduYap() {
        oturum().yetkiKontrol(Yetki.BILDIRIM_GORUNTULEME);
        bildirimDao.tumunuOkunduYap(oturum().getAktifKullaniciId());
    }

    public int okunmamisSayisi() {
        if (!oturum().getAktifKullanici().yetkisiVarMi(Yetki.BILDIRIM_GORUNTULEME)) {
            return 0;
        }
        return bildirimDao.okunmamisSayisi(oturum().getAktifKullaniciId());
    }
}
