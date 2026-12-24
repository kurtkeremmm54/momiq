package com.momiq.servis;

import com.momiq.depo.BildirimAyariDeposu;
import com.momiq.depo.KullaniciDeposu;
import com.momiq.dto.KayitIstegi;
import com.momiq.dto.TercihIstegi;
import com.momiq.model.BildirimAyari;
import com.momiq.model.Kullanici;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Kayıt, giriş ve kişisel tercihler. */
@Service
@Transactional
public class KullaniciServisi implements UserDetailsService {

    private final KullaniciDeposu kullaniciDeposu;
    private final BildirimAyariDeposu bildirimAyariDeposu;
    private final PasswordEncoder sifreKodlayici;
    private final Clock saat;

    public KullaniciServisi(KullaniciDeposu kullaniciDeposu, BildirimAyariDeposu bildirimAyariDeposu,
            PasswordEncoder sifreKodlayici, Clock saat) {
        this.kullaniciDeposu = kullaniciDeposu;
        this.bildirimAyariDeposu = bildirimAyariDeposu;
        this.sifreKodlayici = sifreKodlayici;
        this.saat = saat;
    }

    /** Spring Security giriş sırasında bu metodu çağırır. */
    @Override
    public UserDetails loadUserByUsername(String eposta) {
        Kullanici kullanici = kullaniciDeposu.findByEposta(duzenle(eposta))
                .orElseThrow(() -> new UsernameNotFoundException("Kullanıcı bulunamadı"));
        return User.withUsername(kullanici.getEposta()).password(kullanici.getSifre()).roles("KULLANICI").build();
    }

    public Kullanici kaydol(KayitIstegi istek) {
        String eposta = duzenle(istek.eposta());
        if (kullaniciDeposu.existsByEposta(eposta)) {
            throw new IslemHatasi(HttpStatus.CONFLICT, "hata.epostaKayitli");
        }
        return olustur(istek.ad().trim(), eposta, istek.sifre(), false);
    }

    /** Yeni kullanıcıyı ve kapalı durumdaki bildirim ayarlarını birlikte oluşturur. */
    public Kullanici olustur(String ad, String eposta, String sifre, boolean demo) {
        // BCrypt en fazla 72 bayt işler; Türkçe harfler iki bayt tutar.
        if (sifre.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw IslemHatasi.gecersiz("hata.sifre");
        }
        Kullanici kullanici = new Kullanici();
        kullanici.setAd(ad);
        kullanici.setEposta(eposta);
        kullanici.setSifre(sifreKodlayici.encode(sifre));
        kullanici.setDemo(demo);
        kullanici.setKayitTarihi(LocalDateTime.now(saat));
        kullanici.setDil("en".equals(LocaleContextHolder.getLocale().getLanguage()) ? "en" : "tr");
        kullaniciDeposu.save(kullanici);

        BildirimAyari ayar = new BildirimAyari();
        ayar.setKullanici(kullanici);
        bildirimAyariDeposu.save(ayar);
        return kullanici;
    }

    /** Oturum açmış kullanıcıyı getirir. Bütün servisler "kimin kaydı?" sorusunu buradan yanıtlar. */
    public Kullanici aktifKullanici() {
        return aktifKullaniciVarsa()
                .orElseThrow(() -> new IslemHatasi(HttpStatus.UNAUTHORIZED, "hata.oturum"));
    }

    public Optional<Kullanici> aktifKullaniciVarsa() {
        Authentication kimlik = SecurityContextHolder.getContext().getAuthentication();
        if (kimlik == null || kimlik instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return kullaniciDeposu.findByEposta(kimlik.getName());
    }

    public Kullanici epostaIleBul(String eposta) {
        return kullaniciDeposu.findByEposta(eposta).orElseThrow(IslemHatasi::bulunamadi);
    }

    public Kullanici tercihleriKaydet(TercihIstegi istek) {
        Kullanici kullanici = aktifKullanici();
        kullanici.setDil(istek.dil());
        kullanici.setKiloBirimi(istek.kiloBirimi());
        kullanici.setSadeGorunum(istek.sadeGorunum());
        kullanici.setAnimasyonKapali(istek.animasyonKapali());
        kullanici.setBuyukYazi(istek.buyukYazi());
        return kullanici;
    }

    public void yapayZekaOnayiniKaydet(boolean onay) {
        aktifKullanici().setYapayZekaOnayi(onay);
    }

    /** Kalıcı silme öncesinde şifreyi doğrular. Demo hesabının kullanıcıya bildirilmiş bir şifresi yoktur. */
    public void sifreyiDogrula(String sifre) {
        Kullanici kullanici = aktifKullanici();
        if (!kullanici.isDemo() && (sifre == null || !sifreKodlayici.matches(sifre, kullanici.getSifre()))) {
            throw IslemHatasi.gecersiz("hata.sifreYanlis");
        }
    }

    private String duzenle(String eposta) {
        return eposta.trim().toLowerCase(Locale.ROOT);
    }
}
