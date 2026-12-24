package com.momiq.depo;

import com.momiq.model.BebekGelisim;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Haftalık içerik sorguları. */
public interface BebekGelisimDeposu extends JpaRepository<BebekGelisim, Long> {

    Optional<BebekGelisim> findByHafta(int hafta);
}
