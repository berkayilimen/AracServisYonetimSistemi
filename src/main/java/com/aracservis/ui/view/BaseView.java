package com.aracservis.ui.view;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * ABSTRACT CLASS - 4 (arayüz katmanı)
 *
 * Ana ekranın orta bölümünde açılan tüm sayfaların ortak iskeletini tanımlar:
 * her sayfanın bir başlığı ve bir içeriği vardır. getGorunum() iskeleti oluşturur,
 * alt sınıflar yalnızca getBaslik() ve icerikOlustur() metotlarını doldurur.
 */
public abstract class BaseView {

    private Node gorunum;

    protected abstract String getBaslik();

    protected abstract Node icerikOlustur();

    public Node getGorunum() {
        if (gorunum == null) {
            Label baslik = new Label(getBaslik());
            baslik.getStyleClass().add("sayfa-basligi");
            Node icerik = icerikOlustur();
            VBox.setVgrow(icerik, Priority.ALWAYS);
            VBox kutu = new VBox(14, baslik, icerik);
            kutu.setPadding(new Insets(20, 24, 20, 24));
            gorunum = kutu;
        }
        return gorunum;
    }
}
