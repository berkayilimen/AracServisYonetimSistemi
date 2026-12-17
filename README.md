# Araç Servis ve Bakım Yönetim Sistemi (PRJ-6)

![Java 17+](https://img.shields.io/badge/Java-17%2B-ED8B00?style=flat&logo=openjdk&logoColor=white)
![JavaFX 21](https://img.shields.io/badge/JavaFX-21-007396?style=flat)
![SQLite](https://img.shields.io/badge/SQLite-3-003B57?style=flat&logo=sqlite&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?style=flat&logo=apachemaven&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit-5-25A162?style=flat&logo=junit5&logoColor=white)
![PlantUML](https://img.shields.io/badge/UML-PlantUML-4A90D9?style=flat)

Kırklareli Üniversitesi, Yazılım Mühendisliği Bölümü
**YAZ16303 Yazılım Mimarisi ve Tasarımı** dönem projesi

## Ekip Üyeleri

| Ad Soyad | GitHub |
|----------|--------|
| Berkay İlimen | [github.com/berkayilimen](https://github.com/berkayilimen) |
| Toprak Kaya | [github.com/Toprak58](https://github.com/Toprak58) |

### Görev Dağılımı

| Üye | Kod ve Testler | Sorumlu Olduğu Desenler ve Konular | Dokümantasyon |
|-----|----------------|------------------------------------|---------------|
| **Berkay İlimen** | Proje altyapısı (Maven, JavaFX iskeleti), SQLite şeması ve demo veriler, DAO katmanı, giriş/oturum ve rol bazlı yetkilendirme, randevu ve iş emri servisleri, testler | Singleton (`DatabaseConnection`, `OturumYoneticisi`), Factory (`KullaniciFactory`, `IsEmriStateFactory`), State (iş emri durumları), Strategy (ücret hesaplama), soyut sınıflar `Kullanici` ve `BaseDao` | ER diyagramı, sınıf diyagramları, README |
| **Toprak Kaya** | Kullanıcı arayüzü ekranları (müşteri, personel ve yönetici ekranları, ortak bileşenler, tema), bildirim ve servis geçmişi akışı, iş emri oluşturma | Observer (bildirim, servis geçmişi ve randevu güncellemeleri), Builder (iş emri oluşturma), soyut sınıflar `BaseView` ve `AbstractIsEmriState` | Use-Case diyagramı, sıra diyagramları, tasarım deseni dokümanı |

Her ekip üyesi kendi GitHub hesabından commit atar. Yeni geliştirmeler ayrı bir dalda (branch) yapılır ve Pull Request ile `main` dalına alınır.

---

## 1. Projenin Amacı

Araç servislerinde müşteri, araç, randevu, iş emri ve servis geçmişi kayıtları çoğu zaman defterlerde veya dağınık tablolarda tutulur. Bu proje, bir araç servisinin günlük işleyişini tek bir masaüstü uygulamasında toplar:

- Müşteri aracını sisteme kaydeder ve servis randevusu alır.
- Servis personeli randevuyu onaylar, randevudan **iş emri** oluşturur, yapılan işlemleri ekler ve iş emrini durum adımlarından geçirerek ücretlendirir.
- Tamamlanan her servis otomatik olarak aracın **servis geçmişine** yazılır, müşteriye bildirim gönderilir.
- Yönetici personeli ve servis türlerini yönetir, özet bilgileri izler.

## 2. Kapsam ve Özellikler

Sistemde üç rol vardır. Her rol yalnızca kendi yetkisindeki ekranları görür. Yetki kontrolü hem arayüzde (menü) hem de service katmanında yapılır.

### Müşteri
- Kayıt olma, giriş yapma, profil görüntüleme/güncelleme, şifre değiştirme
- Araç ekleme, listeleme, detay görüntüleme, güncelleme ve silme (plaka, marka, model, model yılı, kilometre)
- Araç için servis randevusu oluşturma (tarih, saat, servis türü, açıklama). Dolu ve geçmiş saatler seçilemez.
- Kendi randevularını listeleme, detay görüntüleme, kurallara uygun şekilde iptal etme
- İş emri durumunu takip etme (işlem kalemleri, ücret, durum)
- Aracın bakım/onarım geçmişini görüntüleme
- Bildirimleri görüntüleme (iş emri her durum değiştirdiğinde otomatik oluşur)
- **Yalnızca kendi verilerine erişebilir.** Başka bir müşterinin aracına, randevusuna veya iş emrine erişim service katmanında engellenir.

### Servis Personeli
- Giriş yapma, profil yönetimi
- Müşteri ve araçları listeleme, ad/soyad/telefon/e-posta/plaka ile arama
- Yeni müşteri ve araç kaydı oluşturma, güncelleme; müşteri detayında araçlar, randevular ve servis geçmişi
- Randevuları tarih, müşteri, plaka, servis türü ve duruma göre filtreleme
- Randevu onaylama, güncelleme (tarih/saat/servis türü), iptal etme
- Onaylanmış randevudan iş emri oluşturma (araç, işlemler, açıklama, atanan personel, tahmini maliyet). İsteğe bağlı "kapsamlı bakım" paketi eklenebilir.
- İş emrine işlem kalemi ekleme/silme, bilgileri düzenleme
- İş emri durumlarını güncelleme: **Bekliyor → İşleme Alındı → Bakım/Onarım Devam Ediyor → Tamamlandı → Teslim Edildi** (veya İptal Edildi)
- Servis ücretini hesaplama: Standart, Acil Servis (+%25), Sadık Müşteri (−%10), Garanti Kapsamı (0 TL)
- Tüm servis geçmişini görüntüleme ve arama

### Yönetici
- Giriş yapma, profil yönetimi
- Servis personeli ekleme, listeleme, güncelleme, aktif/pasif yapma, silme
- Servis türü tanımlama (ad, açıklama, fiyat, aktiflik)
- Tüm randevuları ve iş emirlerini listeleme (salt okunur)
- Özet bilgi ekranı: müşteri, personel ve araç sayıları, bugünkü ve onay bekleyen randevular, toplam ciro, iş emri durum dağılımı, personel bazında tamamlanan işler

### Rol ve Yetki Tablosu

| Ekran / İşlem | Müşteri | Personel | Yönetici |
|---------------|:-------:|:--------:|:--------:|
| Profilim | ✔ | ✔ | ✔ |
| Araçlarım / kendi randevularım / kendi iş emirlerim / servis geçmişim / bildirimler | ✔ | | |
| Müşteriler, Araçlar (tümü) | | ✔ | |
| Randevular: listeleme | | ✔ | ✔ (salt okunur) |
| Randevular: onay, güncelleme, iptal, iş emri oluşturma | | ✔ | |
| İş emirleri: listeleme | | ✔ | ✔ (salt okunur) |
| İş emirleri: durum güncelleme, ücretlendirme | | ✔ | |
| Servis geçmişi (tümü) | | ✔ | |
| Personel yönetimi, servis türleri, özet bilgiler | | | ✔ |

### İş Kuralları
| Kural | Nerede uygulanıyor |
|-------|--------------------|
| Geçmiş bir tarihe/saate randevu alınamaz | `RandevuService.kurallariKontrolEt` |
| Pazar günleri servis kapalıdır, saatler 09:00–16:00 arasıdır | `AppConfig`, `RandevuService` |
| Aynı araca aynı gün için ikinci aktif randevu alınamaz (çakışma) | `RandevuService` + `RandevuDao.aracinGunlukAktifRandevuSayisi` |
| Bir saat diliminde en fazla 3 araç kabul edilir (kapasite) | `AppConfig.SAAT_DILIMI_KAPASITESI`, `RandevuDao.saatDilimiDolulugu` |
| Yalnızca "Onay Bekliyor" veya "Onaylandı" durumundaki randevu iptal edilebilir/güncellenebilir | `RandevuDurumu.degistirilebilirMi` |
| İş emri yalnızca onaylanmış randevudan, personel atanarak ve en az 1 işlemle oluşturulur | `StandartIsEmriBuilder.build` |
| İş emri durum geçişleri yalnızca tanımlı sırada yapılabilir | State deseni (`AbstractIsEmriState`) |
| İşlem kalemi yalnızca Bekliyor / İşleme Alındı / Devam Ediyor durumlarında değiştirilebilir | `IsEmriState.duzenlenebilirMi` |
| Servis tamamlandığında servis geçmişi otomatik güncellenir | Observer deseni (`ServisGecmisiObserver`) |
| Aracın kilometresi azaltılamaz | `AracService`, `IsEmriService.tamamla` |
| Plaka ve e-posta benzersizdir, plaka/telefon/e-posta formatı doğrulanır | `Dogrulama`, veritabanı `UNIQUE` kısıtları |
| Aracı olan müşteri, randevusu olan araç, iş emri olan personel ve kullanılmış servis türü silinemez | İlgili service sınıfları |
| Pasif personel giriş yapamaz ve iş emrine atanamaz | `AuthService`, `IsEmriService` |
| Şifreler SHA-256 ile özetlenerek saklanır, en az 6 karakterdir | `SifreUtil`, `Dogrulama.sifre` |

Kural ihlallerinde kullanıcıya açıklayıcı hata/uyarı mesajı gösterilir, başarılı işlemlerde bilgi mesajı verilir.

## 3. Kullanılan Teknolojiler

| Teknoloji | Sürüm | Kullanım amacı |
|-----------|-------|----------------|
| Java | 17+ | Programlama dili |
| JavaFX | 21 | Grafik kullanıcı arayüzü (masaüstü) |
| SQLite (sqlite-jdbc) | 3.55 | İlişkisel veritabanı (dosya tabanlı, kurulum gerektirmez) |
| JDBC | – | Veri erişimi (DAO deseni) |
| Maven (Maven Wrapper) | 3.9 | Bağımlılık yönetimi ve derleme |
| JUnit 5 | 5.11 | Birim ve entegrasyon testleri |
| PlantUML | – | UML diyagramları |

## 4. Mimari Yapı

Uygulama **katmanlı mimari** ile geliştirilmiştir. Her katman yalnızca bir alt katmanı kullanır:

```
┌─────────────────────────────────────────────┐
│ UI (JavaFX)        ui, ui.view               │  Ekranlar, formlar, mesajlar
├─────────────────────────────────────────────┤
│ Service            service                   │  İş kuralları, yetki kontrolü, transaction
├─────────────────────────────────────────────┤
│ DAO                dao                       │  SQL sorguları (JDBC, PreparedStatement)
├─────────────────────────────────────────────┤
│ Veritabanı         SQLite (arac_servis.db)   │  PK / FK / UNIQUE / CHECK kısıtları
└─────────────────────────────────────────────┘
   model, state, strategy, observer, builder, factory, config, util, exception
```

### Paket Yapısı

```
src/main/java/com/aracservis
├── app        App (JavaFX giriş noktası), Launcher
├── config     AppConfig, DatabaseConnection (Singleton), OturumYoneticisi (Singleton), VeritabaniBaslatici
├── model      Kullanici (abstract), Musteri, ServisPersoneli, Yonetici, Arac, Randevu, IsEmri, ...
├── state      IsEmriState, AbstractIsEmriState (abstract) + 6 durum sınıfı   (State)
├── strategy   UcretStrategy + 4 ücret stratejisi                            (Strategy)
├── observer   IsEmriSubject, IsEmriObserver + 3 gözlemci                    (Observer)
├── builder    IsEmriBuilder, StandartIsEmriBuilder, IsEmriDirector          (Builder)
├── factory    KullaniciFactory, IsEmriStateFactory                          (Factory)
├── dao        BaseDao<T> (abstract) + 7 DAO sınıfı
├── service    AuthService, KullaniciService, AracService, RandevuService, IsEmriService, ...
├── ui         Navigator, UiYardimci
│   └── view   BaseView (abstract) + tüm ekranlar
├── util       Dogrulama, SifreUtil, TarihUtil, ParaFormat
└── exception  IsKuraliException, YetkisizErisimException, VeriErisimException
src/main/resources
├── db/schema.sql   Veritabanı şeması
└── css/stil.css    Arayüz stilleri
```

### Tasarım Desenleri (6 adet)

| Desen | Kullanıldığı yer | Çözdüğü problem |
|-------|------------------|-----------------|
| **Singleton** | `DatabaseConnection`, `OturumYoneticisi` | Tek veritabanı bağlantısı ve transaction yönetimi; oturumdaki kullanıcıya her yerden erişim |
| **Factory** | `KullaniciFactory`, `IsEmriStateFactory` | Rol bilgisine göre doğru kullanıcı alt sınıfını, durum koduna göre doğru State nesnesini oluşturmak |
| **Observer** | `IsEmriService` (subject) → `MusteriBildirimObserver`, `ServisGecmisiObserver`, `RandevuDurumObserver` | İş emri değişince bildirim, servis geçmişi ve randevu durumunun otomatik güncellenmesi |
| **State** | `IsEmri` + `BekliyorState`, `IslemeAlindiState`, `BakimDevamEdiyorState`, `TamamlandiState`, `TeslimEdildiState`, `IptalEdildiState` | İş emri durum geçişlerinin tutarlı olması, geçersiz geçişlerin engellenmesi |
| **Strategy** (ek) | `IsEmri` + `StandartUcretStrategy`, `AcilServisUcretStrategy`, `SadikMusteriUcretStrategy`, `GarantiKapsamiUcretStrategy` | Servis ücretinin farklı yöntemlerle hesaplanması |
| **Builder** (ek) | `IsEmriDirector` + `StandartIsEmriBuilder` | Çok parçalı iş emrinin kurallara uygun şekilde adım adım oluşturulması |

Her desenin amacı, desen kullanılmasaydı ortaya çıkacak problem, sınıfları ve aralarındaki ilişkiler [docs/TASARIM_DESENLERI.md](docs/TASARIM_DESENLERI.md) dosyasında ayrıntılı olarak açıklanmıştır.

### Soyut Sınıflar
- `model.Kullanici` → `Musteri`, `ServisPersoneli`, `Yonetici`
- `dao.BaseDao<T>` → `KullaniciDao`, `AracDao`, `RandevuDao`, `IsEmriDao`, `ServisTuruDao`, `ServisGecmisiDao`, `BildirimDao`
- `state.AbstractIsEmriState` → 6 durum sınıfı
- `ui.view.BaseView` → tüm ekranlar

## 5. UML Diyagramları

PlantUML kaynak dosyaları (`.puml`) ve görüntüleri (`.png`) [docs/uml](docs/uml) klasöründedir.

| Diyagram | Dosya |
|----------|-------|
| Use-Case diyagramı | [01-use-case-diyagrami.png](docs/uml/01-use-case-diyagrami.png) |
| ER diyagramı (PK/FK) | [02-er-diyagrami.png](docs/uml/02-er-diyagrami.png) |
| Sınıf diyagramı – Model (soyut `Kullanici`) | [03-sinif-diyagrami-model.png](docs/uml/03-sinif-diyagrami-model.png) |
| Sınıf diyagramı – Katmanlar (soyut `BaseDao`, `BaseView`) | [04-sinif-diyagrami-katmanlar.png](docs/uml/04-sinif-diyagrami-katmanlar.png) |
| Sınıf diyagramı – Tasarım desenleri (soyut `AbstractIsEmriState`) | [05-sinif-diyagrami-desenler.png](docs/uml/05-sinif-diyagrami-desenler.png) |
| Sıra diyagramı – Giriş (Singleton + Factory) | [06-sd-giris.png](docs/uml/06-sd-giris.png) |
| Sıra diyagramı – Randevu oluşturma (iş kuralları) | [07-sd-randevu-olusturma.png](docs/uml/07-sd-randevu-olusturma.png) |
| Sıra diyagramı – İş emri oluşturma (Builder + Observer) | [08-sd-is-emri-olusturma.png](docs/uml/08-sd-is-emri-olusturma.png) |
| Sıra diyagramı – İş emri tamamlama (State + Strategy + Observer) | [09-sd-is-emri-tamamlama.png](docs/uml/09-sd-is-emri-tamamlama.png) |
| İş emri durum diyagramı | [10-is-emri-durum-diyagrami.png](docs/uml/10-is-emri-durum-diyagrami.png) |

## 6. Kurulum ve Çalıştırma

### Gereksinimler
- **JDK 17 veya üzeri** (`java -version` ile kontrol edilebilir)
- İnternet bağlantısı (yalnızca ilk çalıştırmada Maven bağımlılıklarını indirmek için)
- Maven ayrıca kurulmak zorunda değildir; proje içindeki Maven Wrapper (`mvnw`) kullanılır.

### Adımlar
```bash
# 1. Depoyu klonlayın
git clone https://github.com/berkayilimen/AracServisYonetimSistemi.git
cd AracServisYonetimSistemi

# 2. Uygulamayı çalıştırın
./mvnw javafx:run          # Linux / macOS / Git Bash
mvnw.cmd javafx:run        # Windows (CMD / PowerShell)
```

### IDE ile çalıştırma (IntelliJ IDEA / Eclipse / VS Code)
1. Projeyi **Maven projesi** olarak açın (`pom.xml`).
2. `com.aracservis.app.Launcher` sınıfını çalıştırın.
   (`Launcher`, JavaFX modül uyarısı almadan çalıştırmak için `App` sınıfını başlatır.)

### Testleri çalıştırma
```bash
./mvnw test
```
- `DesenTest`: Singleton, Factory, State, Strategy, Builder ve soyut sınıf davranışlarını test eder.
- `IsAkisiTest`: geçici bir veritabanı üzerinde uçtan uca senaryoyu test eder: hatalı giriş, randevu çakışması, geçmiş tarih, kapasite, erişim kısıtları, iş emri durum zinciri, ücret hesaplama, servis geçmişi ve bildirimler.

## 7. Veritabanı

- Veritabanı **SQLite**'tır ve ayrı bir kurulum gerektirmez.
- Uygulama ilk açıldığında çalışma klasöründe `arac_servis.db` dosyası oluşturulur, tablolar [`src/main/resources/db/schema.sql`](src/main/resources/db/schema.sql) dosyasından kurulur ve örnek (demo) veriler eklenir.
- Veriler bu dosyada kalıcı olarak saklanır; uygulama kapatılıp açıldığında kayıtlar korunur.
- Veritabanını sıfırlamak için uygulama kapalıyken `arac_servis.db` dosyasını silmek yeterlidir; bir sonraki açılışta yeniden oluşturulur.
- Tablolar: `kullanici`, `arac`, `servis_turu`, `randevu`, `is_emri`, `is_emri_islem`, `servis_gecmisi`, `bildirim`. Tüm ilişkiler `FOREIGN KEY` ile tanımlıdır, `PRAGMA foreign_keys = ON` ile zorunlu tutulur. Ayrıntı için [ER diyagramı](docs/uml/02-er-diyagrami.png).

### Demo Hesaplar

| Rol | E-posta | Şifre |
|-----|---------|-------|
| Yönetici | admin@aracservis.com | admin123 |
| Servis Personeli | ahmet@aracservis.com | personel123 |
| Servis Personeli | mehmet@aracservis.com | personel123 |
| Müşteri | ali@ornek.com | musteri123 |
| Müşteri | ayse@ornek.com | musteri123 |

Yeni müşteri hesabı giriş ekranındaki "Müşteri olarak kayıt olun" bağlantısıyla oluşturulabilir.

## 8. Ekran Görüntüleri

| Giriş | Yönetici – Özet Bilgiler |
|-------|--------------------------|
| ![Giriş](docs/ekran-goruntuleri/01-giris.png) | ![Özet](docs/ekran-goruntuleri/02-yonetici-ozet.png) |

| Müşteri – Randevularım | Personel – Randevular |
|------------------------|-----------------------|
| ![Randevularım](docs/ekran-goruntuleri/03-musteri-randevularim.png) | ![Randevular](docs/ekran-goruntuleri/04-personel-randevular.png) |

| Personel – İş Emri Detayı | Tamamla ve Ücretlendir (Strategy) |
|---------------------------|-----------------------------------|
| ![İş emri](docs/ekran-goruntuleri/05-personel-is-emri-detay.png) | ![Tamamla](docs/ekran-goruntuleri/06-tamamla-ucretlendir.png) |

| Müşteri – Bildirimler (Observer) |
|----------------------------------|
| ![Bildirimler](docs/ekran-goruntuleri/07-musteri-bildirimler.png) |
