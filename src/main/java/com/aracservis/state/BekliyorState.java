package com.aracservis.state;

import com.aracservis.model.IsEmri;

import java.util.List;

/** İş emri oluşturuldu, henüz işleme alınmadı. */
public class BekliyorState extends AbstractIsEmriState {

    public static final String KOD = "BEKLIYOR";

    public BekliyorState(IsEmri isEmri) {
        super(isEmri);
    }

    @Override
    public void islemeAl() {
        isEmri.setState(new IslemeAlindiState(isEmri));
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
        return List.of("İşleme Al", "İptal Et");
    }

    @Override
    public String getKod() {
        return KOD;
    }

    @Override
    public String getAd() {
        return "Bekliyor";
    }
}
