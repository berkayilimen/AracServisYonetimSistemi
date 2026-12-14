package com.aracservis.ui.view;

import com.aracservis.model.Bildirim;
import com.aracservis.service.BildirimService;
import com.aracservis.ui.UiYardimci;
import com.aracservis.util.TarihUtil;
import javafx.scene.Node;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Müşteri bildirimleri. İş emri bildirimleri OBSERVER deseni ile
 * (MusteriBildirimObserver) otomatik olarak oluşturulur.
 */
public class BildirimView extends BaseView {

    private final BildirimService bildirimService = new BildirimService();
    private final Runnable sayacGuncelle;
    private final TableView<Bildirim> tablo = UiYardimci.tablo();

    public BildirimView(Runnable sayacGuncelle) {
        this.sayacGuncelle = sayacGuncelle;
    }

    @Override
    protected String getBaslik() {
        return "Bildirimler";
    }

    @Override
    protected Node icerikOlustur() {
        tablo.getColumns().add(UiYardimci.kolon("Tarih", b -> TarihUtil.ekranTarihi(b.getTarih()), 130));
        tablo.getColumns().add(UiYardimci.kolon("Durum", b -> b.isOkundu() ? "Okundu" : "Yeni", 70));
        tablo.getColumns().add(UiYardimci.kolon("Mesaj", Bildirim::getMesaj, 600));
        tablo.setRowFactory(t -> new TableRow<>() {
            @Override
            protected void updateItem(Bildirim b, boolean bos) {
                super.updateItem(b, bos);
                getStyleClass().remove("okunmamis");
                if (!bos && b != null && !b.isOkundu()) {
                    getStyleClass().add("okunmamis");
                }
            }
        });
        listele();
        VBox kutu = new VBox(10, UiYardimci.butonSatiri(UiYardimci.buton("Tümünü Okundu İşaretle", "btn-birincil", () -> {
            if (UiYardimci.calistir(bildirimService::tumunuOkunduYap)) {
                listele();
                sayacGuncelle.run();
            }
        })), tablo);
        VBox.setVgrow(tablo, Priority.ALWAYS);
        return kutu;
    }

    private void listele() {
        UiYardimci.calistir(() -> tablo.getItems().setAll(bildirimService.kendiBildirimlerim()));
    }
}
