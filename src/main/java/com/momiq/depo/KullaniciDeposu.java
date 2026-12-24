package com.momiq.depo;

import com.momiq.model.Kullanici;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Kullanıcı sorguları. */
public interface KullaniciDeposu extends JpaRepository<Kullanici, Long> {

    Optional<Kullanici> findByEposta(String eposta);

    boolean existsByEposta(String eposta);

    List<Kullanici> findByDemoTrueAndKayitTarihiBefore(LocalDateTime tarih);
}
