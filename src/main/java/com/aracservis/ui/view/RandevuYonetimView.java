package com.aracservis.ui.view;

import com.aracservis.config.OturumYoneticisi;
import com.aracservis.model.IsEmri;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Randevu;
import com.aracservis.model.RandevuDurumu;
import com.aracservis.model.ServisTuru;
import com.aracservis.model.Yetki;
import com.aracservis.service.IsEmriService;
import com.aracservis.service.KullaniciService;
import com.aracservis.service.RandevuService;
import com.aracservis.service.ServisTuruService;
import com.aracservis.ui.UiYardimci;
import com.aracservis.util.Dogrulama;
import com.aracservis.util.ParaFormat;
import com.aracservis.util.TarihUtil;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

/**
 * Servis personeli: randevuları tarih, müşteri, plaka, servis türü ve duruma göre filtreler;
 * onaylar, iptal eder, günceller ve onaylanan randevu için iş emri oluşturur.
 * Yönetici aynı listeyi yalnızca görüntüleyebilir (RANDEVU_YONETIMI yetkisi yoktur).
 */
public class RandevuYonetimView extends BaseView {

    private final RandevuService randevuService = new RandevuService();
    private final boolean yonetimYetkisi;
    private final TableView<Randevu> tablo = UiYardimci.tablo();

    private final DatePicker filtreTarih = UiYardimci.tarihSecici(false);
    private final TextField filtreMusteri = new TextField();
    private final TextField filtrePlaka = new TextField();
    private final ComboBox<ServisTuru> filtreServis = new ComboBox<>();
    private final ComboBox<RandevuDurumu> filtreDurum = new ComboBox<>();

    public RandevuYonetimView() {
        OturumYoneticisi.getInstance().yetkiKontrol(Yetki.RANDEVU_LISTELEME);
        yonetimYetkisi = OturumYoneticisi.getInstance().getAktifKullanici().yetkisiVarMi(Yetki.RANDEVU_YONETIMI);
    }

    @Override
    protected String getBaslik() {
        return "Servis Randevuları";
    }

