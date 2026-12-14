package com.aracservis.observer;

import com.aracservis.dao.AracDao;
import com.aracservis.dao.ServisGecmisiDao;
import com.aracservis.model.IsEmri;
import com.aracservis.model.IsEmriIslem;
import com.aracservis.model.ServisGecmisi;
import com.aracservis.state.TamamlandiState;
import com.aracservis.util.TarihUtil;

import java.util.StringJoiner;

/**
 * Concrete Observer: İş emri "Tamamlandı" durumuna geçtiğinde aracın
 * bakım/onarım geçmişine yeni bir kayıt ekler.
 * (Yönerge: "Servis tamamlandığında araç servis geçmişi güncellenmelidir.")
 */
public class ServisGecmisiObserver implements IsEmriObserver {

    private final ServisGecmisiDao servisGecmisiDao = new ServisGecmisiDao();
    private final AracDao aracDao = new AracDao();

    @Override
    public void guncelle(IsEmri isEmri, String eskiDurumKodu) {
        if (!TamamlandiState.KOD.equals(isEmri.getDurumKodu())) {
            return; // Bu gözlemci yalnızca tamamlanma olayıyla ilgilenir.
        }
        StringJoiner islemler = new StringJoiner(", ");
        for (IsEmriIslem islem : isEmri.getIslemler()) {
            islemler.add(islem.getIslemAdi());
        }
        ServisGecmisi kayit = new ServisGecmisi();
        kayit.setAracId(isEmri.getAracId());
        kayit.setIsEmriId(isEmri.getId());
        kayit.setTarih(TarihUtil.simdi());
        kayit.setYapilanIslemler(islemler.toString());
        kayit.setKilometre(aracDao.idIleBul(isEmri.getAracId()).getKilometre());
        kayit.setUcret(isEmri.getToplamUcret() == null ? 0 : isEmri.getToplamUcret());
        servisGecmisiDao.ekle(kayit);
    }
}
