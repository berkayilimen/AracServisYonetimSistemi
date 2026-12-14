package com.aracservis.ui.view;

import com.aracservis.model.ServisTuru;
import com.aracservis.service.ServisTuruService;
import com.aracservis.ui.UiYardimci;
import com.aracservis.util.Dogrulama;
import com.aracservis.util.ParaFormat;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Yönetici: servis türlerini (periyodik bakım, yağ değişimi vb.) ve fiyatlarını tanımlar.
 * Pasif servis türleri yeni randevularda seçilemez.
 */
public class ServisTuruView extends BaseView {

    private final ServisTuruService servisTuruService = new ServisTuruService();
    private final TableView<ServisTuru> tablo = UiYardimci.tablo();
    private final TextField ad = new TextField();
    private final TextArea aciklama = new TextArea();
    private final TextField fiyat = new TextField();
    private final CheckBox aktif = new CheckBox("Aktif (randevuda seçilebilir)");
    private final Label formBasligi = UiYardimci.bolumBasligi("Yeni Servis Türü");

    @Override
    protected String getBaslik() {
        return "Servis Türleri";
    }

    @Override
    protected Node icerikOlustur() {
        tablo.getColumns().add(UiYardimci.kolon("Servis Türü", ServisTuru::getAd, 150));
        tablo.getColumns().add(UiYardimci.kolon("Açıklama", ServisTuru::getAciklama, 220));
        tablo.getColumns().add(UiYardimci.kolon("Fiyat", s -> ParaFormat.tl(s.getFiyat()), 100));
        tablo.getColumns().add(UiYardimci.kolon("Durum", s -> s.isAktif() ? "Aktif" : "Pasif", 70));
        tablo.getSelectionModel().selectedItemProperty().addListener((o, e, secili) -> formuDoldur(secili));
        VBox sol = new VBox(10, tablo);
        VBox.setVgrow(tablo, Priority.ALWAYS);
        HBox.setHgrow(sol, Priority.ALWAYS);

        aciklama.setPrefRowCount(3);
        aciklama.setWrapText(true);
        fiyat.setPromptText("Boş bırakılırsa 0");
        aktif.setSelected(true);
        GridPane form = UiYardimci.formGrid();
        UiYardimci.formSatiri(form, 0, "Ad *", ad);
        UiYardimci.formSatiri(form, 1, "Açıklama", aciklama);
        UiYardimci.formSatiri(form, 2, "Fiyat (TL)", fiyat);
        UiYardimci.formSatiri(form, 3, "", aktif);

        VBox sag = new VBox(10, formBasligi, form, UiYardimci.butonSatiri(
                UiYardimci.buton("Kaydet", "btn-birincil", this::kaydet),
                UiYardimci.buton("Yeni", null, () -> tablo.getSelectionModel().clearSelection()),
                UiYardimci.buton("Sil", "btn-tehlike", this::sil)));
        sag.getStyleClass().add("kart");
        sag.setPrefWidth(360);
        sag.setMinWidth(340);

        listele();
        return new HBox(16, sol, sag);
    }

    private void listele() {
        UiYardimci.calistir(() -> tablo.getItems().setAll(servisTuruService.tumunuListele()));
    }

    private void formuDoldur(ServisTuru s) {
        if (s == null) {
            formBasligi.setText("Yeni Servis Türü");
            ad.clear();
            aciklama.clear();
            fiyat.clear();
            aktif.setSelected(true);
            return;
        }
        formBasligi.setText("Servis Türü Düzenle");
        ad.setText(s.getAd());
        aciklama.setText(s.getAciklama());
        fiyat.setText(ParaFormat.sayi(s.getFiyat()));
        aktif.setSelected(s.isAktif());
    }

    private void kaydet() {
        ServisTuru secili = tablo.getSelectionModel().getSelectedItem();
        boolean ok = UiYardimci.calistir(() -> {
            double tutar = fiyat.getText().isBlank() ? 0 : Dogrulama.ondalikOku(fiyat.getText(), "Fiyat");
            if (secili == null) {
                servisTuruService.ekle(ad.getText(), aciklama.getText(), tutar, aktif.isSelected());
            } else {
                servisTuruService.guncelle(secili.getId(), ad.getText(), aciklama.getText(), tutar, aktif.isSelected());
            }
        }, secili == null ? "Servis türü eklendi." : "Servis türü güncellendi.");
        if (ok) {
            listele();
        }
    }

    private void sil() {
        ServisTuru secili = tablo.getSelectionModel().getSelectedItem();
        if (secili == null) {
            UiYardimci.uyari("Lütfen silinecek servis türünü seçiniz.");
            return;
        }
        if (UiYardimci.onayla("'" + secili.getAd() + "' servis türünü silmek istediğinize emin misiniz?")
                && UiYardimci.calistir(() -> servisTuruService.sil(secili.getId()), "Servis türü silindi.")) {
            listele();
        }
    }
}
