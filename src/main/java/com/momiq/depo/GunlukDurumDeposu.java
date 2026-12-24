package com.momiq.depo;

import com.momiq.model.GunlukDurum;
import com.momiq.model.Kullanici;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Günlük durum sorguları. */
public interface GunlukDurumDeposu extends JpaRepository<GunlukDurum, Long> {

    Optional<GunlukDurum> findByKullaniciAndTarih(Kullanici kullanici, LocalDate tarih);

    List<GunlukDurum> findByKullaniciOrderByTarihDesc(Kullanici kullanici);

    void deleteByKullanici(Kullanici kullanici);
}
