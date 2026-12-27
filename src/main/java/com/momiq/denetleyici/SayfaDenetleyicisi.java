package com.momiq.denetleyici;

import com.momiq.dto.GebelikOzeti;
import com.momiq.model.GebelikDurumu;
import com.momiq.model.Kullanici;
import com.momiq.servis.BildirimServisi;
import com.momiq.servis.GebelikServisi;
import com.momiq.servis.IslemHatasi;
import com.momiq.servis.KullaniciServisi;
import com.momiq.servis.PremiumServisi;
import com.momiq.servis.YapayZekaIstemcisi;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import tools.jackson.databind.json.JsonMapper;

/** HTML sayfalarını açar. Sayfalardaki veriler daha sonra /api adreslerinden alınır. */
@Controller
public class SayfaDenetleyicisi {

    private final KullaniciServisi kullaniciServisi;
    private final GebelikServisi gebelikServisi;
    private final BildirimServisi bildirimServisi;
    private final PremiumServisi premiumServisi;
    private final YapayZekaIstemcisi yapayZeka;
    private final JsonMapper json;
    private final Clock saat;
    private final String uygulamaAdi;

    public SayfaDenetleyicisi(KullaniciServisi kullaniciServisi, GebelikServisi gebelikServisi,
            BildirimServisi bildirimServisi, PremiumServisi premiumServisi, YapayZekaIstemcisi yapayZeka,
            JsonMapper json, Clock saat, @Value("${momiq.uygulama-adi}") String uygulamaAdi) {
        this.kullaniciServisi = kullaniciServisi;
        this.gebelikServisi = gebelikServisi;
        this.bildirimServisi = bildirimServisi;
        this.premiumServisi = premiumServisi;
        this.yapayZeka = yapayZeka;
        this.json = json;
        this.saat = saat;
        this.uygulamaAdi = uygulamaAdi;
    }

    /** Bütün sayfaların ortak kullandığı bilgiler. */
    @ModelAttribute
    public void ortakBilgiler(Model model, Locale dil) {
        Kullanici kullanici = kullaniciServisi.aktifKullaniciVarsa().orElse(null);
        model.addAttribute("uygulamaAdi", uygulamaAdi);
        model.addAttribute("kullanici", kullanici);
        model.addAttribute("bugun", LocalDate.now(saat));
        model.addAttribute("metinler", json.writeValueAsString(javascriptMetinleri(dil)));
        if (kullanici != null) {
            GebelikOzeti ozet = gebelikServisi.ozetVarsa(kullanici).orElse(null);
            model.addAttribute("gebelik", ozet);
            model.addAttribute("bildirimlerAcik", bildirimServisi.ayarlar().isBildirimlerAcik());
            model.addAttribute("takipSuruyor", ozet != null && ozet.durum() == GebelikDurumu.DEVAM_EDIYOR);
        }
    }

    @GetMapping("/")
    public String karsilama(Model model) {
        return model.getAttribute("kullanici") == null ? "karsilama" : "redirect:/ana-sayfa";
    }

    @GetMapping("/giris")
    public String giris() {
        return "giris";
    }

    @GetMapping("/kayit")
    public String kayit() {
        return "kayit";
    }

    @GetMapping("/kurulum")
    public String kurulum() {
        return girisGerekli("kurulum");
    }

    @GetMapping("/ana-sayfa")
    public String anaSayfa(Model model) {
        return kurulumGerekli(model, "ana-sayfa");
    }

    @GetMapping("/gelisim")
    public String gelisim(Model model) {
        return takipGerekli(model, "gebelik-takibi");
    }

    @GetMapping("/tekme-sayaci")
    public String tekmeSayaci(Model model) {
        return takipGerekli(model, "tekme-sayaci");
    }

    @GetMapping("/tekme-gecmisi")
    public String tekmeGecmisi(Model model) {
        return kurulumGerekli(model, "tekme-gecmisi");
    }

    @GetMapping("/kilo")
    public String kilo(Model model) {
        return kurulumGerekli(model, "kilo-takibi");
    }

    @GetMapping("/kilo-grafigi")
    public String kiloGrafigi(Model model) {
        return kurulumGerekli(model, "kilo-grafigi");
    }

    @GetMapping("/randevular")
    public String randevular(Model model) {
        return kurulumGerekli(model, "randevular");
    }

