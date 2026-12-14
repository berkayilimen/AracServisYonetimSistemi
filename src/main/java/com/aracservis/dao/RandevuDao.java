package com.aracservis.dao;

import com.aracservis.model.Randevu;
import com.aracservis.model.RandevuDurumu;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** randevu tablosu için veri erişimi. */
public class RandevuDao extends BaseDao<Randevu> {

    private static final String AKTIF_DURUMLAR = "('BEKLIYOR', 'ONAYLANDI', 'IS_EMRI_ACILDI')";

    private static final String SECIM =
            "SELECT r.*, a.plaka, a.marka || ' ' || a.model AS arac_bilgisi, a.musteri_id, "
                    + "k.ad || ' ' || k.soyad AS musteri_ad_soyad, k.telefon AS musteri_telefon, "
                    + "s.ad AS servis_turu_adi "
                    + "FROM randevu r "
                    + "JOIN arac a ON a.id = r.arac_id "
                    + "JOIN kullanici k ON k.id = a.musteri_id "
                    + "JOIN servis_turu s ON s.id = r.servis_turu_id ";

    @Override
    protected Randevu satirdanNesneOlustur(ResultSet rs) throws SQLException {
        Randevu r = new Randevu();
        r.setId(rs.getInt("id"));
        r.setAracId(rs.getInt("arac_id"));
        r.setServisTuruId(rs.getInt("servis_turu_id"));
        r.setTarih(rs.getString("tarih"));
        r.setSaat(rs.getString("saat"));
        r.setAciklama(rs.getString("aciklama"));
        r.setDurum(RandevuDurumu.valueOf(rs.getString("durum")));
        r.setOlusturmaTarihi(rs.getString("olusturma_tarihi"));
        r.setPlaka(rs.getString("plaka"));
        r.setAracBilgisi(rs.getString("arac_bilgisi"));
        r.setMusteriId(rs.getInt("musteri_id"));
        r.setMusteriAdSoyad(rs.getString("musteri_ad_soyad"));
        r.setMusteriTelefon(rs.getString("musteri_telefon"));
        r.setServisTuruAdi(rs.getString("servis_turu_adi"));
        return r;
    }

    public Randevu idIleBul(int id) {
        return tekSorgula(SECIM + "WHERE r.id = ?", id);
    }

    public List<Randevu> musteriRandevulari(int musteriId) {
        return listeSorgula(SECIM + "WHERE a.musteri_id = ? ORDER BY r.tarih DESC, r.saat DESC", musteriId);
    }

    /** Personel/yönetici ekranındaki filtreleme. Boş (null) bırakılan kriterler dikkate alınmaz. */
    public List<Randevu> filtrele(String tarih, String musteriAdi, String plaka, Integer servisTuruId,
                                  RandevuDurumu durum) {
        StringBuilder sql = new StringBuilder(SECIM + "WHERE 1 = 1 ");
        List<Object> parametreler = new ArrayList<>();
        if (tarih != null) {
            sql.append("AND r.tarih = ? ");
            parametreler.add(tarih);
        }
        if (musteriAdi != null && !musteriAdi.isBlank()) {
            sql.append("AND (k.ad || ' ' || k.soyad) LIKE ? ");
            parametreler.add("%" + musteriAdi.trim() + "%");
        }
        if (plaka != null && !plaka.isBlank()) {
            sql.append("AND a.plaka LIKE ? ");
            parametreler.add("%" + plaka.replaceAll("\\s", "").toUpperCase(Locale.ROOT) + "%");
        }
        if (servisTuruId != null) {
            sql.append("AND r.servis_turu_id = ? ");
            parametreler.add(servisTuruId);
        }
        if (durum != null) {
            sql.append("AND r.durum = ? ");
            parametreler.add(durum.name());
        }
        sql.append("ORDER BY r.tarih DESC, r.saat DESC");
        return listeSorgula(sql.toString(), parametreler.toArray());
    }

    public int ekle(Randevu r) {
        int id = ekleVeIdDondur("INSERT INTO randevu (arac_id, servis_turu_id, tarih, saat, aciklama, durum, "
                        + "olusturma_tarihi) VALUES (?, ?, ?, ?, ?, ?, ?)",
                r.getAracId(), r.getServisTuruId(), r.getTarih(), r.getSaat(), r.getAciklama(), r.getDurum().name(),
                r.getOlusturmaTarihi());
        r.setId(id);
        return id;
    }

    public void guncelle(Randevu r) {
        calistir("UPDATE randevu SET servis_turu_id = ?, tarih = ?, saat = ?, aciklama = ? WHERE id = ?",
                r.getServisTuruId(), r.getTarih(), r.getSaat(), r.getAciklama(), r.getId());
    }

    public void durumGuncelle(int randevuId, RandevuDurumu durum) {
        calistir("UPDATE randevu SET durum = ? WHERE id = ?", durum.name(), randevuId);
    }

    /** Aynı aracın aynı gün başka bir aktif randevusu var mı? (çakışma kontrolü) */
    public int aracinGunlukAktifRandevuSayisi(int aracId, String tarih, int haricRandevuId) {
        return (int) sayiSorgula("SELECT COUNT(*) FROM randevu WHERE arac_id = ? AND tarih = ? AND id <> ? "
                + "AND durum IN " + AKTIF_DURUMLAR, aracId, tarih, haricRandevuId);
    }

    /** Belirli bir tarih/saat dilimindeki aktif randevu sayısı (kapasite kontrolü). */
    public int saatDilimiDolulugu(String tarih, String saat, int haricRandevuId) {
        return (int) sayiSorgula("SELECT COUNT(*) FROM randevu WHERE tarih = ? AND saat = ? AND id <> ? "
                + "AND durum IN " + AKTIF_DURUMLAR, tarih, saat, haricRandevuId);
    }

    public int aracinToplamRandevuSayisi(int aracId) {
        return (int) sayiSorgula("SELECT COUNT(*) FROM randevu WHERE arac_id = ?", aracId);
    }

    public int tariheGoreSayi(String tarih) {
        return (int) sayiSorgula("SELECT COUNT(*) FROM randevu WHERE tarih = ? AND durum <> 'IPTAL_EDILDI'", tarih);
    }

    public int durumaGoreSayi(RandevuDurumu durum) {
        return (int) sayiSorgula("SELECT COUNT(*) FROM randevu WHERE durum = ?", durum.name());
    }
}
