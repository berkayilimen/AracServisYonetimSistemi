package com.aracservis.ui.view;

import com.aracservis.model.Arac;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Musteri;
import com.aracservis.model.Randevu;
import com.aracservis.model.ServisGecmisi;
import com.aracservis.service.AracService;
import com.aracservis.service.KullaniciService;
import com.aracservis.service.RandevuService;
import com.aracservis.service.ServisGecmisiService;
import com.aracservis.ui.UiYardimci;
import com.aracservis.util.TarihUtil;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Servis personeli: müşteri kayıtlarını listeler, ad/soyad/telefon/plakaya göre arar,
 * yeni müşteri oluşturur, günceller ve müşteri detayında araçlarını, randevularını ve
 * servis geçmişini görüntüler.
 */
public class MusteriYonetimView extends BaseView {

    private final KullaniciService kullaniciService = new KullaniciService();
    private final TableView<Kullanici> tablo = UiYardimci.tablo();
    private final TextField arama = new TextField();
    private final TextField ad = new TextField();
    private final TextField soyad = new TextField();
    private final TextField email = new TextField();
    private final TextField telefon = new TextField();
    private final TextField adres = new TextField();
    private final PasswordField sifre = new PasswordField();
    private final Label formBasligi = UiYardimci.bolumBasligi("Yeni Müşteri");

    @Override
    protected String getBaslik() {
        return "Müşteriler";
    }

