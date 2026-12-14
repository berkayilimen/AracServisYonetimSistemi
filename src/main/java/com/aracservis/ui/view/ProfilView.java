package com.aracservis.ui.view;

import com.aracservis.model.Kullanici;
import com.aracservis.model.Musteri;
import com.aracservis.model.ServisPersoneli;
import com.aracservis.service.KullaniciService;
import com.aracservis.ui.UiYardimci;
import com.aracservis.util.TarihUtil;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Tüm roller: profil bilgilerini görüntüleme/güncelleme ve şifre değiştirme. */
public class ProfilView extends BaseView {

    private final KullaniciService kullaniciService = new KullaniciService();

    @Override
    protected String getBaslik() {
        return "Profilim";
    }

    @Override
    protected Node icerikOlustur() {
        Kullanici k = kullaniciService.profilGetir();

        TextField ad = new TextField(k.getAd());
        TextField soyad = new TextField(k.getSoyad());
        TextField email = new TextField(k.getEmail());
        TextField telefon = new TextField(k.getTelefon());
        TextField adres = new TextField(k instanceof Musteri ? ((Musteri) k).getAdres() : "");

        GridPane bilgiFormu = UiYardimci.formGrid();
        int satir = 0;
        UiYardimci.formSatiri(bilgiFormu, satir++, "Rol", new Label(k.getRol().getGorunenAd()));
        UiYardimci.formSatiri(bilgiFormu, satir++, "Kayıt tarihi", new Label(TarihUtil.ekranTarihi(k.getKayitTarihi())));
        UiYardimci.formSatiri(bilgiFormu, satir++, "Ad *", ad);
        UiYardimci.formSatiri(bilgiFormu, satir++, "Soyad *", soyad);
        UiYardimci.formSatiri(bilgiFormu, satir++, "E-posta *", email);
        UiYardimci.formSatiri(bilgiFormu, satir++, "Telefon *", telefon);
        if (k instanceof Musteri) {
            UiYardimci.formSatiri(bilgiFormu, satir++, "Adres", adres);
        }
        if (k instanceof ServisPersoneli) {
            UiYardimci.formSatiri(bilgiFormu, satir++, "Uzmanlık", new Label(((ServisPersoneli) k).getUzmanlik()));
        }
        VBox bilgiKutusu = new VBox(10, UiYardimci.bolumBasligi("İletişim Bilgileri"), bilgiFormu,
                UiYardimci.butonSatiri(UiYardimci.buton("Bilgilerimi Güncelle", "btn-birincil", () ->
                        UiYardimci.calistir(() -> kullaniciService.profilGuncelle(ad.getText(), soyad.getText(),
                                email.getText(), telefon.getText(), adres.getText()), "Bilgileriniz güncellendi."))));
        bilgiKutusu.getStyleClass().add("kart");

        PasswordField mevcut = new PasswordField();
        PasswordField yeni = new PasswordField();
        yeni.setPromptText("En az 6 karakter");
        PasswordField yeniTekrar = new PasswordField();
        GridPane sifreFormu = UiYardimci.formGrid();
        UiYardimci.formSatiri(sifreFormu, 0, "Mevcut şifre", mevcut);
        UiYardimci.formSatiri(sifreFormu, 1, "Yeni şifre", yeni);
        UiYardimci.formSatiri(sifreFormu, 2, "Yeni şifre (tekrar)", yeniTekrar);
        VBox sifreKutusu = new VBox(10, UiYardimci.bolumBasligi("Şifre Değiştir"), sifreFormu,
                UiYardimci.butonSatiri(UiYardimci.buton("Şifreyi Değiştir", "btn-birincil", () -> {
                    boolean ok = UiYardimci.calistir(() -> kullaniciService.sifreDegistir(mevcut.getText(),
                            yeni.getText(), yeniTekrar.getText()), "Şifreniz değiştirildi.");
                    if (ok) {
                        mevcut.clear();
                        yeni.clear();
                        yeniTekrar.clear();
                    }
                })));
        sifreKutusu.getStyleClass().add("kart");

        HBox kutu = new HBox(20, bilgiKutusu, sifreKutusu);
        bilgiKutusu.setPrefWidth(480);
        sifreKutusu.setPrefWidth(420);
        return new VBox(kutu);
    }
}
