package com.aracservis.ui.view;

import com.aracservis.model.IsEmri;
import com.aracservis.model.IsEmriIslem;
import com.aracservis.model.Kullanici;
import com.aracservis.model.ServisTuru;
import com.aracservis.service.IsEmriService;
import com.aracservis.service.KullaniciService;
import com.aracservis.service.ServisTuruService;
import com.aracservis.strategy.UcretStrategy;
import com.aracservis.ui.UiYardimci;
import com.aracservis.util.Dogrulama;
import com.aracservis.util.ParaFormat;
import com.aracservis.util.TarihUtil;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Seçilen iş emrinin ayrıntıları. Müşteri için salt okunurdur; servis personeli için
 * işlem kalemi ekleme/çıkarma, bilgi düzenleme ve DURUM GEÇİŞİ butonlarını içerir.
 *
 * Durum butonlarının hepsi görünür; geçersiz bir geçiş denendiğinde iş emrinin
 * mevcut State nesnesi işlemi reddeder ve kullanıcıya nedeni gösterilir.
 */
public class IsEmriDetayPaneli extends VBox {

    private final IsEmriService isEmriService = new IsEmriService();
    private final boolean yonetimYetkisi;
    private final Runnable degisiklikSonrasi;
    private IsEmri isEmri;

    private final Label baslik = UiYardimci.bolumBasligi("İş emri seçiniz");
    private final Label durum = new Label();
    private final Label yapilabilecekler = new Label();
    private final GridPane bilgiler = UiYardimci.formGrid();
    private final TableView<IsEmriIslem> islemTablosu = UiYardimci.tablo();
    private final VBox duzenlemeAlani = new VBox(8);
    private final HBox govde = new HBox(16);
    private final ComboBox<ServisTuru> islemServisTuru = new ComboBox<>();
    private final TextField islemAdi = new TextField();
    private final TextField islemUcreti = new TextField();

    public IsEmriDetayPaneli(boolean yonetimYetkisi, Runnable degisiklikSonrasi) {
        super(10);
        this.yonetimYetkisi = yonetimYetkisi;
        this.degisiklikSonrasi = degisiklikSonrasi;
        getStyleClass().add("kart");

        durum.getStyleClass().add("durum-etiketi");
        yapilabilecekler.getStyleClass().add("ipucu");
        islemTablosu.getColumns().add(UiYardimci.kolon("Yapılacak İşlem", IsEmriIslem::getIslemAdi, 260));
        islemTablosu.getColumns().add(UiYardimci.kolon("Ücret", i -> ParaFormat.tl(i.getUcret()), 100));
        islemTablosu.setPrefHeight(170);

        VBox solKolon = new VBox(8, bilgiler);
        VBox ortaKolon = new VBox(8, new Label("İşlem Kalemleri"), islemTablosu);
        HBox.setHgrow(ortaKolon, Priority.ALWAYS);
        govde.getChildren().addAll(solKolon, ortaKolon);
        solKolon.setPrefWidth(420);

        getChildren().addAll(new HBox(12, baslik, durum), yapilabilecekler, govde);

        if (yonetimYetkisi) {
            duzenlemeAlaniniOlustur();
            getChildren().add(duzenlemeAlani);
        }
        goster(null);
    }

    private void duzenlemeAlaniniOlustur() {
        UiYardimci.calistir(() -> islemServisTuru.getItems().setAll(new ServisTuruService().aktifleriListele()));
        islemServisTuru.setPromptText("Servis türünden seç");
        islemServisTuru.valueProperty().addListener((o, eski, st) -> {
            if (st != null) {
                islemAdi.setText(st.getAd());
                islemUcreti.setText(ParaFormat.sayi(st.getFiyat()));
            }
        });
        islemAdi.setPromptText("İşlem adı");
        islemUcreti.setPromptText("Ücret (TL)");
        islemUcreti.setPrefWidth(110);
        HBox.setHgrow(islemAdi, Priority.ALWAYS);

        HBox islemEkleSatiri = new HBox(8, islemServisTuru, islemAdi, islemUcreti,
                UiYardimci.buton("İşlem Ekle", "btn-birincil", this::islemEkle),
                UiYardimci.buton("Seçili İşlemi Sil", "btn-tehlike", this::islemSil),
                UiYardimci.buton("Bilgileri Düzenle", null, this::bilgileriDuzenle));

        Button islemeAl = UiYardimci.buton("İşleme Al", "btn-durum", () -> gecis(isEmriService::islemeAl, "İş emri işleme alındı."));
        Button bakimaBasla = UiYardimci.buton("Bakım/Onarıma Başla", "btn-durum",
                () -> gecis(isEmriService::bakimaBasla, "Bakım/onarım başlatıldı."));
        Button tamamla = UiYardimci.buton("Tamamla ve Ücretlendir", "btn-basari", this::tamamlaDialogu);
        Button teslimEt = UiYardimci.buton("Teslim Et", "btn-basari",
                () -> gecis(isEmriService::teslimEt, "Araç müşteriye teslim edildi."));
        Button iptal = UiYardimci.buton("İptal Et", "btn-tehlike", () -> {
            if (UiYardimci.onayla("İş emrini iptal etmek istediğinize emin misiniz?")) {
                gecis(isEmriService::iptalEt, "İş emri iptal edildi.");
            }
        });

        duzenlemeAlani.getChildren().addAll(
                new Label("İşlem kalemi ekle (yalnızca Bekliyor / İşleme Alındı / Devam Ediyor durumlarında):"),
                islemEkleSatiri,
                new Label("Durum işlemleri:"),
                UiYardimci.butonSatiri(islemeAl, bakimaBasla, tamamla, teslimEt, iptal));
    }

