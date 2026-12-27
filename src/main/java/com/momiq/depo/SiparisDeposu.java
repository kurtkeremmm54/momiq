package com.momiq.depo;

import com.momiq.model.Kullanici;
import com.momiq.model.Siparis;
import com.momiq.model.SiparisDurumu;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

/** Sipariş sorguları. */
public interface SiparisDeposu extends JpaRepository<Siparis, Long> {

    /** Satırı kilitler: aynı ödemenin sonucu iki kez gelirse Premium iki kez eklenmez. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Siparis> findByToken(String token);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Siparis> findByIdAndKullanici(Long id, Kullanici kullanici);

    List<Siparis> findByKullaniciOrderByIdDesc(Kullanici kullanici);

    Optional<Siparis> findFirstByKullaniciAndDurumOrderByPremiumBitisDesc(Kullanici kullanici, SiparisDurumu durum);
}
