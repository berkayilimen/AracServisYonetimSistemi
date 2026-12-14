package com.aracservis.state;

import com.aracservis.model.IsEmri;

/** Son durum: iş emri iptal edildi. Hiçbir geçişe izin verilmez. */
public class IptalEdildiState extends AbstractIsEmriState {

    public static final String KOD = "IPTAL_EDILDI";

    public IptalEdildiState(IsEmri isEmri) {
        super(isEmri);
    }

    @Override
    public String getKod() {
        return KOD;
    }

    @Override
    public String getAd() {
        return "İptal Edildi";
    }
}
