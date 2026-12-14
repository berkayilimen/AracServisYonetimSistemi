package com.aracservis.strategy;

import com.aracservis.model.IsEmri;

/** Garanti kapsamındaki işlerde müşteriden ücret alınmaz. */
public class GarantiKapsamiUcretStrategy implements UcretStrategy {

    @Override
    public double hesapla(IsEmri isEmri) {
        return 0;
    }

    @Override
    public String getAd() {
        return "Garanti Kapsamında (Ücretsiz)";
    }

    @Override
    public String toString() {
        return getAd();
    }
}
