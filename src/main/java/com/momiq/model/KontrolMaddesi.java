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
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Hastane çantası, doğum planı veya doktor soruları listesindeki bir madde. */
@Entity
@Table(name = "kontrol_listeleri")
public class KontrolMaddesi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kullanici kullanici;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ListeTuru tur;

    @Convert(converter = MetinSifreleyici.class)
    @Column(columnDefinition = "text")
    private String metin;

    @Column(nullable = false)
    private boolean tamamlandi;

    public Long getId() {
        return id;
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }

    public ListeTuru getTur() {
        return tur;
    }

    public void setTur(ListeTuru tur) {
        this.tur = tur;
    }

    public String getMetin() {
        return metin;
    }

    public void setMetin(String metin) {
        this.metin = metin;
    }

    public boolean isTamamlandi() {
        return tamamlandi;
    }

    public void setTamamlandi(boolean tamamlandi) {
        this.tamamlandi = tamamlandi;
    }
}
