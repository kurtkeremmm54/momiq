package com.momiq.denetleyici;

import com.momiq.dto.MaddeIstegi;
import com.momiq.model.KontrolMaddesi;
import com.momiq.servis.ListeServisi;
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

/** Kontrol listeleri. */
@RestController
@RequestMapping("/api/listeler")
public class ListeDenetleyicisi {

    private final ListeServisi listeServisi;

    public ListeDenetleyicisi(ListeServisi listeServisi) {
        this.listeServisi = listeServisi;
    }

    @GetMapping
    public List<KontrolMaddesi> listele() {
        return listeServisi.listele();
    }

    @PostMapping
    public KontrolMaddesi ekle(@Valid @RequestBody MaddeIstegi istek) {
        return listeServisi.ekle(istek);
    }

    @PutMapping("/{id}")
    public KontrolMaddesi guncelle(@PathVariable Long id, @Valid @RequestBody MaddeIstegi istek) {
        return listeServisi.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    public void sil(@PathVariable Long id) {
        listeServisi.sil(id);
    }
}
