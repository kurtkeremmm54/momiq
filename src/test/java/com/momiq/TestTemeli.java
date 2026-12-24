package com.momiq;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import com.momiq.dto.KayitIstegi;
import com.momiq.model.Kullanici;
import com.momiq.servis.KullaniciServisi;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.mockito.Mockito.when;

/**
 * Testlerin ortak hazırlığı: sabit bir saat, iki kullanıcı ve kısa istek metotları.
 * Her test kendi işlemi içinde çalışır ve sonunda kayıtlar geri alınır.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class TestTemeli {

    protected static final String SIFRE = "gizli-sifre-1";
    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected KullaniciServisi kullaniciServisi;
    @MockitoBean
    protected Clock saat;

    protected Kullanici ayse;
    protected Kullanici elif;

    @BeforeEach
    void hazirla() {
        saatiAyarla("2026-06-15T12:00");
        ayse = kullaniciServisi.kaydol(new KayitIstegi("Ayşe", UUID.randomUUID() + "@test.com", SIFRE));
        elif = kullaniciServisi.kaydol(new KayitIstegi("Elif", UUID.randomUUID() + "@test.com", SIFRE));
    }

    /** Uygulamanın "şimdi" saydığı zamanı değiştirir. */
    protected void saatiAyarla(String yerelZaman) {
        Instant an = LocalDateTime.parse(yerelZaman).atZone(ISTANBUL).toInstant();
        when(saat.instant()).thenReturn(an);
        when(saat.getZone()).thenReturn(ISTANBUL);
    }

    /** Verilen kullanıcı olarak API isteği gönderir. */
    protected ResultActions istek(Kullanici kullanici, HttpMethod yontem, String adres, String json) throws Exception {
        return mockMvc.perform(request(yontem, adres)
                .with(user(kullanici.getEposta())).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json == null ? "" : json));
    }

    protected ResultActions getir(Kullanici kullanici, String adres) throws Exception {
        return istek(kullanici, HttpMethod.GET, adres, null);
    }

    protected ResultActions ekle(Kullanici kullanici, String adres, String json) throws Exception {
        return istek(kullanici, HttpMethod.POST, adres, json);
    }

    protected ResultActions guncelle(Kullanici kullanici, String adres, String json) throws Exception {
        return istek(kullanici, HttpMethod.PUT, adres, json);
    }

    protected ResultActions sil(Kullanici kullanici, String adres) throws Exception {
        return istek(kullanici, HttpMethod.DELETE, adres, null);
    }

    /** Yanıttaki bir alanı okur, örneğin "$.id". */
    protected String oku(ResultActions sonuc, String alan) throws Exception {
        Object deger = com.jayway.jsonpath.JsonPath.read(sonuc.andReturn().getResponse().getContentAsString(), alan);
        return String.valueOf(deger);
    }
}
