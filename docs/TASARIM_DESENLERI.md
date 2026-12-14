# Tasarım Desenleri Açıklamaları

Projede **6 farklı tasarım deseni** kullanılmıştır. Yönergede zorunlu tutulan dört desen (Singleton, Factory, Observer, State) ve ekip tarafından seçilen iki ek desen (Strategy, Builder) aşağıda ayrı ayrı açıklanmıştır. Desenlerin hiçbiri if-else ile taklit edilmemiş; her biri arayüz, soyut sınıf ve somut sınıflardan oluşan gerçek bir yapıyla uygulanmıştır.

| # | Desen | Tür | Paket / Sınıflar |
|---|-------|-----|------------------|
| 1 | Singleton | Yaratımsal | `config.DatabaseConnection`, `config.OturumYoneticisi` |
| 2 | Factory | Yaratımsal | `factory.KullaniciFactory`, `factory.IsEmriStateFactory` |
| 3 | Observer | Davranışsal | `observer.IsEmriSubject`, `observer.IsEmriObserver`, `service.IsEmriService` ve 3 gözlemci |
| 4 | State | Davranışsal | `state.IsEmriState`, `state.AbstractIsEmriState` ve 6 durum sınıfı, bağlam (context): `model.IsEmri` |
| 5 | Strategy (ek) | Davranışsal | `strategy.UcretStrategy` ve 4 ücret stratejisi, bağlam (context): `model.IsEmri` |
| 6 | Builder (ek) | Yaratımsal | `builder.IsEmriBuilder`, `builder.StandartIsEmriBuilder`, `builder.IsEmriDirector` |

İlgili sınıf diyagramı: [`uml/05-sinif-diyagrami-desenler.png`](uml/05-sinif-diyagrami-desenler.png)

---

## 1. Singleton

**Amaç:** Bir sınıftan uygulama boyunca yalnızca tek bir nesne oluşturulmasını ve bu nesneye her yerden aynı noktadan erişilmesini sağlamak.

**Desen kullanılmasaydı:** Her DAO kendi veritabanı bağlantısını açardı. SQLite dosyasına aynı anda birden fazla bağlantı açılması kilitlenme (`database is locked`) hatalarına yol açar, ayrıca transaction yönetimi (commit/rollback) farklı bağlantılara dağıldığı için mümkün olmazdı. Oturumdaki kullanıcı bilgisi ise her ekrana parametre olarak taşınmak zorunda kalırdı.

**Uygulama:**
- `DatabaseConnection`: yapıcısı `private`, tek örnek `private static instance` alanında tutulur, `getInstance()` ile erişilir. İlk çağrıda bağlantı açılır ve `PRAGMA foreign_keys = ON` çalıştırılır. Tüm DAO'lar `BaseDao.getConnection()` üzerinden aynı bağlantıyı kullanır. `transactionIcindeCalistir(Runnable)` metodu birden fazla tabloyu etkileyen işlemleri tek transaction içinde çalıştırır; hata olursa rollback yapar.
- `OturumYoneticisi`: giriş yapan kullanıcıyı tutar. Service katmanındaki her metot `OturumYoneticisi.getInstance().yetkiKontrol(Yetki.X)` ile rol bazlı yetki kontrolü yapar.

```java
public static synchronized DatabaseConnection getInstance() {
    if (instance == null) {
        instance = new DatabaseConnection();
    }
    return instance;
}
```

---

## 2. Factory

**Amaç:** Nesne oluşturma işini, hangi somut sınıfın oluşturulacağına karar veren ayrı bir sınıfa devretmek.

**Desen kullanılmasaydı:** Veritabanından okunan `rol` sütununa göre `Musteri`, `ServisPersoneli` veya `Yonetici` nesnesi oluşturma kodu DAO, servis ve kayıt ekranı gibi birçok yere kopyalanırdı. Yeni bir rol eklendiğinde bu yerlerin hepsinin değiştirilmesi gerekirdi.

**Uygulama:**
- `KullaniciFactory.createKullanici(String rol)`: `"MUSTERI"`, `"PERSONEL"` ve `"YONETICI"` değerlerine göre `Kullanici` soyut sınıfının uygun alt sınıfını döndürür. Bilinmeyen bir rol için `IllegalArgumentException` fırlatır. `KullaniciDao.satirdanNesneOlustur()` ve `KullaniciService` bu fabrikayı kullanır.
- `IsEmriStateFactory.createState(String kod, IsEmri isEmri)`: veritabanında yalnızca durum kodu (ör. `DEVAM_EDIYOR`) saklanır. İş emri okunurken bu koda karşılık gelen State nesnesi (ör. `BakimDevamEdiyorState`) fabrika ile oluşturulur. Bu sayede State deseni kalıcı veriyle birlikte çalışır.

