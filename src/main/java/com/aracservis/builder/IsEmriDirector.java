package com.aracservis.builder;

import com.aracservis.model.IsEmri;
import com.aracservis.model.Randevu;
import com.aracservis.model.ServisPersoneli;
import com.aracservis.model.ServisTuru;

/**
 * BUILDER TASARIM DESENİ - Director
 *
 * Hangi adımların hangi sırayla çağrılacağını belirler. Böylece farklı iş emri
 * "tarifleri" (yalnızca randevudaki işlem / randevudaki işlem + ücretsiz kontrol paketi)
 * aynı builder ile üretilebilir.
 */
public class IsEmriDirector {

    /** Kapsamlı bakımda randevudaki işleme ek olarak ücretsiz yapılan kontroller. */
    private static final String[] UCRETSIZ_KONTROL_PAKETI = {
            "Fren sistemi kontrolü", "Lastik ve hava basıncı kontrolü",
            "Sıvı seviyeleri kontrolü", "Akü ve şarj sistemi kontrolü"
    };

    private final IsEmriBuilder isEmriBuilder;

    public IsEmriDirector(IsEmriBuilder isEmriBuilder) {
        this.isEmriBuilder = isEmriBuilder;
    }

    /** Randevuda seçilen servis türünden tek işlemli bir iş emri oluşturur. */
    public IsEmri randevudanIsEmriOlustur(Randevu randevu, ServisTuru servisTuru,
                                         ServisPersoneli personel, String aciklama, Double tahminiMaliyet) {
        isEmriBuilder.setRandevu(randevu);
        isEmriBuilder.setPersonel(personel);
        isEmriBuilder.setAciklama(aciklama);
        isEmriBuilder.islemEkle(servisTuru);
        if (tahminiMaliyet != null) {
            isEmriBuilder.setTahminiMaliyet(tahminiMaliyet);
        }
        return isEmriBuilder.build();
    }

    /** Randevudaki işleme ek olarak ücretsiz genel kontrol paketini de içeren iş emri oluşturur. */
    public IsEmri kapsamliBakimIsEmriOlustur(Randevu randevu, ServisTuru servisTuru,
                                            ServisPersoneli personel, String aciklama, Double tahminiMaliyet) {
        isEmriBuilder.setRandevu(randevu);
        isEmriBuilder.setPersonel(personel);
        isEmriBuilder.setAciklama(aciklama);
        isEmriBuilder.islemEkle(servisTuru);
        for (String kontrol : UCRETSIZ_KONTROL_PAKETI) {
            isEmriBuilder.islemEkle(kontrol, 0);
        }
        if (tahminiMaliyet != null) {
            isEmriBuilder.setTahminiMaliyet(tahminiMaliyet);
        }
        return isEmriBuilder.build();
    }
}
