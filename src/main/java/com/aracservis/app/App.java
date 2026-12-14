package com.aracservis.app;

import com.aracservis.config.DatabaseConnection;
import com.aracservis.config.VeritabaniBaslatici;
import com.aracservis.ui.Navigator;
import com.aracservis.ui.UiYardimci;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/** JavaFX uygulamasının giriş noktası. */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        Navigator.baslat(stage);
        try {
            VeritabaniBaslatici.baslat();
        } catch (RuntimeException e) {
            e.printStackTrace();
            UiYardimci.hata("Veritabanı hazırlanamadı: " + e.getMessage());
            Platform.exit();
            return;
        }
        Navigator.girisEkrani();
        stage.show();
    }

    @Override
    public void stop() {
        DatabaseConnection.getInstance().baglantiyiKapat();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
