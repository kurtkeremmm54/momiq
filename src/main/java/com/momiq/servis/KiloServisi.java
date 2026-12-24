package com.momiq.servis;

import com.momiq.depo.KiloDeposu;
import com.momiq.dto.KiloIstegi;
import com.momiq.model.KiloBirimi;
import com.momiq.model.KiloKaydi;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Kilo günlüğü. Değerler hakkında normal/anormal yorumu yapmaz. */
@Service
@Transactional
public class KiloServisi {

    private static final BigDecimal LIBRE_KG = new BigDecimal("0.45359237");
    // Yalnızca yazım hatalarını yakalayan geniş sınırlar; sağlık hedefi değildir.
    private static final BigDecimal EN_AZ = new BigDecimal("25");
    private static final BigDecimal EN_COK = new BigDecimal("350");

    private final KiloDeposu kiloDeposu;
    private final KullaniciServisi kullaniciServisi;
    private final Clock saat;

    public KiloServisi(KiloDeposu kiloDeposu, KullaniciServisi kullaniciServisi, Clock saat) {
        this.kiloDeposu = kiloDeposu;
        this.kullaniciServisi = kullaniciServisi;
        this.saat = saat;
    }

    public List<KiloKaydi> listele() {
        return kiloDeposu.findByKullaniciOrderByTarihAscIdAsc(kullaniciServisi.aktifKullanici());
    }

    public KiloKaydi ekle(KiloIstegi istek) {
        KiloKaydi kayit = new KiloKaydi();
        kayit.setKullanici(kullaniciServisi.aktifKullanici());
        return doldurVeKaydet(kayit, istek);
    }

    public KiloKaydi guncelle(Long id, KiloIstegi istek) {
        return doldurVeKaydet(bul(id), istek);
    }

    public void sil(Long id) {
        kiloDeposu.delete(bul(id));
    }

    private KiloKaydi doldurVeKaydet(KiloKaydi kayit, KiloIstegi istek) {
        BigDecimal kilo = istek.birim() == KiloBirimi.LB ? istek.deger().multiply(LIBRE_KG) : istek.deger();
        kilo = kilo.setScale(2, RoundingMode.HALF_UP);
        if (kilo.compareTo(EN_AZ) < 0 || kilo.compareTo(EN_COK) > 0) {
            throw IslemHatasi.gecersiz("hata.kilo");
        }
        if (istek.tarih().isAfter(LocalDate.now(saat))) {
            throw IslemHatasi.gecersiz("hata.gelecekTarih");
        }
        kayit.setTarih(istek.tarih());
        kayit.setKilo(kilo);
        kayit.setAciklama(istek.aciklama());
        return kiloDeposu.save(kayit);
    }

    private KiloKaydi bul(Long id) {
        return kiloDeposu.findByIdAndKullanici(id, kullaniciServisi.aktifKullanici())
                .orElseThrow(IslemHatasi::bulunamadi);
    }
}
