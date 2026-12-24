package com.momiq.depo;

import com.momiq.model.KiloKaydi;
import com.momiq.model.Kullanici;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Kilo kaydı sorguları. */
public interface KiloDeposu extends JpaRepository<KiloKaydi, Long> {

    Optional<KiloKaydi> findByIdAndKullanici(Long id, Kullanici kullanici);

    List<KiloKaydi> findByKullaniciOrderByTarihAscIdAsc(Kullanici kullanici);

    void deleteByKullanici(Kullanici kullanici);
}
