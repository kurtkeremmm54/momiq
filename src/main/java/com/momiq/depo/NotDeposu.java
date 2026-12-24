package com.momiq.depo;

import com.momiq.model.KisiselNot;
import com.momiq.model.Kullanici;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Kişisel not sorguları. */
public interface NotDeposu extends JpaRepository<KisiselNot, Long> {

    Optional<KisiselNot> findByIdAndKullanici(Long id, Kullanici kullanici);

    List<KisiselNot> findByKullaniciOrderByGuncellenmeDesc(Kullanici kullanici);

    void deleteByKullanici(Kullanici kullanici);
}
