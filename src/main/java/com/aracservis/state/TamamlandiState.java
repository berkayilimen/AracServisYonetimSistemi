package com.aracservis.state;

import com.aracservis.model.IsEmri;
import com.aracservis.util.TarihUtil;

import java.util.List;

/** Bakım/onarım bitti, ücret hesaplandı; araç müşteriye teslim edilmeyi bekliyor. */
public class TamamlandiState extends AbstractIsEmriState {

    public static final String KOD = "TAMAMLANDI";

    public TamamlandiState(IsEmri isEmri) {
        super(isEmri);
    }

    @Override
    public void teslimEt() {
        isEmri.setTeslimTarihi(TarihUtil.simdi());
        isEmri.setState(new TeslimEdildiState(isEmri));
    }

    @Override
    public List<String> getYapilabilecekIslemler() {
        return List.of("Teslim Et");
    }

    @Override
    public String getKod() {
        return KOD;
    }

    @Override
    public String getAd() {
        return "Tamamlandı";
    }
}
