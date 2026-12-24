package com.momiq.servis;

import com.momiq.depo.GunlukDurumDeposu;
import com.momiq.dto.GunlukIstegi;
import com.momiq.model.GunlukDurum;
import com.momiq.model.Kullanici;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** İsteğe bağlı günlük ruh hâli ve belirti kaydı. */
@Service
@Transactional
public class GunlukServisi {

    private final GunlukDurumDeposu gunlukDeposu;
    private final KullaniciServisi kullaniciServisi;
    private final Clock saat;

    public GunlukServisi(GunlukDurumDeposu gunlukDeposu, KullaniciServisi kullaniciServisi, Clock saat) {
        this.gunlukDeposu = gunlukDeposu;
        this.kullaniciServisi = kullaniciServisi;
        this.saat = saat;
    }

    /** Bugünün kaydını getirir; henüz yoksa boş (kaydedilmemiş) bir kayıt döner. */
    public GunlukDurum bugun() {
        Kullanici kullanici = kullaniciServisi.aktifKullanici();
        LocalDate tarih = LocalDate.now(saat);
        return gunlukDeposu.findByKullaniciAndTarih(kullanici, tarih).orElseGet(() -> {
            GunlukDurum yeni = new GunlukDurum();
            yeni.setKullanici(kullanici);
            yeni.setTarih(tarih);
            return yeni;
        });
    }

    public GunlukDurum bugunuKaydet(GunlukIstegi istek) {
        GunlukDurum durum = bugun();
        durum.setRuhHali(istek.ruhHali());
        durum.setBelirtiler(istek.belirtiler());
        durum.setAciklama(istek.aciklama());
        return gunlukDeposu.save(durum);
    }

    public void bugunuSil() {
        gunlukDeposu.findByKullaniciAndTarih(kullaniciServisi.aktifKullanici(), LocalDate.now(saat))
                .ifPresent(gunlukDeposu::delete);
    }
}
