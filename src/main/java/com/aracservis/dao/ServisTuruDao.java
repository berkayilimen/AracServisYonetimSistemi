package com.aracservis.dao;

import com.aracservis.model.ServisTuru;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** servis_turu tablosu için veri erişimi. */
public class ServisTuruDao extends BaseDao<ServisTuru> {

    @Override
    protected ServisTuru satirdanNesneOlustur(ResultSet rs) throws SQLException {
        ServisTuru st = new ServisTuru();
        st.setId(rs.getInt("id"));
        st.setAd(rs.getString("ad"));
        st.setAciklama(rs.getString("aciklama"));
        st.setFiyat(rs.getDouble("fiyat"));
        st.setAktif(rs.getInt("aktif") == 1);
        return st;
    }

    public ServisTuru idIleBul(int id) {
        return tekSorgula("SELECT * FROM servis_turu WHERE id = ?", id);
    }

    public List<ServisTuru> tumunuListele() {
        return listeSorgula("SELECT * FROM servis_turu ORDER BY ad");
    }

    public List<ServisTuru> aktifleriListele() {
        return listeSorgula("SELECT * FROM servis_turu WHERE aktif = 1 ORDER BY ad");
    }

    public boolean adKullaniliyorMu(String ad, int haricId) {
        return sayiSorgula("SELECT COUNT(*) FROM servis_turu WHERE LOWER(ad) = LOWER(?) AND id <> ?",
                ad, haricId) > 0;
    }

    public int ekle(ServisTuru st) {
        int id = ekleVeIdDondur("INSERT INTO servis_turu (ad, aciklama, fiyat, aktif) VALUES (?, ?, ?, ?)",
                st.getAd(), st.getAciklama(), st.getFiyat(), st.isAktif());
        st.setId(id);
        return id;
    }

    public void guncelle(ServisTuru st) {
        calistir("UPDATE servis_turu SET ad = ?, aciklama = ?, fiyat = ?, aktif = ? WHERE id = ?",
                st.getAd(), st.getAciklama(), st.getFiyat(), st.isAktif(), st.getId());
    }

    public void sil(int id) {
        calistir("DELETE FROM servis_turu WHERE id = ?", id);
    }

    /** Servis türünün randevularda veya iş emri kalemlerinde kullanılma sayısı. */
    public int kullanimSayisi(int id) {
        return (int) sayiSorgula("SELECT (SELECT COUNT(*) FROM randevu WHERE servis_turu_id = ?) "
                + "+ (SELECT COUNT(*) FROM is_emri_islem WHERE servis_turu_id = ?)", id, id);
    }
}