    @Override
    protected Node icerikOlustur() {
        arama.setPromptText("Ad, soyad, telefon, e-posta veya plaka");
        arama.setOnAction(e -> listele());
        HBox.setHgrow(arama, Priority.ALWAYS);
        HBox aramaSatiri = new HBox(8, arama, UiYardimci.buton("Ara", "btn-birincil", this::listele),
                UiYardimci.buton("Temizle", null, () -> {
                    arama.clear();
                    listele();
                }));

        tablo.getColumns().add(UiYardimci.kolon("Ad Soyad", Kullanici::getAdSoyad, 140));
        tablo.getColumns().add(UiYardimci.kolon("Telefon", Kullanici::getTelefon, 100));
        tablo.getColumns().add(UiYardimci.kolon("E-posta", Kullanici::getEmail, 160));
        tablo.getColumns().add(UiYardimci.kolon("Adres", k -> ((Musteri) k).getAdres(), 160));
        tablo.getColumns().add(UiYardimci.kolon("Kayıt", k -> TarihUtil.ekranTarihi(k.getKayitTarihi()), 110));
        tablo.getSelectionModel().selectedItemProperty().addListener((o, e, secili) -> formuDoldur(secili));

        VBox sol = new VBox(10, aramaSatiri, tablo,
                UiYardimci.butonSatiri(UiYardimci.buton("Müşteri Detayı (Araçlar, Randevular, Servis Geçmişi)",
                        null, this::detay)));
        VBox.setVgrow(tablo, Priority.ALWAYS);
        HBox.setHgrow(sol, Priority.ALWAYS);

        sifre.setPromptText("Yeni kayıtta zorunlu");
        GridPane form = UiYardimci.formGrid();
        UiYardimci.formSatiri(form, 0, "Ad *", ad);
        UiYardimci.formSatiri(form, 1, "Soyad *", soyad);
        UiYardimci.formSatiri(form, 2, "E-posta *", email);
        UiYardimci.formSatiri(form, 3, "Telefon *", telefon);
        UiYardimci.formSatiri(form, 4, "Adres", adres);
        UiYardimci.formSatiri(form, 5, "Şifre", sifre);
        Label not = new Label("Güncellemede şifre boş bırakılırsa değişmez.");
        not.getStyleClass().add("ipucu");

        VBox sag = new VBox(10, formBasligi, form, not, UiYardimci.butonSatiri(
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
        UiYardimci.calistir(() -> tablo.getItems().setAll(kullaniciService.musteriAra(arama.getText())));
    }

    private void formuDoldur(Kullanici k) {
        sifre.clear();
        if (k == null) {
            formBasligi.setText("Yeni Müşteri");
            ad.clear();
            soyad.clear();
            email.clear();
            telefon.clear();
            adres.clear();
            return;
        }
        formBasligi.setText("Müşteri Düzenle");
        ad.setText(k.getAd());
        soyad.setText(k.getSoyad());
        email.setText(k.getEmail());
        telefon.setText(k.getTelefon());
        adres.setText(((Musteri) k).getAdres());
    }

    private void kaydet() {
        Kullanici secili = tablo.getSelectionModel().getSelectedItem();
        boolean ok = UiYardimci.calistir(() -> {
            if (secili == null) {
                kullaniciService.musteriOlustur(ad.getText(), soyad.getText(), email.getText(), telefon.getText(),
                        adres.getText(), sifre.getText());
            } else {
                kullaniciService.musteriGuncelle(secili.getId(), ad.getText(), soyad.getText(), email.getText(),
                        telefon.getText(), adres.getText(), sifre.getText());
            }
        }, secili == null ? "Müşteri kaydı oluşturuldu." : "Müşteri bilgileri güncellendi.");
        if (ok) {
            listele();
        }
    }

    private void sil() {
        Kullanici secili = tablo.getSelectionModel().getSelectedItem();
        if (secili == null) {
            UiYardimci.uyari("Lütfen silinecek müşteriyi seçiniz.");
            return;
        }
        if (UiYardimci.onayla(secili.getAdSoyad() + " adlı müşteriyi silmek istediğinize emin misiniz?")
                && UiYardimci.calistir(() -> kullaniciService.musteriSil(secili.getId()), "Müşteri silindi.")) {
            listele();
        }
    }

    private void detay() {
        Kullanici secili = tablo.getSelectionModel().getSelectedItem();
        if (secili == null) {
            UiYardimci.uyari("Lütfen bir müşteri seçiniz.");
            return;
        }
        TableView<Arac> araclar = UiYardimci.tablo();
        araclar.getColumns().add(UiYardimci.kolon("Plaka", Arac::getPlaka, 90));
        araclar.getColumns().add(UiYardimci.kolon("Marka", Arac::getMarka, 90));
        araclar.getColumns().add(UiYardimci.kolon("Model", Arac::getModel, 90));
        araclar.getColumns().add(UiYardimci.kolon("Yıl", Arac::getModelYili, 60));
        araclar.getColumns().add(UiYardimci.kolon("Kilometre", a -> String.format("%,d km", a.getKilometre()), 90));

        TableView<Randevu> randevular = UiYardimci.tablo();
        randevular.getColumns().add(UiYardimci.kolon("Tarih", r -> TarihUtil.ekranTarihi(r.getTarih()) + " " + r.getSaat(), 120));
        randevular.getColumns().add(UiYardimci.kolon("Plaka", Randevu::getPlaka, 90));
        randevular.getColumns().add(UiYardimci.kolon("Servis", Randevu::getServisTuruAdi, 120));
        randevular.getColumns().add(UiYardimci.kolon("Durum", r -> r.getDurum().getGorunenAd(), 110));

        TableView<ServisGecmisi> gecmis = ServisGecmisiView.gecmisTablosu(true, false);

        boolean ok = UiYardimci.calistir(() -> {
            araclar.getItems().setAll(new AracService().musteriAraclari(secili.getId()));
            randevular.getItems().setAll(new RandevuService().musteriRandevulari(secili.getId()));
            gecmis.getItems().setAll(new ServisGecmisiService().musteriGecmisi(secili.getId()));
        });
        if (!ok) {
            return;
        }
        TabPane sekmeler = new TabPane(
                new Tab("Araçlar (" + araclar.getItems().size() + ")", araclar),
                new Tab("Randevular (" + randevular.getItems().size() + ")", randevular),
                new Tab("Servis Geçmişi (" + gecmis.getItems().size() + ")", gecmis));
        sekmeler.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        sekmeler.setPrefSize(860, 360);
        UiYardimci.bilgiDialogu("Müşteri Detayı", secili.getAdSoyad() + "  •  " + secili.getTelefon()
                + "  •  " + secili.getEmail(), sekmeler);
    }
}
