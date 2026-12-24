package com.momiq.depo;

import com.momiq.model.Kullanici;
import com.momiq.model.Randevu;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Randevu sorguları. */
public interface RandevuDeposu extends JpaRepository<Randevu, Long> {

    Optional<Randevu> findByIdAndKullanici(Long id, Kullanici kullanici);

    List<Randevu> findByKullaniciOrderByTarihSaat(Kullanici kullanici);

    void deleteByKullanici(Kullanici kullanici);
}
