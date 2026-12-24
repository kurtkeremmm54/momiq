package com.momiq.servis;

import com.momiq.depo.BildirimAyariDeposu;
import com.momiq.depo.RandevuDeposu;
import com.momiq.dto.Bildirim;
import com.momiq.dto.BildirimIstegi;
import com.momiq.dto.GebelikOzeti;
import com.momiq.model.BildirimAyari;
import com.momiq.model.GebelikDurumu;
import com.momiq.model.Kullanici;
import com.momiq.model.Randevu;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Bildirim tercihleri ve o anda gösterilmesi gereken hatırlatmalar. */
@Service
@Transactional
public class BildirimServisi {

    private final BildirimAyariDeposu ayarDeposu;
    private final RandevuDeposu randevuDeposu;
    private final GebelikServisi gebelikServisi;
    private final KullaniciServisi kullaniciServisi;
    private final Clock saat;

    public BildirimServisi(BildirimAyariDeposu ayarDeposu, RandevuDeposu randevuDeposu,
            GebelikServisi gebelikServisi, KullaniciServisi kullaniciServisi, Clock saat) {
        this.ayarDeposu = ayarDeposu;
        this.randevuDeposu = randevuDeposu;
        this.gebelikServisi = gebelikServisi;
        this.kullaniciServisi = kullaniciServisi;
        this.saat = saat;
    }

    public BildirimAyari ayarlar() {
        return ayarDeposu.findByKullanici(kullaniciServisi.aktifKullanici()).orElseThrow(IslemHatasi::bulunamadi);
    }

    public BildirimAyari kaydet(BildirimIstegi istek) {
        BildirimAyari ayar = ayarlar();
        ayar.setBildirimlerAcik(istek.bildirimlerAcik());
        ayar.setRandevuHatirlatma(istek.randevuHatirlatma());
        ayar.setHaftalikOzet(istek.haftalikOzet());
        ayar.setGunlukHatirlatma(istek.gunlukHatirlatma());
        ayar.setGunlukSaat(istek.gunlukSaat());
        ayar.setSessizBaslangic(istek.sessizBaslangic());
        ayar.setSessizBitis(istek.sessizBitis());
        if (istek.susturSaat() != null) {
            ayar.setSusturmaBitis(istek.susturSaat() == 0 ? null
                    : LocalDateTime.now(saat).plusHours(istek.susturSaat()));
        }
        return ayar;
    }

    /** Şu an gösterilmesi gereken hatırlatmaları döndürür ve bir daha gösterilmemeleri için işaretler. */
    public List<Bildirim> bekleyenler() {
        Kullanici kullanici = kullaniciServisi.aktifKullanici();
        BildirimAyari ayar = ayarlar();
        LocalDateTime simdi = LocalDateTime.now(saat);
        List<Bildirim> bildirimler = new ArrayList<>();
        if (!gosterilebilir(ayar, simdi)) {
            return bildirimler;
        }

        if (ayar.isRandevuHatirlatma() && randevuZamaniGeldi(kullanici, simdi)) {
            bildirimler.add(new Bildirim("RANDEVU", "/randevular"));
        }

        // Gebelikle ilgili hatırlatmalar yalnızca takip sürerken gösterilir.
        Optional<GebelikOzeti> ozet = gebelikServisi.ozetVarsa(kullanici)
                .filter(gebelik -> gebelik.durum() == GebelikDurumu.DEVAM_EDIYOR);
        if (ozet.isPresent()) {
            int hafta = ozet.get().hafta();
            if (ayar.isHaftalikOzet() && ayar.getSonBildirilenHafta() != null
                    && ayar.getSonBildirilenHafta() != hafta) {
                bildirimler.add(new Bildirim("HAFTALIK", "/gelisim"));
            }
            ayar.setSonBildirilenHafta(hafta);

            boolean gunlukVakti = !simdi.toLocalTime().isBefore(ayar.getGunlukSaat());
            if (ayar.isGunlukHatirlatma() && gunlukVakti
                    && !simdi.toLocalDate().equals(ayar.getSonGunlukBildirim())) {
                bildirimler.add(new Bildirim("GUNLUK", "/ana-sayfa#gunluk"));
                ayar.setSonGunlukBildirim(simdi.toLocalDate());
            }
        }
        return bildirimler;
    }

    private boolean gosterilebilir(BildirimAyari ayar, LocalDateTime simdi) {
        boolean susturuldu = ayar.getSusturmaBitis() != null && simdi.isBefore(ayar.getSusturmaBitis());
        return ayar.isBildirimlerAcik() && !susturuldu
                && !sessizSaatte(simdi.toLocalTime(), ayar.getSessizBaslangic(), ayar.getSessizBitis());
    }

    /** Sessiz aralık gece yarısını geçebilir (örneğin 22:00 - 08:00). */
    static boolean sessizSaatte(LocalTime simdi, LocalTime baslangic, LocalTime bitis) {
        if (baslangic.equals(bitis)) {
            return false;
        }
        if (baslangic.isBefore(bitis)) {
            return !simdi.isBefore(baslangic) && simdi.isBefore(bitis);
        }
        return !simdi.isBefore(baslangic) || simdi.isBefore(bitis);
    }

    private boolean randevuZamaniGeldi(Kullanici kullanici, LocalDateTime simdi) {
        boolean bulundu = false;
        for (Randevu randevu : randevuDeposu.findByKullaniciOrderByTarihSaat(kullanici)) {
            if (randevu.isHatirlatildi() || randevu.getHatirlatmaDakika() == null) {
                continue;
            }
            LocalDateTime hatirlatmaZamani = randevu.getTarihSaat().minusMinutes(randevu.getHatirlatmaDakika());
            if (!simdi.isBefore(hatirlatmaZamani) && simdi.isBefore(randevu.getTarihSaat())) {
                randevu.setHatirlatildi(true);
                bulundu = true;
            }
        }
        return bulundu;
    }
}
