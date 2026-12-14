package com.aracservis.builder;

import com.aracservis.model.IsEmri;
import com.aracservis.model.Randevu;
import com.aracservis.model.ServisPersoneli;
import com.aracservis.model.ServisTuru;

/**
 * BUILDER TASARIM DESENİ - Builder arayüzü
 *
 * İş emri; randevu, araç, atanan personel, açıklama, birden fazla işlem kalemi ve
 * tahmini maliyet gibi çok sayıda parçadan oluşan karmaşık bir nesnedir.
 * Builder, bu nesnenin adım adım oluşturulmasını ve build() aşamasında
 * eksik/geçersiz bir iş emri üretilmesinin engellenmesini sağlar.
 */
public interface IsEmriBuilder {

    void setRandevu(Randevu randevu);

    void setPersonel(ServisPersoneli personel);

    void setAciklama(String aciklama);

    void islemEkle(ServisTuru servisTuru);

    void islemEkle(String islemAdi, double ucret);

    void setTahminiMaliyet(double tahminiMaliyet);

    IsEmri build();
}
