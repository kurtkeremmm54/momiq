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
import java.time.LocalDateTime;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Kullanıcının kişisel notu. Başlık ve metin şifreli saklanır. */
@Entity
@Table(name = "kisisel_notlar")
public class KisiselNot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kullanici kullanici;

    @Convert(converter = MetinSifreleyici.class)
    @Column(columnDefinition = "text")
    private String baslik;

    @Convert(converter = MetinSifreleyici.class)
    @Column(columnDefinition = "text")
    private String metin;

    @Column(nullable = false)
    private LocalDateTime guncellenme;

    public Long getId() {
        return id;
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }

    public String getBaslik() {
        return baslik;
    }

    public void setBaslik(String baslik) {
        this.baslik = baslik;
    }

    public String getMetin() {
        return metin;
    }

    public void setMetin(String metin) {
        this.metin = metin;
    }

    public LocalDateTime getGuncellenme() {
        return guncellenme;
    }

    public void setGuncellenme(LocalDateTime guncellenme) {
        this.guncellenme = guncellenme;
    }
}
