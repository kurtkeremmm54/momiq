package com.momiq.denetleyici;

import com.momiq.dto.RandevuIstegi;
import com.momiq.model.Randevu;
import com.momiq.servis.RandevuServisi;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Randevular ve takvim dosyası. */
@RestController
@RequestMapping("/api/randevular")
public class RandevuDenetleyicisi {

    private final RandevuServisi randevuServisi;

    public RandevuDenetleyicisi(RandevuServisi randevuServisi) {
        this.randevuServisi = randevuServisi;
    }

    @GetMapping
    public List<Randevu> listele() {
        return randevuServisi.listele();
    }

    @PostMapping
    public Randevu ekle(@Valid @RequestBody RandevuIstegi istek) {
        return randevuServisi.ekle(istek);
    }

    @PutMapping("/{id}")
    public Randevu guncelle(@PathVariable Long id, @Valid @RequestBody RandevuIstegi istek) {
        return randevuServisi.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    public void sil(@PathVariable Long id) {
        randevuServisi.sil(id);
    }

    /** Kullanıcı isterse randevuyu kendi takvimine ekleyebilsin diye .ics dosyası indirir. */
    @GetMapping("/{id}/takvim")
    public ResponseEntity<String> takvim(@PathVariable Long id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "text/calendar;charset=UTF-8")
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"randevu.ics\"")
                .body(randevuServisi.takvimDosyasi(id));
    }
}
