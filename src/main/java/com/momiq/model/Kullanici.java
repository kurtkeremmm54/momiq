package com.momiq.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Uygulamaya kayıtlı kişi ve görünüm tercihleri. */
@Entity
@Table(name = "kullanicilar")
public class Kullanici {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String ad;

    @Column(nullable = false, unique = true, length = 120)
    private String eposta;

    // Şifrenin kendisi değil, BCrypt özeti saklanır.
    @JsonIgnore
    @Column(nullable = false, length = 100)
    private String sifre;

    // Demo hesapları 24 saat sonra silinir.
    @Column(nullable = false)
    private boolean demo;

    @Column(nullable = false)
    private LocalDateTime kayitTarihi;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private KiloBirimi kiloBirimi = KiloBirimi.KG;

    @Column(nullable = false, length = 5)
    private String dil = "tr";

    @Column(nullable = false)
    private boolean sadeGorunum;

    @Column(nullable = false)
    private boolean animasyonKapali;

    @Column(nullable = false)
    private boolean buyukYazi;

    // Kullanıcı açıkça izin vermeden asistan soru yanıtlamaz.
    @Column(nullable = false)
    private boolean yapayZekaOnayi;

    public Long getId() {
        return id;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getEposta() {
        return eposta;
    }

    public void setEposta(String eposta) {
        this.eposta = eposta;
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
    }

    public boolean isDemo() {
        return demo;
    }

    public void setDemo(boolean demo) {
        this.demo = demo;
    }

    public LocalDateTime getKayitTarihi() {
        return kayitTarihi;
    }

    public void setKayitTarihi(LocalDateTime kayitTarihi) {
        this.kayitTarihi = kayitTarihi;
    }

    public KiloBirimi getKiloBirimi() {
        return kiloBirimi;
    }

    public void setKiloBirimi(KiloBirimi kiloBirimi) {
        this.kiloBirimi = kiloBirimi;
    }

    public String getDil() {
        return dil;
    }

    public void setDil(String dil) {
        this.dil = dil;
    }

    public boolean isSadeGorunum() {
        return sadeGorunum;
    }

    public void setSadeGorunum(boolean sadeGorunum) {
        this.sadeGorunum = sadeGorunum;
    }

    public boolean isAnimasyonKapali() {
        return animasyonKapali;
    }

    public void setAnimasyonKapali(boolean animasyonKapali) {
        this.animasyonKapali = animasyonKapali;
    }

    public boolean isBuyukYazi() {
        return buyukYazi;
    }

    public void setBuyukYazi(boolean buyukYazi) {
        this.buyukYazi = buyukYazi;
    }

    public boolean isYapayZekaOnayi() {
        return yapayZekaOnayi;
    }

    public void setYapayZekaOnayi(boolean yapayZekaOnayi) {
        this.yapayZekaOnayi = yapayZekaOnayi;
    }
}
