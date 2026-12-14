package com.aracservis.strategy;

import com.aracservis.model.IsEmri;

/** Standart ücretlendirme: işlem kalemlerinin toplamı. */
public class StandartUcretStrategy implements UcretStrategy {

    @Override
    public double hesapla(IsEmri isEmri) {
        return ParaUtil.yuvarla(isEmri.getIslemlerToplami());
    }

    @Override
    public String getAd() {
        return "Standart Ücret";
    }

    @Override
    public String toString() {
        return getAd();
    }
}
