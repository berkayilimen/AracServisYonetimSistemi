package com.aracservis.ui.view;

import com.aracservis.config.OturumYoneticisi;
import com.aracservis.factory.IsEmriStateFactory;
import com.aracservis.model.IsEmri;
import com.aracservis.model.Yetki;
import com.aracservis.service.IsEmriService;
import com.aracservis.state.IsEmriState;
import com.aracservis.ui.UiYardimci;
import com.aracservis.util.ParaFormat;
import com.aracservis.util.TarihUtil;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * İş emirleri. Servis personeli bakım/onarım sürecini iş emri üzerinden yönetir
 * (işlem ekleme, durum geçişleri, ücret hesaplama). Yönetici yalnızca görüntüler.
 */
public class IsEmriYonetimView extends BaseView {

    private static final List<String> DURUM_KODLARI = List.of("BEKLIYOR", "ISLEME_ALINDI", "DEVAM_EDIYOR",
            "TAMAMLANDI", "TESLIM_EDILDI", "IPTAL_EDILDI");

    private final IsEmriService isEmriService = new IsEmriService();
    private final TableView<IsEmri> tablo = UiYardimci.tablo();
    private final ComboBox<IsEmriState> filtreDurum = new ComboBox<>();
    private final TextField filtrePlaka = new TextField();
    private final TextField filtreMusteri = new TextField();
    private final IsEmriDetayPaneli detay;

    public IsEmriYonetimView() {
        OturumYoneticisi.getInstance().yetkiKontrol(Yetki.IS_EMRI_LISTELEME);
        boolean yonetim = OturumYoneticisi.getInstance().getAktifKullanici().yetkisiVarMi(Yetki.IS_EMRI_YONETIMI);
        detay = new IsEmriDetayPaneli(yonetim, this::listele);
    }

    @Override
    protected String getBaslik() {
        return "İş Emirleri";
    }

    @Override
    protected Node icerikOlustur() {
        // Filtre için durum adları, State sınıflarının kendisinden alınır.
        IsEmriStateFactory stateFactory = new IsEmriStateFactory();
        for (String kod : DURUM_KODLARI) {
            filtreDurum.getItems().add(stateFactory.createState(kod, null));
        }
        filtreDurum.setPromptText("Tüm durumlar");
        filtrePlaka.setPromptText("Plaka");
        filtreMusteri.setPromptText("Müşteri adı");

        FlowPane filtreler = new FlowPane(8, 8, filtreDurum, filtrePlaka, filtreMusteri,
                UiYardimci.buton("Filtrele", "btn-birincil", this::listele),
                UiYardimci.buton("Temizle", null, () -> {
                    filtreDurum.setValue(null);
                    filtrePlaka.clear();
                    filtreMusteri.clear();
                    listele();
                }));

        tablo.getColumns().add(UiYardimci.kolon("No", IsEmri::getId, 45));
        tablo.getColumns().add(UiYardimci.kolon("Plaka", IsEmri::getPlaka, 85));
        tablo.getColumns().add(UiYardimci.kolon("Araç", IsEmri::getAracBilgisi, 110));
        tablo.getColumns().add(UiYardimci.kolon("Müşteri", IsEmri::getMusteriAdSoyad, 110));
        tablo.getColumns().add(UiYardimci.kolon("Servis", IsEmri::getServisTuruAdi, 110));
        tablo.getColumns().add(UiYardimci.kolon("Personel", IsEmri::getPersonelAdSoyad, 110));
        tablo.getColumns().add(UiYardimci.kolon("Durum", IsEmri::getDurumAdi, 160));
        tablo.getColumns().add(UiYardimci.kolon("Tahmini", e -> ParaFormat.tl(e.getTahminiMaliyet()), 90));
        tablo.getColumns().add(UiYardimci.kolon("Ücret", e -> ParaFormat.tl(e.getToplamUcret()), 90));
        tablo.getColumns().add(UiYardimci.kolon("Oluşturma", e -> TarihUtil.ekranTarihi(e.getOlusturmaTarihi()), 110));
        tablo.setPrefHeight(240);
        tablo.setMinHeight(180);
        tablo.getSelectionModel().selectedItemProperty().addListener((o, eski, secili) -> {
            if (secili != null) {
                detay.goster(secili.getId());
            }
        });

        listele();
        return new VBox(10, filtreler, tablo, detay);
    }

    private void listele() {
        IsEmri secili = tablo.getSelectionModel().getSelectedItem();
        Integer seciliId = secili == null ? null : secili.getId();
        UiYardimci.calistir(() -> tablo.getItems().setAll(isEmriService.filtrele(
                filtreDurum.getValue() == null ? null : filtreDurum.getValue().getKod(),
                filtrePlaka.getText(), filtreMusteri.getText())));
        if (seciliId != null) {
            tablo.getItems().stream().filter(e -> e.getId() == seciliId).findFirst()
                    .ifPresent(e -> tablo.getSelectionModel().select(e));
        }
    }
}
