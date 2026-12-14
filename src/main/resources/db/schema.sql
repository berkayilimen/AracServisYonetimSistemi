-- =====================================================================
-- Araç Servis ve Bakım Yönetim Sistemi - Veritabanı Şeması (SQLite)
-- Uygulama ilk açılışta bu dosyayı çalıştırarak tabloları oluşturur.
-- =====================================================================

-- Sistemdeki tüm kullanıcılar (Müşteri, Servis Personeli, Yönetici).
-- Rol sütunu, Java tarafında KullaniciFactory ile doğru alt sınıfın
-- (Musteri / ServisPersoneli / Yonetici) oluşturulmasını sağlar.
CREATE TABLE IF NOT EXISTS kullanici (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    ad            TEXT    NOT NULL,
    soyad         TEXT    NOT NULL,
    email         TEXT    NOT NULL UNIQUE,
    telefon       TEXT    NOT NULL,
    sifre_hash    TEXT    NOT NULL,
    rol           TEXT    NOT NULL CHECK (rol IN ('MUSTERI', 'PERSONEL', 'YONETICI')),
    adres         TEXT,                       -- yalnızca müşteri için
    uzmanlik      TEXT,                       -- yalnızca servis personeli için
    aktif         INTEGER NOT NULL DEFAULT 1 CHECK (aktif IN (0, 1)),
    kayit_tarihi  TEXT    NOT NULL
);

-- Müşterilere ait araçlar.
CREATE TABLE IF NOT EXISTS arac (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    musteri_id  INTEGER NOT NULL,
    plaka       TEXT    NOT NULL UNIQUE,
    marka       TEXT    NOT NULL,
    model       TEXT    NOT NULL,
    model_yili  INTEGER NOT NULL,
    kilometre   INTEGER NOT NULL DEFAULT 0 CHECK (kilometre >= 0),
    FOREIGN KEY (musteri_id) REFERENCES kullanici (id)
);

-- Yöneticinin tanımladığı servis türleri (bakım, yağ değişimi, fren kontrolü vb.).
CREATE TABLE IF NOT EXISTS servis_turu (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    ad        TEXT    NOT NULL UNIQUE,
    aciklama  TEXT,
    fiyat     REAL    NOT NULL DEFAULT 0 CHECK (fiyat >= 0),
    aktif     INTEGER NOT NULL DEFAULT 1 CHECK (aktif IN (0, 1))
);

-- Servis randevuları. Bir araç için aynı gün birden fazla aktif randevu
-- ve aynı tarih/saat diliminde kapasiteyi aşan randevu servis katmanında engellenir.
CREATE TABLE IF NOT EXISTS randevu (
    id                INTEGER PRIMARY KEY AUTOINCREMENT,
    arac_id           INTEGER NOT NULL,
    servis_turu_id    INTEGER NOT NULL,
    tarih             TEXT    NOT NULL,       -- yyyy-MM-dd
    saat              TEXT    NOT NULL,       -- HH:mm
    aciklama          TEXT,
    durum             TEXT    NOT NULL DEFAULT 'BEKLIYOR'
                      CHECK (durum IN ('BEKLIYOR', 'ONAYLANDI', 'IS_EMRI_ACILDI', 'TAMAMLANDI', 'IPTAL_EDILDI')),
    olusturma_tarihi  TEXT    NOT NULL,
    FOREIGN KEY (arac_id) REFERENCES arac (id),
    FOREIGN KEY (servis_turu_id) REFERENCES servis_turu (id)
);

-- İş emirleri. Her iş emri tek bir randevudan oluşturulur (randevu_id UNIQUE).
-- durum sütunu State desenindeki durum sınıflarının kodunu saklar.
CREATE TABLE IF NOT EXISTS is_emri (
    id                 INTEGER PRIMARY KEY AUTOINCREMENT,
    randevu_id         INTEGER NOT NULL UNIQUE,
    personel_id        INTEGER NOT NULL,
    aciklama           TEXT,
    tahmini_maliyet    REAL    NOT NULL DEFAULT 0 CHECK (tahmini_maliyet >= 0),
    toplam_ucret       REAL,                  -- tamamlandığında Strategy ile hesaplanır
    ucret_tipi         TEXT,                  -- kullanılan ücret stratejisinin adı
    durum              TEXT    NOT NULL DEFAULT 'BEKLIYOR'
                       CHECK (durum IN ('BEKLIYOR', 'ISLEME_ALINDI', 'DEVAM_EDIYOR', 'TAMAMLANDI', 'TESLIM_EDILDI', 'IPTAL_EDILDI')),
    olusturma_tarihi   TEXT    NOT NULL,
    tamamlanma_tarihi  TEXT,
    teslim_tarihi      TEXT,
    FOREIGN KEY (randevu_id) REFERENCES randevu (id),
    FOREIGN KEY (personel_id) REFERENCES kullanici (id)
);

-- Bir iş emrinde yapılacak işlemler (iş emri kalemleri).
CREATE TABLE IF NOT EXISTS is_emri_islem (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    is_emri_id      INTEGER NOT NULL,
    servis_turu_id  INTEGER,
    islem_adi       TEXT    NOT NULL,
    ucret           REAL    NOT NULL CHECK (ucret >= 0),
    FOREIGN KEY (is_emri_id) REFERENCES is_emri (id) ON DELETE CASCADE,
    FOREIGN KEY (servis_turu_id) REFERENCES servis_turu (id)
);

-- Araç bakım/onarım geçmişi. İş emri "Tamamlandı" durumuna geçtiğinde
-- ServisGecmisiObserver tarafından otomatik olarak eklenir.
CREATE TABLE IF NOT EXISTS servis_gecmisi (
    id                INTEGER PRIMARY KEY AUTOINCREMENT,
    arac_id           INTEGER NOT NULL,
    is_emri_id        INTEGER NOT NULL UNIQUE,
    tarih             TEXT    NOT NULL,
    yapilan_islemler  TEXT    NOT NULL,
    kilometre         INTEGER NOT NULL,
    ucret             REAL    NOT NULL,
    FOREIGN KEY (arac_id) REFERENCES arac (id),
    FOREIGN KEY (is_emri_id) REFERENCES is_emri (id)
);

-- Kullanıcı bildirimleri. İş emri durumu değiştiğinde
-- MusteriBildirimObserver tarafından müşteriye bildirim yazılır.
CREATE TABLE IF NOT EXISTS bildirim (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    kullanici_id  INTEGER NOT NULL,
    mesaj         TEXT    NOT NULL,
    tarih         TEXT    NOT NULL,
    okundu        INTEGER NOT NULL DEFAULT 0 CHECK (okundu IN (0, 1)),
    FOREIGN KEY (kullanici_id) REFERENCES kullanici (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_arac_musteri     ON arac (musteri_id);
CREATE INDEX IF NOT EXISTS idx_randevu_tarih    ON randevu (tarih, saat);
CREATE INDEX IF NOT EXISTS idx_randevu_arac     ON randevu (arac_id);
CREATE INDEX IF NOT EXISTS idx_is_emri_personel ON is_emri (personel_id);
CREATE INDEX IF NOT EXISTS idx_bildirim_kullanici ON bildirim (kullanici_id);
