package com.aracservis.builder;

import com.aracservis.exception.IsKuraliException;
import com.aracservis.model.IsEmri;
import com.aracservis.model.IsEmriIslem;
import com.aracservis.model.Randevu;
import com.aracservis.model.RandevuDurumu;
import com.aracservis.model.ServisPersoneli;
import com.aracservis.model.ServisTuru;
import com.aracservis.util.TarihUtil;

/**
 * BUILDER TASARIM DESENİ - Concrete Builder
 *
 * IsEmri ürününü parça parça oluşturur. build() çağrıldığında iş emrinin tutarlı olup
 * olmadığını kontrol eder: onaylanmış bir randevu, atanmış bir personel ve en az bir
 * işlem kalemi olmadan iş emri oluşturulamaz.
 */
public class StandartIsEmriBuilder implements IsEmriBuilder {

    private final IsEmri isEmri;
    private Randevu randevu;
    private boolean personelAtandi;
    private boolean tahminiMaliyetGirildi;

    public StandartIsEmriBuilder() {
        this.isEmri = new IsEmri();
    }

    @Override
    public void setRandevu(Randevu randevu) {
        this.randevu = randevu;
        isEmri.setRandevuId(randevu.getId());
        isEmri.setAracId(randevu.getAracId());
        isEmri.setPlaka(randevu.getPlaka());
        isEmri.setMusteriId(randevu.getMusteriId());
        isEmri.setMusteriAdSoyad(randevu.getMusteriAdSoyad());
        isEmri.setServisTuruAdi(randevu.getServisTuruAdi());
        isEmri.setRandevuTarihi(randevu.getTarih());
    }

    @Override
    public void setPersonel(ServisPersoneli personel) {
        if (personel == null) {
            return;
        }
        isEmri.setPersonelId(personel.getId());
        isEmri.setPersonelAdSoyad(personel.getAdSoyad());
        personelAtandi = true;
    }

    @Override
    public void setAciklama(String aciklama) {
        isEmri.setAciklama(aciklama == null ? "" : aciklama.trim());
    }

    @Override
    public void islemEkle(ServisTuru servisTuru) {
        isEmri.islemEkle(new IsEmriIslem(servisTuru.getId(), servisTuru.getAd(), servisTuru.getFiyat()));
    }

    @Override
    public void islemEkle(String islemAdi, double ucret) {
        isEmri.islemEkle(new IsEmriIslem(null, islemAdi, ucret));
    }

    @Override
    public void setTahminiMaliyet(double tahminiMaliyet) {
        if (tahminiMaliyet < 0) {
            throw new IsKuraliException("Tahmini maliyet negatif olamaz.");
        }
        isEmri.setTahminiMaliyet(tahminiMaliyet);
        tahminiMaliyetGirildi = true;
    }

    @Override
    public IsEmri build() {
        if (randevu == null) {
            throw new IsKuraliException("İş emri bir randevuya bağlı olmalıdır.");
        }
        if (randevu.getDurum() != RandevuDurumu.ONAYLANDI) {
            throw new IsKuraliException("Yalnızca onaylanmış randevular için iş emri oluşturulabilir. "
                    + "Randevunun durumu: " + randevu.getDurum().getGorunenAd());
        }
        if (!personelAtandi) {
            throw new IsKuraliException("İş emrine bir servis personeli atanmalıdır.");
        }
        if (isEmri.getIslemler().isEmpty()) {
            throw new IsKuraliException("İş emrinde en az bir işlem bulunmalıdır.");
        }
        if (!tahminiMaliyetGirildi) {
            // Tahmini maliyet girilmediyse işlem kalemlerinin toplamı kullanılır.
            isEmri.setTahminiMaliyet(isEmri.getIslemlerToplami());
        }
        isEmri.setOlusturmaTarihi(TarihUtil.simdi());
        return isEmri;
    }
}
