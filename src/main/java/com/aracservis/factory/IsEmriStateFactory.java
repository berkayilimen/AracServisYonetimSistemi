package com.aracservis.factory;

import com.aracservis.model.IsEmri;
import com.aracservis.state.BakimDevamEdiyorState;
import com.aracservis.state.BekliyorState;
import com.aracservis.state.IptalEdildiState;
import com.aracservis.state.IsEmriState;
import com.aracservis.state.IslemeAlindiState;
import com.aracservis.state.TamamlandiState;
import com.aracservis.state.TeslimEdildiState;

/**
 * FACTORY TASARIM DESENİ (ikinci kullanım)
 *
 * Veritabanında yalnızca durum kodu (ör. "DEVAM_EDIYOR") saklanır. İş emri veritabanından
 * okunurken bu koda karşılık gelen State nesnesi bu fabrika ile oluşturulur.
 */
public class IsEmriStateFactory {

    public IsEmriState createState(String durumKodu, IsEmri isEmri) {
        if (durumKodu == null) {
            throw new IllegalArgumentException("İş emri durum kodu boş olamaz.");
        }
        switch (durumKodu) {
            case BekliyorState.KOD:
                return new BekliyorState(isEmri);
            case IslemeAlindiState.KOD:
                return new IslemeAlindiState(isEmri);
            case BakimDevamEdiyorState.KOD:
                return new BakimDevamEdiyorState(isEmri);
            case TamamlandiState.KOD:
                return new TamamlandiState(isEmri);
            case TeslimEdildiState.KOD:
                return new TeslimEdildiState(isEmri);
            case IptalEdildiState.KOD:
                return new IptalEdildiState(isEmri);
            default:
                throw new IllegalArgumentException("Tanımsız iş emri durumu: " + durumKodu);
        }
    }
}
