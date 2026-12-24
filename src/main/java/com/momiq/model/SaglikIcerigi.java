package com.momiq.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** Asistanın yanıt verirken kullanabildiği, kaynağı belli bilgi metni. */
@Entity
@Table(name = "saglik_icerikleri")
public class SaglikIcerigi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String baslik;

    @Column(nullable = false, length = 2000)
    private String metin;

    // Virgülle ayrılmış, küçük harfli ve Türkçe karaktersiz kelimeler.
    @Column(nullable = false, length = 500)
    private String anahtarKelimeler;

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

    public String getAnahtarKelimeler() {
        return anahtarKelimeler;
    }

    public void setAnahtarKelimeler(String anahtarKelimeler) {
        this.anahtarKelimeler = anahtarKelimeler;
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
