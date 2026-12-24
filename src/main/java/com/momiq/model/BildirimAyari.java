package com.momiq.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Kullanıcının bildirim tercihleri. Bildirimler ilk başta kapalıdır. */
@Entity
@Table(name = "bildirim_ayarlari")
public class BildirimAyari {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kullanici kullanici;

    @Column(nullable = false)
    private boolean bildirimlerAcik;

    @Column(nullable = false)
    private boolean randevuHatirlatma = true;

    @Column(nullable = false)
    private boolean haftalikOzet = true;

    @Column(nullable = false)
    private boolean gunlukHatirlatma;

    @Column(nullable = false)
    private LocalTime gunlukSaat = LocalTime.of(20, 0);

    @Column(nullable = false)
    private LocalTime sessizBaslangic = LocalTime.of(22, 0);

    @Column(nullable = false)
    private LocalTime sessizBitis = LocalTime.of(8, 0);

    // Bu zamana kadar hiçbir bildirim gösterilmez.
    private LocalDateTime susturmaBitis;

    // Aynı bildirimi iki kez göstermemek için tutulur.
    @JsonIgnore
    private Integer sonBildirilenHafta;

    @JsonIgnore
    private LocalDate sonGunlukBildirim;

    public Long getId() {
        return id;
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }

    public boolean isBildirimlerAcik() {
        return bildirimlerAcik;
    }

    public void setBildirimlerAcik(boolean bildirimlerAcik) {
        this.bildirimlerAcik = bildirimlerAcik;
    }

    public boolean isRandevuHatirlatma() {
        return randevuHatirlatma;
    }

    public void setRandevuHatirlatma(boolean randevuHatirlatma) {
        this.randevuHatirlatma = randevuHatirlatma;
    }

    public boolean isHaftalikOzet() {
        return haftalikOzet;
    }

    public void setHaftalikOzet(boolean haftalikOzet) {
        this.haftalikOzet = haftalikOzet;
    }

    public boolean isGunlukHatirlatma() {
        return gunlukHatirlatma;
    }

    public void setGunlukHatirlatma(boolean gunlukHatirlatma) {
        this.gunlukHatirlatma = gunlukHatirlatma;
    }

    public LocalTime getGunlukSaat() {
        return gunlukSaat;
    }

    public void setGunlukSaat(LocalTime gunlukSaat) {
        this.gunlukSaat = gunlukSaat;
    }

    public LocalTime getSessizBaslangic() {
        return sessizBaslangic;
    }

    public void setSessizBaslangic(LocalTime sessizBaslangic) {
        this.sessizBaslangic = sessizBaslangic;
    }

    public LocalTime getSessizBitis() {
        return sessizBitis;
    }

    public void setSessizBitis(LocalTime sessizBitis) {
        this.sessizBitis = sessizBitis;
    }

    public LocalDateTime getSusturmaBitis() {
        return susturmaBitis;
    }

    public void setSusturmaBitis(LocalDateTime susturmaBitis) {
        this.susturmaBitis = susturmaBitis;
    }

    public Integer getSonBildirilenHafta() {
        return sonBildirilenHafta;
    }

    public void setSonBildirilenHafta(Integer sonBildirilenHafta) {
        this.sonBildirilenHafta = sonBildirilenHafta;
    }

    public LocalDate getSonGunlukBildirim() {
        return sonGunlukBildirim;
    }

    public void setSonGunlukBildirim(LocalDate sonGunlukBildirim) {
        this.sonGunlukBildirim = sonGunlukBildirim;
    }
}
