package com.momiq.depo;

import com.momiq.model.KontrolMaddesi;
import com.momiq.model.Kullanici;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Kontrol listesi sorguları. */
public interface KontrolListesiDeposu extends JpaRepository<KontrolMaddesi, Long> {

    Optional<KontrolMaddesi> findByIdAndKullanici(Long id, Kullanici kullanici);

    List<KontrolMaddesi> findByKullaniciOrderById(Kullanici kullanici);

    void deleteByKullanici(Kullanici kullanici);
}
