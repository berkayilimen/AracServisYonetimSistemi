package com.aracservis.observer;

import com.aracservis.model.IsEmri;

/**
 * OBSERVER TASARIM DESENİ - Observer (gözlemci) arayüzü
 *
 * İş emrinde bir olay (oluşturulma veya durum değişikliği) gerçekleştiğinde
 * haberdar edilmek isteyen bileşenler bu arayüzü uygular.
 */
public interface IsEmriObserver {

    /**
     * @param isEmri         durumu değişen iş emri (yeni durumda)
     * @param eskiDurumKodu  önceki durum kodu; iş emri yeni oluşturulduysa null
     */
    void guncelle(IsEmri isEmri, String eskiDurumKodu);
}
