package com.aracservis.state;

import com.aracservis.model.IsEmri;

import java.util.List;

/** Araç servise kabul edildi, bakım/onarım henüz başlamadı. */
public class IslemeAlindiState extends AbstractIsEmriState {

    public static final String KOD = "ISLEME_ALINDI";

    public IslemeAlindiState(IsEmri isEmri) {
        super(isEmri);
    }

    @Override
    public void bakimaBasla() {
        isEmri.setState(new BakimDevamEdiyorState(isEmri));
    }

    @Override
    public void iptalEt() {
        isEmri.setState(new IptalEdildiState(isEmri));
    }

    @Override
    public boolean duzenlenebilirMi() {
        return true;
    }

    @Override
    public List<String> getYapilabilecekIslemler() {
        return List.of("Bakım/Onarıma Başla", "İptal Et");
    }

    @Override
    public String getKod() {
        return KOD;
    }

    @Override
    public String getAd() {
        return "İşleme Alındı";
    }
}
