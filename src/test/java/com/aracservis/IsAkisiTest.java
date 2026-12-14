package com.aracservis;

import com.aracservis.config.AppConfig;
import com.aracservis.config.VeritabaniBaslatici;
import com.aracservis.dao.BildirimDao;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.exception.YetkisizErisimException;
import com.aracservis.model.Arac;
import com.aracservis.model.IsEmri;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Randevu;
import com.aracservis.model.RandevuDurumu;
import com.aracservis.model.ServisGecmisi;
import com.aracservis.model.ServisTuru;
import com.aracservis.service.AracService;
import com.aracservis.service.AuthService;
import com.aracservis.service.IsEmriService;
import com.aracservis.service.KullaniciService;
import com.aracservis.service.RandevuService;
import com.aracservis.service.ServisGecmisiService;
import com.aracservis.service.ServisTuruService;
import com.aracservis.strategy.SadikMusteriUcretStrategy;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Uçtan uca iş akışı testi: geçici bir SQLite veritabanı üzerinde
 * müşteri randevusu -> personel onayı -> iş emri (Builder) -> durum geçişleri (State)
 * -> ücret (Strategy) -> servis geçmişi ve bildirim (Observer) akışını doğrular.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class IsAkisiTest {

    private static final AuthService auth = new AuthService();
    private static LocalDate randevuGunu;
    private static int yeniRandevuId;
    private static int yeniIsEmriId;

    @BeforeAll
    static void veritabaniniHazirla() throws Exception {
        File dosya = File.createTempFile("arac_servis_test", ".db");
        dosya.deleteOnExit();
        System.setProperty("aracservis.db", dosya.getAbsolutePath());
        VeritabaniBaslatici.baslat();

        LocalDate gun = LocalDate.now().plusDays(7);
        while (gun.getDayOfWeek() == AppConfig.KAPALI_GUN) {
            gun = gun.plusDays(1);
        }
        randevuGunu = gun;
    }

    private static Arac aracBul(List<Arac> araclar, String plaka) {
        return araclar.stream().filter(a -> a.getPlaka().equals(plaka)).findFirst().orElseThrow();
    }

    private static ServisTuru servisTuru(String ad) {
        return new ServisTuruService().aktifleriListele().stream()
                .filter(s -> s.getAd().equals(ad)).findFirst().orElseThrow();
    }

    @Test
    @Order(1)
    void hataliGirisReddedilir() {
        assertThrows(IsKuraliException.class, () -> auth.girisYap("ali@ornek.com", "yanlis-sifre"));
    }

    @Test
    @Order(2)
    void musteriRandevuOlusturur_veCakismaEngellenir() {
        auth.girisYap("ali@ornek.com", "musteri123");
        List<Arac> araclar = new AracService().kendiAraclarim();
        assertEquals(2, araclar.size());
        Arac clio = aracBul(araclar, "39ABC123");

        RandevuService randevuService = new RandevuService();
        Randevu r = randevuService.randevuOlustur(clio.getId(), servisTuru("Yağ Değişimi").getId(),
                randevuGunu, "15:00", "test");
        yeniRandevuId = r.getId();
        assertEquals(RandevuDurumu.BEKLIYOR, r.getDurum());

        // Aynı araç için aynı gün ikinci aktif randevu -> çakışma
        assertThrows(IsKuraliException.class, () -> randevuService.randevuOlustur(clio.getId(),
                servisTuru("Klima Bakımı").getId(), randevuGunu, "16:00", "çakışma"));

        // Geçmiş tarih
        assertThrows(IsKuraliException.class, () -> randevuService.randevuOlustur(clio.getId(),
                servisTuru("Klima Bakımı").getId(), LocalDate.now().minusDays(1), "10:00", ""));
    }

    @Test
    @Order(3)
    void saatDilimiKapasitesiAsilamaz() {
        auth.girisYap("ali@ornek.com", "musteri123");
        AracService aracService = new AracService();
        RandevuService randevuService = new RandevuService();
        int yagId = servisTuru("Yağ Değişimi").getId();

        // Kapasite kadar farklı araçla aynı saate randevu al
        for (int i = 0; i < AppConfig.SAAT_DILIMI_KAPASITESI; i++) {
            Arac a = aracService.aracEkle(null, "59KP" + (100 + i), "Test", "Araç", 2020, 1000);
            randevuService.randevuOlustur(a.getId(), yagId, randevuGunu, "11:00", "");
        }
        Arac fazla = aracService.aracEkle(null, "59KP999", "Test", "Araç", 2020, 1000);
        IsKuraliException hata = assertThrows(IsKuraliException.class,
                () -> randevuService.randevuOlustur(fazla.getId(), yagId, randevuGunu, "11:00", ""));
        assertTrue(hata.getMessage().contains("dolu"));
    }

    @Test
    @Order(4)
    void musteriBaskasininKaydinaVeYonetimEkranlarinaErisemez() {
        auth.girisYap("ayse@ornek.com", "musteri123");
        int ayseninAraci = new AracService().kendiAraclarim().get(0).getId();

        auth.girisYap("ali@ornek.com", "musteri123");
        assertThrows(YetkisizErisimException.class, () -> new AracService().aracGetir(ayseninAraci));
        assertThrows(YetkisizErisimException.class, () -> new KullaniciService().musteriListele());
        assertThrows(YetkisizErisimException.class, () -> new IsEmriService().filtrele(null, null, null));
    }

    @Test
    @Order(5)
    void personelOnaylar_veBuilderIleIsEmriOlusturur() {
        Kullanici ahmet = auth.girisYap("ahmet@aracservis.com", "personel123");
        RandevuService randevuService = new RandevuService();
        IsEmriService isEmriService = new IsEmriService();

        // Onaylanmamış randevudan iş emri oluşturulamaz (Builder doğrulaması)
        assertThrows(IsKuraliException.class,
                () -> isEmriService.isEmriOlustur(yeniRandevuId, ahmet.getId(), "", null, false));

        randevuService.onayla(yeniRandevuId);
        IsEmri isEmri = isEmriService.isEmriOlustur(yeniRandevuId, ahmet.getId(), "test iş emri", null, true);
        yeniIsEmriId = isEmri.getId();

        // Director "kapsamlı bakım" tarifi: 1 randevu işlemi + 4 ücretsiz kontrol
        assertEquals(5, isEmri.getIslemler().size());
        assertEquals(1500, isEmri.getTahminiMaliyet(), 0.001);
        assertEquals("BEKLIYOR", isEmri.getDurumKodu());

        // Observer: randevu durumu güncellendi
        assertEquals(RandevuDurumu.IS_EMRI_ACILDI, randevuService.randevuGetir(yeniRandevuId).getDurum());
    }

    @Test
    @Order(6)
    void stateGecisleriKurallaraUyar_veObserverlarCalisir() {
        auth.girisYap("ahmet@aracservis.com", "personel123");
        IsEmriService service = new IsEmriService();

        // Bekliyor durumunda teslim/tamamlama yapılamaz
        assertThrows(IsKuraliException.class, () -> service.teslimEt(yeniIsEmriId));
        assertThrows(IsKuraliException.class, () -> service.bakimaBasla(yeniIsEmriId));

        service.islemeAl(yeniIsEmriId);
        assertEquals("ISLEME_ALINDI", service.isEmriGetir(yeniIsEmriId).getDurumKodu());

        service.bakimaBasla(yeniIsEmriId);
        assertEquals("DEVAM_EDIYOR", service.isEmriGetir(yeniIsEmriId).getDurumKodu());

        // Bakım başladıktan sonra iptal edilemez
        assertThrows(IsKuraliException.class, () -> service.iptalEt(yeniIsEmriId));

        // Kilometre geri alınamaz; hata olursa transaction geri alınır ve durum değişmez
        assertThrows(IsKuraliException.class,
                () -> service.tamamla(yeniIsEmriId, new SadikMusteriUcretStrategy(), 100));
        assertEquals("DEVAM_EDIYOR", service.isEmriGetir(yeniIsEmriId).getDurumKodu());

        // Ek işlem ekle ve Strategy ile tamamla
        service.islemEkle(yeniIsEmriId, null, "Hava filtresi", 500);
        service.tamamla(yeniIsEmriId, new SadikMusteriUcretStrategy(), 86000);
        IsEmri tamamlanan = service.isEmriGetir(yeniIsEmriId);
        assertEquals("TAMAMLANDI", tamamlanan.getDurumKodu());
        assertEquals((1500 + 500) * 0.9, tamamlanan.getToplamUcret(), 0.001);
        assertFalse(tamamlanan.duzenlenebilirMi());
        assertThrows(IsKuraliException.class, () -> service.islemEkle(yeniIsEmriId, null, "Geç işlem", 10));

        // Observer: servis geçmişi oluştu ve aracın kilometresi güncellendi
        List<ServisGecmisi> gecmis = new ServisGecmisiService().aracGecmisi(tamamlanan.getAracId());
        assertTrue(gecmis.stream().anyMatch(g -> g.getIsEmriId() == yeniIsEmriId && g.getKilometre() == 86000));

        service.teslimEt(yeniIsEmriId);
        assertEquals("TESLIM_EDILDI", service.isEmriGetir(yeniIsEmriId).getDurumKodu());
        assertEquals(RandevuDurumu.TAMAMLANDI, new RandevuService().randevuGetir(yeniRandevuId).getDurum());

        // Teslim edilmiş iş emri hiçbir duruma geçemez
        assertThrows(IsKuraliException.class, () -> service.iptalEt(yeniIsEmriId));
        assertThrows(IsKuraliException.class, () -> service.islemeAl(yeniIsEmriId));
    }

    @Test
    @Order(7)
    void musteriBildirimleriniVeIsEmriniGorur() {
        Kullanici ali = auth.girisYap("ali@ornek.com", "musteri123");
        assertTrue(new BildirimDao().kullaniciBildirimleri(ali.getId()).size() >= 5);
        IsEmri kendi = new IsEmriService().isEmriGetir(yeniIsEmriId);
        assertNotNull(kendi);
        assertEquals("Teslim Edildi", kendi.getDurumAdi());
    }

    @Test
    @Order(8)
    void yoneticiPersonelYonetir_amaIsEmriDegistiremez() {
        auth.girisYap("admin@aracservis.com", "admin123");
        KullaniciService ks = new KullaniciService();
        int once = ks.personelListele().size();
        Kullanici yeni = ks.personelOlustur("Can", "Usta", "can@aracservis.com", "05551112233", "Lastik", "gizli123");
        assertEquals(once + 1, ks.personelListele().size());

        ks.personelAktiflikDegistir(yeni.getId(), false);
        assertThrows(IsKuraliException.class, () -> auth.girisYap("can@aracservis.com", "gizli123"));

        auth.girisYap("admin@aracservis.com", "admin123");
        assertThrows(YetkisizErisimException.class, () -> new IsEmriService().islemeAl(yeniIsEmriId));
        // Yönetici iş emirlerini listeleyebilir
        assertFalse(new IsEmriService().filtrele(null, null, null).isEmpty());
    }
}
