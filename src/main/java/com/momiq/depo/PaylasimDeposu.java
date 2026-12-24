package com.momiq.depo;

import com.momiq.model.Kullanici;
import com.momiq.model.PaylasimIzni;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Paylaşım izni sorguları. */
public interface PaylasimDeposu extends JpaRepository<PaylasimIzni, Long> {

    List<PaylasimIzni> findBySahipOrderById(Kullanici sahip);

    Optional<PaylasimIzni> findByIdAndSahip(Long id, Kullanici sahip);

    List<PaylasimIzni> findByIzleyiciOrderById(Kullanici izleyici);

    Optional<PaylasimIzni> findByIdAndIzleyici(Long id, Kullanici izleyici);

    Optional<PaylasimIzni> findByDavetKodu(String davetKodu);

    void deleteBySahip(Kullanici sahip);
}
