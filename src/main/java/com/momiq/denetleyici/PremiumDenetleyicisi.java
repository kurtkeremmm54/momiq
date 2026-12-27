package com.momiq.denetleyici;

import com.momiq.dto.DoktorRaporu;
import com.momiq.dto.PremiumDurumu;
import com.momiq.model.SiparisDurumu;
import com.momiq.servis.PremiumServisi;
import com.momiq.servis.SiparisServisi;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Premium bilgisi, siparişler ve doktor raporu. */
@RestController
@RequestMapping("/api/premium")
public class PremiumDenetleyicisi {

    private final PremiumServisi premiumServisi;
    private final SiparisServisi siparisServisi;

    public PremiumDenetleyicisi(PremiumServisi premiumServisi, SiparisServisi siparisServisi) {
        this.premiumServisi = premiumServisi;
        this.siparisServisi = siparisServisi;
    }

    @GetMapping
    public PremiumDurumu durum() {
        return premiumServisi.durum();
    }

    @PostMapping("/siparisler/{id}/kontrol")
    public SiparisDurumu kontrolEt(@PathVariable Long id) {
        return siparisServisi.yenidenKontrolEt(id);
    }

    @GetMapping("/rapor")
    public DoktorRaporu rapor() {
        return premiumServisi.rapor();
    }
}
