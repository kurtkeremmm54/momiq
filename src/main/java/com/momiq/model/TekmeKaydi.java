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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Bir oturum içinde kaydedilen tek hareket. */
@Entity
@Table(name = "tekme_kayitlari")
public class TekmeKaydi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private TekmeOturumu oturum;

    @Column(nullable = false)
    private LocalDateTime zaman;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private HareketTuru tur;

    public Long getId() {
        return id;
    }

    public TekmeOturumu getOturum() {
        return oturum;
    }

    public void setOturum(TekmeOturumu oturum) {
        this.oturum = oturum;
    }

    public LocalDateTime getZaman() {
        return zaman;
    }

    public void setZaman(LocalDateTime zaman) {
        this.zaman = zaman;
    }

    public HareketTuru getTur() {
        return tur;
    }

    public void setTur(HareketTuru tur) {
        this.tur = tur;
    }
}
