package com.momiq.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Kullanıcının başlatıp bitirdiği bir hareket sayım oturumu. */
@Entity
@Table(name = "tekme_oturumlari")
public class TekmeOturumu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kullanici kullanici;

    @Column(nullable = false)
    private LocalDateTime baslangic;

    // Boşsa oturum hâlâ sürüyor demektir.
    private LocalDateTime bitis;

    @OneToMany(mappedBy = "oturum", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("zaman, id")
    private List<TekmeKaydi> kayitlar = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }

    public LocalDateTime getBaslangic() {
        return baslangic;
    }

    public void setBaslangic(LocalDateTime baslangic) {
        this.baslangic = baslangic;
    }

    public LocalDateTime getBitis() {
        return bitis;
    }

    public void setBitis(LocalDateTime bitis) {
        this.bitis = bitis;
    }

    public List<TekmeKaydi> getKayitlar() {
        return kayitlar;
    }

    public void setKayitlar(List<TekmeKaydi> kayitlar) {
        this.kayitlar = kayitlar;
    }
}
