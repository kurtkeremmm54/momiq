package com.momiq.servis;

import com.momiq.depo.BebekGelisimDeposu;
import com.momiq.depo.BildirimAyariDeposu;
import com.momiq.depo.GebelikDeposu;
import com.momiq.dto.GebelikIstegi;
import com.momiq.dto.GebelikOzeti;
import com.momiq.model.BebekGelisim;
import com.momiq.model.GebelikBilgisi;
import com.momiq.model.GebelikDurumu;
import com.momiq.model.Kullanici;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Gebelik haftası hesabı, tarih ve durum değişiklikleri. */
@Service
@Transactional
public class GebelikServisi {

    /** Son adet tarihinden tahmini doğum tarihine kadar geçen süre: 40 hafta. */
    public static final int GEBELIK_SURESI_GUN = 280;
    private static final int EN_UZUN_SURE_GUN = 301; // 43 hafta
    public static final int SON_ICERIK_HAFTASI = 42;

    private final GebelikDeposu gebelikDeposu;
    private final BebekGelisimDeposu gelisimDeposu;
    private final BildirimAyariDeposu bildirimAyariDeposu;
    private final KullaniciServisi kullaniciServisi;
    private final ListeServisi listeServisi;
    private final Clock saat;

    public GebelikServisi(GebelikDeposu gebelikDeposu, BebekGelisimDeposu gelisimDeposu,
            BildirimAyariDeposu bildirimAyariDeposu, KullaniciServisi kullaniciServisi, ListeServisi listeServisi,
            Clock saat) {
        this.gebelikDeposu = gebelikDeposu;
        this.gelisimDeposu = gelisimDeposu;
        this.bildirimAyariDeposu = bildirimAyariDeposu;
        this.kullaniciServisi = kullaniciServisi;
        this.listeServisi = listeServisi;
        this.saat = saat;
    }

    /** Oturum açan kullanıcının özeti; kurulum yapılmadıysa boş döner. */
    public Optional<GebelikOzeti> ozetVarsa() {
        return ozetVarsa(kullaniciServisi.aktifKullanici());
    }

    public Optional<GebelikOzeti> ozetVarsa(Kullanici kullanici) {
        return gebelikDeposu.findByKullanici(kullanici).map(bilgi -> hesapla(bilgi, LocalDate.now(saat)));
    }

    /** Haftayı hesaplar: geçen gün sayısının 7'ye bölümü haftayı, kalanı günü verir. */
    public static GebelikOzeti hesapla(GebelikBilgisi bilgi, LocalDate bugun) {
        LocalDate dogum = bilgi.getTahminiDogumTarihi();
        LocalDate sonAdet = dogum.minusDays(GEBELIK_SURESI_GUN);
        int gecenGun = (int) Math.max(0, ChronoUnit.DAYS.between(sonAdet, bugun));
        int hafta = gecenGun / 7;
        int trimester = hafta < 13 ? 1 : hafta < 28 ? 2 : 3;
        int yuzde = Math.min(100, gecenGun * 100 / GEBELIK_SURESI_GUN);

        return new GebelikOzeti(hafta, gecenGun % 7, ChronoUnit.DAYS.between(bugun, dogum), trimester, yuzde,
                sonAdet, dogum, bilgi.getDurum(), bilgi.getSaglikEkibiTelefonu());
    }

    /** İlk kurulumu yapar veya tarihi günceller. */
    public GebelikOzeti kaydet(GebelikIstegi istek) {
        LocalDate bugun = LocalDate.now(saat);
        LocalDate dogum = dogumTarihiniBelirle(istek);
        LocalDate sonAdet = dogum.minusDays(GEBELIK_SURESI_GUN);
        if (sonAdet.isAfter(bugun) || sonAdet.isBefore(bugun.minusDays(EN_UZUN_SURE_GUN))) {
            throw IslemHatasi.gecersiz("hata.gebelikTarihi");
        }

        Kullanici kullanici = kullaniciServisi.aktifKullanici();
        GebelikBilgisi bilgi = gebelikDeposu.findByKullanici(kullanici).orElseGet(GebelikBilgisi::new);
        bilgi.setKullanici(kullanici);
        bilgi.setTahminiDogumTarihi(dogum);
        String telefon = istek.saglikEkibiTelefonu();
        bilgi.setSaglikEkibiTelefonu(telefon == null || telefon.isBlank() ? null : telefon.trim());
        boolean ilkKurulum = bilgi.getId() == null;
        gebelikDeposu.save(bilgi);
        if (ilkKurulum) {
            listeServisi.onerileriEkle(kullanici);
        }
        return hesapla(bilgi, bugun);
    }

    private LocalDate dogumTarihiniBelirle(GebelikIstegi istek) {
        // Doktorun belirlediği tarih varsa her zaman o geçerlidir.
        if (istek.tahminiDogumTarihi() != null) {
            return istek.tahminiDogumTarihi();
        }
        if (istek.sonAdetTarihi() != null) {
            return istek.sonAdetTarihi().plusDays(GEBELIK_SURESI_GUN);
        }
        throw IslemHatasi.gecersiz("hata.gebelikTarihiGerekli");
    }

    /** Durum değişince bildirimler kapanır; yeniden açmak yalnızca kullanıcının elindedir. */
    public GebelikOzeti durumDegistir(GebelikDurumu yeniDurum) {
        Kullanici kullanici = kullaniciServisi.aktifKullanici();
        GebelikBilgisi bilgi = gebelikDeposu.findByKullanici(kullanici).orElseThrow(IslemHatasi::bulunamadi);
        LocalDate bugun = LocalDate.now(saat);
        if (bilgi.getDurum() != yeniDurum) {
            bilgi.setDurum(yeniDurum);
            bilgi.setDurumTarihi(bugun);
            bildirimAyariDeposu.findByKullanici(kullanici).ifPresent(ayar -> ayar.setBildirimlerAcik(false));
        }
        return hesapla(bilgi, bugun);
    }

    /** İstenen haftanın içeriğini getirir; aralık dışındaki değerleri en yakın haftaya çeker. */
    public BebekGelisim haftaIcerigi(int hafta) {
        int gecerliHafta = Math.max(1, Math.min(SON_ICERIK_HAFTASI, hafta));
        return gelisimDeposu.findByHafta(gecerliHafta).orElseThrow(IslemHatasi::bulunamadi);
    }
}
