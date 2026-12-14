package com.aracservis.ui.view;

import com.aracservis.service.RandevuService;
import com.aracservis.ui.UiYardimci;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;

/**
 * Randevu saati seçimi. Seçilen gün için her saat diliminin boş kontenjanını gösterir;
 * dolu veya geçmiş saatler seçilemez.
 */
public class SaatSecici extends ComboBox<SaatSecici.Secenek> {

    /** Bir saat dilimi ve o dilimdeki boş yer sayısı. */
    public static final class Secenek {
        final String saat;
        final int bosYer;

        Secenek(String saat, int bosYer) {
            this.saat = saat;
            this.bosYer = bosYer;
        }

        boolean secilebilir() {
            return bosYer > 0;
        }

        @Override
        public String toString() {
            return saat + (bosYer > 0 ? "   (" + bosYer + " yer boş)" : "   (dolu)");
        }
    }

    private final RandevuService randevuService = new RandevuService();

    public SaatSecici() {
        setPromptText("Önce tarih seçiniz");
        setMaxWidth(Double.MAX_VALUE);
        setCellFactory(liste -> new ListCell<>() {
            @Override
            protected void updateItem(Secenek secenek, boolean bos) {
                super.updateItem(secenek, bos);
                setText(bos || secenek == null ? null : secenek.toString());
                setDisable(!bos && secenek != null && !secenek.secilebilir());
            }
        });
    }

    /** Verilen günün saatlerini yükler. Güncellenen randevu kendi yerini dolu saymasın diye hariç tutulur. */
    public void yukle(LocalDate tarih, int haricRandevuId) {
        getItems().clear();
        if (tarih == null) {
            return;
        }
        UiYardimci.calistir(() -> {
            Map<String, Integer> kontenjan = randevuService.bosKontenjanlar(tarih, haricRandevuId);
            kontenjan.forEach((saat, bos) -> {
                boolean gecmisSaat = tarih.equals(LocalDate.now()) && !LocalTime.parse(saat).isAfter(LocalTime.now());
                getItems().add(new Secenek(saat, gecmisSaat ? 0 : bos));
            });
        });
        setPromptText(getItems().stream().anyMatch(Secenek::secilebilir) ? "Saat seçiniz" : "Bu gün için boş saat yok");
    }

    public String getSeciliSaat() {
        Secenek s = getValue();
        return s == null ? null : s.saat;
    }

    public void saatSec(String saat) {
        getItems().stream().filter(s -> s.saat.equals(saat)).findFirst().ifPresent(this::setValue);
    }
}
