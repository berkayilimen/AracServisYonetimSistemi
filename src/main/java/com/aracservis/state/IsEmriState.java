package com.aracservis.state;

import java.util.List;

/**
 * STATE TASARIM DESENİ - Durum arayüzü
 *
 * İş emrinin her durumu bu arayüzü uygulayan ayrı bir sınıftır:
 *   BekliyorState -> IslemeAlindiState -> BakimDevamEdiyorState -> TamamlandiState -> TeslimEdildiState
 *   (Bekliyor ve İşleme Alındı durumlarından IptalEdildiState'e geçilebilir.)
 *
 * İş emri (context) üzerinde çağrılan her işlem, mevcut durum nesnesine devredilir.
 * Böylece "durum şuysa şunu yap" şeklindeki uzun if-else/switch blokları ortadan kalkar;
 * her durumun kuralları kendi sınıfında toplanır.
 */
public interface IsEmriState {

    void islemeAl();

    void bakimaBasla();

    void tamamla();

    void teslimEt();

    void iptalEt();

    /** Veritabanında saklanan durum kodu (ör. "DEVAM_EDIYOR"). */
    String getKod();

    /** Ekranda gösterilen durum adı (ör. "Bakım/Onarım Devam Ediyor"). */
    String getAd();

    /** Bu durumda iş emrine işlem eklenip çıkarılabilir mi? */
    boolean duzenlenebilirMi();

    /** Bu durumda yapılabilecek geçişlerin adları (kullanıcıya bilgi vermek için). */
    List<String> getYapilabilecekIslemler();
}
