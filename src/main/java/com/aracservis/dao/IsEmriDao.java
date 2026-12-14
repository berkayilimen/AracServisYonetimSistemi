package com.aracservis.dao;

import com.aracservis.exception.VeriErisimException;
import com.aracservis.factory.IsEmriStateFactory;
import com.aracservis.model.IsEmri;
import com.aracservis.model.IsEmriIslem;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** is_emri ve is_emri_islem tabloları için veri erişimi. */
public class IsEmriDao extends BaseDao<IsEmri> {

    private static final String SECIM =
            "SELECT e.*, r.arac_id, r.tarih AS randevu_tarihi, a.plaka, "
                    + "a.marka || ' ' || a.model AS arac_bilgisi, a.kilometre AS arac_kilometre, a.musteri_id, "
                    + "m.ad || ' ' || m.soyad AS musteri_ad_soyad, p.ad || ' ' || p.soyad AS personel_ad_soyad, "
                    + "s.ad AS servis_turu_adi "
                    + "FROM is_emri e "
                    + "JOIN randevu r ON r.id = e.randevu_id "
                    + "JOIN arac a ON a.id = r.arac_id "
                    + "JOIN kullanici m ON m.id = a.musteri_id "
                    + "JOIN kullanici p ON p.id = e.personel_id "
                    + "JOIN servis_turu s ON s.id = r.servis_turu_id ";

    private final IsEmriStateFactory stateFactory = new IsEmriStateFactory();
    private final IslemDao islemDao = new IslemDao();

    @Override
    protected IsEmri satirdanNesneOlustur(ResultSet rs) throws SQLException {
        IsEmri e = new IsEmri();
        e.setId(rs.getInt("id"));
        e.setRandevuId(rs.getInt("randevu_id"));
        e.setPersonelId(rs.getInt("personel_id"));
        e.setAciklama(rs.getString("aciklama"));
        e.setTahminiMaliyet(rs.getDouble("tahmini_maliyet"));
        e.setToplamUcret(nullableDouble(rs, "toplam_ucret"));
        e.setUcretTipi(rs.getString("ucret_tipi"));
        e.setOlusturmaTarihi(rs.getString("olusturma_tarihi"));
        e.setTamamlanmaTarihi(rs.getString("tamamlanma_tarihi"));
        e.setTeslimTarihi(rs.getString("teslim_tarihi"));
        // FACTORY + STATE: veritabanındaki durum kodundan ilgili durum nesnesi oluşturulur.
        e.setState(stateFactory.createState(rs.getString("durum"), e));
        e.setAracId(rs.getInt("arac_id"));
        e.setPlaka(rs.getString("plaka"));
        e.setAracBilgisi(rs.getString("arac_bilgisi"));
        e.setAracKilometre(rs.getInt("arac_kilometre"));
        e.setMusteriId(rs.getInt("musteri_id"));
        e.setMusteriAdSoyad(rs.getString("musteri_ad_soyad"));
        e.setPersonelAdSoyad(rs.getString("personel_ad_soyad"));
        e.setServisTuruAdi(rs.getString("servis_turu_adi"));
        e.setRandevuTarihi(rs.getString("randevu_tarihi"));
        return e;
    }

    /** İş emrini işlem kalemleriyle birlikte getirir. */
    public IsEmri idIleBul(int id) {
        IsEmri isEmri = tekSorgula(SECIM + "WHERE e.id = ?", id);
        if (isEmri != null) {
            isEmri.getIslemler().addAll(islemDao.isEmriIslemleri(id));
        }
        return isEmri;
    }

    public List<IsEmri> filtrele(String durumKodu, String plaka, String musteriAdi) {
        StringBuilder sql = new StringBuilder(SECIM + "WHERE 1 = 1 ");
        List<Object> parametreler = new ArrayList<>();
        if (durumKodu != null) {
            sql.append("AND e.durum = ? ");
            parametreler.add(durumKodu);
        }
        if (plaka != null && !plaka.isBlank()) {
            sql.append("AND a.plaka LIKE ? ");
            parametreler.add("%" + plaka.replaceAll("\\s", "").toUpperCase(Locale.ROOT) + "%");
        }
        if (musteriAdi != null && !musteriAdi.isBlank()) {
            sql.append("AND (m.ad || ' ' || m.soyad) LIKE ? ");
            parametreler.add("%" + musteriAdi.trim() + "%");
        }
        sql.append("ORDER BY e.id DESC");
        return listeSorgula(sql.toString(), parametreler.toArray());
    }

    public List<IsEmri> musteriIsEmirleri(int musteriId) {
        return listeSorgula(SECIM + "WHERE a.musteri_id = ? ORDER BY e.id DESC", musteriId);
    }

