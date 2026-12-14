package com.aracservis.service;

import com.aracservis.config.OturumYoneticisi;
import com.aracservis.dao.AracDao;
import com.aracservis.dao.IsEmriDao;
import com.aracservis.dao.KullaniciDao;
import com.aracservis.dao.RandevuDao;
import com.aracservis.model.RandevuDurumu;
import com.aracservis.model.Rol;
import com.aracservis.model.Yetki;
import com.aracservis.util.TarihUtil;

import java.util.Map;

/** Yönetici özet ekranı için sayısal bilgiler. */
public class RaporService {

    private final KullaniciDao kullaniciDao = new KullaniciDao();
    private final AracDao aracDao = new AracDao();
    private final RandevuDao randevuDao = new RandevuDao();
    private final IsEmriDao isEmriDao = new IsEmriDao();

    /** Özet ekranında gösterilen değerler. */
    public static class Ozet {
        public int musteriSayisi;
        public int personelSayisi;
        public int aracSayisi;
        public int bugunkuRandevuSayisi;
        public int onayBekleyenRandevuSayisi;
        public double toplamCiro;
        public Map<String, Integer> isEmriDurumSayilari;
        public Map<String, Integer> personelBazindaTamamlanan;
    }

    public Ozet ozetGetir() {
        OturumYoneticisi.getInstance().yetkiKontrol(Yetki.OZET_RAPOR_GORUNTULEME);
        Ozet ozet = new Ozet();
        ozet.musteriSayisi = kullaniciDao.rolSayisi(Rol.MUSTERI);
        ozet.personelSayisi = kullaniciDao.rolSayisi(Rol.PERSONEL);
        ozet.aracSayisi = aracDao.toplamSayi();
        ozet.bugunkuRandevuSayisi = randevuDao.tariheGoreSayi(TarihUtil.bugun());
        ozet.onayBekleyenRandevuSayisi = randevuDao.durumaGoreSayi(RandevuDurumu.BEKLIYOR);
        ozet.toplamCiro = isEmriDao.toplamCiro();
        ozet.isEmriDurumSayilari = isEmriDao.durumaGoreSayilar();
        ozet.personelBazindaTamamlanan = isEmriDao.personelBazindaTamamlananlar();
        return ozet;
    }
}
