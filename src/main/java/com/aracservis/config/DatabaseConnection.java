package com.aracservis.config;

import com.aracservis.exception.VeriErisimException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * SINGLETON TASARIM DESENİ
 *
 * Uygulamanın tamamı tek bir veritabanı bağlantısı üzerinden çalışır.
 * - Kurucu metot private olduğu için dışarıdan "new DatabaseConnection()" yapılamaz.
 * - Tek örnek, static "instance" alanında tutulur.
 * - Örneğe yalnızca getInstance() metodu ile erişilir; örnek yoksa ilk çağrıda oluşturulur.
 *
 * Desen kullanılmasaydı her DAO sınıfı kendi bağlantısını açardı; bu hem kaynak israfına
 * hem de SQLite dosyasında kilitlenme (database is locked) hatalarına yol açardı.
 * Ayrıca birden fazla tabloyu etkileyen işlemler aynı bağlantı üzerinden yürüdüğü için
 * transaction (işlem bütünlüğü) yönetimi mümkün olur.
 */
public class DatabaseConnection {

    private static DatabaseConnection instance;

    private final Connection connection;

    private DatabaseConnection() {
        try {
            connection = DriverManager.getConnection(AppConfig.getDbUrl());
            try (Statement statement = connection.createStatement()) {
                // SQLite'ta yabancı anahtar kontrolleri varsayılan olarak kapalıdır, açıyoruz.
                statement.execute("PRAGMA foreign_keys = ON");
            }
        } catch (SQLException e) {
            throw new VeriErisimException("Veritabanı bağlantısı kurulamadı: " + e.getMessage(), e);
        }
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    /**
     * Verilen işi tek bir transaction içinde çalıştırır. Herhangi bir adımda hata olursa
     * tüm değişiklikler geri alınır (rollback); böylece veritabanı tutarlı kalır.
     */
    public void transactionIcindeCalistir(Runnable is) {
        try {
            connection.setAutoCommit(false);
            try {
                is.run();
                connection.commit();
            } catch (RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new VeriErisimException("İşlem sırasında veritabanı hatası: " + e.getMessage(), e);
        }
    }

    public void baglantiyiKapat() {
        try {
            if (!connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Bağlantı kapatılırken hata: " + e.getMessage());
        }
    }
}
