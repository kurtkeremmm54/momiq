package com.momiq.servis;

import com.momiq.depo.KiloDeposu;
import com.momiq.depo.NotDeposu;
import com.momiq.depo.PaylasimDeposu;
import com.momiq.depo.RandevuDeposu;
import com.momiq.dto.GebelikOzeti;
import com.momiq.dto.PaylasilanBilgi;
import com.momiq.dto.PaylasimIstegi;
import com.momiq.model.GebelikDurumu;
import com.momiq.model.Kullanici;
import com.momiq.model.PaylasimIzni;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Yakınlara verilen salt okunur izinler. */
@Service
@Transactional
public class PaylasimServisi {

    // Birbirine benzeyen karakterler (0/O, 1/I) kodda kullanılmaz.
    private static final String KOD_HARFLERI = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int KOD_UZUNLUGU = 10;
    private static final int KOD_GECERLILIK_GUN = 7;

    private final PaylasimDeposu paylasimDeposu;
    private final RandevuDeposu randevuDeposu;
    private final KiloDeposu kiloDeposu;
    private final NotDeposu notDeposu;
    private final GebelikServisi gebelikServisi;
    private final KullaniciServisi kullaniciServisi;
    private final Clock saat;
    private final SecureRandom rastgele = new SecureRandom();

    public PaylasimServisi(PaylasimDeposu paylasimDeposu, RandevuDeposu randevuDeposu, KiloDeposu kiloDeposu,
            NotDeposu notDeposu, GebelikServisi gebelikServisi, KullaniciServisi kullaniciServisi, Clock saat) {
        this.paylasimDeposu = paylasimDeposu;
        this.randevuDeposu = randevuDeposu;
        this.kiloDeposu = kiloDeposu;
        this.notDeposu = notDeposu;
        this.gebelikServisi = gebelikServisi;
        this.kullaniciServisi = kullaniciServisi;
        this.saat = saat;
    }

    public List<PaylasimIzni> verdigimIzinler() {
        return paylasimDeposu.findBySahipOrderById(kullaniciServisi.aktifKullanici());
    }

    /** Yeni izin oluşturur. Yakın, dönen tek kullanımlık kodu kendi hesabında girer. */
    public PaylasimIzni ekle(PaylasimIstegi istek) {
        PaylasimIzni izin = new PaylasimIzni();
        izin.setSahip(kullaniciServisi.aktifKullanici());
        izin.setDavetKodu(kodUret());
        izin.setKodSonTarihi(LocalDateTime.now(saat).plusDays(KOD_GECERLILIK_GUN));
        return doldurVeKaydet(izin, istek);
    }

    public PaylasimIzni guncelle(Long id, PaylasimIstegi istek) {
        return doldurVeKaydet(verdigimIzin(id), istek);
    }

    /** İptal edilince yakın hiçbir bilgiye erişemez. */
    public void iptalEt(Long id) {
        paylasimDeposu.delete(verdigimIzin(id));
    }

    public PaylasilanBilgi koduKullan(String kod) {
        Kullanici izleyici = kullaniciServisi.aktifKullanici();
        PaylasimIzni izin = paylasimDeposu.findByDavetKodu(kod.trim().toUpperCase(Locale.ROOT))
                .filter(aday -> aday.getKodSonTarihi().isAfter(LocalDateTime.now(saat)))
                .orElseThrow(() -> IslemHatasi.gecersiz("hata.kod"));
        if (izin.getSahip().getId().equals(izleyici.getId())) {
            throw IslemHatasi.gecersiz("hata.kendiKodun");
        }
        izin.setIzleyici(izleyici);
        izin.setDavetKodu(null);
        izin.setKodSonTarihi(null);
        return bilgiyeCevir(izin);
    }

