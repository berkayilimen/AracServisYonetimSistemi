package com.aracservis.dao;

import com.aracservis.model.ServisGecmisi;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

/** servis_gecmisi tablosu için veri erişimi. */
public class ServisGecmisiDao extends BaseDao<ServisGecmisi> {

    private static final String SECIM =
            "SELECT g.*, a.plaka, k.ad || ' ' || k.soyad AS musteri_ad_soyad "
                    + "FROM servis_gecmisi g "
                    + "JOIN arac a ON a.id = g.arac_id "
                    + "JOIN kullanici k ON k.id = a.musteri_id ";

    @Override
    protected ServisGecmisi satirdanNesneOlustur(ResultSet rs) throws SQLException {
        ServisGecmisi g = new ServisGecmisi();
        g.setId(rs.getInt("id"));
        g.setAracId(rs.getInt("arac_id"));
        g.setIsEmriId(rs.getInt("is_emri_id"));
        g.setTarih(rs.getString("tarih"));
        g.setYapilanIslemler(rs.getString("yapilan_islemler"));
        g.setKilometre(rs.getInt("kilometre"));
        g.setUcret(rs.getDouble("ucret"));
        g.setPlaka(rs.getString("plaka"));
        g.setMusteriAdSoyad(rs.getString("musteri_ad_soyad"));
        return g;
    }

    public List<ServisGecmisi> aracGecmisi(int aracId) {
        return listeSorgula(SECIM + "WHERE g.arac_id = ? ORDER BY g.tarih DESC", aracId);
    }

    public List<ServisGecmisi> musteriGecmisi(int musteriId) {
        return listeSorgula(SECIM + "WHERE a.musteri_id = ? ORDER BY g.tarih DESC", musteriId);
    }

    public List<ServisGecmisi> tumunuListele() {
        return listeSorgula(SECIM + "ORDER BY g.tarih DESC");
    }

    public List<ServisGecmisi> ara(String aranan) {
        String plakaKalibi = "%" + aranan.replaceAll("\\s", "").toUpperCase(Locale.ROOT) + "%";
        String adKalibi = "%" + aranan.trim() + "%";
        return listeSorgula(SECIM + "WHERE a.plaka LIKE ? OR (k.ad || ' ' || k.soyad) LIKE ? ORDER BY g.tarih DESC",
                plakaKalibi, adKalibi);
    }

    public int ekle(ServisGecmisi g) {
        int id = ekleVeIdDondur("INSERT INTO servis_gecmisi (arac_id, is_emri_id, tarih, yapilan_islemler, "
                        + "kilometre, ucret) VALUES (?, ?, ?, ?, ?, ?)",
                g.getAracId(), g.getIsEmriId(), g.getTarih(), g.getYapilanIslemler(), g.getKilometre(), g.getUcret());
        g.setId(id);
        return id;
    }
}
