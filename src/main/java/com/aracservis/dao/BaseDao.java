package com.aracservis.dao;

import com.aracservis.config.DatabaseConnection;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.exception.VeriErisimException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * ABSTRACT CLASS - 2
 *
 * Tüm DAO (Data Access Object) sınıflarının ortak veritabanı işlemlerini tanımlar:
 * bağlantıyı Singleton'dan alma, parametreli sorgu çalıştırma, liste/tek kayıt okuma,
 * ekleme sonrası üretilen id'yi döndürme ve SQL hatalarını anlamlı mesajlara çevirme.
 *
 * Alt sınıflar yalnızca "bir veritabanı satırının hangi nesneye dönüşeceğini"
 * (satirdanNesneOlustur) tanımlar. Böylece aynı JDBC kodu her DAO'da tekrar yazılmaz.
 *
 * @param <T> DAO'nun yönettiği model sınıfı
 */
public abstract class BaseDao<T> {

    /** Alt sınıf, sorgu sonucundaki bir satırı model nesnesine dönüştürür. */
    protected abstract T satirdanNesneOlustur(ResultSet rs) throws SQLException;

    protected Connection getConnection() {
        return DatabaseConnection.getInstance().getConnection();
    }

    protected List<T> listeSorgula(String sql, Object... parametreler) {
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            parametreleriAyarla(ps, parametreler);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> liste = new ArrayList<>();
                while (rs.next()) {
                    liste.add(satirdanNesneOlustur(rs));
                }
                return liste;
            }
        } catch (SQLException e) {
            throw hataDonustur(e);
        }
    }

    protected T tekSorgula(String sql, Object... parametreler) {
        List<T> sonuc = listeSorgula(sql, parametreler);
        return sonuc.isEmpty() ? null : sonuc.get(0);
    }

    /** INSERT çalıştırır ve veritabanının ürettiği birincil anahtarı döndürür. */
    protected int ekleVeIdDondur(String sql, Object... parametreler) {
        try (PreparedStatement ps = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            parametreleriAyarla(ps, parametreler);
            ps.executeUpdate();
            try (ResultSet anahtarlar = ps.getGeneratedKeys()) {
                if (anahtarlar.next()) {
                    return anahtarlar.getInt(1);
                }
            }
            throw new VeriErisimException("Eklenen kaydın numarası alınamadı.", null);
        } catch (SQLException e) {
            throw hataDonustur(e);
        }
    }

    /** UPDATE / DELETE çalıştırır, etkilenen satır sayısını döndürür. */
    protected int calistir(String sql, Object... parametreler) {
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            parametreleriAyarla(ps, parametreler);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw hataDonustur(e);
        }
    }

    /** COUNT / SUM gibi tek sayı döndüren sorgular için. */
    protected double sayiSorgula(String sql, Object... parametreler) {
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            parametreleriAyarla(ps, parametreler);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        } catch (SQLException e) {
            throw hataDonustur(e);
        }
    }

    protected static Double nullableDouble(ResultSet rs, String sutun) throws SQLException {
        double deger = rs.getDouble(sutun);
        return rs.wasNull() ? null : deger;
    }

    private void parametreleriAyarla(PreparedStatement ps, Object... parametreler) throws SQLException {
        for (int i = 0; i < parametreler.length; i++) {
            Object deger = parametreler[i];
            if (deger == null) {
                ps.setNull(i + 1, Types.NULL);
            } else if (deger instanceof Boolean) {
                ps.setInt(i + 1, (Boolean) deger ? 1 : 0);
            } else {
                ps.setObject(i + 1, deger);
            }
        }
    }

    /** Kısıt ihlallerini kullanıcıya gösterilebilir iş kuralı mesajlarına çevirir. */
    private RuntimeException hataDonustur(SQLException e) {
        String mesaj = e.getMessage() == null ? "" : e.getMessage();
        if (mesaj.contains("UNIQUE constraint failed")) {
            return new IsKuraliException("Bu bilgilerle kayıtlı başka bir kayıt zaten mevcut.");
        }
        if (mesaj.contains("FOREIGN KEY constraint failed")) {
            return new IsKuraliException("Bu kayıt başka kayıtlarla ilişkili olduğu için işlem yapılamaz.");
        }
        if (mesaj.contains("CHECK constraint failed")) {
            return new IsKuraliException("Girilen değerlerden biri geçerli aralıkta değil.");
        }
        return new VeriErisimException("Veritabanı hatası: " + mesaj, e);
    }
}