    /** Başkalarının bu kullanıcıyla paylaştığı bilgiler. */
    public List<PaylasilanBilgi> benimlePaylasilanlar() {
        return paylasimDeposu.findByIzleyiciOrderById(kullaniciServisi.aktifKullanici()).stream()
                .map(this::bilgiyeCevir)
                .toList();
    }

    /** Yakın, kendisine verilen erişimden vazgeçebilir. */
    public void paylasimdanAyril(Long id) {
        PaylasimIzni izin = paylasimDeposu.findByIdAndIzleyici(id, kullaniciServisi.aktifKullanici())
                .orElseThrow(IslemHatasi::bulunamadi);
        paylasimDeposu.delete(izin);
    }

    /** Yalnızca izin verilen alanları doldurur. Takip sürmüyorsa neden belirtmeden hiçbir bilgi gösterilmez. */
    private PaylasilanBilgi bilgiyeCevir(PaylasimIzni izin) {
        Kullanici sahip = izin.getSahip();
        Optional<GebelikOzeti> ozet = gebelikServisi.ozetVarsa(sahip)
                .filter(gebelik -> gebelik.durum() == GebelikDurumu.DEVAM_EDIYOR);
        if (ozet.isEmpty()) {
            return new PaylasilanBilgi(izin.getId(), sahip.getAd(), null, null, null, null);
        }

        PaylasilanBilgi.Hafta hafta = null;
        List<PaylasilanBilgi.PaylasilanRandevu> randevular = null;
        List<PaylasilanBilgi.PaylasilanKilo> kilolar = null;
        List<PaylasilanBilgi.PaylasilanNot> notlar = null;
        if (izin.isHaftaPaylas()) {
            hafta = new PaylasilanBilgi.Hafta(ozet.get().hafta(), ozet.get().gun(), ozet.get().kalanGun());
        }
        if (izin.isRandevuPaylas()) {
            LocalDateTime simdi = LocalDateTime.now(saat);
            randevular = randevuDeposu.findByKullaniciOrderByTarihSaat(sahip).stream()
                    .filter(randevu -> randevu.getTarihSaat().isAfter(simdi))
                    .map(r -> new PaylasilanBilgi.PaylasilanRandevu(r.getBaslik(), r.getTarihSaat(), r.getYer()))
                    .toList();
        }
        if (izin.isKiloPaylas()) {
            kilolar = kiloDeposu.findByKullaniciOrderByTarihAscIdAsc(sahip).stream()
                    .map(k -> new PaylasilanBilgi.PaylasilanKilo(k.getTarih(), k.getKilo()))
                    .toList();
        }
        if (izin.isNotPaylas()) {
            notlar = notDeposu.findByKullaniciOrderByGuncellenmeDesc(sahip).stream()
                    .map(n -> new PaylasilanBilgi.PaylasilanNot(n.getBaslik(), n.getMetin()))
                    .toList();
        }
        return new PaylasilanBilgi(izin.getId(), sahip.getAd(), hafta, randevular, kilolar, notlar);
    }

    private PaylasimIzni doldurVeKaydet(PaylasimIzni izin, PaylasimIstegi istek) {
        izin.setEtiket(istek.etiket().trim());
        izin.setHaftaPaylas(istek.haftaPaylas());
        izin.setRandevuPaylas(istek.randevuPaylas());
        izin.setKiloPaylas(istek.kiloPaylas());
        izin.setNotPaylas(istek.notPaylas());
        return paylasimDeposu.save(izin);
    }

    private PaylasimIzni verdigimIzin(Long id) {
        return paylasimDeposu.findByIdAndSahip(id, kullaniciServisi.aktifKullanici())
                .orElseThrow(IslemHatasi::bulunamadi);
    }

    private String kodUret() {
        StringBuilder kod = new StringBuilder();
        for (int i = 0; i < KOD_UZUNLUGU; i++) {
            kod.append(KOD_HARFLERI.charAt(rastgele.nextInt(KOD_HARFLERI.length())));
        }
        return kod.toString();
    }
}
