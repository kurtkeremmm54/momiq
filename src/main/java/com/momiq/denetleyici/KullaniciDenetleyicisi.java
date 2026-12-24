package com.momiq.denetleyici;

import com.momiq.dto.KayitIstegi;
import com.momiq.dto.SilmeIstegi;
import com.momiq.dto.TercihIstegi;
import com.momiq.model.Kullanici;
import com.momiq.servis.DemoServisi;
import com.momiq.servis.KullaniciServisi;
import com.momiq.servis.VeriServisi;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.LocaleResolver;

/** Kayıt, demo, tercihler, dışa aktarma ve silme. Giriş ve çıkışı Spring Security yürütür. */
@RestController
@RequestMapping("/api/hesap")
public class KullaniciDenetleyicisi {

    private final KullaniciServisi kullaniciServisi;
    private final DemoServisi demoServisi;
    private final VeriServisi veriServisi;
    private final LocaleResolver dilCozucu;

    public KullaniciDenetleyicisi(KullaniciServisi kullaniciServisi, DemoServisi demoServisi,
            VeriServisi veriServisi, LocaleResolver dilCozucu) {
        this.kullaniciServisi = kullaniciServisi;
        this.demoServisi = demoServisi;
        this.veriServisi = veriServisi;
        this.dilCozucu = dilCozucu;
    }

    @PostMapping("/kayit")
    public void kayit(@Valid @RequestBody KayitIstegi istek, HttpServletRequest http) throws ServletException {
        Kullanici kullanici = kullaniciServisi.kaydol(istek);
        girisYap(http, kullanici, istek.sifre());
    }

    @PostMapping("/demo")
    public void demo(HttpServletRequest http) throws ServletException {
        String geciciSifre = UUID.randomUUID().toString();
        girisYap(http, demoServisi.demoHesabiAc(geciciSifre), geciciSifre);
    }

    @PutMapping("/tercihler")
    public void tercihler(@Valid @RequestBody TercihIstegi istek, HttpServletRequest http, HttpServletResponse yanit) {
        kullaniciServisi.tercihleriKaydet(istek);
        dilCozucu.setLocale(http, yanit, Locale.forLanguageTag(istek.dil()));
    }

    @GetMapping("/disa-aktar")
    public ResponseEntity<Map<String, Object>> disaAktar() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"verilerim.json\"")
                .body(veriServisi.disaAktar());
    }

    @PostMapping("/kayitlari-sil")
    public void kayitlariSil(@RequestBody SilmeIstegi istek) {
        veriServisi.kayitlariSil(istek.sifre());
    }

    @PostMapping("/hesabi-sil")
    public void hesabiSil(@RequestBody SilmeIstegi istek, HttpServletRequest http) throws ServletException {
        veriServisi.hesabiSil(istek.sifre());
        http.logout();
    }

    /** Oturum açar ve oturum sabitleme saldırısına karşı oturum numarasını yeniler. */
    private void girisYap(HttpServletRequest http, Kullanici kullanici, String sifre) throws ServletException {
        if (http.getUserPrincipal() != null) {
            http.logout();
        }
        http.getSession();
        http.changeSessionId();
        http.login(kullanici.getEposta(), sifre);
    }
}
