package com.aracservis.strategy;

import com.aracservis.config.AppConfig;
import com.aracservis.model.IsEmri;

/** Acil servis: sıra beklemeden yapılan işlerde toplam tutara acil servis farkı eklenir. */
public class AcilServisUcretStrategy implements UcretStrategy {

    @Override
    public double hesapla(IsEmri isEmri) {
        return ParaUtil.yuvarla(isEmri.getIslemlerToplami() * (1 + AppConfig.ACIL_SERVIS_FARK_ORANI));
    }

    @Override
    public String getAd() {
        return "Acil Servis (+%" + Math.round(AppConfig.ACIL_SERVIS_FARK_ORANI * 100) + ")";
    }

    @Override
    public String toString() {
        return getAd();
    }
}
