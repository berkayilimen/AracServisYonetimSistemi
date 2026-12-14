package com.aracservis.observer;

import com.aracservis.dao.RandevuDao;
import com.aracservis.model.IsEmri;
import com.aracservis.model.RandevuDurumu;
import com.aracservis.state.IptalEdildiState;
import com.aracservis.state.TeslimEdildiState;

/**
 * Concrete Observer: İş emrindeki gelişmeleri bağlı olduğu randevuya yansıtır.
 *  - İş emri oluşturuldu  -> randevu "İş Emri Açıldı"
 *  - İş emri teslim edildi -> randevu "Tamamlandı"
 *  - İş emri iptal edildi  -> randevu "İptal Edildi"
 */
public class RandevuDurumObserver implements IsEmriObserver {

    private final RandevuDao randevuDao = new RandevuDao();

    @Override
    public void guncelle(IsEmri isEmri, String eskiDurumKodu) {
        if (eskiDurumKodu == null) {
            randevuDao.durumGuncelle(isEmri.getRandevuId(), RandevuDurumu.IS_EMRI_ACILDI);
        } else if (TeslimEdildiState.KOD.equals(isEmri.getDurumKodu())) {
            randevuDao.durumGuncelle(isEmri.getRandevuId(), RandevuDurumu.TAMAMLANDI);
        } else if (IptalEdildiState.KOD.equals(isEmri.getDurumKodu())) {
            randevuDao.durumGuncelle(isEmri.getRandevuId(), RandevuDurumu.IPTAL_EDILDI);
        }
    }
}
