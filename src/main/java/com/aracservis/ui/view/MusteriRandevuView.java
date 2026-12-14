package com.aracservis.ui.view;

import com.aracservis.model.Arac;
import com.aracservis.model.Randevu;
import com.aracservis.model.ServisTuru;
import com.aracservis.service.AracService;
import com.aracservis.service.RandevuService;
import com.aracservis.service.ServisTuruService;
import com.aracservis.ui.UiYardimci;
import com.aracservis.util.ParaFormat;
import com.aracservis.util.TarihUtil;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Müşteri: araç seçerek servis randevusu oluşturma, randevularını listeleme,
 * detay görüntüleme ve kurallara uygun randevuları iptal etme.
 */
public class MusteriRandevuView extends BaseView {

    private final RandevuService randevuService = new RandevuService();
    private final TableView<Randevu> tablo = UiYardimci.tablo();

    @Override
    protected String getBaslik() {
        return "Randevularım";
    }

    @Override
    protected Node icerikOlustur() {
        // --- Yeni randevu formu ---
        ComboBox<Arac> arac = new ComboBox<>();
        ComboBox<ServisTuru> servisTuru = new ComboBox<>();
        UiYardimci.calistir(() -> {
            arac.getItems().setAll(new AracService().kendiAraclarim());
            servisTuru.getItems().setAll(new ServisTuruService().aktifleriListele());
        });
        arac.setPromptText(arac.getItems().isEmpty() ? "Önce 'Araçlarım' sayfasından araç ekleyiniz" : "Araç seçiniz");
        arac.setMaxWidth(Double.MAX_VALUE);
        servisTuru.setPromptText("Servis türü seçiniz");
        servisTuru.setMaxWidth(Double.MAX_VALUE);
        servisTuru.setCellFactory(l -> new ListCell<>() {
            @Override
            protected void updateItem(ServisTuru st, boolean bos) {
                super.updateItem(st, bos);
                setText(bos || st == null ? null : st.getAd() + "  -  " + ParaFormat.tl(st.getFiyat()));
            }
        });
        DatePicker tarih = UiYardimci.tarihSecici(true);
        SaatSecici saat = new SaatSecici();
        tarih.valueProperty().addListener((o, eski, yeni) -> saat.yukle(yeni, 0));
        TextArea aciklama = new TextArea();
        aciklama.setPromptText("Şikâyetinizi veya isteğinizi kısaca yazınız");
        aciklama.setPrefRowCount(3);
        aciklama.setWrapText(true);

        GridPane form = UiYardimci.formGrid();
        UiYardimci.formSatiri(form, 0, "Araç *", arac);
        UiYardimci.formSatiri(form, 1, "Servis türü *", servisTuru);
        UiYardimci.formSatiri(form, 2, "Tarih *", tarih);
        UiYardimci.formSatiri(form, 3, "Saat *", saat);
        UiYardimci.formSatiri(form, 4, "Açıklama", aciklama);
        Label not = new Label("Servisimiz pazar günleri kapalıdır. Her saat diliminde en fazla 3 araç kabul edilir.");
        not.getStyleClass().add("ipucu");
        not.setWrapText(true);

        VBox formKutusu = new VBox(10, UiYardimci.bolumBasligi("Yeni Randevu"), form, not,
                UiYardimci.butonSatiri(UiYardimci.buton("Randevu Oluştur", "btn-birincil", () -> {
                    boolean ok = UiYardimci.calistir(() -> {
                        if (arac.getValue() == null) {
                            throw new com.aracservis.exception.IsKuraliException("Lütfen aracınızı seçiniz.");
                        }
                        randevuService.randevuOlustur(arac.getValue().getId(),
                                servisTuru.getValue() == null ? null : servisTuru.getValue().getId(),
                                tarih.getValue(), saat.getSeciliSaat(), aciklama.getText());
                    }, "Randevu talebiniz alındı. Servis onayladığında bildirim alacaksınız.");
                    if (ok) {
                        aciklama.clear();
                        saat.yukle(tarih.getValue(), 0);
                        listele();
                    }
                })));
        formKutusu.getStyleClass().add("kart");
        formKutusu.setPrefWidth(400);
        formKutusu.setMinWidth(380);

        // --- Randevu listesi ---
        tablo.getColumns().add(UiYardimci.kolon("No", Randevu::getId, 45));
        tablo.getColumns().add(UiYardimci.kolon("Tarih", r -> TarihUtil.ekranTarihi(r.getTarih()), 90));
        tablo.getColumns().add(UiYardimci.kolon("Saat", Randevu::getSaat, 55));
        tablo.getColumns().add(UiYardimci.kolon("Araç", Randevu::getPlaka, 90));
        tablo.getColumns().add(UiYardimci.kolon("Servis", Randevu::getServisTuruAdi, 120));
        tablo.getColumns().add(UiYardimci.kolon("Durum", r -> r.getDurum().getGorunenAd(), 110));
        tablo.getColumns().add(UiYardimci.kolon("Açıklama", Randevu::getAciklama, 160));

        VBox listeKutusu = new VBox(10, UiYardimci.bolumBasligi("Randevu Listem"), tablo,
                UiYardimci.butonSatiri(
                        UiYardimci.buton("Detay", null, this::detay),
                        UiYardimci.buton("Randevuyu İptal Et", "btn-tehlike", this::iptal)));
        VBox.setVgrow(tablo, Priority.ALWAYS);
        HBox.setHgrow(listeKutusu, Priority.ALWAYS);

        listele();
        return new HBox(16, formKutusu, listeKutusu);
    }

    private void listele() {
        UiYardimci.calistir(() -> tablo.getItems().setAll(randevuService.kendiRandevularim()));
    }

    private Randevu secili() {
        Randevu r = tablo.getSelectionModel().getSelectedItem();
        if (r == null) {
            UiYardimci.uyari("Lütfen listeden bir randevu seçiniz.");
        }
        return r;
    }

    private void detay() {
        Randevu r = secili();
        if (r != null) {
            RandevuYonetimView.randevuDetayDialogu(r);
        }
    }

    private void iptal() {
        Randevu r = secili();
        if (r != null && !r.getDurum().degistirilebilirMi()) {
            UiYardimci.uyari("'" + r.getDurum().getGorunenAd() + "' durumundaki randevu iptal edilemez. "
                    + "Yalnızca onay bekleyen veya onaylanmış randevular iptal edilebilir.");
            return;
        }
        if (r != null && UiYardimci.onayla(TarihUtil.ekranTarihi(r.getTarih()) + " " + r.getSaat()
                + " tarihli randevunuzu iptal etmek istiyor musunuz?")
                && UiYardimci.calistir(() -> randevuService.musteriIptal(r.getId()), "Randevunuz iptal edildi.")) {
            listele();
        }
    }
}
