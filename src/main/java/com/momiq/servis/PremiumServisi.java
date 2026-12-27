package com.momiq.servis;

import com.momiq.depo.GunlukDurumDeposu;
import com.momiq.depo.KontrolListesiDeposu;
import com.momiq.depo.RandevuDeposu;
import com.momiq.dto.DoktorRaporu;
import com.momiq.dto.PremiumDurumu;
import com.momiq.model.Kullanici;
import com.momiq.model.ListeTuru;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Premium üyelik bilgisi ve yalnızca Premium üyelere açık olan doktor raporu. */
@Service
@Transactional
public class PremiumServisi {

    private static final int RAPOR_GUN_SAYISI = 14;

    private final SiparisServisi siparisServisi;
    private final OdemeServisi odemeServisi;
    private final RandevuDeposu randevuDeposu;
    private final KontrolListesiDeposu listeDeposu;
    private final GunlukDurumDeposu gunlukDeposu;
    private final KullaniciServisi kullaniciServisi;
    private final GebelikServisi gebelikServisi;
    private final Clock saat;
    private final BigDecimal fiyat;
    private final int gun;

    public PremiumServisi(SiparisServisi siparisServisi, OdemeServisi odemeServisi, RandevuDeposu randevuDeposu,
            KontrolListesiDeposu listeDeposu, GunlukDurumDeposu gunlukDeposu, KullaniciServisi kullaniciServisi,
            GebelikServisi gebelikServisi, Clock saat, @Value("${momiq.premium.fiyat}") BigDecimal fiyat,
            @Value("${momiq.premium.gun}") int gun) {
        this.siparisServisi = siparisServisi;
        this.odemeServisi = odemeServisi;
        this.randevuDeposu = randevuDeposu;
        this.listeDeposu = listeDeposu;
        this.gunlukDeposu = gunlukDeposu;
        this.kullaniciServisi = kullaniciServisi;
        this.gebelikServisi = gebelikServisi;
        this.saat = saat;
        this.fiyat = fiyat;
        this.gun = gun;
    }

    public PremiumDurumu durum() {
        LocalDateTime bitis = siparisServisi.premiumBitisi(kullaniciServisi.aktifKullanici()).orElse(null);
        return new PremiumDurumu(odemeServisi.acikMi(), bitis, fiyat, gun, siparisServisi.siparisler());
    }

    public boolean premiumVarMi() {
        return siparisServisi.premiumBitisi(kullaniciServisi.aktifKullanici()).isPresent();
    }

    public DoktorRaporu rapor() {
        if (!premiumVarMi()) {
            throw new IslemHatasi(HttpStatus.PAYMENT_REQUIRED, "hata.premiumGerekli");
        }
        Kullanici kullanici = kullaniciServisi.aktifKullanici();
        LocalDateTime simdi = LocalDateTime.now(saat);
        LocalDate ilkGun = simdi.toLocalDate().minusDays(RAPOR_GUN_SAYISI - 1);
        return new DoktorRaporu(
                gebelikServisi.ozetVarsa(kullanici).orElseThrow(IslemHatasi::bulunamadi),
                randevuDeposu.findByKullaniciOrderByTarihSaat(kullanici).stream()
                        .filter(randevu -> randevu.getTarihSaat().isAfter(simdi)).toList(),
                listeDeposu.findByKullaniciOrderById(kullanici).stream()
                        .filter(madde -> madde.getTur() == ListeTuru.DOKTOR_SORULARI && !madde.isTamamlandi()).toList(),
                gunlukDeposu.findByKullaniciOrderByTarihDesc(kullanici).stream()
                        .filter(gunluk -> !gunluk.getTarih().isBefore(ilkGun)).toList());
    }
}
