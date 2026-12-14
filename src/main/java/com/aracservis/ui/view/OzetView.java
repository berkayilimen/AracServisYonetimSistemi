package com.aracservis.ui.view;

import com.aracservis.factory.IsEmriStateFactory;
import com.aracservis.service.RaporService;
import com.aracservis.ui.UiYardimci;
import com.aracservis.util.ParaFormat;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Map;

/**
 * Yönetici için özet bilgi ekranı (dashboard): müşteri/personel/araç sayıları,
 * bugünkü ve onay bekleyen randevular, toplam ciro, iş emri durum dağılımı ve
 * personel bazında tamamlanan iş emri sayıları.
 */
public class OzetView extends BaseView {

    private final RaporService raporService = new RaporService();
    private final FlowPane kartlar = new FlowPane(12, 12);
    private final TableView<Map.Entry<String, Integer>> durumTablosu = UiYardimci.tablo();
    private final TableView<Map.Entry<String, Integer>> personelTablosu = UiYardimci.tablo();

    @Override
    protected String getBaslik() {
        return "Özet Bilgiler";
    }

    @Override
    protected Node icerikOlustur() {
        IsEmriStateFactory stateFactory = new IsEmriStateFactory();
        durumTablosu.getColumns().add(UiYardimci.kolon("İş Emri Durumu",
                e -> stateFactory.createState(e.getKey(), null).getAd(), 200));
        durumTablosu.getColumns().add(UiYardimci.kolon("Adet", Map.Entry::getValue, 80));
        durumTablosu.setPrefHeight(250);

        personelTablosu.getColumns().add(UiYardimci.kolon("Personel", Map.Entry::getKey, 200));
        personelTablosu.getColumns().add(UiYardimci.kolon("Tamamlanan İş Emri", Map.Entry::getValue, 140));
        personelTablosu.setPrefHeight(250);

        VBox durumKutusu = new VBox(8, UiYardimci.bolumBasligi("İş Emri Durum Dağılımı"), durumTablosu);
        VBox personelKutusu = new VBox(8, UiYardimci.bolumBasligi("Personel Bazında Tamamlanan İşler"),
                personelTablosu);
        durumKutusu.getStyleClass().add("kart");
        personelKutusu.getStyleClass().add("kart");
        HBox.setHgrow(durumKutusu, Priority.ALWAYS);
        HBox.setHgrow(personelKutusu, Priority.ALWAYS);

        yenile();
        return new VBox(16, kartlar, new HBox(16, durumKutusu, personelKutusu),
                UiYardimci.butonSatiri(UiYardimci.buton("Yenile", "btn-birincil", this::yenile)));
    }

    private void yenile() {
        UiYardimci.calistir(() -> {
            RaporService.Ozet ozet = raporService.ozetGetir();
            kartlar.getChildren().setAll(
                    kart("Müşteri", String.valueOf(ozet.musteriSayisi)),
                    kart("Servis Personeli", String.valueOf(ozet.personelSayisi)),
                    kart("Kayıtlı Araç", String.valueOf(ozet.aracSayisi)),
                    kart("Bugünkü Randevu", String.valueOf(ozet.bugunkuRandevuSayisi)),
                    kart("Onay Bekleyen Randevu", String.valueOf(ozet.onayBekleyenRandevuSayisi)),
                    kart("Toplam Ciro", ParaFormat.tl(ozet.toplamCiro)));
            durumTablosu.getItems().setAll(ozet.isEmriDurumSayilari.entrySet());
            personelTablosu.getItems().setAll(ozet.personelBazindaTamamlanan.entrySet());
        });
    }

    private VBox kart(String baslik, String deger) {
        Label b = new Label(baslik);
        b.getStyleClass().add("ozet-baslik");
        Label d = new Label(deger);
        d.getStyleClass().add("ozet-deger");
        VBox kutu = new VBox(4, b, d);
        kutu.getStyleClass().addAll("kart", "ozet-karti");
        kutu.setPrefWidth(158);
        return kutu;
    }
}
