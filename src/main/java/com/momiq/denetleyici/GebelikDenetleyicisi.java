package com.momiq.denetleyici;

import com.momiq.dto.DurumIstegi;
import com.momiq.dto.GebelikIstegi;
import com.momiq.dto.GebelikOzeti;
import com.momiq.model.BebekGelisim;
import com.momiq.servis.GebelikServisi;
import com.momiq.servis.IslemHatasi;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Gebelik bilgisi ve haftalık gelişim içeriği. */
@RestController
public class GebelikDenetleyicisi {

    private final GebelikServisi gebelikServisi;

    public GebelikDenetleyicisi(GebelikServisi gebelikServisi) {
        this.gebelikServisi = gebelikServisi;
    }

    @GetMapping("/api/gebelik")
    public GebelikOzeti ozet() {
        return gebelikServisi.ozetVarsa().orElseThrow(IslemHatasi::bulunamadi);
    }

    @PutMapping("/api/gebelik")
    public GebelikOzeti kaydet(@Valid @RequestBody GebelikIstegi istek) {
        return gebelikServisi.kaydet(istek);
    }

    @PutMapping("/api/gebelik/durum")
    public GebelikOzeti durumDegistir(@Valid @RequestBody DurumIstegi istek) {
        return gebelikServisi.durumDegistir(istek.durum());
    }

    @GetMapping("/api/gelisim/{hafta}")
    public BebekGelisim haftaIcerigi(@PathVariable int hafta) {
        return gebelikServisi.haftaIcerigi(hafta);
    }
}
