package com.momiq.ayar;

import java.time.Clock;
import java.time.Duration;
import java.time.ZoneId;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

/** Dil seçimi ve uygulama saati. */
@Configuration
public class WebAyarlari implements WebMvcConfigurer {

    /** Seçilen dil çerezde tutulur; seçim yoksa Türkçe kullanılır. Bean adını Spring belirler. */
    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver cozucu = new CookieLocaleResolver("momiq_dil");
        cozucu.setDefaultLocale(Locale.forLanguageTag("tr"));
        cozucu.setCookieMaxAge(Duration.ofDays(365));
        cozucu.setCookieSameSite("Lax");
        return cozucu;
    }

    /** Adrese ?dil=en eklenince dil değişir. */
    @Override
    public void addInterceptors(InterceptorRegistry kayitlar) {
        LocaleChangeInterceptor dilDegistirici = new LocaleChangeInterceptor();
        dilDegistirici.setParamName("dil");
        dilDegistirici.setIgnoreInvalidLocale(true);
        kayitlar.addInterceptor(dilDegistirici);
    }

    /** Bütün tarih hesapları bu saati kullanır; testlerde sabit bir saatle değiştirilebilir. */
    @Bean
    public Clock saat(@Value("${momiq.saat-dilimi}") String saatDilimi) {
        return Clock.system(ZoneId.of(saatDilimi));
    }
}
