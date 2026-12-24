package com.momiq.denetleyici;

import com.momiq.dto.KiloIstegi;
import com.momiq.model.KiloKaydi;
import com.momiq.servis.KiloServisi;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Kilo günlüğü. */
@RestController
@RequestMapping("/api/kilolar")
public class KiloDenetleyicisi {

    private final KiloServisi kiloServisi;

    public KiloDenetleyicisi(KiloServisi kiloServisi) {
        this.kiloServisi = kiloServisi;
    }

    @GetMapping
    public List<KiloKaydi> listele() {
        return kiloServisi.listele();
    }

    @PostMapping
    public KiloKaydi ekle(@Valid @RequestBody KiloIstegi istek) {
        return kiloServisi.ekle(istek);
    }

    @PutMapping("/{id}")
    public KiloKaydi guncelle(@PathVariable Long id, @Valid @RequestBody KiloIstegi istek) {
        return kiloServisi.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    public void sil(@PathVariable Long id) {
        kiloServisi.sil(id);
    }
}
