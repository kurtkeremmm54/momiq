package com.momiq.denetleyici;

import com.momiq.dto.AktifOturum;
import com.momiq.dto.HareketIstegi;
import com.momiq.model.TekmeOturumu;
import com.momiq.servis.TekmeServisi;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Hareket sayım oturumları. */
@RestController
@RequestMapping("/api/tekme-oturumlari")
public class TekmeDenetleyicisi {

    private final TekmeServisi tekmeServisi;

    public TekmeDenetleyicisi(TekmeServisi tekmeServisi) {
        this.tekmeServisi = tekmeServisi;
    }

    @GetMapping
    public List<TekmeOturumu> gecmis() {
        return tekmeServisi.gecmis();
    }

    @GetMapping("/aktif")
    public AktifOturum aktif() {
        return tekmeServisi.aktifOturum();
    }

    @PostMapping
    public AktifOturum baslat() {
        return tekmeServisi.baslat();
    }

    @PostMapping("/{id}/hareketler")
    public TekmeOturumu hareketEkle(@PathVariable Long id, @Valid @RequestBody HareketIstegi istek) {
        return tekmeServisi.hareketEkle(id, istek.tur());
    }

    @DeleteMapping("/{id}/hareketler/son")
    public TekmeOturumu sonHareketiSil(@PathVariable Long id) {
        return tekmeServisi.sonHareketiSil(id);
    }

    @PostMapping("/{id}/bitir")
    public TekmeOturumu bitir(@PathVariable Long id) {
        return tekmeServisi.bitir(id);
    }

    @DeleteMapping("/{id}")
    public void sil(@PathVariable Long id) {
        tekmeServisi.sil(id);
    }
}
