package com.aracservis.dao;

import com.aracservis.model.Bildirim;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** bildirim tablosu için veri erişimi. */
public class BildirimDao extends BaseDao<Bildirim> {

    @Override
    protected Bildirim satirdanNesneOlustur(ResultSet rs) throws SQLException {
        Bildirim b = new Bildirim();
        b.setId(rs.getInt("id"));
        b.setKullaniciId(rs.getInt("kullanici_id"));
        b.setMesaj(rs.getString("mesaj"));
        b.setTarih(rs.getString("tarih"));
        b.setOkundu(rs.getInt("okundu") == 1);
        return b;
    }

    public List<Bildirim> kullaniciBildirimleri(int kullaniciId) {
        return listeSorgula("SELECT * FROM bildirim WHERE kullanici_id = ? ORDER BY id DESC", kullaniciId);
    }

    public int ekle(Bildirim b) {
        int id = ekleVeIdDondur("INSERT INTO bildirim (kullanici_id, mesaj, tarih, okundu) VALUES (?, ?, ?, ?)",
                b.getKullaniciId(), b.getMesaj(), b.getTarih(), b.isOkundu());
        b.setId(id);
        return id;
    }

    public void tumunuOkunduYap(int kullaniciId) {
        calistir("UPDATE bildirim SET okundu = 1 WHERE kullanici_id = ?", kullaniciId);
    }

    public int okunmamisSayisi(int kullaniciId) {
        return (int) sayiSorgula("SELECT COUNT(*) FROM bildirim WHERE kullanici_id = ? AND okundu = 0",
                kullaniciId);
    }
}
