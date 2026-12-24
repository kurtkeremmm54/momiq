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
import java.time.LocalDateTime;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Doktor, ebe veya başka bir randevu. */
@Entity
@Table(name = "randevular")
public class Randevu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kullanici kullanici;

    @Column(nullable = false, length = 120)
    private String baslik;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RandevuTuru tur;

    @Column(nullable = false)
    private LocalDateTime tarihSaat;

    @Column(length = 150)
    private String yer;

    @Convert(converter = MetinSifreleyici.class)
    @Column(columnDefinition = "text")
    private String aciklama;

    // Boşsa hatırlatma istenmemiştir.
    private Integer hatirlatmaDakika;

    @Column(nullable = false)
    private boolean hatirlatildi;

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

    public RandevuTuru getTur() {
        return tur;
    }

    public void setTur(RandevuTuru tur) {
        this.tur = tur;
    }

    public LocalDateTime getTarihSaat() {
        return tarihSaat;
    }

    public void setTarihSaat(LocalDateTime tarihSaat) {
        this.tarihSaat = tarihSaat;
    }

    public String getYer() {
        return yer;
    }

    public void setYer(String yer) {
        this.yer = yer;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public Integer getHatirlatmaDakika() {
        return hatirlatmaDakika;
    }

    public void setHatirlatmaDakika(Integer hatirlatmaDakika) {
        this.hatirlatmaDakika = hatirlatmaDakika;
    }

    public boolean isHatirlatildi() {
        return hatirlatildi;
    }

    public void setHatirlatildi(boolean hatirlatildi) {
        this.hatirlatildi = hatirlatildi;
    }
}
