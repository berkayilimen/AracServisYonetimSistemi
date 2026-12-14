package com.aracservis.service;

import com.aracservis.config.OturumYoneticisi;
import com.aracservis.dao.ServisGecmisiDao;
import com.aracservis.model.ServisGecmisi;
import com.aracservis.model.Yetki;

import java.util.List;

/** Araç bakım/onarım geçmişinin görüntülenmesi. */
public class ServisGecmisiService {

    private final ServisGecmisiDao servisGecmisiDao = new ServisGecmisiDao();
    private final AracService aracService = new AracService();

    private OturumYoneticisi oturum() {
        return OturumYoneticisi.getInstance();
    }

    /** Bir aracın geçmişi. Müşteri yalnızca kendi aracının geçmişini görebilir. */
    public List<ServisGecmisi> aracGecmisi(int aracId) {
        aracService.aracGetir(aracId); // sahiplik / yetki kontrolü
        return servisGecmisiDao.aracGecmisi(aracId);
    }

    public List<ServisGecmisi> kendiGecmisim() {
        oturum().yetkiKontrol(Yetki.KENDI_SERVIS_GECMISI);
        return servisGecmisiDao.musteriGecmisi(oturum().getAktifKullaniciId());
    }

    public List<ServisGecmisi> musteriGecmisi(int musteriId) {
        oturum().yetkiKontrol(Yetki.SERVIS_GECMISI_GORUNTULEME);
        return servisGecmisiDao.musteriGecmisi(musteriId);
    }

    public List<ServisGecmisi> ara(String aranan) {
        oturum().yetkiKontrol(Yetki.SERVIS_GECMISI_GORUNTULEME);
        if (aranan == null || aranan.isBlank()) {
            return servisGecmisiDao.tumunuListele();
        }
        return servisGecmisiDao.ara(aranan);
    }
}
