package com.aracservis.observer;

import com.aracservis.dao.BildirimDao;
import com.aracservis.model.Bildirim;
import com.aracservis.model.IsEmri;
import com.aracservis.util.TarihUtil;

/**
 * Concrete Observer: İş emri oluşturulduğunda veya durumu değiştiğinde
 * aracın sahibi olan müşteriye bildirim kaydı oluşturur.
 */
public class MusteriBildirimObserver implements IsEmriObserver {

    private final BildirimDao bildirimDao = new BildirimDao();

    @Override
    public void guncelle(IsEmri isEmri, String eskiDurumKodu) {
        String mesaj;
        if (eskiDurumKodu == null) {
            mesaj = isEmri.getPlaka() + " plakalı aracınız için #" + isEmri.getId()
                    + " numaralı iş emri oluşturuldu.";
        } else {
            mesaj = isEmri.getPlaka() + " plakalı aracınıza ait #" + isEmri.getId()
                    + " numaralı iş emrinin durumu '" + isEmri.getDurumAdi() + "' olarak güncellendi.";
        }
        bildirimDao.ekle(new Bildirim(isEmri.getMusteriId(), mesaj, TarihUtil.simdi()));
    }
}
