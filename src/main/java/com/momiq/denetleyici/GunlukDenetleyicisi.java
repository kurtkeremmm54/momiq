package com.momiq.denetleyici;

import com.momiq.dto.GunlukIstegi;
import com.momiq.model.GunlukDurum;
import com.momiq.servis.GunlukServisi;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Bugünün ruh hâli ve belirti kaydı. */
@RestController
@RequestMapping("/api/gunluk/bugun")
public class GunlukDenetleyicisi {

    private final GunlukServisi gunlukServisi;

    public GunlukDenetleyicisi(GunlukServisi gunlukServisi) {
        this.gunlukServisi = gunlukServisi;
    }

    @GetMapping
    public GunlukDurum getir() {
        return gunlukServisi.bugun();
    }

    @PutMapping
    public GunlukDurum kaydet(@Valid @RequestBody GunlukIstegi istek) {
        return gunlukServisi.bugunuKaydet(istek);
    }

    @DeleteMapping
    public void sil() {
        gunlukServisi.bugunuSil();
    }
}
