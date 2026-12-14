package com.aracservis.ui;

import com.aracservis.config.AppConfig;
import com.aracservis.ui.view.AnaEkran;
import com.aracservis.ui.view.GirisEkrani;
import com.aracservis.ui.view.KayitEkrani;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Giriş, kayıt ve ana ekran arasındaki geçişleri yönetir. */
public final class Navigator {

    private static final String CSS = "/css/stil.css";
    private static Stage stage;

    private Navigator() {
    }

    public static void baslat(Stage anaPencere) {
        stage = anaPencere;
        stage.setTitle(AppConfig.UYGULAMA_ADI);
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
    }

    public static Stage getStage() {
        return stage;
    }

    public static void girisEkrani() {
        sahneAyarla(new GirisEkrani().olustur());
    }

    public static void kayitEkrani() {
        sahneAyarla(new KayitEkrani().olustur());
    }

    public static void anaEkran() {
        sahneAyarla(new AnaEkran().olustur());
    }

    private static void sahneAyarla(Parent kok) {
        if (stage.getScene() == null) {
            Scene sahne = new Scene(kok, 1280, 800);
            sahne.getStylesheets().add(Navigator.class.getResource(CSS).toExternalForm());
            stage.setScene(sahne);
        } else {
            stage.getScene().setRoot(kok);
        }
    }
}
