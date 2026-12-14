package com.aracservis.config;

import com.aracservis.dao.AracDao;
import com.aracservis.dao.BildirimDao;
import com.aracservis.dao.IsEmriDao;
import com.aracservis.dao.KullaniciDao;
import com.aracservis.dao.RandevuDao;
import com.aracservis.dao.ServisGecmisiDao;
import com.aracservis.dao.ServisTuruDao;
import com.aracservis.exception.VeriErisimException;
import com.aracservis.factory.KullaniciFactory;
import com.aracservis.model.Arac;
import com.aracservis.model.Bildirim;
import com.aracservis.model.IsEmri;
import com.aracservis.model.IsEmriIslem;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Musteri;
import com.aracservis.model.Randevu;
import com.aracservis.model.RandevuDurumu;
import com.aracservis.model.ServisGecmisi;
import com.aracservis.model.ServisPersoneli;
import com.aracservis.model.ServisTuru;
import com.aracservis.state.BakimDevamEdiyorState;
import com.aracservis.state.TeslimEdildiState;
import com.aracservis.util.SifreUtil;
import com.aracservis.util.TarihUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 * Uygulama açılırken veritabanını hazırlar:
 *  1) src/main/resources/db/schema.sql dosyasındaki tabloları (yoksa) oluşturur.
 *  2) Veritabanı boşsa sunumda kullanılabilecek örnek (demo) verileri ekler.
 *
 * Veriler SQLite dosyasında (arac_servis.db) saklandığı için uygulama kapatılıp
 * açıldığında kayıtlar korunur. Sıfırlamak için uygulama kapalıyken bu dosya silinebilir.
 */
public final class VeritabaniBaslatici {

    private VeritabaniBaslatici() {
    }

    public static void baslat() {
        semayiOlustur();
        if (new KullaniciDao().rolSayisi(com.aracservis.model.Rol.YONETICI) == 0) {
            DatabaseConnection.getInstance().transactionIcindeCalistir(VeritabaniBaslatici::ornekVerileriEkle);
        }
    }

    private static void semayiOlustur() {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        try (Statement statement = connection.createStatement()) {
            for (String komut : sqlDosyasiniOku("/db/schema.sql").split(";")) {
                if (!komut.isBlank()) {
                    statement.execute(komut);
                }
            }
        } catch (SQLException e) {
            throw new VeriErisimException("Veritabanı tabloları oluşturulamadı: " + e.getMessage(), e);
        }
    }

