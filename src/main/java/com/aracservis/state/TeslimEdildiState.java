package com.aracservis.state;

import com.aracservis.model.IsEmri;

/** Son durum: araç müşteriye teslim edildi. Hiçbir geçişe izin verilmez. */
public class TeslimEdildiState extends AbstractIsEmriState {

    public static final String KOD = "TESLIM_EDILDI";

    public TeslimEdildiState(IsEmri isEmri) {
        super(isEmri);
    }

    @Override
    public String getKod() {
        return KOD;
    }

    @Override
    public String getAd() {
        return "Teslim Edildi";
    }
}
