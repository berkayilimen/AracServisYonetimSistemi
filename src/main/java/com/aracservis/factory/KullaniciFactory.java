package com.aracservis.factory;

import com.aracservis.model.Kullanici;
import com.aracservis.model.Musteri;
import com.aracservis.model.ServisPersoneli;
import com.aracservis.model.Yonetici;

/**
 * FACTORY TASARIM DESENİ
 *
 * Product          : Kullanici (abstract class)
 * Concrete Products: Musteri, ServisPersoneli, Yonetici
 * Factory          : KullaniciFactory
 * Client           : KullaniciDao (veritabanından okunan satırı nesneye çevirirken),
 *                    AuthService ve KullaniciService (yeni kullanıcı oluştururken)
 *
 * Veritabanındaki "rol" sütununa göre hangi alt sınıfın oluşturulacağı bilgisi
 * tek bir yerde toplanır. İstemciler "new Musteri()" gibi somut sınıfları bilmek zorunda
 * kalmaz; yeni bir rol eklendiğinde yalnızca bu fabrika değişir.
 */
public class KullaniciFactory {

    public Kullanici createKullanici(String rol) {
        if (rol == null) {
            throw new IllegalArgumentException("Kullanıcı rolü belirtilmedi.");
        }
        if (rol.equalsIgnoreCase("MUSTERI")) {
            return new Musteri();
        } else if (rol.equalsIgnoreCase("PERSONEL")) {
            return new ServisPersoneli();
        } else if (rol.equalsIgnoreCase("YONETICI")) {
            return new Yonetici();
        }
        throw new IllegalArgumentException("Tanımsız kullanıcı rolü: " + rol);
    }
}
