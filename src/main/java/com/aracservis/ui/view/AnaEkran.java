package com.aracservis.ui.view;

import com.aracservis.config.AppConfig;
import com.aracservis.config.OturumYoneticisi;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Yetki;
import com.aracservis.service.AuthService;
import com.aracservis.service.BildirimService;
import com.aracservis.ui.Navigator;
import com.aracservis.ui.UiYardimci;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Giriş sonrası ana ekran. Sol menü, giriş yapan kullanıcının ROLÜNE GÖRE oluşturulur:
 * her menü öğesi bir yetkiye bağlıdır ve yalnızca kullanıcının yetkisi varsa gösterilir.
 */
public class AnaEkran {

    /** Menüdeki bir sayfa: başlık, gerekli yetki ve sayfayı oluşturan fonksiyon. */
    private static final class MenuOgesi {
        final String baslik;
        final Yetki yetki;
        final Supplier<BaseView> sayfa;

        MenuOgesi(String baslik, Yetki yetki, Supplier<BaseView> sayfa) {
            this.baslik = baslik;
            this.yetki = yetki;
            this.sayfa = sayfa;
        }
    }

    private final StackPane icerikAlani = new StackPane();
    private final List<Button> menuButonlari = new ArrayList<>();
    private final BildirimService bildirimService = new BildirimService();
    private Button bildirimButonu;

    private List<MenuOgesi> tumMenuler() {
        List<MenuOgesi> menuler = new ArrayList<>();
        // Yönetici
        menuler.add(new MenuOgesi("Özet Bilgiler", Yetki.OZET_RAPOR_GORUNTULEME, OzetView::new));
        menuler.add(new MenuOgesi("Personel Yönetimi", Yetki.PERSONEL_YONETIMI, PersonelYonetimView::new));
        menuler.add(new MenuOgesi("Servis Türleri", Yetki.SERVIS_TURU_YONETIMI, ServisTuruView::new));
        // Müşteri
        menuler.add(new MenuOgesi("Araçlarım", Yetki.KENDI_ARAC_YONETIMI, AracView::new));
        menuler.add(new MenuOgesi("Randevularım", Yetki.KENDI_RANDEVU_YONETIMI, MusteriRandevuView::new));
        menuler.add(new MenuOgesi("İş Emirlerim", Yetki.KENDI_IS_EMRI_TAKIBI, MusteriIsEmriView::new));
        menuler.add(new MenuOgesi("Servis Geçmişim", Yetki.KENDI_SERVIS_GECMISI, ServisGecmisiView::new));
        menuler.add(new MenuOgesi("Bildirimler", Yetki.BILDIRIM_GORUNTULEME,
                () -> new BildirimView(this::bildirimSayisiniGuncelle)));
        // Servis personeli
        menuler.add(new MenuOgesi("Müşteriler", Yetki.MUSTERI_YONETIMI, MusteriYonetimView::new));
        menuler.add(new MenuOgesi("Araçlar", Yetki.ARAC_YONETIMI, AracView::new));
        // Personel ve yönetici
        menuler.add(new MenuOgesi("Randevular", Yetki.RANDEVU_LISTELEME, RandevuYonetimView::new));
        menuler.add(new MenuOgesi("İş Emirleri", Yetki.IS_EMRI_LISTELEME, IsEmriYonetimView::new));
        menuler.add(new MenuOgesi("Servis Geçmişi", Yetki.SERVIS_GECMISI_GORUNTULEME, ServisGecmisiView::new));
        // Herkes
        menuler.add(new MenuOgesi("Profilim", Yetki.PROFIL_YONETIMI, ProfilView::new));
        return menuler;
    }

    public Parent olustur() {
        Kullanici kullanici = OturumYoneticisi.getInstance().getAktifKullanici();

        // Üst bar
        Label uygulamaAdi = new Label(AppConfig.UYGULAMA_ADI);
        uygulamaAdi.getStyleClass().add("ust-bar-baslik");
        Label kullaniciBilgisi = new Label(kullanici.getAdSoyad() + "  •  " + kullanici.getRol().getGorunenAd());
        kullaniciBilgisi.getStyleClass().add("ust-bar-kullanici");
        Button cikis = UiYardimci.buton("Çıkış Yap", "btn-cikis", () -> {
            new AuthService().cikisYap();
            Navigator.girisEkrani();
        });
        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);
        HBox ustBar = new HBox(16, uygulamaAdi, bosluk, kullaniciBilgisi, cikis);
        ustBar.setAlignment(Pos.CENTER_LEFT);
        ustBar.getStyleClass().add("ust-bar");

        // Sol menü: yalnızca rolün yetkili olduğu sayfalar
        VBox menu = new VBox(4);
        menu.getStyleClass().add("yan-menu");
        menu.setPadding(new Insets(16, 10, 16, 10));
        MenuOgesi ilkSayfa = null;
        for (MenuOgesi oge : tumMenuler()) {
            if (!kullanici.yetkisiVarMi(oge.yetki)) {
                continue;
            }
            Button buton = new Button(oge.baslik);
            buton.getStyleClass().add("menu-butonu");
            buton.setMaxWidth(Double.MAX_VALUE);
            buton.setOnAction(e -> sayfaAc(oge, buton));
            menuButonlari.add(buton);
            menu.getChildren().add(buton);
            if (oge.yetki == Yetki.BILDIRIM_GORUNTULEME) {
                bildirimButonu = buton;
            }
            if (ilkSayfa == null) {
                ilkSayfa = oge;
            }
        }
        bildirimSayisiniGuncelle();

        BorderPane kok = new BorderPane();
        kok.setTop(ustBar);
        kok.setLeft(menu);
        kok.setCenter(icerikAlani);
        icerikAlani.getStyleClass().add("icerik-alani");

        if (ilkSayfa != null) {
            sayfaAc(ilkSayfa, menuButonlari.get(0));
        }
        return kok;
    }

    private void sayfaAc(MenuOgesi oge, Button buton) {
        menuButonlari.forEach(b -> b.getStyleClass().remove("secili"));
        buton.getStyleClass().add("secili");
        UiYardimci.calistir(() -> {
            ScrollPane kaydirma = new ScrollPane(oge.sayfa.get().getGorunum());
            kaydirma.setFitToWidth(true);
            kaydirma.setFitToHeight(true);
            icerikAlani.getChildren().setAll(kaydirma);
        });
    }

    private void bildirimSayisiniGuncelle() {
        if (bildirimButonu != null) {
            int okunmamis = bildirimService.okunmamisSayisi();
            bildirimButonu.setText(okunmamis > 0 ? "Bildirimler (" + okunmamis + ")" : "Bildirimler");
        }
    }
}
