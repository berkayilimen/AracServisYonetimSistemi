package com.aracservis.ui.view;

import com.aracservis.config.AppConfig;
import com.aracservis.service.AuthService;
import com.aracservis.ui.Navigator;
import com.aracservis.ui.UiYardimci;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Tüm roller için ortak giriş ekranı. */
public class GirisEkrani {

    private final AuthService authService = new AuthService();

    public Parent olustur() {
        Label baslik = new Label(AppConfig.UYGULAMA_ADI);
        baslik.getStyleClass().add("giris-baslik");
        baslik.setWrapText(true);
        Label altBaslik = new Label("Sisteme giriş yapın");
        altBaslik.getStyleClass().add("giris-alt-baslik");

        TextField email = new TextField();
        email.setPromptText("E-posta adresi");
        PasswordField sifre = new PasswordField();
        sifre.setPromptText("Şifre");

        Button giris = new Button("Giriş Yap");
        giris.getStyleClass().add("btn-birincil");
        giris.setMaxWidth(Double.MAX_VALUE);
        giris.setDefaultButton(true);
        giris.setOnAction(e -> {
            boolean basarili = UiYardimci.calistir(() -> authService.girisYap(email.getText(), sifre.getText()));
            if (basarili) {
                Navigator.anaEkran();
            }
        });

        Hyperlink kayit = new Hyperlink("Hesabınız yok mu? Müşteri olarak kayıt olun");
        kayit.setOnAction(e -> Navigator.kayitEkrani());

        Label demo = new Label("Demo hesaplar (şifre):\n"
                + "Yönetici: admin@aracservis.com (admin123)\n"
                + "Personel: ahmet@aracservis.com (personel123)\n"
                + "Müşteri: ali@ornek.com (musteri123)");
        demo.getStyleClass().add("demo-bilgi");

        VBox kart = new VBox(12, baslik, altBaslik, new Label("E-posta"), email, new Label("Şifre"), sifre,
                giris, kayit, demo);
        kart.getStyleClass().add("giris-karti");
        kart.setMaxWidth(420);
        kart.setMaxHeight(VBox.USE_PREF_SIZE);

        StackPane kok = new StackPane(kart);
        kok.getStyleClass().add("giris-arka-plan");
        StackPane.setAlignment(kart, Pos.CENTER);
        return kok;
    }
}
