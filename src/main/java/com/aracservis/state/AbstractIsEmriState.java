package com.aracservis.state;

import com.aracservis.exception.IsKuraliException;
import com.aracservis.model.IsEmri;

import java.util.List;

/**
 * ABSTRACT CLASS - 3
 *
 * Tüm iş emri durumlarının ortak davranışını tanımlar:
 *  - Context (iş emri) referansını tutar.
 *  - Varsayılan olarak HER geçiş "geçersiz geçiş" hatası verir.
 *
 * Somut durum sınıfları yalnızca kendilerinde geçerli olan geçişleri override eder.
 * Örneğin TeslimEdildiState hiçbir metodu override etmez; bu yüzden teslim edilmiş bir
 * iş emri hiçbir duruma geçirilemez. Bu, yönergedeki "iş emri durum geçişleri tutarlı
 * olmalıdır" kuralını sağlar.
 */
public abstract class AbstractIsEmriState implements IsEmriState {

    protected final IsEmri isEmri;

    protected AbstractIsEmriState(IsEmri isEmri) {
        this.isEmri = isEmri;
    }

    protected IsKuraliException gecersizGecis(String islemAdi) {
        return new IsKuraliException("'" + getAd() + "' durumundaki iş emri için '"
                + islemAdi + "' işlemi yapılamaz.");
    }

    @Override
    public void islemeAl() {
        throw gecersizGecis("İşleme Al");
    }

    @Override
    public void bakimaBasla() {
        throw gecersizGecis("Bakım/Onarıma Başla");
    }

    @Override
    public void tamamla() {
        throw gecersizGecis("Tamamla");
    }

    @Override
    public void teslimEt() {
        throw gecersizGecis("Teslim Et");
    }

    @Override
    public void iptalEt() {
        throw gecersizGecis("İptal Et");
    }

    @Override
    public boolean duzenlenebilirMi() {
        return false;
    }

    @Override
    public List<String> getYapilabilecekIslemler() {
        return List.of();
    }

    @Override
    public String toString() {
        return getAd();
    }
}
