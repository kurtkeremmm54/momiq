package com.momiq.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Kullanıcının bir yakınına verdiği salt okunur izin. */
@Entity
@Table(name = "paylasim_izinleri")
public class PaylasimIzni {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kullanici sahip;

    // Davet kodu kullanılana kadar boştur.
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kullanici izleyici;

    @Column(nullable = false, length = 60)
    private String etiket;

    // Kod kullanılınca silinir, ikinci kez kullanılamaz.
    @Column(unique = true, length = 12)
    private String davetKodu;

    private LocalDateTime kodSonTarihi;

    @Column(nullable = false)
    private boolean haftaPaylas;

    @Column(nullable = false)
    private boolean randevuPaylas;

    @Column(nullable = false)
    private boolean kiloPaylas;

    @Column(nullable = false)
    private boolean notPaylas;

    public Long getId() {
        return id;
    }

    public Kullanici getSahip() {
        return sahip;
    }

    public void setSahip(Kullanici sahip) {
        this.sahip = sahip;
    }

    public Kullanici getIzleyici() {
        return izleyici;
    }

    public void setIzleyici(Kullanici izleyici) {
        this.izleyici = izleyici;
    }

    public String getEtiket() {
        return etiket;
    }

    public void setEtiket(String etiket) {
        this.etiket = etiket;
    }

    public String getDavetKodu() {
        return davetKodu;
    }

    public void setDavetKodu(String davetKodu) {
        this.davetKodu = davetKodu;
    }

    public LocalDateTime getKodSonTarihi() {
        return kodSonTarihi;
    }

    public void setKodSonTarihi(LocalDateTime kodSonTarihi) {
        this.kodSonTarihi = kodSonTarihi;
    }

    public boolean isHaftaPaylas() {
        return haftaPaylas;
    }

    public void setHaftaPaylas(boolean haftaPaylas) {
        this.haftaPaylas = haftaPaylas;
    }

    public boolean isRandevuPaylas() {
        return randevuPaylas;
    }

    public void setRandevuPaylas(boolean randevuPaylas) {
        this.randevuPaylas = randevuPaylas;
    }

    public boolean isKiloPaylas() {
        return kiloPaylas;
    }

    public void setKiloPaylas(boolean kiloPaylas) {
        this.kiloPaylas = kiloPaylas;
    }

    public boolean isNotPaylas() {
        return notPaylas;
    }

    public void setNotPaylas(boolean notPaylas) {
        this.notPaylas = notPaylas;
    }
}
