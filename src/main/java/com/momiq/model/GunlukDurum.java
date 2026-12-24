package com.momiq.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.momiq.ayar.MetinSifreleyici;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** İsteğe bağlı günlük ruh hâli ve belirti kaydı. Her gün için en fazla bir kayıt vardır. */
@Entity
@Table(name = "gunluk_durumlar",
        uniqueConstraints = @UniqueConstraint(columnNames = { "kullanici_id", "tarih" }))
public class GunlukDurum {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kullanici kullanici;

    @Column(nullable = false)
    private LocalDate tarih;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private RuhHali ruhHali;

    // Virgülle ayrılmış belirti kodları, örneğin: BULANTI,YORGUNLUK
    @Convert(converter = MetinSifreleyici.class)
    @Column(columnDefinition = "text")
    private String belirtiler;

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

    public RuhHali getRuhHali() {
        return ruhHali;
    }

    public void setRuhHali(RuhHali ruhHali) {
        this.ruhHali = ruhHali;
    }

    public String getBelirtiler() {
        return belirtiler;
    }

    public void setBelirtiler(String belirtiler) {
        this.belirtiler = belirtiler;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }
}
