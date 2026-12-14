package com.aracservis.dao;

import com.aracservis.factory.KullaniciFactory;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Musteri;
import com.aracservis.model.Rol;
import com.aracservis.model.ServisPersoneli;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

/** kullanici tablosu için veri erişimi. */
public class KullaniciDao extends BaseDao<Kullanici> {

    private final KullaniciFactory kullaniciFactory = new KullaniciFactory();

    @Override
    protected Kullanici satirdanNesneOlustur(ResultSet rs) throws SQLException {
        // FACTORY: rol sütununa göre doğru alt sınıf (Musteri / ServisPersoneli / Yonetici) oluşturulur.
        Kullanici kullanici = kullaniciFactory.createKullanici(rs.getString("rol"));
        kullanici.setId(rs.getInt("id"));
        kullanici.setAd(rs.getString("ad"));
        kullanici.setSoyad(rs.getString("soyad"));
        kullanici.setEmail(rs.getString("email"));
        kullanici.setTelefon(rs.getString("telefon"));
        kullanici.setSifreHash(rs.getString("sifre_hash"));
        kullanici.setAktif(rs.getInt("aktif") == 1);
        kullanici.setKayitTarihi(rs.getString("kayit_tarihi"));
        if (kullanici instanceof Musteri) {
            ((Musteri) kullanici).setAdres(rs.getString("adres"));
        } else if (kullanici instanceof ServisPersoneli) {
            ((ServisPersoneli) kullanici).setUzmanlik(rs.getString("uzmanlik"));
        }
        return kullanici;
    }

    public Kullanici idIleBul(int id) {
        return tekSorgula("SELECT * FROM kullanici WHERE id = ?", id);
    }

    public Kullanici emailIleBul(String email) {
        return tekSorgula("SELECT * FROM kullanici WHERE email = ?", email);
    }

    public boolean emailKullaniliyorMu(String email, int haricKullaniciId) {
        return sayiSorgula("SELECT COUNT(*) FROM kullanici WHERE email = ? AND id <> ?",
                email, haricKullaniciId) > 0;
    }

    public int ekle(Kullanici k) {
        int id = ekleVeIdDondur(
                "INSERT INTO kullanici (ad, soyad, email, telefon, sifre_hash, rol, adres, uzmanlik, aktif, "
                        + "kayit_tarihi) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                k.getAd(), k.getSoyad(), k.getEmail(), k.getTelefon(), k.getSifreHash(), k.getRol().name(),
                adres(k), uzmanlik(k), k.isAktif(), k.getKayitTarihi());
        k.setId(id);
        return id;
    }

    /** Şifre dışındaki bilgileri günceller. */
    public void guncelle(Kullanici k) {
        calistir("UPDATE kullanici SET ad = ?, soyad = ?, email = ?, telefon = ?, adres = ?, uzmanlik = ?, "
                        + "aktif = ? WHERE id = ?",
                k.getAd(), k.getSoyad(), k.getEmail(), k.getTelefon(), adres(k), uzmanlik(k), k.isAktif(), k.getId());
    }

    public void sifreGuncelle(int kullaniciId, String sifreHash) {
        calistir("UPDATE kullanici SET sifre_hash = ? WHERE id = ?", sifreHash, kullaniciId);
    }

    public void aktiflikGuncelle(int kullaniciId, boolean aktif) {
        calistir("UPDATE kullanici SET aktif = ? WHERE id = ?", aktif, kullaniciId);
    }

    public void sil(int kullaniciId) {
        calistir("DELETE FROM kullanici WHERE id = ?", kullaniciId);
    }

    public List<Kullanici> rolIleListele(Rol rol) {
        return listeSorgula("SELECT * FROM kullanici WHERE rol = ? ORDER BY ad, soyad", rol.name());
    }

    public List<Kullanici> aktifPersonelListele() {
        return listeSorgula("SELECT * FROM kullanici WHERE rol = 'PERSONEL' AND aktif = 1 ORDER BY ad, soyad");
    }

    /** Müşterileri ad, soyad, telefon, e-posta veya araç plakasına göre arar. */
    public List<Kullanici> musteriAra(String aranan) {
        String kalip = "%" + aranan.trim() + "%";
        String plakaKalibi = "%" + aranan.replaceAll("\\s", "").toUpperCase(Locale.ROOT) + "%";
        return listeSorgula(
                "SELECT * FROM kullanici k WHERE k.rol = 'MUSTERI' AND ("
                        + " (k.ad || ' ' || k.soyad) LIKE ? OR k.soyad LIKE ? OR k.telefon LIKE ? OR k.email LIKE ? "
                        + " OR EXISTS (SELECT 1 FROM arac a WHERE a.musteri_id = k.id AND a.plaka LIKE ?)) "
                        + "ORDER BY k.ad, k.soyad",
                kalip, kalip, kalip, kalip, plakaKalibi);
    }

    public int rolSayisi(Rol rol) {
        return (int) sayiSorgula("SELECT COUNT(*) FROM kullanici WHERE rol = ?", rol.name());
    }

    private static String adres(Kullanici k) {
        return (k instanceof Musteri) ? ((Musteri) k).getAdres() : null;
    }

    private static String uzmanlik(Kullanici k) {
        return (k instanceof ServisPersoneli) ? ((ServisPersoneli) k).getUzmanlik() : null;
    }
}
