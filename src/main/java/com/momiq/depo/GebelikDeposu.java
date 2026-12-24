package com.momiq.depo;

import com.momiq.model.GebelikBilgisi;
import com.momiq.model.Kullanici;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Gebelik bilgisi sorguları. */
public interface GebelikDeposu extends JpaRepository<GebelikBilgisi, Long> {

    Optional<GebelikBilgisi> findByKullanici(Kullanici kullanici);

    void deleteByKullanici(Kullanici kullanici);
}