---

## 3. Observer

**Amaç:** Bir nesnede (subject) değişiklik olduğunda, ona bağlı nesnelerin (observer) birbirini tanımadan otomatik olarak haberdar edilmesi.

**Desen kullanılmasaydı:** İş emri durumu değiştiğinde yapılması gereken işler, yani müşteriye bildirim göndermek, servis geçmişine kayıt eklemek ve randevu durumunu güncellemek, `IsEmriService` içinde art arda yazılmış if bloklarıyla yapılırdı. Yeni bir tepki eklemek (ör. e-posta göndermek) servis kodunu değiştirmeyi gerektirirdi.

**Uygulama:**
- `IsEmriSubject` arayüzü (`observerEkle`, `observerCikar`, `observerlariBilgilendir`) `IsEmriService` tarafından uygulanır.
- `IsEmriObserver` arayüzünün tek metodu `guncelle(IsEmri isEmri, String eskiDurumKodu)`'dur. İş emri yeni oluşturulduysa `eskiDurumKodu` değeri `null` gelir.
- Gözlemciler:
  - `MusteriBildirimObserver`: her olayda müşteriye bildirim kaydı ekler ("Bildirimler" ekranı).
  - `ServisGecmisiObserver`: iş emri **Tamamlandı** olduğunda `servis_gecmisi` tablosuna kayıt ekler. Yönergedeki "servis tamamlandığında servis geçmişi güncellenir" kuralı bu gözlemciyle sağlanır.
  - `RandevuDurumObserver`: iş emri oluşturulunca randevuyu `IS_EMRI_ACILDI`, teslim edilince `TAMAMLANDI`, iptal edilince `IPTAL_EDILDI` yapar.
- Durum değişikliği ve gözlemcilerin yaptığı yazma işlemleri aynı transaction içinde çalışır. Bir gözlemci hata verirse tüm işlem geri alınır.

---

## 4. State

**Amaç:** Bir nesnenin davranışının iç durumuna göre değişmesini, durumları ayrı sınıflar olarak modelleyerek sağlamak.

**Desen kullanılmasaydı:** `IsEmri` sınıfının her metodunda `if (durum == "BEKLIYOR") ... else if (durum == "ISLEME_ALINDI") ...` gibi uzun koşul blokları bulunurdu. Geçersiz geçişleri (ör. "Bekliyor" durumundaki iş emrini "Teslim Edildi" yapmak) unutmak çok kolay olurdu.

**Uygulama:**
- `IsEmriState` arayüzü geçiş metotlarını tanımlar: `islemeAl()`, `bakimaBasla()`, `tamamla()`, `teslimEt()`, `iptalEt()`. Ayrıca `getKod()`, `getAd()`, `duzenlenebilirMi()` ve `getYapilabilecekIslemler()` metotlarını içerir.
- `AbstractIsEmriState` (soyut sınıf): bağlam olan `IsEmri` referansını tutar. **Tüm geçişler varsayılan olarak `IsKuraliException` fırlatır.** Somut durum sınıfları yalnızca kendilerinde geçerli olan geçişleri override eder:

| Durum sınıfı | Geçerli geçişler |
|--------------|------------------|
| `BekliyorState` | İşleme Al → `IslemeAlindiState`, İptal Et → `IptalEdildiState` |
| `IslemeAlindiState` | Bakım/Onarıma Başla → `BakimDevamEdiyorState`, İptal Et |
| `BakimDevamEdiyorState` | Tamamla → `TamamlandiState` (ücret Strategy ile hesaplanır) |
| `TamamlandiState` | Teslim Et → `TeslimEdildiState` |
| `TeslimEdildiState`, `IptalEdildiState` | Son durumlar, hiçbir geçiş yok |

- Bağlam (context) `IsEmri` sınıfıdır. `isEmri.tamamla()` çağrısı `state.tamamla()` metoduna devredilir. Durum sınıfı işini bitirince `isEmri.setState(new TamamlandiState(isEmri))` ile bir sonraki duruma geçer.
- Yönergedeki "iş emri durum geçişleri tutarlı olmalıdır" kuralı bu yapı ile sağlanır. Durum diyagramı: [`uml/10-is-emri-durum-diyagrami.png`](uml/10-is-emri-durum-diyagrami.png)

---

## 5. Strategy (ek desen 1)