    @Override
    protected Node icerikOlustur() {
        filtreMusteri.setPromptText("Müşteri adı");
        filtrePlaka.setPromptText("Plaka");
        filtreServis.setPromptText("Tüm servis türleri");
        UiYardimci.calistir(() -> filtreServis.getItems().setAll(new ServisTuruService().aktifleriListele()));
        filtreDurum.setPromptText("Tüm durumlar");
        filtreDurum.getItems().setAll(RandevuDurumu.values());

        FlowPane filtreler = new FlowPane(8, 8, new Label("Tarih:"), filtreTarih, filtreMusteri, filtrePlaka,
                filtreServis, filtreDurum,
                UiYardimci.buton("Filtrele", "btn-birincil", this::listele),
                UiYardimci.buton("Temizle", null, () -> {
                    filtreTarih.setValue(null);
                    filtreMusteri.clear();
                    filtrePlaka.clear();
                    filtreServis.setValue(null);
                    filtreDurum.setValue(null);
                    listele();
                }));

        tablo.getColumns().add(UiYardimci.kolon("No", Randevu::getId, 45));
        tablo.getColumns().add(UiYardimci.kolon("Tarih", r -> TarihUtil.ekranTarihi(r.getTarih()), 90));
        tablo.getColumns().add(UiYardimci.kolon("Saat", Randevu::getSaat, 55));
        tablo.getColumns().add(UiYardimci.kolon("Müşteri", Randevu::getMusteriAdSoyad, 120));
        tablo.getColumns().add(UiYardimci.kolon("Telefon", Randevu::getMusteriTelefon, 100));
        tablo.getColumns().add(UiYardimci.kolon("Plaka", Randevu::getPlaka, 85));
        tablo.getColumns().add(UiYardimci.kolon("Araç", Randevu::getAracBilgisi, 120));
        tablo.getColumns().add(UiYardimci.kolon("Servis Türü", Randevu::getServisTuruAdi, 120));
        tablo.getColumns().add(UiYardimci.kolon("Durum", r -> r.getDurum().getGorunenAd(), 105));
        tablo.getColumns().add(UiYardimci.kolon("Açıklama", Randevu::getAciklama, 150));
        tablo.setRowFactory(t -> {
            javafx.scene.control.TableRow<Randevu> satir = new javafx.scene.control.TableRow<>();
            satir.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !satir.isEmpty()) {
                    randevuDetayDialogu(satir.getItem());
                }
            });
            return satir;
        });

        VBox kutu = new VBox(10, filtreler, tablo);
        VBox.setVgrow(tablo, Priority.ALWAYS);
        if (yonetimYetkisi) {
            kutu.getChildren().add(UiYardimci.butonSatiri(
                    UiYardimci.buton("Onayla", "btn-basari", this::onayla),
                    UiYardimci.buton("Güncelle", null, this::guncelle),
                    UiYardimci.buton("İptal Et", "btn-tehlike", this::iptal),
                    UiYardimci.buton("İş Emri Oluştur", "btn-birincil", this::isEmriOlustur),
                    UiYardimci.buton("Detay", null, this::detay)));
        } else {
            Label bilgi = new Label("Yönetici olarak randevuları yalnızca görüntüleyebilirsiniz. "
                    + "Ayrıntı için satıra çift tıklayınız.");
            bilgi.getStyleClass().add("ipucu");
            kutu.getChildren().add(bilgi);
        }
        listele();
        return kutu;
    }

    private void listele() {
        UiYardimci.calistir(() -> tablo.getItems().setAll(randevuService.filtrele(filtreTarih.getValue(),
                filtreMusteri.getText(), filtrePlaka.getText(),
                filtreServis.getValue() == null ? null : filtreServis.getValue().getId(), filtreDurum.getValue())));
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
            randevuDetayDialogu(r);
        }
    }

    private void onayla() {
        Randevu r = secili();
        if (r != null && UiYardimci.calistir(() -> randevuService.onayla(r.getId()),
                "Randevu onaylandı. Müşteriye bildirim gönderildi.")) {
            listele();
        }
    }

    private void iptal() {
        Randevu r = secili();
        if (r != null && !r.getDurum().degistirilebilirMi()) {
            UiYardimci.uyari("'" + r.getDurum().getGorunenAd() + "' durumundaki randevu iptal edilemez. "
                    + "Yalnızca onay bekleyen veya onaylanmış randevular iptal edilebilir.");
            return;
        }
        if (r != null && UiYardimci.onayla("#" + r.getId() + " numaralı randevuyu iptal etmek istiyor musunuz?")
                && UiYardimci.calistir(() -> randevuService.personelIptal(r.getId()), "Randevu iptal edildi.")) {
            listele();
        }
    }

    private void guncelle() {
        Randevu r = secili();
        if (r == null) {
            return;
        }
        ComboBox<ServisTuru> servis = new ComboBox<>();
        UiYardimci.calistir(() -> servis.getItems().setAll(new ServisTuruService().aktifleriListele()));
        servis.getItems().stream().filter(s -> s.getId() == r.getServisTuruId()).findFirst().ifPresent(servis::setValue);
        DatePicker tarih = UiYardimci.tarihSecici(true);
        SaatSecici saat = new SaatSecici();
        tarih.valueProperty().addListener((o, e, y) -> saat.yukle(y, r.getId()));
        LocalDate mevcut = TarihUtil.tarihOku(r.getTarih());
        tarih.setValue(mevcut.isBefore(LocalDate.now()) ? null : mevcut);
        saat.saatSec(r.getSaat());
        TextArea aciklama = new TextArea(r.getAciklama());
        aciklama.setPrefRowCount(3);

        GridPane form = UiYardimci.formGrid();
        UiYardimci.formSatiri(form, 0, "Servis türü", servis);
        UiYardimci.formSatiri(form, 1, "Tarih", tarih);
        UiYardimci.formSatiri(form, 2, "Saat", saat);
        UiYardimci.formSatiri(form, 3, "Açıklama", aciklama);
        boolean kaydedildi = UiYardimci.dialogGoster("Randevu Güncelle",
                "#" + r.getId() + " - " + r.getPlaka() + " (" + r.getMusteriAdSoyad() + ")", form,
                () -> UiYardimci.calistir(() -> randevuService.guncelle(r.getId(),
                        servis.getValue() == null ? null : servis.getValue().getId(), tarih.getValue(),
                        saat.getSeciliSaat(), aciklama.getText())));
        if (kaydedildi) {
            UiYardimci.bilgi("Randevu güncellendi. Müşteriye bildirim gönderildi.");
            listele();
        }
    }

    /** BUILDER: onaylanmış randevudan iş emri oluşturma penceresi. */
    private void isEmriOlustur() {
        Randevu r = secili();
        if (r == null) {
            return;
        }
        if (r.getDurum() != RandevuDurumu.ONAYLANDI) {
            UiYardimci.uyari("İş emri yalnızca onaylanmış randevular için oluşturulabilir. Seçilen randevunun durumu: "
                    + r.getDurum().getGorunenAd());
            return;
        }
        ComboBox<Kullanici> personel = new ComboBox<>();
        UiYardimci.calistir(() -> personel.getItems().setAll(new KullaniciService().aktifPersonelListele()));
        int benimId = OturumYoneticisi.getInstance().getAktifKullaniciId();
        personel.getItems().stream().filter(p -> p.getId() == benimId).findFirst().ifPresent(personel::setValue);
        personel.setMaxWidth(Double.MAX_VALUE);

        ServisTuru servisTuru = new ServisTuruService().aktifleriListele().stream()
                .filter(s -> s.getId() == r.getServisTuruId()).findFirst().orElse(null);
        TextField tahmini = new TextField(servisTuru == null ? "" : ParaFormat.sayi(servisTuru.getFiyat()));
        TextArea aciklama = new TextArea(r.getAciklama());
        aciklama.setPrefRowCount(3);
        aciklama.setWrapText(true);
        CheckBox kapsamli = new CheckBox("Kapsamlı bakım: ücretsiz kontrol paketini de ekle "
                + "(fren, lastik, sıvı, akü kontrolü)");

        GridPane form = UiYardimci.formGrid();
        UiYardimci.formSatiri(form, 0, "Randevu", new Label(TarihUtil.ekranTarihi(r.getTarih()) + " " + r.getSaat()));
        UiYardimci.formSatiri(form, 1, "Araç", new Label(r.getPlaka() + " - " + r.getAracBilgisi()));
        UiYardimci.formSatiri(form, 2, "Müşteri", new Label(r.getMusteriAdSoyad()));
        UiYardimci.formSatiri(form, 3, "Servis türü", new Label(r.getServisTuruAdi()
                + (servisTuru == null ? "" : "  (" + ParaFormat.tl(servisTuru.getFiyat()) + ")")));
        UiYardimci.formSatiri(form, 4, "Atanan personel *", personel);
        UiYardimci.formSatiri(form, 5, "Yapılacaklar / Açıklama", aciklama);
        UiYardimci.formSatiri(form, 6, "Tahmini maliyet (TL)", tahmini);
        UiYardimci.formSatiri(form, 7, "", kapsamli);

        IsEmri[] olusan = new IsEmri[1];
        boolean kaydedildi = UiYardimci.dialogGoster("İş Emri Oluştur", "Randevu #" + r.getId()
                        + " için iş emri oluşturuluyor", form,
                () -> UiYardimci.calistir(() -> {
                    Double tahminiMaliyet = tahmini.getText().isBlank() ? null
                            : Dogrulama.ondalikOku(tahmini.getText(), "Tahmini maliyet");
                    olusan[0] = new IsEmriService().isEmriOlustur(r.getId(),
                            personel.getValue() == null ? null : personel.getValue().getId(),
                            aciklama.getText(), tahminiMaliyet, kapsamli.isSelected());
                }));
        if (kaydedildi) {
            UiYardimci.bilgi("#" + olusan[0].getId() + " numaralı iş emri oluşturuldu ("
                    + olusan[0].getIslemler().size() + " işlem kalemi). İş Emirleri sayfasından takip edebilirsiniz.");
            listele();
        }
    }

    /** Randevu ayrıntılarını gösteren pencere (müşteri ve personel ekranlarında kullanılır). */
    static void randevuDetayDialogu(Randevu r) {
        GridPane form = UiYardimci.formGrid();
        int s = 0;
        UiYardimci.formSatiri(form, s++, "Randevu No", new Label("#" + r.getId()));
        UiYardimci.formSatiri(form, s++, "Tarih / Saat", new Label(TarihUtil.ekranTarihi(r.getTarih()) + " " + r.getSaat()));
        UiYardimci.formSatiri(form, s++, "Durum", new Label(r.getDurum().getGorunenAd()));
        UiYardimci.formSatiri(form, s++, "Araç", new Label(r.getPlaka() + " - " + r.getAracBilgisi()));
        UiYardimci.formSatiri(form, s++, "Müşteri", new Label(r.getMusteriAdSoyad() + " (" + r.getMusteriTelefon() + ")"));
        UiYardimci.formSatiri(form, s++, "Servis türü", new Label(r.getServisTuruAdi()));
        Label aciklama = new Label(r.getAciklama());
        aciklama.setWrapText(true);
        aciklama.setMaxWidth(380);
        UiYardimci.formSatiri(form, s++, "Açıklama", aciklama);
        UiYardimci.formSatiri(form, s, "Oluşturulma", new Label(TarihUtil.ekranTarihi(r.getOlusturmaTarihi())));
        UiYardimci.bilgiDialogu("Randevu Detayı", null, form);
    }
}
