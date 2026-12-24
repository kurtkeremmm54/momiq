package com.momiq.servis;

import com.momiq.depo.GebelikDeposu;
import com.momiq.depo.GunlukDurumDeposu;
import com.momiq.depo.KiloDeposu;
import com.momiq.depo.KullaniciDeposu;
import com.momiq.depo.NotDeposu;
import com.momiq.depo.RandevuDeposu;
import com.momiq.depo.TekmeDeposu;
import com.momiq.model.GebelikBilgisi;
import com.momiq.model.GunlukDurum;
import com.momiq.model.HareketTuru;
import com.momiq.model.KiloKaydi;
import com.momiq.model.KisiselNot;
import com.momiq.model.Kullanici;
import com.momiq.model.Randevu;
import com.momiq.model.RandevuTuru;
import com.momiq.model.RuhHali;
import com.momiq.model.TekmeKaydi;
import com.momiq.model.TekmeOturumu;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Örnek verilerle dolu, geçici demo hesapları. Buradaki bütün kayıtlar uydurmadır. */
@Service
@Transactional
public class DemoServisi {

    private static final int DEMO_HAFTASI = 26;

    private final KullaniciServisi kullaniciServisi;
    private final ListeServisi listeServisi;
    private final KullaniciDeposu kullaniciDeposu;
    private final GebelikDeposu gebelikDeposu;
    private final KiloDeposu kiloDeposu;
    private final TekmeDeposu tekmeDeposu;
    private final RandevuDeposu randevuDeposu;
    private final NotDeposu notDeposu;
    private final GunlukDurumDeposu gunlukDeposu;
    private final Clock saat;

    public DemoServisi(KullaniciServisi kullaniciServisi, ListeServisi listeServisi, KullaniciDeposu kullaniciDeposu,
            GebelikDeposu gebelikDeposu, KiloDeposu kiloDeposu, TekmeDeposu tekmeDeposu,
            RandevuDeposu randevuDeposu, NotDeposu notDeposu, GunlukDurumDeposu gunlukDeposu, Clock saat) {
        this.kullaniciServisi = kullaniciServisi;
        this.listeServisi = listeServisi;
        this.kullaniciDeposu = kullaniciDeposu;
        this.gebelikDeposu = gebelikDeposu;
        this.kiloDeposu = kiloDeposu;
        this.tekmeDeposu = tekmeDeposu;
        this.randevuDeposu = randevuDeposu;
        this.notDeposu = notDeposu;
        this.gunlukDeposu = gunlukDeposu;
        this.saat = saat;
    }

    /** Yeni bir demo hesabı açar. Şifre yalnızca hemen ardından yapılan otomatik giriş için kullanılır. */
    public Kullanici demoHesabiAc(String geciciSifre) {
        String eposta = "demo-" + UUID.randomUUID() + "@demo.invalid";
        Kullanici kullanici = kullaniciServisi.olustur("Deniz (Demo)", eposta, geciciSifre, true);
        LocalDate bugun = LocalDate.now(saat);

        GebelikBilgisi gebelik = new GebelikBilgisi();
        gebelik.setKullanici(kullanici);
        gebelik.setTahminiDogumTarihi(bugun.minusDays(DEMO_HAFTASI * 7L + 3).plusDays(GebelikServisi.GEBELIK_SURESI_GUN));
        gebelikDeposu.save(gebelik);

        listeServisi.onerileriEkle(kullanici);
        ornekKilolar(kullanici, bugun);
        ornekOturumlar(kullanici, bugun);
        ornekRandevu(kullanici, "Ebe izlemi (örnek)", RandevuTuru.EBE, bugun.plusDays(4).atTime(10, 30), "Aile Sağlığı Merkezi");
        ornekRandevu(kullanici, "Doktor kontrolü (örnek)", RandevuTuru.DOKTOR, bugun.plusDays(16).atTime(14, 0), "Kadın Doğum Polikliniği");
        ornekRandevu(kullanici, "Ultrason (örnek)", RandevuTuru.DOKTOR, bugun.minusDays(20).atTime(9, 15), "Kadın Doğum Polikliniği");
        ornekNot(kullanici, "İsim fikirleri (örnek)", "Deniz, Defne, Ege, Ada");
        ornekNot(kullanici, "Bugün aklımda kalanlar (örnek)", "Akşam yürüyüşü iyi geldi. Doğum hazırlık sınıfının saatlerini sor.");

        GunlukDurum durum = new GunlukDurum();
        durum.setKullanici(kullanici);
        durum.setTarih(bugun.minusDays(1));
        durum.setRuhHali(RuhHali.HUZURLU);
        gunlukDeposu.save(durum);
        return kullanici;
    }

    /** Bir günden eski demo hesaplarını saat başı temizler. */
    @Scheduled(cron = "0 0 * * * *")
    public void eskiDemolariSil() {
        kullaniciDeposu.deleteAll(
                kullaniciDeposu.findByDemoTrueAndKayitTarihiBefore(LocalDateTime.now(saat).minusDays(1)));
    }

    private void ornekKilolar(Kullanici kullanici, LocalDate bugun) {
        String[] degerler = { "61.4", "61.2", "61.9", "62.6", "63.1", "64.0", "64.4", "65.3" };
        for (int i = 0; i < degerler.length; i++) {
            KiloKaydi kayit = new KiloKaydi();
            kayit.setKullanici(kullanici);
            kayit.setTarih(bugun.minusWeeks((degerler.length - 1 - i) * 2L));
            kayit.setKilo(new BigDecimal(degerler[i]));
            kiloDeposu.save(kayit);
        }
    }

    private void ornekOturumlar(Kullanici kullanici, LocalDate bugun) {
        int[][] oturumlar = { { 1, 21, 7 }, { 2, 20, 9 }, { 4, 14, 5 }, { 5, 21, 8 }, { 7, 9, 4 } }; // gün önce, saat, adet
        for (int[] bilgi : oturumlar) {
            TekmeOturumu oturum = new TekmeOturumu();
            oturum.setKullanici(kullanici);
            oturum.setBaslangic(bugun.minusDays(bilgi[0]).atTime(bilgi[1], 10));
            oturum.setBitis(oturum.getBaslangic().plusMinutes(bilgi[2] * 5L + 3));
            for (int i = 0; i < bilgi[2]; i++) {
                TekmeKaydi kayit = new TekmeKaydi();
                kayit.setOturum(oturum);
                kayit.setZaman(oturum.getBaslangic().plusMinutes(i * 5L + 1));
                kayit.setTur(HareketTuru.values()[i % 3]);
                oturum.getKayitlar().add(kayit);
            }
            tekmeDeposu.save(oturum);
        }
    }

    private void ornekRandevu(Kullanici kullanici, String baslik, RandevuTuru tur, LocalDateTime zaman, String yer) {
        Randevu randevu = new Randevu();
        randevu.setKullanici(kullanici);
        randevu.setBaslik(baslik);
        randevu.setTur(tur);
        randevu.setTarihSaat(zaman);
        randevu.setYer(yer);
        randevu.setHatirlatmaDakika(60);
        randevuDeposu.save(randevu);
    }

    private void ornekNot(Kullanici kullanici, String baslik, String metin) {
        KisiselNot not = new KisiselNot();
        not.setKullanici(kullanici);
        not.setBaslik(baslik);
        not.setMetin(metin);
        not.setGuncellenme(LocalDateTime.now(saat));
        notDeposu.save(not);
    }
}
