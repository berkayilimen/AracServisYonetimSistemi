package com.aracservis.dao;

import com.aracservis.model.Arac;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

/** arac tablosu için veri erişimi. */
public class AracDao extends BaseDao<Arac> {

    private static final String SECIM =
            "SELECT a.*, k.ad || ' ' || k.soyad AS musteri_ad_soyad "
                    + "FROM arac a JOIN kullanici k ON k.id = a.musteri_id ";

    @Override
    protected Arac satirdanNesneOlustur(ResultSet rs) throws SQLException {
        Arac arac = new Arac();
        arac.setId(rs.getInt("id"));
        arac.setMusteriId(rs.getInt("musteri_id"));
        arac.setPlaka(rs.getString("plaka"));
        arac.setMarka(rs.getString("marka"));
        arac.setModel(rs.getString("model"));
        arac.setModelYili(rs.getInt("model_yili"));
        arac.setKilometre(rs.getInt("kilometre"));
        arac.setMusteriAdSoyad(rs.getString("musteri_ad_soyad"));
        return arac;
    }

    public Arac idIleBul(int id) {
        return tekSorgula(SECIM + "WHERE a.id = ?", id);
    }

    public List<Arac> musteriAraclari(int musteriId) {
        return listeSorgula(SECIM + "WHERE a.musteri_id = ? ORDER BY a.plaka", musteriId);
    }

    public List<Arac> tumunuListele() {
        return listeSorgula(SECIM + "ORDER BY a.plaka");
    }

    /** Plaka, müşteri adı, marka veya modele göre arama. */
    public List<Arac> ara(String aranan) {
        String plakaKalibi = "%" + aranan.replaceAll("\\s", "").toUpperCase(Locale.ROOT) + "%";
        String kalip = "%" + aranan.trim() + "%";
        return listeSorgula(SECIM + "WHERE a.plaka LIKE ? OR (k.ad || ' ' || k.soyad) LIKE ? "
                + "OR a.marka LIKE ? OR a.model LIKE ? ORDER BY a.plaka", plakaKalibi, kalip, kalip, kalip);
    }

    public boolean plakaKullaniliyorMu(String plaka, int haricAracId) {
        return sayiSorgula("SELECT COUNT(*) FROM arac WHERE plaka = ? AND id <> ?", plaka, haricAracId) > 0;
    }

    public int ekle(Arac a) {
        int id = ekleVeIdDondur("INSERT INTO arac (musteri_id, plaka, marka, model, model_yili, kilometre) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                a.getMusteriId(), a.getPlaka(), a.getMarka(), a.getModel(), a.getModelYili(), a.getKilometre());
        a.setId(id);
        return id;
    }

    public void guncelle(Arac a) {
        calistir("UPDATE arac SET musteri_id = ?, plaka = ?, marka = ?, model = ?, model_yili = ?, kilometre = ? "
                        + "WHERE id = ?",
                a.getMusteriId(), a.getPlaka(), a.getMarka(), a.getModel(), a.getModelYili(), a.getKilometre(),
                a.getId());
    }

    public void kilometreGuncelle(int aracId, int kilometre) {
        calistir("UPDATE arac SET kilometre = ? WHERE id = ?", kilometre, aracId);
    }

    public void sil(int aracId) {
        calistir("DELETE FROM arac WHERE id = ?", aracId);
    }

    public int musteriAracSayisi(int musteriId) {
        return (int) sayiSorgula("SELECT COUNT(*) FROM arac WHERE musteri_id = ?", musteriId);
    }

    public int toplamSayi() {
        return (int) sayiSorgula("SELECT COUNT(*) FROM arac");
    }
}
