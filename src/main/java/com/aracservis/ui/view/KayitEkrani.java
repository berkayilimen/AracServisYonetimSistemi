package com.aracservis.ui.view;

import com.aracservis.service.AuthService;
import com.aracservis.ui.Navigator;
import com.aracservis.ui.UiYardimci;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Müşterinin kendi hesabını oluşturduğu kayıt ekranı. */
public class KayitEkrani {

    private final AuthService authService = new AuthService();

    public Parent olustur() {
        Label baslik = new Label("Müşteri Kaydı");
        baslik.getStyleClass().add("giris-baslik");

        TextField ad = new TextField();
        TextField soyad = new TextField();
        TextField email = new TextField();
        TextField telefon = new TextField();
        telefon.setPromptText("05XXXXXXXXX");
        TextField adres = new TextField();
        PasswordField sifre = new PasswordField();
        sifre.setPromptText("En az 6 karakter");
        PasswordField sifreTekrar = new PasswordField();

        GridPane form = UiYardimci.formGrid();
        UiYardimci.formSatiri(form, 0, "Ad *", ad);
        UiYardimci.formSatiri(form, 1, "Soyad *", soyad);
        UiYardimci.formSatiri(form, 2, "E-posta *", email);
        UiYardimci.formSatiri(form, 3, "Telefon *", telefon);
        UiYardimci.formSatiri(form, 4, "Adres", adres);
        UiYardimci.formSatiri(form, 5, "Şifre *", sifre);
        UiYardimci.formSatiri(form, 6, "Şifre (tekrar) *", sifreTekrar);

        Button kaydol = new Button("Kayıt Ol");
        kaydol.getStyleClass().add("btn-birincil");
        kaydol.setDefaultButton(true);
        kaydol.setOnAction(e -> {
            boolean basarili = UiYardimci.calistir(() -> authService.musteriKaydiOlustur(ad.getText(),
                            soyad.getText(), email.getText(), telefon.getText(), adres.getText(), sifre.getText(),
                            sifreTekrar.getText()),
                    "Kaydınız oluşturuldu. E-posta adresiniz ve şifrenizle giriş yapabilirsiniz.");
            if (basarili) {
                Navigator.girisEkrani();
            }
        });
        Button geri = new Button("Giriş Ekranına Dön");
        geri.setOnAction(e -> Navigator.girisEkrani());

        VBox kart = new VBox(14, baslik, form, UiYardimci.butonSatiri(kaydol, geri));
        kart.getStyleClass().add("giris-karti");
        kart.setMaxWidth(520);
        kart.setMaxHeight(VBox.USE_PREF_SIZE);

        StackPane kok = new StackPane(kart);
        kok.getStyleClass().add("giris-arka-plan");
        StackPane.setAlignment(kart, Pos.CENTER);
        return kok;
    }
}