    /** İş emrini ve işlem kalemlerini kaydeder (çağıran taraf transaction içinde çalıştırır). */
    public int ekle(IsEmri e) {
        int id = ekleVeIdDondur("INSERT INTO is_emri (randevu_id, personel_id, aciklama, tahmini_maliyet, durum, "
                        + "olusturma_tarihi) VALUES (?, ?, ?, ?, ?, ?)",
                e.getRandevuId(), e.getPersonelId(), e.getAciklama(), e.getTahminiMaliyet(), e.getDurumKodu(),
                e.getOlusturmaTarihi());
        e.setId(id);
        for (IsEmriIslem islem : e.getIslemler()) {
            islemEkle(id, islem);
        }
        return id;
    }

    /** Durum geçişinden sonra durumu ve geçişle değişen alanları kaydeder. */
    public void durumKaydet(IsEmri e) {
        calistir("UPDATE is_emri SET durum = ?, toplam_ucret = ?, ucret_tipi = ?, tamamlanma_tarihi = ?, "
                        + "teslim_tarihi = ? WHERE id = ?",
                e.getDurumKodu(), e.getToplamUcret(), e.getUcretTipi(), e.getTamamlanmaTarihi(), e.getTeslimTarihi(),
                e.getId());
    }

    public void bilgileriGuncelle(int isEmriId, int personelId, String aciklama, double tahminiMaliyet) {
        calistir("UPDATE is_emri SET personel_id = ?, aciklama = ?, tahmini_maliyet = ? WHERE id = ?",
                personelId, aciklama, tahminiMaliyet, isEmriId);
    }

    public int islemEkle(int isEmriId, IsEmriIslem islem) {
        int id = ekleVeIdDondur("INSERT INTO is_emri_islem (is_emri_id, servis_turu_id, islem_adi, ucret) "
                + "VALUES (?, ?, ?, ?)", isEmriId, islem.getServisTuruId(), islem.getIslemAdi(), islem.getUcret());
        islem.setId(id);
        islem.setIsEmriId(isEmriId);
        return id;
    }

    public void islemSil(int islemId) {
        calistir("DELETE FROM is_emri_islem WHERE id = ?", islemId);
    }

    public int personelIsEmriSayisi(int personelId) {
        return (int) sayiSorgula("SELECT COUNT(*) FROM is_emri WHERE personel_id = ?", personelId);
    }

    /** Durum koduna göre iş emri sayıları (yönetici özet ekranı için). */
    public Map<String, Integer> durumaGoreSayilar() {
        Map<String, Integer> sonuc = new LinkedHashMap<>();
        try (PreparedStatement ps = getConnection().prepareStatement(
                "SELECT durum, COUNT(*) AS adet FROM is_emri GROUP BY durum");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sonuc.put(rs.getString("durum"), rs.getInt("adet"));
            }
        } catch (SQLException ex) {
            throw new VeriErisimException("Özet bilgiler okunamadı: " + ex.getMessage(), ex);
        }
        return sonuc;
    }

    /** Personel bazında tamamlanan iş emri sayıları (yönetici özet ekranı için). */
    public Map<String, Integer> personelBazindaTamamlananlar() {
        Map<String, Integer> sonuc = new LinkedHashMap<>();
        try (PreparedStatement ps = getConnection().prepareStatement(
                "SELECT p.ad || ' ' || p.soyad AS personel, COUNT(e.id) AS adet FROM kullanici p "
                        + "LEFT JOIN is_emri e ON e.personel_id = p.id AND e.durum IN ('TAMAMLANDI', 'TESLIM_EDILDI') "
                        + "WHERE p.rol = 'PERSONEL' GROUP BY p.id ORDER BY adet DESC, personel");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sonuc.put(rs.getString("personel"), rs.getInt("adet"));
            }
        } catch (SQLException ex) {
            throw new VeriErisimException("Özet bilgiler okunamadı: " + ex.getMessage(), ex);
        }
        return sonuc;
    }

    public double toplamCiro() {
        return sayiSorgula("SELECT COALESCE(SUM(toplam_ucret), 0) FROM is_emri "
                + "WHERE durum IN ('TAMAMLANDI', 'TESLIM_EDILDI')");
    }

    /** is_emri_islem satırlarını okuyan yardımcı DAO. */
    private static class IslemDao extends BaseDao<IsEmriIslem> {

        @Override
        protected IsEmriIslem satirdanNesneOlustur(ResultSet rs) throws SQLException {
            IsEmriIslem islem = new IsEmriIslem();
            islem.setId(rs.getInt("id"));
            islem.setIsEmriId(rs.getInt("is_emri_id"));
            int servisTuruId = rs.getInt("servis_turu_id");
            islem.setServisTuruId(rs.wasNull() ? null : servisTuruId);
            islem.setIslemAdi(rs.getString("islem_adi"));
            islem.setUcret(rs.getDouble("ucret"));
            return islem;
        }

        List<IsEmriIslem> isEmriIslemleri(int isEmriId) {
            return listeSorgula("SELECT * FROM is_emri_islem WHERE is_emri_id = ? ORDER BY id", isEmriId);
        }
    }
}
