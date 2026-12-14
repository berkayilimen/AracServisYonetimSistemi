package com.aracservis.strategy;

import com.aracservis.model.IsEmri;

/**
 * STRATEGY TASARIM DESENİ - Strateji arayüzü
 *
 * Tamamlanan bir iş emrinin müşteriye yansıtılacak ücretini hesaplama algoritması.
 * Personel, iş emrini tamamlarken hangi ücretlendirmenin uygulanacağını seçer ve seçilen
 * strateji iş emrine (context) setUcretStrategy(...) ile verilir.
 *
 * Desen kullanılmasaydı ücret hesabı tek bir metotta "tip standart ise..., acil ise...,
 * garanti ise..." şeklinde büyüyen bir if-else bloğu olurdu ve yeni bir ücretlendirme
 * eklemek için mevcut kodu değiştirmek gerekirdi (Open/Closed ilkesine aykırı).
 */
public interface UcretStrategy {

    double hesapla(IsEmri isEmri);

    /** Ekranda ve veritabanında görünen strateji adı. */
    String getAd();
}
