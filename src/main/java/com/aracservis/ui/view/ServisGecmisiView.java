package com.aracservis.ui.view;

import com.aracservis.config.OturumYoneticisi;
import com.aracservis.model.Arac;
import com.aracservis.model.ServisGecmisi;
import com.aracservis.model.Yetki;
import com.aracservis.service.AracService;
import com.aracservis.service.ServisGecmisiService;
import com.aracservis.ui.UiYardimci;
import com.aracservis.util.ParaFormat;
import com.aracservis.util.TarihUtil;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Araç bakım/onarım geçmişi.
 *  - Müşteri: kendi araçlarının geçmişi (araç seçilerek filtrelenebilir).
 *  - Servis personeli: tüm kayıtlar; plaka veya müşteri adına göre arama.
 */
public class ServisGecmisiView extends BaseView {

    private final ServisGecmisiService servisGecmisiService = new ServisGecmisiService();
    private final boolean personelModu;
    private TableView<ServisGecmisi> tablo;

    public ServisGecmisiView() {
        personelModu = OturumYoneticisi.getInstance().getAktifKullanici()
                .yetkisiVarMi(Yetki.SERVIS_GECMISI_GORUNTULEME);
    }

    @Override
    protected String getBaslik() {
        return personelModu ? "Servis Geçmişi" : "Servis Geçmişim";
    }

    @Override
    protected Node icerikOlustur() {
        tablo = gecmisTablosu(true, personelModu);
        HBox filtre;
        if (personelModu) {
            TextField arama = new TextField();
            arama.setPromptText("Plaka veya müşteri adı");
            HBox.setHgrow(arama, Priority.ALWAYS);
            Runnable ara = () -> UiYardimci.calistir(() -> tablo.getItems().setAll(servisGecmisiService.ara(arama.getText())));
            arama.setOnAction(e -> ara.run());
            filtre = new HBox(8, arama, UiYardimci.buton("Ara", "btn-birincil", ara));
            ara.run();
        } else {
            ComboBox<Arac> arac = new ComboBox<>();
            UiYardimci.calistir(() -> arac.getItems().setAll(new AracService().kendiAraclarim()));
            arac.setPromptText("Tüm araçlarım");
            Runnable yukle = () -> UiYardimci.calistir(() -> {
                List<ServisGecmisi> liste = arac.getValue() == null ? servisGecmisiService.kendiGecmisim()
                        : servisGecmisiService.aracGecmisi(arac.getValue().getId());
                tablo.getItems().setAll(liste);
            });
            arac.valueProperty().addListener((o, e, y) -> yukle.run());
            filtre = new HBox(8, new Label("Araç:"), arac, UiYardimci.buton("Tüm Araçlarım", null, () -> {
                arac.setValue(null);
                yukle.run();
            }));
            yukle.run();
        }
        filtre.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        VBox kutu = new VBox(10, filtre, tablo);
        VBox.setVgrow(tablo, Priority.ALWAYS);
        return kutu;
    }

    static TableView<ServisGecmisi> gecmisTablosu(boolean plakaGoster, boolean musteriGoster) {
        TableView<ServisGecmisi> t = UiYardimci.tablo();
        t.getColumns().add(UiYardimci.kolon("Tarih", g -> TarihUtil.ekranTarihi(g.getTarih()), 120));
        if (plakaGoster) {
            t.getColumns().add(UiYardimci.kolon("Plaka", ServisGecmisi::getPlaka, 90));
        }
        if (musteriGoster) {
            t.getColumns().add(UiYardimci.kolon("Müşteri", ServisGecmisi::getMusteriAdSoyad, 130));
        }
        t.getColumns().add(UiYardimci.kolon("İş Emri", g -> "#" + g.getIsEmriId(), 70));
        t.getColumns().add(UiYardimci.kolon("Yapılan İşlemler", ServisGecmisi::getYapilanIslemler, 320));
        t.getColumns().add(UiYardimci.kolon("Kilometre", g -> String.format("%,d km", g.getKilometre()), 100));
        t.getColumns().add(UiYardimci.kolon("Ücret", g -> ParaFormat.tl(g.getUcret()), 100));
        return t;
    }

    /** Seçilen aracın geçmişini pencere içinde gösterir (Araçlar ekranından açılır). */
    static void aracGecmisiDialogu(Arac arac) {
        TableView<ServisGecmisi> t = gecmisTablosu(false, false);
        t.setPrefSize(820, 320);
        boolean ok = UiYardimci.calistir(() -> t.getItems().setAll(new ServisGecmisiService().aracGecmisi(arac.getId())));
        if (ok) {
            UiYardimci.bilgiDialogu("Servis Geçmişi", arac.getPlaka() + " - " + arac.getMarka() + " "
                    + arac.getModel() + "  (güncel: " + String.format("%,d km", arac.getKilometre()) + ")", t);
        }
    }
}
