package com.aracservis.ui.view;

import com.aracservis.model.IsEmri;
import com.aracservis.service.IsEmriService;
import com.aracservis.ui.UiYardimci;
import com.aracservis.util.ParaFormat;
import com.aracservis.util.TarihUtil;
import javafx.scene.Node;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Müşteri: araçlarına ait iş emirlerini ve servis işlemlerinin durumunu takip eder. */
public class MusteriIsEmriView extends BaseView {

    private final IsEmriService isEmriService = new IsEmriService();
    private final TableView<IsEmri> tablo = UiYardimci.tablo();
    private final IsEmriDetayPaneli detay = new IsEmriDetayPaneli(false, null);

    @Override
    protected String getBaslik() {
        return "İş Emirlerim";
    }

    @Override
    protected Node icerikOlustur() {
        tablo.getColumns().add(UiYardimci.kolon("No", IsEmri::getId, 45));
        tablo.getColumns().add(UiYardimci.kolon("Araç", IsEmri::getPlaka, 90));
        tablo.getColumns().add(UiYardimci.kolon("Servis", IsEmri::getServisTuruAdi, 120));
        tablo.getColumns().add(UiYardimci.kolon("Durum", IsEmri::getDurumAdi, 170));
        tablo.getColumns().add(UiYardimci.kolon("Personel", IsEmri::getPersonelAdSoyad, 120));
        tablo.getColumns().add(UiYardimci.kolon("Tahmini", e -> ParaFormat.tl(e.getTahminiMaliyet()), 100));
        tablo.getColumns().add(UiYardimci.kolon("Ücret", e -> ParaFormat.tl(e.getToplamUcret()), 100));
        tablo.getColumns().add(UiYardimci.kolon("Oluşturma", e -> TarihUtil.ekranTarihi(e.getOlusturmaTarihi()), 120));
        tablo.setPrefHeight(260);
        tablo.getSelectionModel().selectedItemProperty().addListener((o, eski, secili) ->
                detay.goster(secili == null ? null : secili.getId()));

        UiYardimci.calistir(() -> tablo.getItems().setAll(isEmriService.kendiIsEmirlerim()));
        VBox kutu = new VBox(12, tablo, detay);
        VBox.setVgrow(tablo, Priority.ALWAYS);
        return kutu;
    }
}
