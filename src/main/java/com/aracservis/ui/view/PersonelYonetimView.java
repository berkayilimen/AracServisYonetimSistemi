package com.aracservis.ui.view;

import com.aracservis.model.Kullanici;
import com.aracservis.model.ServisPersoneli;
import com.aracservis.service.KullaniciService;
import com.aracservis.ui.UiYardimci;
import com.aracservis.util.TarihUtil;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Yönetici: servis personeli ekler, listeler, günceller, aktif/pasif yapar ve siler.
 * Pasif personel sisteme giriş yapamaz ve iş emrine atanamaz.
 */
public class PersonelYonetimView extends BaseView {

    private final KullaniciService kullaniciService = new KullaniciService();
    private final TableView<Kullanici> tablo = UiYardimci.tablo();
    private final TextField ad = new TextField();
    private final TextField soyad = new TextField();
    private final TextField email = new TextField();
    private final TextField telefon = new TextField();
    private final TextField uzmanlik = new TextField();
    private final PasswordField sifre = new PasswordField();
    private final Label formBasligi = UiYardimci.bolumBasligi("Yeni Personel");

    @Override
    protected String getBaslik() {
        return "Personel Yönetimi";
    }

    @Override
    protected Node icerikOlustur() {
        tablo.getColumns().add(UiYardimci.kolon("Ad Soyad", Kullanici::getAdSoyad, 140));
        tablo.getColumns().add(UiYardimci.kolon("E-posta", Kullanici::getEmail, 170));
        tablo.getColumns().add(UiYardimci.kolon("Telefon", Kullanici::getTelefon, 100));
        tablo.getColumns().add(UiYardimci.kolon("Uzmanlık", k -> ((ServisPersoneli) k).getUzmanlik(), 120));
        tablo.getColumns().add(UiYardimci.kolon("Durum", k -> k.isAktif() ? "Aktif" : "Pasif", 70));
        tablo.getColumns().add(UiYardimci.kolon("Kayıt", k -> TarihUtil.ekranTarihi(k.getKayitTarihi()), 110));
        tablo.getSelectionModel().selectedItemProperty().addListener((o, e, secili) -> formuDoldur(secili));

        VBox sol = new VBox(10, tablo, UiYardimci.butonSatiri(
                UiYardimci.buton("Aktif / Pasif Yap", null, this::aktiflikDegistir),
                UiYardimci.buton("Sil", "btn-tehlike", this::sil)));
        VBox.setVgrow(tablo, Priority.ALWAYS);
        HBox.setHgrow(sol, Priority.ALWAYS);

        uzmanlik.setPromptText("Ör. Motor, Elektrik, Kaporta");
        sifre.setPromptText("Yeni kayıtta zorunlu");
        GridPane form = UiYardimci.formGrid();
        UiYardimci.formSatiri(form, 0, "Ad *", ad);
        UiYardimci.formSatiri(form, 1, "Soyad *", soyad);
        UiYardimci.formSatiri(form, 2, "E-posta *", email);
        UiYardimci.formSatiri(form, 3, "Telefon *", telefon);
        UiYardimci.formSatiri(form, 4, "Uzmanlık", uzmanlik);
        UiYardimci.formSatiri(form, 5, "Şifre", sifre);
        Label not = new Label("Güncellemede şifre boş bırakılırsa değişmez.");
        not.getStyleClass().add("ipucu");

        VBox sag = new VBox(10, formBasligi, form, not, UiYardimci.butonSatiri(
                UiYardimci.buton("Kaydet", "btn-birincil", this::kaydet),
                UiYardimci.buton("Yeni", null, () -> tablo.getSelectionModel().clearSelection())));
        sag.getStyleClass().add("kart");
        sag.setPrefWidth(360);
        sag.setMinWidth(340);

        listele();
        return new HBox(16, sol, sag);
    }

    private void listele() {
        UiYardimci.calistir(() -> tablo.getItems().setAll(kullaniciService.personelListele()));
    }

    private void formuDoldur(Kullanici k) {
        sifre.clear();
        if (k == null) {
            formBasligi.setText("Yeni Personel");
            ad.clear();
            soyad.clear();
            email.clear();
            telefon.clear();
            uzmanlik.clear();
            return;
        }
        formBasligi.setText("Personel Düzenle");
        ad.setText(k.getAd());
        soyad.setText(k.getSoyad());
        email.setText(k.getEmail());
        telefon.setText(k.getTelefon());
        uzmanlik.setText(((ServisPersoneli) k).getUzmanlik());
    }

    private void kaydet() {
        Kullanici secili = tablo.getSelectionModel().getSelectedItem();
        boolean ok = UiYardimci.calistir(() -> {
            if (secili == null) {
                kullaniciService.personelOlustur(ad.getText(), soyad.getText(), email.getText(), telefon.getText(),
                        uzmanlik.getText(), sifre.getText());
            } else {
                kullaniciService.personelGuncelle(secili.getId(), ad.getText(), soyad.getText(), email.getText(),
                        telefon.getText(), uzmanlik.getText(), sifre.getText());
            }
        }, secili == null ? "Personel kaydı oluşturuldu." : "Personel bilgileri güncellendi.");
        if (ok) {
            listele();
        }
    }

    private void aktiflikDegistir() {
        Kullanici secili = tablo.getSelectionModel().getSelectedItem();
        if (secili == null) {
            UiYardimci.uyari("Lütfen bir personel seçiniz.");
            return;
        }
        boolean yeniDurum = !secili.isAktif();
        if (UiYardimci.calistir(() -> kullaniciService.personelAktiflikDegistir(secili.getId(), yeniDurum),
                secili.getAdSoyad() + (yeniDurum ? " aktif yapıldı." : " pasif yapıldı. Artık sisteme giriş yapamaz."))) {
            listele();
        }
    }

    private void sil() {
        Kullanici secili = tablo.getSelectionModel().getSelectedItem();
        if (secili == null) {
            UiYardimci.uyari("Lütfen silinecek personeli seçiniz.");
            return;
        }
        if (UiYardimci.onayla(secili.getAdSoyad() + " adlı personeli silmek istediğinize emin misiniz?")
                && UiYardimci.calistir(() -> kullaniciService.personelSil(secili.getId()), "Personel silindi.")) {
            listele();
        }
    }
}
