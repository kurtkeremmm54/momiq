package com.momiq.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Kullanıcının gebelik bilgisi. Hafta saklanmaz, her seferinde tarihten hesaplanır. */
@Entity
@Table(name = "gebelik_bilgileri")
public class GebelikBilgisi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kullanici kullanici;

    @Column(nullable = false)
    private LocalDate tahminiDogumTarihi;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GebelikDurumu durum = GebelikDurumu.DEVAM_EDIYOR;

    private LocalDate durumTarihi;

    // İsteğe bağlı: uyarılarda "Ara" düğmesi olarak gösterilir.
    @Column(length = 20)
    private String saglikEkibiTelefonu;

    public Long getId() {
        return id;
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }

    public LocalDate getTahminiDogumTarihi() {
        return tahminiDogumTarihi;
    }

    public void setTahminiDogumTarihi(LocalDate tahminiDogumTarihi) {
        this.tahminiDogumTarihi = tahminiDogumTarihi;
    }

    public GebelikDurumu getDurum() {
        return durum;
    }

    public void setDurum(GebelikDurumu durum) {
        this.durum = durum;
    }

    public LocalDate getDurumTarihi() {
        return durumTarihi;
    }

    public void setDurumTarihi(LocalDate durumTarihi) {
        this.durumTarihi = durumTarihi;
    }

    public String getSaglikEkibiTelefonu() {
        return saglikEkibiTelefonu;
    }

    public void setSaglikEkibiTelefonu(String saglikEkibiTelefonu) {
        this.saglikEkibiTelefonu = saglikEkibiTelefonu;
    }
}
