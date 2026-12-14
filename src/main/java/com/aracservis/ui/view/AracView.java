package com.aracservis.ui.view;

import com.aracservis.config.OturumYoneticisi;
import com.aracservis.model.Arac;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Yetki;
import com.aracservis.service.AracService;
import com.aracservis.service.KullaniciService;
import com.aracservis.ui.UiYardimci;
import com.aracservis.util.Dogrulama;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Araç kayıtları (CRUD).
 *  - Müşteri: yalnızca kendi araçlarını görür, ekler, günceller, siler.
 *  - Servis personeli: tüm araçları listeler, plaka/müşteri adına göre arar ve
 *    seçtiği müşteri adına araç ekler/günceller.
 */
public class AracView extends BaseView {

    private final AracService aracService = new AracService();
    private final boolean personelModu;

    private final TableView<Arac> tablo = UiYardimci.tablo();
    private final TextField aramaAlani = new TextField();
    private final ComboBox<Kullanici> musteriSecimi = new ComboBox<>();
    private final TextField plaka = new TextField();
    private final TextField marka = new TextField();
    private final TextField model = new TextField();
    private final TextField modelYili = new TextField();
    private final TextField kilometre = new TextField();
    private final Label formBasligi = UiYardimci.bolumBasligi("Yeni Araç");

    public AracView() {
        this.personelModu = OturumYoneticisi.getInstance().getAktifKullanici().yetkisiVarMi(Yetki.ARAC_YONETIMI);
    }

    @Override
    protected String getBaslik() {
        return personelModu ? "Araç Kayıtları" : "Araçlarım";
    }

    @Override
    protected Node icerikOlustur() {
        if (!personelModu) {
            tablo.getColumns().add(UiYardimci.kolon("Plaka", Arac::getPlaka, 100));
        } else {
            tablo.getColumns().add(UiYardimci.kolon("Plaka", Arac::getPlaka, 100));
            tablo.getColumns().add(UiYardimci.kolon("Müşteri", Arac::getMusteriAdSoyad, 150));
        }
        tablo.getColumns().add(UiYardimci.kolon("Marka", Arac::getMarka, 100));
        tablo.getColumns().add(UiYardimci.kolon("Model", Arac::getModel, 100));
        tablo.getColumns().add(UiYardimci.kolon("Model Yılı", Arac::getModelYili, 80));
        tablo.getColumns().add(UiYardimci.kolon("Kilometre", a -> String.format("%,d km", a.getKilometre()), 100));
        tablo.getSelectionModel().selectedItemProperty().addListener((obs, eski, secili) -> formuDoldur(secili));

        VBox solTaraf = new VBox(10);
        if (personelModu) {
            aramaAlani.setPromptText("Plaka, müşteri adı, marka veya model");
            aramaAlani.setOnAction(e -> listele());
            HBox.setHgrow(aramaAlani, Priority.ALWAYS);
            solTaraf.getChildren().add(new HBox(8, aramaAlani,
                    UiYardimci.buton("Ara", "btn-birincil", this::listele),
                    UiYardimci.buton("Temizle", null, () -> {
                        aramaAlani.clear();
                        listele();
                    })));
        }
        solTaraf.getChildren().add(tablo);
        VBox.setVgrow(tablo, Priority.ALWAYS);
        HBox.setHgrow(solTaraf, Priority.ALWAYS);

        plaka.setPromptText("ör. 39 ABC 123");
        GridPane form = UiYardimci.formGrid();
        int satir = 0;
        if (personelModu) {
            UiYardimci.calistir(() -> musteriSecimi.getItems().setAll(new KullaniciService().musteriListele()));
            musteriSecimi.setMaxWidth(Double.MAX_VALUE);
            musteriSecimi.setPromptText("Müşteri seçiniz");
            UiYardimci.formSatiri(form, satir++, "Müşteri *", musteriSecimi);
        }
        UiYardimci.formSatiri(form, satir++, "Plaka *", plaka);
        UiYardimci.formSatiri(form, satir++, "Marka *", marka);
        UiYardimci.formSatiri(form, satir++, "Model *", model);
        UiYardimci.formSatiri(form, satir++, "Model yılı *", modelYili);
        UiYardimci.formSatiri(form, satir, "Kilometre *", kilometre);

        VBox sagTaraf = new VBox(10, formBasligi, form,
                UiYardimci.butonSatiri(
                        UiYardimci.buton("Kaydet", "btn-birincil", this::kaydet),
                        UiYardimci.buton("Yeni", null, () -> tablo.getSelectionModel().clearSelection())),
                UiYardimci.butonSatiri(
                        UiYardimci.buton("Sil", "btn-tehlike", this::sil),
                        UiYardimci.buton("Servis Geçmişi", null, this::gecmisGoster)));
        sagTaraf.getStyleClass().add("kart");
        sagTaraf.setPrefWidth(360);
        sagTaraf.setMinWidth(340);

        listele();
        return new HBox(16, solTaraf, sagTaraf);
    }

