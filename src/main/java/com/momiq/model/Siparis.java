package com.momiq.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Kullanıcının verdiği sipariş ve ödeme durumu. Kart bilgisi hiçbir zaman burada tutulmaz. */
@Entity
@Table(name = "siparisler")
public class Siparis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kullanici kullanici;

    @OneToMany(mappedBy = "siparis", cascade = CascadeType.ALL)
    private List<SiparisUrun> urunler = new ArrayList<>();

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal toplamTutar;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SiparisDurumu durum = SiparisDurumu.BEKLIYOR;

    @Column(nullable = false)
    private LocalDateTime olusturma;

    // iyzico'nun bu ödeme formuna verdiği tek kullanımlık numara. Ödeme sonucu bununla sorulur.
    @JsonIgnore
    @Column(unique = true, length = 100)
    private String token;

    // Ödeme başarılıysa iyzico'daki ödeme numarası.
    @Column(length = 50)
    private String iyzicoNo;

    // Ödeme başarılıysa Premium'un bittiği an.
    private LocalDateTime premiumBitis;

    /** iyzico'ya gönderilen sipariş numarası. */
    @JsonIgnore
    public String getSiparisNo() {
        return "MOMIQ-" + id;
    }

    public Long getId() {
        return id;
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }

    public List<SiparisUrun> getUrunler() {
        return urunler;
    }

    public BigDecimal getToplamTutar() {
        return toplamTutar;
    }

    public void setToplamTutar(BigDecimal toplamTutar) {
        this.toplamTutar = toplamTutar;
    }

    public SiparisDurumu getDurum() {
        return durum;
    }

    public void setDurum(SiparisDurumu durum) {
        this.durum = durum;
    }

    public LocalDateTime getOlusturma() {
        return olusturma;
    }

    public void setOlusturma(LocalDateTime olusturma) {
        this.olusturma = olusturma;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getIyzicoNo() {
        return iyzicoNo;
    }

    public void setIyzicoNo(String iyzicoNo) {
        this.iyzicoNo = iyzicoNo;
    }

    public LocalDateTime getPremiumBitis() {
        return premiumBitis;
    }

    public void setPremiumBitis(LocalDateTime premiumBitis) {
        this.premiumBitis = premiumBitis;
    }
}
