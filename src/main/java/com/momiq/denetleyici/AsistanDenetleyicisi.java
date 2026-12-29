package com.momiq.denetleyici;

import com.momiq.dto.AsistanYaniti;
import com.momiq.dto.SoruIstegi;
import com.momiq.servis.AsistanServisi;
import com.momiq.servis.KullaniciServisi;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Yapay zekâ asistanı ve kullanım onayı. */
@RestController
@RequestMapping("/api/asistan")
public class AsistanDenetleyicisi {

    private final AsistanServisi asistanServisi;
    private final KullaniciServisi kullaniciServisi;

    public AsistanDenetleyicisi(AsistanServisi asistanServisi, KullaniciServisi kullaniciServisi) {
        this.asistanServisi = asistanServisi;
        this.kullaniciServisi = kullaniciServisi;
        //github deneme
    }

    @PostMapping
    public AsistanYaniti sor(@Valid @RequestBody SoruIstegi istek) {
        return asistanServisi.yanitla(istek.soru());
    }

    @PutMapping("/onay")
    public void onayVer() {
        kullaniciServisi.yapayZekaOnayiniKaydet(true);
    }

    @DeleteMapping("/onay")
    public void onayiGeriAl() {
        kullaniciServisi.yapayZekaOnayiniKaydet(false);
    }
}