    private void listele() {
        UiYardimci.calistir(() -> {
            List<Arac> araclar = personelModu ? aracService.aracAra(aramaAlani.getText())
                    : aracService.kendiAraclarim();
            tablo.getItems().setAll(araclar);
        });
    }

    private void formuDoldur(Arac arac) {
        if (arac == null) {
            formBasligi.setText("Yeni Araç");
            plaka.clear();
            marka.clear();
            model.clear();
            modelYili.clear();
            kilometre.clear();
            musteriSecimi.getSelectionModel().clearSelection();
            return;
        }
        formBasligi.setText("Araç Düzenle: " + arac.getPlaka());
        plaka.setText(arac.getPlaka());
        marka.setText(arac.getMarka());
        model.setText(arac.getModel());
        modelYili.setText(String.valueOf(arac.getModelYili()));
        kilometre.setText(String.valueOf(arac.getKilometre()));
        musteriSecimi.getItems().stream().filter(m -> m.getId() == arac.getMusteriId()).findFirst()
                .ifPresent(m -> musteriSecimi.getSelectionModel().select(m));
    }

    private void kaydet() {
        Arac secili = tablo.getSelectionModel().getSelectedItem();
        boolean basarili = UiYardimci.calistir(() -> {
            int yil = Dogrulama.tamSayiOku(modelYili.getText(), "Model yılı");
            int km = Dogrulama.tamSayiOku(kilometre.getText(), "Kilometre");
            Integer musteriId = musteriSecimi.getValue() == null ? null : musteriSecimi.getValue().getId();
            if (secili == null) {
                aracService.aracEkle(musteriId, plaka.getText(), marka.getText(), model.getText(), yil, km);
            } else {
                aracService.aracGuncelle(secili.getId(), musteriId, plaka.getText(), marka.getText(),
                        model.getText(), yil, km);
            }
        }, secili == null ? "Araç kaydedildi." : "Araç bilgileri güncellendi.");
        if (basarili) {
            listele();
        }
    }

    private void sil() {
        Arac secili = tablo.getSelectionModel().getSelectedItem();
        if (secili == null) {
            UiYardimci.uyari("Lütfen silinecek aracı seçiniz.");
            return;
        }
        if (UiYardimci.onayla(secili.getPlaka() + " plakalı aracı silmek istediğinize emin misiniz?")
                && UiYardimci.calistir(() -> aracService.aracSil(secili.getId()), "Araç silindi.")) {
            listele();
        }
    }

    private void gecmisGoster() {
        Arac secili = tablo.getSelectionModel().getSelectedItem();
        if (secili == null) {
            UiYardimci.uyari("Lütfen servis geçmişini görmek istediğiniz aracı seçiniz.");
            return;
        }
        ServisGecmisiView.aracGecmisiDialogu(secili);
    }
}
