package com.momiq.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Bir gebelik haftasının gelişim içeriği. Bütün kullanıcılar için ortaktır. */
@Entity
@Table(name = "bebek_gelisimleri")
public class BebekGelisim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private int hafta;

    // 19. haftaya kadar baştan popoya, 20. haftadan itibaren baştan topuğa ölçülür.
    @Column(precision = 4, scale = 1)
    private BigDecimal boyCm;

    @Column(length = 60)
    private String benzetme;

    @Column(nullable = false, length = 1000)
    private String gelisim;

    @Column(nullable = false, length = 1000)
    private String anneDegisimleri;

    @Column(nullable = false, length = 1000)
    private String hazirlik;

    @Column(nullable = false, length = 200)
    private String kaynakAdi;

    @Column(nullable = false, length = 300)
    private String kaynakAdresi;

    // Boşsa içerik henüz bir uzman tarafından incelenmemiştir; ekranda böyle belirtilir.
    @Column(length = 100)
    private String inceleyenUzmanRolu;

    @Column(nullable = false)
    private LocalDate sonGozdenGecirme;

    public Long getId() {
        return id;
    }

    public int getHafta() {
        return hafta;
    }

    public void setHafta(int hafta) {
        this.hafta = hafta;
    }

    public BigDecimal getBoyCm() {
        return boyCm;
    }

    public void setBoyCm(BigDecimal boyCm) {
        this.boyCm = boyCm;
    }

    public String getBenzetme() {
        return benzetme;
    }

    public void setBenzetme(String benzetme) {
        this.benzetme = benzetme;
    }

    public String getGelisim() {
        return gelisim;
    }

    public void setGelisim(String gelisim) {
        this.gelisim = gelisim;
    }

    public String getAnneDegisimleri() {
        return anneDegisimleri;
    }

    public void setAnneDegisimleri(String anneDegisimleri) {
        this.anneDegisimleri = anneDegisimleri;
    }

    public String getHazirlik() {
        return hazirlik;
    }

    public void setHazirlik(String hazirlik) {
        this.hazirlik = hazirlik;
    }

    public String getKaynakAdi() {
        return kaynakAdi;
    }

    public void setKaynakAdi(String kaynakAdi) {
        this.kaynakAdi = kaynakAdi;
    }

    public String getKaynakAdresi() {
        return kaynakAdresi;
    }

    public void setKaynakAdresi(String kaynakAdresi) {
        this.kaynakAdresi = kaynakAdresi;
    }

    public String getInceleyenUzmanRolu() {
        return inceleyenUzmanRolu;
    }

    public void setInceleyenUzmanRolu(String inceleyenUzmanRolu) {
        this.inceleyenUzmanRolu = inceleyenUzmanRolu;
    }

    public LocalDate getSonGozdenGecirme() {
        return sonGozdenGecirme;
    }

    public void setSonGozdenGecirme(LocalDate sonGozdenGecirme) {
        this.sonGozdenGecirme = sonGozdenGecirme;
    }
}