    private void gorunurluk(boolean secimVar) {
        for (javafx.scene.Node n : new javafx.scene.Node[]{govde, duzenlemeAlani, yapilabilecekler}) {
            n.setVisible(secimVar);
            n.setManaged(secimVar);
        }
    }

    /** Paneli verilen iş emrinin güncel bilgileriyle doldurur. */
    public void goster(Integer isEmriId) {
        bilgiler.getChildren().clear();
        islemTablosu.getItems().clear();
        isEmri = null;
        if (isEmriId == null) {
            baslik.setText("Ayrıntıları görmek için listeden bir iş emri seçiniz");
            durum.setText("");
            durum.setVisible(false);
            yapilabilecekler.setText("");
            gorunurluk(false);
            return;
        }
        UiYardimci.calistir(() -> isEmri = isEmriService.isEmriGetir(isEmriId));
        if (isEmri == null) {
            return;
        }
        gorunurluk(true);
        baslik.setText("İş Emri #" + isEmri.getId());
        durum.setText(isEmri.getDurumAdi());
        durum.setVisible(true);
        durum.getStyleClass().removeIf(s -> s.startsWith("durum-"));
        durum.getStyleClass().addAll("durum-etiketi", "durum-" + isEmri.getDurumKodu().toLowerCase(java.util.Locale.ROOT));
        yapilabilecekler.setText(isEmri.getState().getYapilabilecekIslemler().isEmpty()
                ? "Bu iş emri son durumundadır; başka bir duruma geçirilemez."
                : "Bu durumda yapılabilecek işlemler: " + String.join(", ", isEmri.getState().getYapilabilecekIslemler()));

        int s = 0;
        UiYardimci.formSatiri(bilgiler, s++, "Araç", new Label(isEmri.getPlaka() + " - " + isEmri.getAracBilgisi()));
        UiYardimci.formSatiri(bilgiler, s++, "Müşteri", new Label(isEmri.getMusteriAdSoyad()));
        UiYardimci.formSatiri(bilgiler, s++, "Randevu tarihi", new Label(TarihUtil.ekranTarihi(isEmri.getRandevuTarihi())));
        UiYardimci.formSatiri(bilgiler, s++, "Atanan personel", new Label(isEmri.getPersonelAdSoyad()));
        Label aciklama = new Label(isEmri.getAciklama());
        aciklama.setWrapText(true);
        UiYardimci.formSatiri(bilgiler, s++, "Açıklama", aciklama);
        UiYardimci.formSatiri(bilgiler, s++, "Tahmini maliyet", new Label(ParaFormat.tl(isEmri.getTahminiMaliyet())));
        UiYardimci.formSatiri(bilgiler, s++, "İşlemler toplamı", new Label(ParaFormat.tl(isEmri.getIslemlerToplami())));
        String ucret = isEmri.getToplamUcret() == null ? "Henüz hesaplanmadı"
                : ParaFormat.tl(isEmri.getToplamUcret()) + "  (" + isEmri.getUcretTipi() + ")";
        UiYardimci.formSatiri(bilgiler, s++, "Servis ücreti", new Label(ucret));
        UiYardimci.formSatiri(bilgiler, s++, "Oluşturulma", new Label(TarihUtil.ekranTarihi(isEmri.getOlusturmaTarihi())));
        if (isEmri.getTamamlanmaTarihi() != null) {
            UiYardimci.formSatiri(bilgiler, s++, "Tamamlanma", new Label(TarihUtil.ekranTarihi(isEmri.getTamamlanmaTarihi())));
        }
        if (isEmri.getTeslimTarihi() != null) {
            UiYardimci.formSatiri(bilgiler, s, "Teslim", new Label(TarihUtil.ekranTarihi(isEmri.getTeslimTarihi())));
        }
        islemTablosu.getItems().setAll(isEmri.getIslemler());
    }

    private void yenile() {
        int id = isEmri.getId();
        goster(id);
        if (degisiklikSonrasi != null) {
            degisiklikSonrasi.run();
        }
    }