    @GetMapping("/notlar")
    public String notlar(Model model) {
        return kurulumGerekli(model, "notlar");
    }

    @GetMapping("/listeler")
    public String listeler(Model model) {
        return kurulumGerekli(model, "listeler");
    }

    @GetMapping("/asistan")
    public String asistan(Model model) {
        model.addAttribute("yapayZekaBagli", yapayZeka.acikMi());
        return kurulumGerekli(model, "yapay-zeka");
    }

    @GetMapping("/gebelik-durumu")
    public String gebelikDurumu(Model model) {
        return kurulumGerekli(model, "gebelik-durumu");
    }

    @GetMapping("/paylasim")
    public String paylasim() {
        return girisGerekli("paylasim");
    }

    @GetMapping("/premium")
    public String premium() {
        return girisGerekli("premium");
    }

    /** Rapor yalnızca Premium kullanıcılara açılır. */
    @GetMapping("/rapor")
    public String rapor(Model model) {
        return premiumServisi.premiumVarMi() ? kurulumGerekli(model, "rapor") : "redirect:/premium";
    }

    @GetMapping("/bildirimler")
    public String bildirimler() {
        return girisGerekli("bildirimler");
    }

    @GetMapping("/hesap")
    public String hesap() {
        return girisGerekli("hesap");
    }

    @GetMapping("/ayarlar")
    public String ayarlar() {
        return girisGerekli("ayarlar");
    }

    @GetMapping("/daha")
    public String daha() {
        return girisGerekli("daha");
    }

    @GetMapping("/gizlilik")
    public String gizlilik(Model model) {
        model.addAttribute("yapayZekaBagli", yapayZeka.acikMi());
        return "gizlilik";
    }

    /** Uygulamanın telefona eklenebilmesi için gereken tanım (PWA). */
    @GetMapping(value = "/manifest.webmanifest", produces = "application/manifest+json;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<String> pwaTanimi() {
        Map<String, Object> tanim = Map.of(
                "name", uygulamaAdi,
                "short_name", uygulamaAdi,
                "start_url", "/ana-sayfa",
                "display", "standalone",
                "background_color", "#FBF5EE",
                "theme_color", "#FBF5EE",
                "lang", "tr",
                "icons", List.of(
                        Map.of("src", "/resimler/simge-192.png", "sizes", "192x192", "type", "image/png"),
                        Map.of("src", "/resimler/simge-512.png", "sizes", "512x512", "type", "image/png",
                                "purpose", "any maskable")));
        return ResponseEntity.ok().cacheControl(CacheControl.noCache()).body(json.writeValueAsString(tanim));
    }

    /** Hesap silinmiş ama tarayıcıda oturum kalmışsa oturumu kapatıp girişe yönlendirir. */
    @ExceptionHandler(IslemHatasi.class)
    public String oturumGecersiz(HttpServletRequest istek) throws ServletException {
        istek.logout();
        return "redirect:/giris";
    }

    private String girisGerekli(String sablon) {
        kullaniciServisi.aktifKullanici();
        return sablon;
    }

    private String kurulumGerekli(Model model, String sablon) {
        kullaniciServisi.aktifKullanici();
        return model.getAttribute("gebelik") == null ? "redirect:/kurulum" : sablon;
    }

    private String takipGerekli(Model model, String sablon) {
        String sonuc = kurulumGerekli(model, sablon);
        boolean takipSuruyor = Boolean.TRUE.equals(model.getAttribute("takipSuruyor"));
        return sonuc.equals(sablon) && !takipSuruyor ? "redirect:/ana-sayfa" : sonuc;
    }

    /** "js." ile başlayan metinleri JavaScript dosyalarının kullanabilmesi için toplar. */
    private Map<String, String> javascriptMetinleri(Locale dil) {
        Locale secilen = "en".equals(dil.getLanguage()) ? Locale.ENGLISH : Locale.ROOT;
        ResourceBundle paket = ResourceBundle.getBundle("mesajlar", secilen,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
        Map<String, String> metinler = new TreeMap<>();
        for (String anahtar : paket.keySet()) {
            if (anahtar.startsWith("js.")) {
                metinler.put(anahtar.substring(3), paket.getString(anahtar));
            }
        }
        return metinler;
    }
}