**Amaç:** Aynı işi yapan farklı algoritmaları ayrı sınıflara koyup çalışma anında birbirinin yerine kullanabilmek.

**Neden seçildi:** Yönergede servis personelinin "servis ücretini hesaplayabilmesi" istenmektedir. Gerçek serviste ücret duruma göre farklı hesaplanır (acil servis farkı, sadık müşteri indirimi, garanti kapsamı). Desen kullanılmasaydı ücret hesabı `if (tip == ...)` bloklarıyla yazılır, her yeni kampanya mevcut kodu değiştirmeyi gerektirirdi.

**Uygulama:**
- `UcretStrategy` arayüzü: `hesapla(IsEmri isEmri)` ve `getAd()`.
- Somut stratejiler:
  - `StandartUcretStrategy`: işlem kalemleri toplamı.
  - `AcilServisUcretStrategy`: toplam + %25.
  - `SadikMusteriUcretStrategy`: toplam − %10.
  - `GarantiKapsamiUcretStrategy`: 0 TL.
- Bağlam (context) `IsEmri` sınıfıdır: `setUcretStrategy(UcretStrategy)` ve `ucretHesapla()`. Personel "Tamamla ve Ücretlendir" penceresinde stratejiyi seçer ve önizleme tutarı canlı olarak hesaplanır. Seçilen stratejinin adı `ucret_tipi` sütununa kaydedilir.

**State ile farkı:** State deseninde durum nesnesi kendi kendine bir sonraki duruma geçer ve nesnenin *yaşam döngüsünü* yönetir. Strategy deseninde algoritmayı *dışarıdaki istemci* (personel/servis) seçer; stratejiler birbirinden habersizdir ve birbirine geçiş yapmaz.

---

## 6. Builder (ek desen 2)

**Amaç:** Çok parçalı ve kuralları olan bir nesneyi adım adım oluşturmak, oluşturma sürecini nesnenin kendisinden ayırmak.

**Neden seçildi:** Bir iş emri; randevu, araç, atanan personel, açıklama, bir veya daha fazla işlem kalemi ve tahmini maliyetten oluşur ve oluşturulurken iş kurallarına uyması gerekir. Desen kullanılmasaydı çok parametreli bir yapıcı metot veya rastgele sırada çağrılan setter'lar gerekir, doğrulama kodu da farklı yerlere dağılırdı.

**Uygulama (dersteki `ComputerBuilder` örneğiyle aynı yapı):**
- `IsEmriBuilder` arayüzü: `setRandevu`, `setPersonel`, `setAciklama`, `islemEkle(ServisTuru)`, `islemEkle(String, double)`, `setTahminiMaliyet`, `build`.
- `StandartIsEmriBuilder`: ürünü (`IsEmri`) adım adım oluşturur. `build()` metodu kuralları kontrol eder:
  - randevu seçilmiş olmalı ve durumu **Onaylandı** olmalı,
  - personel atanmış olmalı,
  - en az bir işlem kalemi bulunmalı,
  - tahmini maliyet girilmediyse işlem kalemlerinin toplamı kullanılır.
- `IsEmriDirector` hazır tarifleri içerir:
  - `randevudanIsEmriOlustur(...)`: randevudaki servis türünü işlem kalemi olarak ekler.
  - `kapsamliBakimIsEmriOlustur(...)`: buna ek olarak 4 ücretsiz kontrol kalemi ekler (fren, lastik, sıvı seviyeleri, akü).
- Oluşan iş emri `BekliyorState` durumunda başlar, yani Builder ile State desenleri birlikte çalışır.

---

## Soyut Sınıflar (yönerge: en az 2)

| Soyut sınıf | Somut alt sınıflar | Görevi |
|-------------|--------------------|--------|
| `model.Kullanici` | `Musteri`, `ServisPersoneli`, `Yonetici` | Ortak kullanıcı bilgileri; soyut `getRol()` ve `getYetkiler()` ile rol bazlı yetkilendirme |
| `dao.BaseDao<T>` | `KullaniciDao`, `AracDao`, `RandevuDao`, `IsEmriDao`, `ServisTuruDao`, `ServisGecmisiDao`, `BildirimDao` | Ortak JDBC işlemleri; soyut `satirdanNesneOlustur(ResultSet)` |
| `state.AbstractIsEmriState` | 6 durum sınıfı | Varsayılan olarak geçersiz geçişleri reddetmek |
| `ui.view.BaseView` | Tüm ekranlar (`AracView`, `RandevuYonetimView` vb.) | Ortak sayfa iskeleti; soyut `getBaslik()` ve `icerikOlustur()` |
