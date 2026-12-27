package com.momiq.denetleyici;

import com.momiq.dto.OdemeFormu;
import com.momiq.servis.IslemHatasi;
import com.momiq.servis.SiparisServisi;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Ödeme sayfasını açar ve iyzico'nun ödeme sonunda gönderdiği isteği karşılar. */
@Controller
public class OdemeDenetleyicisi {

    // Diğer sayfalarda yalnızca Momiq'in kendi dosyaları çalışır. Bu sayfada iyzico'nun formuna da izin verilir.
    private static final String IYZICO = " https://*.iyzipay.com https://*.iyzico.com";
    private static final String ICERIK_POLITIKASI = "default-src 'self'; script-src 'self' 'nonce-%s'" + IYZICO
            + "; style-src 'self' 'unsafe-inline'" + IYZICO + "; img-src 'self' data:" + IYZICO
            + "; font-src 'self' data:" + IYZICO + "; connect-src 'self'" + IYZICO
            + "; frame-src https:; form-action 'self' https:; object-src 'none'; base-uri 'self'; frame-ancestors 'none'";

    private final SiparisServisi siparisServisi;

    public OdemeDenetleyicisi(SiparisServisi siparisServisi) {
        this.siparisServisi = siparisServisi;
    }

    /** Siparişi oluşturur, iyzico'dan gelen formu odeme.html sayfasına ekler. */
    @PostMapping("/odeme")
    public String odeme(@RequestParam(defaultValue = "1") int adet, Locale dil, Model model, HttpServletResponse yanit) {
        String donusAdresi = ServletUriComponentsBuilder.fromCurrentContextPath().path("/odeme/sonuc").toUriString();
        OdemeFormu form = siparisServisi.siparisVer(adet, donusAdresi, "en".equals(dil.getLanguage()) ? "en" : "tr");

        // Tek kullanımlık kod: sayfada yalnızca iyzico'dan gelen bu betikler çalışabilir.
        String tekKullanimlik = UUID.randomUUID().toString();
        yanit.setHeader("Content-Security-Policy", ICERIK_POLITIKASI.formatted(tekKullanimlik));
        model.addAttribute("siparis", form.siparis());
        model.addAttribute("sayfaAdresi", form.sayfaAdresi());
        model.addAttribute("formIcerigi", form.formIcerigi().replace("<script", "<script nonce=\"" + tekKullanimlik + "\""));
        return "odeme";
    }

    /**
     * Ödeme bitince iyzico tarayıcıyı buraya gönderir. İstek başka bir siteden gelebilir ve o zaman
     * tarayıcı oturum çerezini eklemez; bu yüzden adres girişsiz çalışır ve sipariş token ile bulunur.
     */
    @PostMapping("/odeme/sonuc")
    public String sonuc(@RequestParam(defaultValue = "") String token) {
        return "redirect:/premium?odeme=" + siparisServisi.sonucuIsle(token);
    }

    @ExceptionHandler(IslemHatasi.class)
    public String odemeBaslamadi() {
        return "redirect:/premium?odeme=HATA";
    }
}