    private void gecis(java.util.function.IntConsumer islem, String mesaj) {
        if (isEmri == null) {
            return;
        }
        if (UiYardimci.calistir(() -> islem.accept(isEmri.getId()), mesaj)) {
            yenile();
        }
    }

    private void islemEkle() {
        if (isEmri == null) {
            return;
        }
        boolean ok = UiYardimci.calistir(() -> {
            double ucret = Dogrulama.ondalikOku(islemUcreti.getText(), "Ücret");
            Integer stId = islemServisTuru.getValue() == null ? null : islemServisTuru.getValue().getId();
            isEmriService.islemEkle(isEmri.getId(), stId, islemAdi.getText(), ucret);
        });
        if (ok) {
            islemServisTuru.getSelectionModel().clearSelection();
            islemAdi.clear();
            islemUcreti.clear();
            yenile();
        }
    }

    private void islemSil() {
        IsEmriIslem secili = islemTablosu.getSelectionModel().getSelectedItem();
        if (isEmri == null || secili == null) {
            UiYardimci.uyari("Lütfen silinecek işlem kalemini seçiniz.");
            return;
        }
        if (UiYardimci.calistir(() -> isEmriService.islemSil(isEmri.getId(), secili.getId()))) {
            yenile();
        }
    }

    private void bilgileriDuzenle() {
        if (isEmri == null) {
            return;
        }
        ComboBox<Kullanici> personel = new ComboBox<>();
        UiYardimci.calistir(() -> personel.getItems().setAll(new KullaniciService().aktifPersonelListele()));
        personel.getItems().stream().filter(p -> p.getId() == isEmri.getPersonelId()).findFirst()
                .ifPresent(personel::setValue);
        TextArea aciklama = new TextArea(isEmri.getAciklama());
        aciklama.setPrefRowCount(3);
        TextField tahmini = new TextField(ParaFormat.sayi(isEmri.getTahminiMaliyet()));

        GridPane form = UiYardimci.formGrid();
        UiYardimci.formSatiri(form, 0, "Atanan personel", personel);
        UiYardimci.formSatiri(form, 1, "Açıklama", aciklama);
        UiYardimci.formSatiri(form, 2, "Tahmini maliyet", tahmini);

        int id = isEmri.getId();
        boolean kaydedildi = UiYardimci.dialogGoster("İş Emri Bilgileri", "İş Emri #" + id, form,
                () -> UiYardimci.calistir(() -> isEmriService.bilgileriGuncelle(id,
                        personel.getValue() == null ? null : personel.getValue().getId(), aciklama.getText(),
                        Dogrulama.ondalikOku(tahmini.getText(), "Tahmini maliyet"))));
        if (kaydedildi) {
            yenile();
        }
    }

    /** STRATEGY: personel ücretlendirme yöntemini seçer, hesaplanan ücret önizlenir. */
    private void tamamlaDialogu() {
        if (isEmri == null) {
            return;
        }
        ComboBox<UcretStrategy> strateji = new ComboBox<>();
        strateji.getItems().setAll(isEmriService.ucretStratejileri());
        strateji.setMaxWidth(Double.MAX_VALUE);
        Label onizleme = new Label("İşlemler toplamı: " + ParaFormat.tl(isEmri.getIslemlerToplami()));
        onizleme.getStyleClass().add("vurgulu");
        int id = isEmri.getId();
        strateji.valueProperty().addListener((o, eski, secilen) -> {
            if (secilen != null) {
                UiYardimci.calistir(() -> onizleme.setText("Müşteriye yansıyacak ücret: "
                        + ParaFormat.tl(isEmriService.ucretOnizle(id, secilen))));
            }
        });
        strateji.getSelectionModel().selectFirst();
        TextField km = new TextField(String.valueOf(isEmri.getAracKilometre()));

        GridPane form = UiYardimci.formGrid();
        UiYardimci.formSatiri(form, 0, "Ücretlendirme", strateji);
        UiYardimci.formSatiri(form, 1, "Teslim km", km);
        UiYardimci.formSatiri(form, 2, "", onizleme);

        boolean tamamlandi = UiYardimci.dialogGoster("İş Emrini Tamamla",
                "İş Emri #" + id + " - " + isEmri.getPlaka() + "\nÜcret seçilen yönteme göre hesaplanacak "
                        + "ve aracın servis geçmişine kaydedilecektir.", form,
                () -> UiYardimci.calistir(() -> isEmriService.tamamla(id, strateji.getValue(),
                        Dogrulama.tamSayiOku(km.getText(), "Kilometre"))));
        if (tamamlandi) {
            UiYardimci.bilgi("İş emri tamamlandı. Servis geçmişi güncellendi ve müşteriye bildirim gönderildi.");
            yenile();
        }
    }
}
