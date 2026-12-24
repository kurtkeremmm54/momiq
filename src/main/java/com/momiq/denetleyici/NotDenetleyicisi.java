package com.momiq.denetleyici;

import com.momiq.dto.NotIstegi;
import com.momiq.model.KisiselNot;
import com.momiq.servis.NotServisi;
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

/** Kişisel notlar. */
@RestController
@RequestMapping("/api/notlar")
public class NotDenetleyicisi {

    private final NotServisi notServisi;

    public NotDenetleyicisi(NotServisi notServisi) {
        this.notServisi = notServisi;
    }

    @GetMapping
    public List<KisiselNot> listele() {
        return notServisi.listele();
    }

    @PostMapping
    public KisiselNot ekle(@Valid @RequestBody NotIstegi istek) {
        return notServisi.ekle(istek);
    }

    @PutMapping("/{id}")
    public KisiselNot guncelle(@PathVariable Long id, @Valid @RequestBody NotIstegi istek) {
        return notServisi.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    public void sil(@PathVariable Long id) {
        notServisi.sil(id);
    }
}
