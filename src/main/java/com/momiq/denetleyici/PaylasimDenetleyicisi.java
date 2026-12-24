package com.momiq.denetleyici;

import com.momiq.dto.KodIstegi;
import com.momiq.dto.PaylasilanBilgi;
import com.momiq.dto.PaylasimIstegi;
import com.momiq.model.PaylasimIzni;
import com.momiq.servis.PaylasimServisi;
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

/** Verilen izinler ve başkalarının bu kullanıcıyla paylaştığı bilgiler. */
@RestController
@RequestMapping("/api/paylasimlar")
public class PaylasimDenetleyicisi {

    private final PaylasimServisi paylasimServisi;

    public PaylasimDenetleyicisi(PaylasimServisi paylasimServisi) {
        this.paylasimServisi = paylasimServisi;
    }

    @GetMapping
    public List<PaylasimIzni> verdigimIzinler() {
        return paylasimServisi.verdigimIzinler();
    }

    @PostMapping
    public PaylasimIzni ekle(@Valid @RequestBody PaylasimIstegi istek) {
        return paylasimServisi.ekle(istek);
    }

    @PutMapping("/{id}")
    public PaylasimIzni guncelle(@PathVariable Long id, @Valid @RequestBody PaylasimIstegi istek) {
        return paylasimServisi.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    public void iptalEt(@PathVariable Long id) {
        paylasimServisi.iptalEt(id);
    }

    @PostMapping("/kod")
    public PaylasilanBilgi koduKullan(@Valid @RequestBody KodIstegi istek) {
        return paylasimServisi.koduKullan(istek.kod());
    }

    @GetMapping("/gelen")
    public List<PaylasilanBilgi> benimlePaylasilanlar() {
        return paylasimServisi.benimlePaylasilanlar();
    }

    @DeleteMapping("/gelen/{id}")
    public void paylasimdanAyril(@PathVariable Long id) {
        paylasimServisi.paylasimdanAyril(id);
    }
}
