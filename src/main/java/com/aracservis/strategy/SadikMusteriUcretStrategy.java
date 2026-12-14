package com.aracservis.strategy;

import com.aracservis.config.AppConfig;
import com.aracservis.model.IsEmri;

/** Sadık müşteri: daha önce servisimizi kullanmış müşterilere indirim uygulanır. */
public class SadikMusteriUcretStrategy implements UcretStrategy {

    @Override
    public double hesapla(IsEmri isEmri) {
        return ParaUtil.yuvarla(isEmri.getIslemlerToplami() * (1 - AppConfig.SADIK_MUSTERI_INDIRIM_ORANI));
    }

    @Override
    public String getAd() {
        return "Sadık Müşteri İndirimi (-%" + Math.round(AppConfig.SADIK_MUSTERI_INDIRIM_ORANI * 100) + ")";
    }

    @Override
    public String toString() {
        return getAd();
    }
}
