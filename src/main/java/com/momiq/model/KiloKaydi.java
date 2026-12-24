package com.momiq.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.momiq.ayar.MetinSifreleyici;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Kilo günlüğündeki bir kayıt. */
@Entity
@Table(name = "kilo_kayitlari")
public class KiloKaydi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kullanici kullanici;

    @Column(nullable = false)
    private LocalDate tarih;

    // Her zaman kilogram olarak saklanır; libre yalnızca ekranda gösterilir.
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal kilo;

    @Convert(converter = MetinSifreleyici.class)
    @Column(columnDefinition = "text")
    private String aciklama;

    public Long getId() {
        return id;
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public void setTarih(LocalDate tarih) {
        this.tarih = tarih;
    }

    public BigDecimal getKilo() {
        return kilo;
    }

    public void setKilo(BigDecimal kilo) {
        this.kilo = kilo;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }
}
