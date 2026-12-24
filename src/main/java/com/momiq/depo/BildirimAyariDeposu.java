package com.momiq.depo;

import com.momiq.model.BildirimAyari;
import com.momiq.model.Kullanici;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Bildirim tercihi sorguları. */
public interface BildirimAyariDeposu extends JpaRepository<BildirimAyari, Long> {

    Optional<BildirimAyari> findByKullanici(Kullanici kullanici);

    void deleteByKullanici(Kullanici kullanici);
}
