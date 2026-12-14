package com.aracservis.observer;

import com.aracservis.model.IsEmri;

/**
 * OBSERVER TASARIM DESENİ - Subject (gözlenen) arayüzü
 *
 * Gözlemcileri kaydeder, çıkarır ve bir olay olduğunda hepsini bilgilendirir.
 * Projede IsEmriService bu arayüzü uygular.
 */
public interface IsEmriSubject {

    void observerEkle(IsEmriObserver observer);

    void observerCikar(IsEmriObserver observer);

    void observerlariBilgilendir(IsEmri isEmri, String eskiDurumKodu);
}
