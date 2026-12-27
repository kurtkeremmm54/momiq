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
import java.math.BigDecimal;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Siparişteki bir ürün. iyzico'ya sepet ürünü (BasketItem) olarak gönderilir. */
@Entity
@Table(name = "siparis_urunleri")
public class SiparisUrun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Siparis siparis;

    @Column(nullable = false, length = 100)
    private String urunAdi;

    @Column(nullable = false)
    private int adet;

    // Fiyat sonradan değişse bile sipariş anındaki fiyat burada kalır.
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal birimFiyat;

    public BigDecimal getAraToplam() {
        return birimFiyat.multiply(BigDecimal.valueOf(adet));
    }

    public Long getId() {
        return id;
    }

    public Siparis getSiparis() {
        return siparis;
    }

    public void setSiparis(Siparis siparis) {
        this.siparis = siparis;
    }

    public String getUrunAdi() {
        return urunAdi;
    }

    public void setUrunAdi(String urunAdi) {
        this.urunAdi = urunAdi;
    }

    public int getAdet() {
        return adet;
    }

    public void setAdet(int adet) {
        this.adet = adet;
    }

    public BigDecimal getBirimFiyat() {
        return birimFiyat;
    }

    public void setBirimFiyat(BigDecimal birimFiyat) {
        this.birimFiyat = birimFiyat;
    }
}
