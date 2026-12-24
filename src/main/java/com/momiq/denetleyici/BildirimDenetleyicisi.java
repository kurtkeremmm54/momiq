package com.momiq.denetleyici;

import com.momiq.dto.Bildirim;
import com.momiq.dto.BildirimIstegi;
import com.momiq.model.BildirimAyari;
import com.momiq.servis.BildirimServisi;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Bildirim tercihleri ve bekleyen hatırlatmalar. */
@RestController
@RequestMapping("/api/bildirimler")
public class BildirimDenetleyicisi {

    private final BildirimServisi bildirimServisi;

    public BildirimDenetleyicisi(BildirimServisi bildirimServisi) {
        this.bildirimServisi = bildirimServisi;
    }

    @GetMapping("/ayarlar")
    public BildirimAyari ayarlar() {
        return bildirimServisi.ayarlar();
    }

    @PutMapping("/ayarlar")
    public BildirimAyari kaydet(@Valid @RequestBody BildirimIstegi istek) {
        return bildirimServisi.kaydet(istek);
    }

    /** Açık olan sayfa dakikada bir çağırır. */
    @PostMapping("/bekleyenler")
    public List<Bildirim> bekleyenler() {
        return bildirimServisi.bekleyenler();
    }
}
