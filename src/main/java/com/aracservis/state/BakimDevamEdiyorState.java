package com.aracservis.state;

import com.aracservis.exception.IsKuraliException;
import com.aracservis.model.IsEmri;
import com.aracservis.util.TarihUtil;

import java.util.List;

/**
 * Bakım/onarım çalışması sürüyor. Bu aşamadan sonra iş emri iptal edilemez
 * (parça/işçilik harcanmaya başlanmıştır); yalnızca tamamlanabilir.
 */
public class BakimDevamEdiyorState extends AbstractIsEmriState {

    public static final String KOD = "DEVAM_EDIYOR";

    public BakimDevamEdiyorState(IsEmri isEmri) {
        super(isEmri);
    }

    @Override
    public void tamamla() {
        if (isEmri.getIslemler().isEmpty()) {
            throw new IsKuraliException("İşlem kalemi bulunmayan iş emri tamamlanamaz.");
        }
        // Ücret, iş emrine verilmiş olan ücret stratejisi ile hesaplanır (Strategy deseni).
        double ucret = isEmri.ucretHesapla();
        isEmri.setToplamUcret(ucret);
        isEmri.setUcretTipi(isEmri.getUcretStrategy().getAd());
        isEmri.setTamamlanmaTarihi(TarihUtil.simdi());
        isEmri.setState(new TamamlandiState(isEmri));
    }

    @Override
    public boolean duzenlenebilirMi() {
        return true;
    }

    @Override
    public List<String> getYapilabilecekIslemler() {
        return List.of("Tamamla");
    }

    @Override
    public String getKod() {
        return KOD;
    }

    @Override
    public String getAd() {
        return "Bakım/Onarım Devam Ediyor";
    }
}
