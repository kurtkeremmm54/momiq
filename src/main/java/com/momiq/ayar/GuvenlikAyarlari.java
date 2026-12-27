package com.momiq.ayar;

import com.momiq.servis.KullaniciServisi;
import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.web.servlet.LocaleResolver;

/** Hangi adreslerin giriş gerektirdiğini ve güvenlik başlıklarını belirler. */
@Configuration
public class GuvenlikAyarlari {

    // iyzico ödeme bitince bu adrese başka bir siteden POST gönderir.
    private static final String ODEME_DONUSU = "/odeme/sonuc";

    // Giriş yapmadan açılabilen adresler. Geri kalan her şey giriş ister.
    private static final String[] HERKESE_ACIK = {
            "/", "/giris", "/kayit", "/gizlilik", "/error",
            "/api/hesap/kayit", "/api/hesap/demo", ODEME_DONUSU,
            "/css/**", "/js/**", "/resimler/**", "/yazi-tipleri/**",
            "/manifest.webmanifest", "/servis-calisani.js", "/cevrimdisi.html"
    };

    // Tarayıcı yalnızca bu sunucudan gelen dosyaları çalıştırabilir.
    private static final String ICERIK_POLITIKASI = "default-src 'self'; img-src 'self' data:; "
            + "object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'";

    @Bean
    public SecurityFilterChain guvenlikZinciri(HttpSecurity http, AuthenticationSuccessHandler girisBasarili)
            throws Exception {
        http.authorizeHttpRequests(istek -> istek
                .requestMatchers(HERKESE_ACIK).permitAll()
                .anyRequest().authenticated());

        // iyzico bizim CSRF kodumuzu bilemez. Bu adres yalnızca iyzico'ya sorulan sonucu işler.
        http.csrf(csrf -> csrf.ignoringRequestMatchers(ODEME_DONUSU));

        http.formLogin(giris -> giris
                .loginPage("/giris")
                .usernameParameter("eposta")
                .passwordParameter("sifre")
                .successHandler(girisBasarili)
                .failureUrl("/giris?hata"));

        http.logout(cikis -> cikis.logoutUrl("/cikis").logoutSuccessUrl("/?cikis"));

        // Giriş yapılmamışsa API yönlendirme yerine 401 döndürür.
        http.exceptionHandling(hata -> hata.defaultAuthenticationEntryPointFor(
                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                PathPatternRequestMatcher.withDefaults().matcher("/api/**")));

        http.headers(baslik -> baslik
                .contentSecurityPolicy(politika -> politika.policyDirectives(ICERIK_POLITIKASI))
                .referrerPolicy(politika -> politika.policy(ReferrerPolicy.SAME_ORIGIN)));

        return http.build();
    }

    /** Girişten sonra kullanıcının kayıtlı dilini uygular ve ana sayfaya yönlendirir. */
    @Bean
    public AuthenticationSuccessHandler girisBasarili(KullaniciServisi kullaniciServisi, LocaleResolver localeResolver) {
        return (istek, yanit, kimlik) -> {
            String dil = kullaniciServisi.epostaIleBul(kimlik.getName()).getDil();
            localeResolver.setLocale(istek, yanit, Locale.forLanguageTag(dil));
            yanit.sendRedirect(istek.getContextPath() + "/ana-sayfa");
        };
    }

    @Bean
    public static PasswordEncoder sifreKodlayici() {
        return new BCryptPasswordEncoder();
    }
}
