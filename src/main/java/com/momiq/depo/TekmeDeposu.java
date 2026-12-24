package com.momiq.depo;

import com.momiq.model.Kullanici;
import com.momiq.model.TekmeOturumu;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Hareket sayım oturumu sorguları. */
public interface TekmeDeposu extends JpaRepository<TekmeOturumu, Long> {

    Optional<TekmeOturumu> findByIdAndKullanici(Long id, Kullanici kullanici);

    Optional<TekmeOturumu> findFirstByKullaniciAndBitisIsNull(Kullanici kullanici);

    List<TekmeOturumu> findByKullaniciOrderByBaslangicDesc(Kullanici kullanici);

    void deleteByKullanici(Kullanici kullanici);
}
