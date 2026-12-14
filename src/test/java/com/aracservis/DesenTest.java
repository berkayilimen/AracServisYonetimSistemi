package com.aracservis;

import com.aracservis.builder.IsEmriDirector;
import com.aracservis.builder.StandartIsEmriBuilder;
import com.aracservis.config.OturumYoneticisi;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.factory.IsEmriStateFactory;
import com.aracservis.factory.KullaniciFactory;
import com.aracservis.model.IsEmri;
import com.aracservis.model.IsEmriIslem;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Musteri;
import com.aracservis.model.Randevu;
import com.aracservis.model.RandevuDurumu;
import com.aracservis.model.ServisPersoneli;
import com.aracservis.model.ServisTuru;
import com.aracservis.model.Yetki;
import com.aracservis.model.Yonetici;
import com.aracservis.state.TamamlandiState;
import com.aracservis.strategy.AcilServisUcretStrategy;
import com.aracservis.strategy.GarantiKapsamiUcretStrategy;
import com.aracservis.strategy.SadikMusteriUcretStrategy;
import com.aracservis.strategy.StandartUcretStrategy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Veritabanı gerektirmeyen tasarım deseni birim testleri. */
class DesenTest {

    @Test
    void singletonHerZamanAyniOrnegiDondurur() {
        assertSame(OturumYoneticisi.getInstance(), OturumYoneticisi.getInstance());
    }

    @Test
    void factoryRoleGoreDogruAltSinifiUretir() {
        KullaniciFactory factory = new KullaniciFactory();
        assertInstanceOf(Musteri.class, factory.createKullanici("MUSTERI"));
        assertInstanceOf(ServisPersoneli.class, factory.createKullanici("PERSONEL"));
        assertInstanceOf(Yonetici.class, factory.createKullanici("YONETICI"));
        assertThrows(IllegalArgumentException.class, () -> factory.createKullanici("MISAFIR"));
    }

    @Test
    void abstractKullaniciRolBazliYetkiVerir() {
        Kullanici musteri = new Musteri();
        Kullanici personel = new ServisPersoneli();
        assertTrue(musteri.yetkisiVarMi(Yetki.KENDI_RANDEVU_YONETIMI));
        assertFalse(musteri.yetkisiVarMi(Yetki.IS_EMRI_YONETIMI));
        assertTrue(personel.yetkisiVarMi(Yetki.IS_EMRI_YONETIMI));
        assertFalse(personel.yetkisiVarMi(Yetki.PERSONEL_YONETIMI));
    }

    @Test
    void stateFactoryVeritabaniKodundanDurumUretir() {
        IsEmri isEmri = new IsEmri();
        isEmri.setState(new IsEmriStateFactory().createState("TAMAMLANDI", isEmri));
        assertInstanceOf(TamamlandiState.class, isEmri.getState());
        isEmri.teslimEt();
        assertEquals("TESLIM_EDILDI", isEmri.getDurumKodu());
    }

    @Test
    void stateTumGecisZinciri() {
        IsEmri isEmri = new IsEmri();
        isEmri.islemEkle(new IsEmriIslem(null, "Yağ", 1000));
        isEmri.setUcretStrategy(new StandartUcretStrategy());
        assertEquals("BEKLIYOR", isEmri.getDurumKodu());
        isEmri.islemeAl();
        isEmri.bakimaBasla();
        isEmri.tamamla();
        assertEquals(1000, isEmri.getToplamUcret(), 0.001);
        isEmri.teslimEt();
        assertEquals("TESLIM_EDILDI", isEmri.getDurumKodu());
        assertThrows(IsKuraliException.class, isEmri::iptalEt);
    }

    @Test
    void strategyStratejiyeGoreFarkliUcretHesaplar() {
        IsEmri isEmri = new IsEmri();
        isEmri.islemEkle(new IsEmriIslem(null, "A", 1000));
        isEmri.islemEkle(new IsEmriIslem(null, "B", 200));

        isEmri.setUcretStrategy(new StandartUcretStrategy());
        assertEquals(1200, isEmri.ucretHesapla(), 0.001);
        isEmri.setUcretStrategy(new AcilServisUcretStrategy());
        assertEquals(1500, isEmri.ucretHesapla(), 0.001);
        isEmri.setUcretStrategy(new SadikMusteriUcretStrategy());
        assertEquals(1080, isEmri.ucretHesapla(), 0.001);
        isEmri.setUcretStrategy(new GarantiKapsamiUcretStrategy());
        assertEquals(0, isEmri.ucretHesapla(), 0.001);
    }

    @Test
    void builderEksikBilgiyleIsEmriOlusturmaz() {
        Randevu randevu = new Randevu();
        randevu.setId(1);
        randevu.setDurum(RandevuDurumu.ONAYLANDI);
        ServisTuru st = new ServisTuru();
        st.setId(1);
        st.setAd("Yağ Değişimi");
        st.setFiyat(1500);
        ServisPersoneli personel = new ServisPersoneli();
        personel.setId(2);

        // Personel atanmadan
        assertThrows(IsKuraliException.class, () ->
                new IsEmriDirector(new StandartIsEmriBuilder()).randevudanIsEmriOlustur(randevu, st, null, "", null));

        IsEmri isEmri = new IsEmriDirector(new StandartIsEmriBuilder())
                .randevudanIsEmriOlustur(randevu, st, personel, "not", null);
        assertEquals(1, isEmri.getIslemler().size());
        assertEquals(1500, isEmri.getTahminiMaliyet(), 0.001);
        assertEquals("BEKLIYOR", isEmri.getDurumKodu());
    }
}