    /** SQL dosyasını okur, "--" ile başlayan yorumları atar. */
    private static String sqlDosyasiniOku(String kaynak) {
        try (InputStream in = VeritabaniBaslatici.class.getResourceAsStream(kaynak)) {
            if (in == null) {
                throw new VeriErisimException(kaynak + " dosyası bulunamadı.", null);
            }
            StringBuilder sql = new StringBuilder();
            BufferedReader okuyucu = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                int yorum = satir.indexOf("--");
                sql.append(yorum >= 0 ? satir.substring(0, yorum) : satir).append('\n');
            }
            return sql.toString();
        } catch (IOException e) {
            throw new VeriErisimException(kaynak + " okunamadı: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------
    // Demo verileri
    // ------------------------------------------------------------------

    private static void ornekVerileriEkle() {
        KullaniciDao kullaniciDao = new KullaniciDao();
        KullaniciFactory factory = new KullaniciFactory();

        kullanici(kullaniciDao, factory, "YONETICI", "Sistem", "Yöneticisi", "admin@aracservis.com",
                "02882001010", "admin123", null, null);
        Kullanici ahmet = kullanici(kullaniciDao, factory, "PERSONEL", "Ahmet", "Yıldız", "ahmet@aracservis.com",
                "05301112233", "personel123", null, "Motor ve Periyodik Bakım");
        Kullanici mehmet = kullanici(kullaniciDao, factory, "PERSONEL", "Mehmet", "Demir", "mehmet@aracservis.com",
                "05304445566", "personel123", null, "Fren ve Elektrik Sistemleri");
        Kullanici ali = kullanici(kullaniciDao, factory, "MUSTERI", "Ali", "Kaya", "ali@ornek.com",
                "05321234567", "musteri123", "Karakaş Mah. No:12 Kırklareli", null);
        Kullanici ayse = kullanici(kullaniciDao, factory, "MUSTERI", "Ayşe", "Çelik", "ayse@ornek.com",
                "05437654321", "musteri123", "Cumhuriyet Mah. No:5 Lüleburgaz", null);

        ServisTuruDao servisTuruDao = new ServisTuruDao();
        ServisTuru periyodik = servisTuru(servisTuruDao, "Periyodik Bakım",
                "Üretici bakım planına göre genel bakım", 3500);
        ServisTuru yag = servisTuru(servisTuruDao, "Yağ Değişimi", "Motor yağı ve yağ filtresi değişimi", 1500);
        ServisTuru fren = servisTuru(servisTuruDao, "Fren Kontrolü", "Balata, disk ve fren hidroliği kontrolü", 1200);
        ServisTuru ariza = servisTuru(servisTuruDao, "Arıza Tespiti", "Bilgisayarlı arıza tespiti", 800);
        servisTuru(servisTuruDao, "Lastik Değişimi", "Lastik değişimi, rot ve balans", 600);
        ServisTuru klima = servisTuru(servisTuruDao, "Klima Bakımı", "Klima gazı dolumu ve polen filtresi", 900);

        AracDao aracDao = new AracDao();
        Arac clio = arac(aracDao, ali.getId(), "39ABC123", "Renault", "Clio", 2018, 85400);
        Arac corolla = arac(aracDao, ali.getId(), "34KL4567", "Toyota", "Corolla", 2021, 42000);
        Arac egea = arac(aracDao, ayse.getId(), "22DE789", "Fiat", "Egea", 2020, 61000);

        RandevuDao randevuDao = new RandevuDao();
        LocalDate bugun = LocalDate.now();
        // 1) Geçmişte tamamlanıp teslim edilmiş bir servis
        Randevu r1 = randevu(randevuDao, clio, periyodik, isGunu(bugun.minusDays(30)), "10:00",
                "Periyodik bakım zamanı geldi.", RandevuDurumu.TAMAMLANDI);
        // 2) Şu anda serviste, bakımı devam eden araç
        Randevu r2 = randevu(randevuDao, egea, fren, isGunu(bugun.minusDays(1)), "11:00",
                "Frenlerden ses geliyor.", RandevuDurumu.IS_EMRI_ACILDI);
        // 3) Onaylanmış, iş emri açılmayı bekleyen randevu
        randevu(randevuDao, corolla, yag, isGunu(bugun.plusDays(2)), "09:00",
                "Yağ değişim zamanı.", RandevuDurumu.ONAYLANDI);
        // 4-5) Onay bekleyen randevular
        randevu(randevuDao, clio, ariza, isGunu(bugun.plusDays(3)), "10:00",
                "Motor arıza lambası yanıyor.", RandevuDurumu.BEKLIYOR);
        randevu(randevuDao, egea, klima, isGunu(bugun.plusDays(5)), "14:00",
                "Klima soğutmuyor.", RandevuDurumu.BEKLIYOR);

        IsEmriDao isEmriDao = new IsEmriDao();
        IsEmri e1 = new IsEmri();
        e1.setRandevuId(r1.getId());
        e1.setPersonelId(ahmet.getId());
        e1.setAciklama("Periyodik bakım yapıldı, filtreler değiştirildi.");
        e1.islemEkle(new IsEmriIslem(periyodik.getId(), periyodik.getAd(), periyodik.getFiyat()));
        e1.islemEkle(new IsEmriIslem(null, "Silecek lastiği değişimi", 250));
        e1.setTahminiMaliyet(3750);
        e1.setOlusturmaTarihi(r1.getTarih() + " 10:15");
        e1.setState(new TeslimEdildiState(e1));
        e1.setToplamUcret(3750.0);
        e1.setUcretTipi("Standart Ücret");
        e1.setTamamlanmaTarihi(r1.getTarih() + " 15:30");
        e1.setTeslimTarihi(r1.getTarih() + " 17:00");
        isEmriDao.ekle(e1);
        isEmriDao.durumKaydet(e1);

        ServisGecmisi g1 = new ServisGecmisi();
        g1.setAracId(clio.getId());
        g1.setIsEmriId(e1.getId());
        g1.setTarih(e1.getTamamlanmaTarihi());
        g1.setYapilanIslemler("Periyodik Bakım, Silecek lastiği değişimi");
        g1.setKilometre(84900);
        g1.setUcret(3750);
        new ServisGecmisiDao().ekle(g1);

        IsEmri e2 = new IsEmri();
        e2.setRandevuId(r2.getId());
        e2.setPersonelId(mehmet.getId());
        e2.setAciklama("Ön balatalar aşınmış, değişim yapılacak.");
        e2.islemEkle(new IsEmriIslem(fren.getId(), fren.getAd(), fren.getFiyat()));
        e2.islemEkle(new IsEmriIslem(null, "Ön balata değişimi", 1800));
        e2.setTahminiMaliyet(3000);
        e2.setOlusturmaTarihi(r2.getTarih() + " 11:20");
        e2.setState(new BakimDevamEdiyorState(e2));
        isEmriDao.ekle(e2);

        BildirimDao bildirimDao = new BildirimDao();
        Bildirim b1 = new Bildirim(ali.getId(), "39ABC123 plakalı aracınıza ait #" + e1.getId()
                + " numaralı iş emrinin durumu 'Teslim Edildi' olarak güncellendi.", e1.getTeslimTarihi());
        b1.setOkundu(true);
        bildirimDao.ekle(b1);
        bildirimDao.ekle(new Bildirim(ayse.getId(), "22DE789 plakalı aracınıza ait #" + e2.getId()
                + " numaralı iş emrinin durumu 'Bakım/Onarım Devam Ediyor' olarak güncellendi.", TarihUtil.simdi()));
    }

    private static Kullanici kullanici(KullaniciDao dao, KullaniciFactory factory, String rol, String ad,
                                       String soyad, String email, String telefon, String sifre, String adres,
                                       String uzmanlik) {
        Kullanici k = factory.createKullanici(rol);
        k.setAd(ad);
        k.setSoyad(soyad);
        k.setEmail(email);
        k.setTelefon(telefon);
        k.setSifreHash(SifreUtil.hashle(sifre));
        k.setAktif(true);
        k.setKayitTarihi(TarihUtil.simdi());
        if (k instanceof Musteri) {
            ((Musteri) k).setAdres(adres);
        } else if (k instanceof ServisPersoneli) {
            ((ServisPersoneli) k).setUzmanlik(uzmanlik);
        }
        dao.ekle(k);
        return k;
    }

    private static ServisTuru servisTuru(ServisTuruDao dao, String ad, String aciklama, double fiyat) {
        ServisTuru st = new ServisTuru();
        st.setAd(ad);
        st.setAciklama(aciklama);
        st.setFiyat(fiyat);
        st.setAktif(true);
        dao.ekle(st);
        return st;
    }

    private static Arac arac(AracDao dao, int musteriId, String plaka, String marka, String model, int yil, int km) {
        Arac a = new Arac();
        a.setMusteriId(musteriId);
        a.setPlaka(plaka);
        a.setMarka(marka);
        a.setModel(model);
        a.setModelYili(yil);
        a.setKilometre(km);
        dao.ekle(a);
        a.setMusteriAdSoyad("");
        return a;
    }

    private static Randevu randevu(RandevuDao dao, Arac arac, ServisTuru st, LocalDate tarih, String saat,
                                   String aciklama, RandevuDurumu durum) {
        Randevu r = new Randevu();
        r.setAracId(arac.getId());
        r.setServisTuruId(st.getId());
        r.setTarih(TarihUtil.dbTarih(tarih));
        r.setSaat(saat);
        r.setAciklama(aciklama);
        r.setDurum(durum);
        r.setOlusturmaTarihi(TarihUtil.simdi());
        dao.ekle(r);
        return r;
    }

    /** Tarih servisin kapalı olduğu güne denk gelirse bir sonraki güne kaydırır. */
    private static LocalDate isGunu(LocalDate tarih) {
        return tarih.getDayOfWeek() == AppConfig.KAPALI_GUN ? tarih.plusDays(1) : tarih;
    }
}
