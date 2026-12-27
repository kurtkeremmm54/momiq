package com.momiq;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.momiq.depo.KullaniciDeposu;
import com.momiq.servis.DemoServisi;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;

/** Giriş, veri sahipliği, paylaşım izinleri, dışa aktarma, silme ve demo. */
class GuvenlikTesti extends TestTemeli {

    private static final String[] SAYFALAR = { "/ana-sayfa", "/gelisim", "/tekme-sayaci", "/tekme-gecmisi", "/kilo",
            "/kilo-grafigi", "/randevular", "/notlar", "/listeler", "/asistan", "/paylasim", "/bildirimler",
            "/gizlilik", "/hesap", "/premium", "/gebelik-durumu", "/kurulum", "/ayarlar", "/daha" };

    @Autowired
    private DemoServisi demoServisi;
    @Autowired
    private KullaniciDeposu kullaniciDeposu;
    @Autowired
    private EntityManager veritabani;

    @Test
    void girisYapmadanVeriyeUlasilamaz() throws Exception {
        mockMvc.perform(get("/api/kilolar")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/ana-sayfa").accept(MediaType.TEXT_HTML)).andExpect(redirectedUrl("/giris"));
        mockMvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")));
    }

    @Test
    void kayitVeGirisCalisir() throws Exception {
        String json = "{\"ad\":\"Zeynep\",\"eposta\":\"Zeynep@Test.com\",\"sifre\":\"" + SIFRE + "\"}";
        mockMvc.perform(post("/api/hesap/kayit").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isOk());
        mockMvc.perform(post("/api/hesap/kayit").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isConflict());
        mockMvc.perform(formLogin("/giris").user("eposta", "zeynep@test.com").password("sifre", SIFRE)).andExpect(redirectedUrl("/ana-sayfa"));
        mockMvc.perform(formLogin("/giris").user("eposta", "zeynep@test.com").password("sifre", "yanlis")).andExpect(redirectedUrl("/giris?hata"));
        assertThat(kullaniciDeposu.findByEposta("zeynep@test.com").orElseThrow().getSifre()).startsWith("$2");
    }

    @Test
    void csrfOlmadanKayitYapilamaz() throws Exception {
        mockMvc.perform(post("/api/notlar").with(user(ayse.getEposta())).contentType(MediaType.APPLICATION_JSON).content("{\"baslik\":\"x\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void baskasininKaydinaErisilemez() throws Exception {
        String kilo = oku(ekle(ayse, "/api/kilolar", "{\"tarih\":\"2026-06-10\",\"deger\":62,\"birim\":\"KG\"}"), "$.id");
        String not = oku(ekle(ayse, "/api/notlar", "{\"baslik\":\"Özel\"}"), "$.id");
        String randevu = oku(ekle(ayse, "/api/randevular", "{\"baslik\":\"K\",\"tur\":\"EBE\",\"tarihSaat\":\"2026-06-20T14:30\"}"), "$.id");
        String oturum = oku(ekle(ayse, "/api/tekme-oturumlari", null), "$.oturum.id");
        String madde = oku(ekle(ayse, "/api/listeler", "{\"tur\":\"DOGUM_PLANI\",\"metin\":\"M\"}"), "$.id");

        getir(elif, "/api/kilolar").andExpect(jsonPath("$.length()").value(0));
        sil(elif, "/api/kilolar/" + kilo).andExpect(status().isNotFound());
        guncelle(elif, "/api/notlar/" + not, "{\"baslik\":\"Ele geçti\"}").andExpect(status().isNotFound());
        getir(elif, "/api/randevular/" + randevu + "/takvim").andExpect(status().isNotFound());
        ekle(elif, "/api/tekme-oturumlari/" + oturum + "/bitir", null).andExpect(status().isNotFound());
        sil(elif, "/api/listeler/" + madde).andExpect(status().isNotFound());
        getir(ayse, "/api/notlar").andExpect(jsonPath("$[0].baslik").value("Özel"));
    }

    @Test
    void paylasimYalnizcaSecilenBilgileriGosterirVeIptalEdilir() throws Exception {
        guncelle(ayse, "/api/gebelik", "{\"tahminiDogumTarihi\":\"2026-10-30\"}");
        ekle(ayse, "/api/kilolar", "{\"tarih\":\"2026-06-10\",\"deger\":62,\"birim\":\"KG\"}");
        ekle(ayse, "/api/notlar", "{\"baslik\":\"Sır\"}");
        var izin = ekle(ayse, "/api/paylasimlar", "{\"etiket\":\"Partnerim\",\"haftaPaylas\":true}").andExpect(status().isOk());
        String id = oku(izin, "$.id");
        String kod = "{\"kod\":\"" + oku(izin, "$.davetKodu") + "\"}";

        ekle(ayse, "/api/paylasimlar/kod", kod).andExpect(status().isBadRequest()); // Kendi kodu
        ekle(elif, "/api/paylasimlar/kod", kod).andExpect(status().isOk());
        ekle(elif, "/api/paylasimlar/kod", kod).andExpect(status().isBadRequest()); // İkinci kullanım

        getir(elif, "/api/paylasimlar/gelen").andExpect(jsonPath("$[0].hafta.hafta").value(20))
                .andExpect(jsonPath("$[0].kilolar").isEmpty()).andExpect(jsonPath("$[0].notlar").isEmpty());
        guncelle(elif, "/api/paylasimlar/" + id, "{\"etiket\":\"X\",\"notPaylas\":true}").andExpect(status().isNotFound());

        guncelle(ayse, "/api/gebelik/durum", "{\"durum\":\"ARA_VERILDI\"}");
        getir(elif, "/api/paylasimlar/gelen").andExpect(jsonPath("$[0].hafta").isEmpty());

        sil(ayse, "/api/paylasimlar/" + id).andExpect(status().isOk());
        getir(elif, "/api/paylasimlar/gelen").andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void suresiDolanDavetKoduKullanilamaz() throws Exception {
        String kod = oku(ekle(ayse, "/api/paylasimlar", "{\"etiket\":\"Annem\",\"haftaPaylas\":true}"), "$.davetKodu");
        saatiAyarla("2026-06-23T12:00");
        ekle(elif, "/api/paylasimlar/kod", "{\"kod\":\"" + kod + "\"}").andExpect(status().isBadRequest());
    }

    @Test
    void disaAktarmaKayitlariIcerirSifreyiIcermez() throws Exception {
        ekle(ayse, "/api/notlar", "{\"baslik\":\"Notum\"}");
        getir(ayse, "/api/hesap/disa-aktar").andExpect(status().isOk())
                .andExpect(jsonPath("$.notlar[0].baslik").value("Notum"))
                .andExpect(jsonPath("$.kullanici.eposta").value(ayse.getEposta()))
                .andExpect(content().string(not(containsString("$2a$"))));
    }

    @Test
    void kayitlarVeHesapKaliciOlarakSilinir() throws Exception {
        guncelle(ayse, "/api/gebelik", "{\"tahminiDogumTarihi\":\"2026-10-30\"}");
        ekle(ayse, "/api/kilolar", "{\"tarih\":\"2026-06-10\",\"deger\":62,\"birim\":\"KG\"}");
        ekle(ayse, "/api/hesap/kayitlari-sil", "{\"sifre\":\"yanlis\"}").andExpect(status().isBadRequest());
        getir(ayse, "/api/kilolar").andExpect(jsonPath("$.length()").value(1));

        ekle(ayse, "/api/hesap/kayitlari-sil", "{\"sifre\":\"" + SIFRE + "\"}").andExpect(status().isOk());
        getir(ayse, "/api/kilolar").andExpect(jsonPath("$.length()").value(0));
        getir(ayse, "/api/gebelik").andExpect(status().isNotFound());

        ekle(ayse, "/api/kilolar", "{\"tarih\":\"2026-06-10\",\"deger\":62,\"birim\":\"KG\"}");
        ekle(ayse, "/api/hesap/hesabi-sil", "{\"sifre\":\"" + SIFRE + "\"}").andExpect(status().isOk());
        veritabani.flush();
        veritabani.clear();
        assertThat(kullaniciDeposu.findByEposta(ayse.getEposta())).isEmpty();
        assertThat(veritabani.createNativeQuery("select count(*) from kilo_kayitlari where kullanici_id = " + ayse.getId()).getSingleResult())
                .hasToString("0");
    }

    @Test
    void demoHesabiButunSayfalariAcarVeSuresiDolucaSilinir() throws Exception {
        MockHttpSession oturum = (MockHttpSession) mockMvc.perform(post("/api/hesap/demo").with(csrf()))
                .andExpect(status().isOk()).andReturn().getRequest().getSession();
        for (String dil : new String[] { "tr", "en" }) {
            for (String sayfa : SAYFALAR) {
                mockMvc.perform(get(sayfa).param("dil", dil).session(oturum)).andExpect(status().isOk())
                        .andExpect(content().string(not(containsString("??")))); // Eksik çeviri işareti
            }
        }
        long once = kullaniciDeposu.count();
        saatiAyarla("2026-06-16T13:00");
        demoServisi.eskiDemolariSil();
        assertThat(kullaniciDeposu.count()).isEqualTo(once - 1);
    }

    @Test
    void kurulumYapilmadanKurulumaYonlendirilir() throws Exception {
        getir(ayse, "/ana-sayfa").andExpect(redirectedUrl("/kurulum"));
        getir(ayse, "/paylasim").andExpect(status().isOk()); // Yalnızca paylaşım görecek yakın için
    }
}
