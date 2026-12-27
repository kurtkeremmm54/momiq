package com.momiq.servis;

import com.momiq.depo.SiparisDeposu;
import com.momiq.dto.OdemeFormu;
import com.momiq.model.Kullanici;
import com.momiq.model.Siparis;
import com.momiq.model.SiparisDurumu;
import com.momiq.model.SiparisUrun;
import com.momiq.servis.OdemeServisi.OdemeSonucu;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Premium siparişi: siparişi kaydeder, ödeme formunu ister ve ödeme sonucunu işler. */
@Service
@Transactional
public class SiparisServisi {

    /** Tek siparişte alınabilecek dönem sayısı. */
    private static final int EN_COK_ADET = 6;

    private final SiparisDeposu siparisDeposu;
    private final KullaniciServisi kullaniciServisi;
    private final OdemeServisi odemeServisi;
    private final Clock saat;
    private final BigDecimal fiyat;
    private final int gun;

    public SiparisServisi(SiparisDeposu siparisDeposu, KullaniciServisi kullaniciServisi, OdemeServisi odemeServisi,
            Clock saat, @Value("${momiq.premium.fiyat}") BigDecimal fiyat, @Value("${momiq.premium.gun}") int gun) {
        this.siparisDeposu = siparisDeposu;
        this.kullaniciServisi = kullaniciServisi;
        this.odemeServisi = odemeServisi;
        this.saat = saat;
        this.fiyat = fiyat;
        this.gun = gun;
    }

    public List<Siparis> siparisler() {
        return siparisDeposu.findByKullaniciOrderByIdDesc(kullaniciServisi.aktifKullanici());
    }

    /** Siparişi "bekliyor" olarak kaydeder ve iyzico'dan ödeme formunu alır. */
    public OdemeFormu siparisVer(int adet, String donusAdresi, String dil) {
        if (!odemeServisi.acikMi()) {
            throw new IslemHatasi(HttpStatus.SERVICE_UNAVAILABLE, "hata.odemeKapali");
        }
        if (adet < 1 || adet > EN_COK_ADET) {
            throw IslemHatasi.gecersiz("hata.adet");
        }
        Kullanici kullanici = kullaniciServisi.aktifKullanici();
        if (premiumBitisi(kullanici).isPresent()) {
            throw new IslemHatasi(HttpStatus.CONFLICT, "hata.premiumVar");
        }

        Siparis siparis = new Siparis();
        siparis.setKullanici(kullanici);
        siparis.setOlusturma(LocalDateTime.now(saat));
        SiparisUrun urun = new SiparisUrun();
        urun.setSiparis(siparis);
        urun.setUrunAdi("Momiq Premium (" + gun + " gün)");
        urun.setAdet(adet);
        urun.setBirimFiyat(fiyat);
        siparis.getUrunler().add(urun);
        siparis.setToplamTutar(urun.getAraToplam());
        siparisDeposu.save(siparis);

        // Form alınamazsa hata fırlatılır ve yukarıdaki sipariş de geri alınır.
        OdemeFormu form = odemeServisi.formOlustur(siparis, donusAdresi, dil)
                .orElseThrow(() -> new IslemHatasi(HttpStatus.BAD_GATEWAY, "hata.odemeBaglanti"));
        siparis.setToken(form.token());
        return form;
    }

    /**
     * iyzico'dan dönünce çalışır. Tarayıcıdan yalnızca token alınır; ödemenin yapılıp yapılmadığı
     * iyzico'ya sorulur. Bilinmeyen token için iyzico'ya hiç gidilmez.
     */
    public SiparisDurumu sonucuIsle(String token) {
        return siparisDeposu.findByToken(token).map(this::sonucuGuncelle).orElse(SiparisDurumu.BASARISIZ);
    }

    /** Kullanıcı ödemeyi bitirip sayfaya dönmeden çıktıysa sonucu sonradan kontrol eder. */
    public SiparisDurumu yenidenKontrolEt(Long siparisId) {
        return siparisDeposu.findByIdAndKullanici(siparisId, kullaniciServisi.aktifKullanici())
                .map(this::sonucuGuncelle)
                .orElseThrow(IslemHatasi::bulunamadi);
    }

    /** Premium'un bittiği an; üyelik yoksa veya süresi dolduysa boştur. */
    public Optional<LocalDateTime> premiumBitisi(Kullanici kullanici) {
        return siparisDeposu.findFirstByKullaniciAndDurumOrderByPremiumBitisDesc(kullanici, SiparisDurumu.BASARILI)
                .map(Siparis::getPremiumBitis)
                .filter(bitis -> bitis.isAfter(LocalDateTime.now(saat)));
    }

    private SiparisDurumu sonucuGuncelle(Siparis siparis) {
        if (siparis.getDurum() == SiparisDurumu.BASARILI) {
            return SiparisDurumu.BASARILI; // Sonuç daha önce işlendi.
        }
        OdemeSonucu sonuc = odemeServisi.sonucuSor(siparis).orElse(null);
        if (sonuc == null) {
            return SiparisDurumu.BEKLIYOR;
        }
        if (sonuc.durum() == SiparisDurumu.BASARILI) {
            boolean ayniSiparis = siparis.getSiparisNo().equals(sonuc.siparisNo())
                    && sonuc.tutar() != null && siparis.getToplamTutar().compareTo(sonuc.tutar()) == 0;
            if (!ayniSiparis) {
                return SiparisDurumu.BEKLIYOR;
            }
            int toplamGun = siparis.getUrunler().stream().mapToInt(SiparisUrun::getAdet).sum() * gun;
            LocalDateTime baslangic = premiumBitisi(siparis.getKullanici()).orElse(LocalDateTime.now(saat));
            siparis.setPremiumBitis(baslangic.plusDays(toplamGun));
            siparis.setIyzicoNo(sonuc.iyzicoNo());
        }
        siparis.setDurum(sonuc.durum());
        return sonuc.durum();
    }
}
