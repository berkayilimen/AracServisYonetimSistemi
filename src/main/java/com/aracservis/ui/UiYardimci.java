package com.aracservis.ui;

import com.aracservis.config.AppConfig;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.exception.VeriErisimException;
import com.aracservis.exception.YetkisizErisimException;
import com.aracservis.util.TarihUtil;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Modality;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

/**
 * Ekranlarda tekrar eden işler: bilgi/hata mesajları, hata yakalama, tablo kolonları,
 * form düzeni ve tarih seçici.
 */
public final class UiYardimci {

    private UiYardimci() {
    }

    // ------------------------------------------------------------------
    // Mesajlar
    // ------------------------------------------------------------------

    public static void bilgi(String mesaj) {
        mesajGoster(Alert.AlertType.INFORMATION, "Bilgi", mesaj);
    }

    public static void uyari(String mesaj) {
        mesajGoster(Alert.AlertType.WARNING, "İşlem yapılamadı", mesaj);
    }

    public static void hata(String mesaj) {
        mesajGoster(Alert.AlertType.ERROR, "Hata", mesaj);
    }

    public static boolean onayla(String mesaj) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, mesaj, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Onay");
        alert.setHeaderText(null);
        sahiplikAyarla(alert);
        Optional<ButtonType> sonuc = alert.showAndWait();
        return sonuc.isPresent() && sonuc.get() == ButtonType.YES;
    }

    private static void mesajGoster(Alert.AlertType tur, String baslik, String mesaj) {
        Alert alert = new Alert(tur, mesaj, ButtonType.OK);
        alert.setTitle(baslik);
        alert.setHeaderText(null);
        sahiplikAyarla(alert);
        alert.showAndWait();
    }

    private static void sahiplikAyarla(Dialog<?> dialog) {
        if (Navigator.getStage() != null && Navigator.getStage().getScene() != null) {
            dialog.initOwner(Navigator.getStage());
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.getDialogPane().getStylesheets().addAll(Navigator.getStage().getScene().getStylesheets());
        }
    }

    // ------------------------------------------------------------------
    // Hata yakalama
    // ------------------------------------------------------------------

    /**
     * İşlemi çalıştırır; iş kuralı, yetki veya veritabanı hatası olursa kullanıcıya
     * uygun mesajı gösterir.
     *
     * @return işlem başarılıysa true
     */
    public static boolean calistir(Runnable islem) {
        try {
            islem.run();
            return true;
        } catch (IsKuraliException e) {
            uyari(e.getMessage());
        } catch (YetkisizErisimException e) {
            hata("Yetkisiz işlem: " + e.getMessage());
        } catch (VeriErisimException e) {
            hata(e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            hata("Beklenmeyen bir hata oluştu: " + e.getMessage());
        }
        return false;
    }

    public static boolean calistir(Runnable islem, String basariMesaji) {
        boolean basarili = calistir(islem);
        if (basarili && basariMesaji != null) {
            bilgi(basariMesaji);
        }
        return basarili;
    }

    // ------------------------------------------------------------------
    // Diyalog
    // ------------------------------------------------------------------

    /**
     * Form içeren bir diyalog gösterir. "Kaydet"e basıldığında onay işlemi çalışır;
     * işlem başarısız olursa (ör. iş kuralı hatası) diyalog açık kalır.
     */
    public static boolean dialogGoster(String baslik, String aciklama, Node icerik, BooleanSupplier onayIslemi) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(baslik);
        dialog.setHeaderText(aciklama);
        sahiplikAyarla(dialog);
        ButtonType kaydet = new ButtonType("Kaydet", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        ButtonType vazgec = new ButtonType("Vazgeç", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(kaydet, vazgec);
        dialog.getDialogPane().setContent(icerik);
        dialog.getDialogPane().lookupButton(kaydet).addEventFilter(ActionEvent.ACTION, olay -> {
            if (!onayIslemi.getAsBoolean()) {
                olay.consume(); // hata varsa pencere kapanmasın
            }
        });
        Optional<ButtonType> sonuc = dialog.showAndWait();
        return sonuc.isPresent() && sonuc.get() == kaydet;
    }

    /** Yalnızca bilgi gösteren (Kapat butonlu) diyalog. */
    public static void bilgiDialogu(String baslik, String aciklama, Node icerik) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(baslik);
        dialog.setHeaderText(aciklama);
        sahiplikAyarla(dialog);
        dialog.getDialogPane().getButtonTypes().add(new ButtonType("Kapat",
                javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE));
        dialog.getDialogPane().setContent(icerik);
        dialog.setResizable(true);
        dialog.showAndWait();
    }

    // ------------------------------------------------------------------
    // Bileşenler
    // ------------------------------------------------------------------

    public static <T> TableView<T> tablo() {
        TableView<T> tablo = new TableView<>();
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tablo.setPlaceholder(new Label("Gösterilecek kayıt bulunamadı."));
        return tablo;
    }

    public static <T> TableColumn<T, String> kolon(String baslik, Function<T, Object> deger) {
        TableColumn<T, String> kolon = new TableColumn<>(baslik);
        kolon.setCellValueFactory(veri -> {
            Object d = deger.apply(veri.getValue());
            return new ReadOnlyStringWrapper(d == null ? "" : d.toString());
        });
        return kolon;
    }

    public static <T> TableColumn<T, String> kolon(String baslik, Function<T, Object> deger, double genislik) {
        TableColumn<T, String> kolon = kolon(baslik, deger);
        kolon.setPrefWidth(genislik);
        return kolon;
    }

    public static GridPane formGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        ColumnConstraints etiket = new ColumnConstraints();
        etiket.setMinWidth(110);
        ColumnConstraints alan = new ColumnConstraints();
        alan.setHgrow(Priority.ALWAYS);
        alan.setMinWidth(200);
        grid.getColumnConstraints().addAll(etiket, alan);
        return grid;
    }

    public static void formSatiri(GridPane grid, int satir, String etiket, Node kontrol) {
        Label label = new Label(etiket);
        label.getStyleClass().add("form-etiket");
        grid.add(label, 0, satir);
        grid.add(kontrol, 1, satir);
    }

    public static Button buton(String metin, String stilSinifi, Runnable eylem) {
        Button buton = new Button(metin);
        if (stilSinifi != null) {
            buton.getStyleClass().add(stilSinifi);
        }
        buton.setOnAction(e -> eylem.run());
        return buton;
    }

    public static HBox butonSatiri(Node... dugmeler) {
        HBox kutu = new HBox(8, dugmeler);
        kutu.setAlignment(Pos.CENTER_LEFT);
        kutu.setPadding(new Insets(4, 0, 4, 0));
        return kutu;
    }

    public static Label bolumBasligi(String metin) {
        Label label = new Label(metin);
        label.getStyleClass().add("bolum-basligi");
        return label;
    }

    /** gg.aa.yyyy biçiminde tarih seçici. gecmisKapali ise geçmiş günler ve kapalı gün seçilemez. */
    public static DatePicker tarihSecici(boolean gecmisKapali) {
        DatePicker secici = new DatePicker();
        secici.setPromptText("gg.aa.yyyy");
        secici.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate tarih) {
                return tarih == null ? "" : tarih.format(TarihUtil.EKRAN_TARIH);
            }

            @Override
            public LocalDate fromString(String metin) {
                if (metin == null || metin.isBlank()) {
                    return null;
                }
                try {
                    return LocalDate.parse(metin.trim(), TarihUtil.EKRAN_TARIH);
                } catch (RuntimeException e) {
                    return null;
                }
            }
        });
        if (gecmisKapali) {
            secici.setDayCellFactory(dp -> new DateCell() {
                @Override
                public void updateItem(LocalDate gun, boolean bos) {
                    super.updateItem(gun, bos);
                    if (!bos && (gun.isBefore(LocalDate.now()) || gun.getDayOfWeek() == AppConfig.KAPALI_GUN)) {
                        setDisable(true);
                        getStyleClass().add("kapali-gun");
                    }
                }
            });
        }
        return secici;
    }
}
