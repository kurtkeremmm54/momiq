package com.momiq;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.momiq.dto.OdemeFormu;
import com.momiq.model.Kullanici;
import com.momiq.model.SiparisDurumu;
import com.momiq.servis.OdemeServisi;
import com.momiq.servis.OdemeServisi.OdemeSonucu;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

/** Premium siparişi ve ödemesi. iyzico'nun yerine taklidi konur; gerçek bağlantı kurulmaz. */
class OdemeTesti extends TestTemeli {

    private static final BigDecimal FIYAT = new BigDecimal("49.90");

    @MockitoBean
    private OdemeServisi iyzico;

    @BeforeEach
    void iyzicoyuHazirla() throws Exception {
        when(iyzico.acikMi()).thenReturn(true);
        when(iyzico.formOlustur(any(), anyString(), anyString())).thenAnswer(cagri -> Optional.of(new OdemeFormu(
                cagri.getArgument(0), "token-1", "<script type=\"text/javascript\">var iyziInit = {};</script>",
                "https://sandbox-cpp.iyzipay.com/?token=token-1")));
        guncelle(ayse, "/api/gebelik", "{\"tahminiDogumTarihi\":\"2026-10-30\"}");
    }

    @Test
    void odemeSayfasiSiparisOzetiniVeIyzicoFormunuGosterir() throws Exception {
        MockHttpServletResponse yanit = odemeyeGec(ayse, 3).andExpect(status().isOk())
                .andExpect(content().string(containsString("Momiq Premium (30 gün)")))
                .andExpect(content().string(containsString("149,70 TL")))
                .andExpect(content().string(containsString("id=\"iyzipay-checkout-form\"")))
                .andExpect(content().string(not(containsString("??"))))
                // iyzico'nun kodu da bu sayfada çalışır; gebelik bilgisi bulunmamalıdır.
                .andExpect(content().string(not(containsString("data-hafta"))))
                .andReturn().getResponse();
        // Yalnızca tek kullanımlık kodu taşıyan betik çalışabilir ve izin yalnızca bu sayfadadır.
        String kod = yanit.getContentAsString().replaceAll("(?s).*<script nonce=\"([^\"]+)\".*", "$1");
        assertThat(yanit.getHeader("Content-Security-Policy")).contains("'nonce-" + kod + "'", "https://*.iyzipay.com");
        getir(ayse, "/kilo").andExpect(header().string("Content-Security-Policy", not(containsString("iyzipay"))));

        getir(ayse, "/api/premium").andExpect(jsonPath("$.siparisler[0].toplamTutar").value(149.70))
                .andExpect(jsonPath("$.siparisler[0].urunler[0].adet").value(3))
                .andExpect(jsonPath("$.siparisler[0].urunler[0].birimFiyat").value(49.90));
    }

    @Test
    void odemeBasariliysaPremiumAcilir() throws Exception {
        premiumYok(ayse);
        iyzicoDer(SiparisDurumu.BASARILI, siparisVer(1), FIYAT);

        // iyzico'dan dönüş: oturum çerezi ve CSRF kodu yoktur.
        MvcResult donus = iyzicodanDon("token-1", "BASARILI");
        assertThat(donus.getRequest().getSession(false)).isNull(); // Yeni oturum açılırsa kullanıcının girişi düşerdi.

        bitis("2026-07-15T12:00").andExpect(jsonPath("$.siparisler[0].durum").value("BASARILI"))
                .andExpect(content().string(not(containsString("token-1"))));
        getir(ayse, "/rapor").andExpect(status().isOk());
        odemeyeGec(ayse, 1).andExpect(redirectedUrl("/premium?odeme=HATA")); // Premium zaten açık.
        premiumYok(elif);
    }

    @Test
    void adetKadarSureEklenir() throws Exception {
        iyzicoDer(SiparisDurumu.BASARILI, siparisVer(3), new BigDecimal("149.7"));
        iyzicodanDon("token-1", "BASARILI");
        bitis("2026-09-13T12:00"); // 90 gün
    }

    @Test
    void ayniSonucIkiKezGelirseSureUzamaz() throws Exception {
        iyzicoDer(SiparisDurumu.BASARILI, siparisVer(1), FIYAT);
        iyzicodanDon("token-1", "BASARILI");
        saatiAyarla("2026-06-20T12:00");
        iyzicodanDon("token-1", "BASARILI");
        bitis("2026-07-15T12:00");
    }

    @Test
    void premiumSuresiDoluncaKapanir() throws Exception {
        iyzicoDer(SiparisDurumu.BASARILI, siparisVer(1), FIYAT);
        iyzicodanDon("token-1", "BASARILI");
        saatiAyarla("2026-07-15T12:01");
        premiumYok(ayse);
    }

    @Test
    void basarisizOdemePremiumAcmaz() throws Exception {
        String no = siparisVer(1);
        iyzicoDer(SiparisDurumu.BASARISIZ, no, FIYAT);
        iyzicodanDon("token-1", "BASARISIZ");
        premiumYok(ayse);

        // Kullanıcı aynı formda başka kartla yeniden dener.
        iyzicoDer(SiparisDurumu.BASARILI, no, FIYAT);
        iyzicodanDon("token-1", "BASARILI");
        getir(ayse, "/api/premium/rapor").andExpect(status().isOk());
    }

    @Test
    void tutarVeyaSiparisUymuyorsaPremiumAcilmaz() throws Exception {
        String no = siparisVer(1);
        iyzicoDer(SiparisDurumu.BASARILI, no, new BigDecimal("1.00"));
        iyzicodanDon("token-1", "BEKLIYOR");
        iyzicoDer(SiparisDurumu.BASARILI, "MOMIQ-0", FIYAT);
        iyzicodanDon("token-1", "BEKLIYOR");
        premiumYok(ayse);
    }

    @Test
    void bilinmeyenTokenIyzicoyaSorulmaz() throws Exception {
        iyzicodanDon("uydurma", "BASARISIZ");
        mockMvc.perform(post("/odeme/sonuc")).andExpect(redirectedUrl("/premium?odeme=BASARISIZ"));
        verify(iyzico, never()).sonucuSor(any());
    }

    @Test
    void yaridaKalanOdemeSonradanKontrolEdilir() throws Exception {
        String no = siparisVer(1);
        String kontrol = "/api/premium/siparisler/" + no.replace("MOMIQ-", "") + "/kontrol";
        when(iyzico.sonucuSor(any())).thenReturn(Optional.empty()); // iyzico'ya ulaşılamıyor
        ekle(ayse, kontrol, null).andExpect(content().json("\"BEKLIYOR\""));

        iyzicoDer(SiparisDurumu.BASARILI, no, FIYAT);
        ekle(elif, kontrol, null).andExpect(status().isNotFound());
        ekle(ayse, kontrol, null).andExpect(content().json("\"BASARILI\""));
    }

    @Test
    void gecersizIstekteSiparisOlusmaz() throws Exception {
        odemeyeGec(ayse, 0).andExpect(redirectedUrl("/premium?odeme=HATA"));
        odemeyeGec(ayse, 7).andExpect(redirectedUrl("/premium?odeme=HATA"));
        when(iyzico.acikMi()).thenReturn(false);
        odemeyeGec(ayse, 1).andExpect(redirectedUrl("/premium?odeme=HATA"));
        mockMvc.perform(post("/odeme").with(user(ayse.getEposta()))).andExpect(status().isForbidden()); // CSRF kodu yok
        getir(ayse, "/api/premium").andExpect(jsonPath("$.siparisler.length()").value(0));
    }

    @Test
    void raporYalnizcaGerekliKayitlariIcerir() throws Exception {
        iyzicoDer(SiparisDurumu.BASARILI, siparisVer(1), FIYAT);
        iyzicodanDon("token-1", "BASARILI");
        ekle(ayse, "/api/randevular", "{\"baslik\":\"Eski\",\"tur\":\"EBE\",\"tarihSaat\":\"2026-06-01T10:00\"}");
        ekle(ayse, "/api/randevular", "{\"baslik\":\"Yeni\",\"tur\":\"EBE\",\"tarihSaat\":\"2026-06-20T10:00\"}");
        ekle(ayse, "/api/listeler", "{\"tur\":\"DOKTOR_SORULARI\",\"metin\":\"Sorum\"}");
        ekle(ayse, "/api/notlar", "{\"baslik\":\"Gizli notum\"}");
        getir(ayse, "/api/premium/rapor").andExpect(status().isOk())
                .andExpect(jsonPath("$.gebelik.hafta").value(20))
                .andExpect(jsonPath("$.randevular.length()").value(1))
                .andExpect(jsonPath("$.randevular[0].baslik").value("Yeni"))
                .andExpect(content().string(containsString("Sorum")))
                .andExpect(content().string(not(containsString("Gizli notum"))));
        getir(ayse, "/api/hesap/disa-aktar").andExpect(jsonPath("$.siparisler.length()").value(1));
    }

    private void premiumYok(Kullanici kullanici) throws Exception {
        getir(kullanici, "/api/premium").andExpect(jsonPath("$.bitis").isEmpty());
        getir(kullanici, "/api/premium/rapor").andExpect(status().isPaymentRequired());
        getir(kullanici, "/rapor").andExpect(redirectedUrl("/premium"));
    }

    private ResultActions bitis(String beklenen) throws Exception {
        return getir(ayse, "/api/premium").andExpect(jsonPath("$.bitis").value(containsString(beklenen)));
    }

    private ResultActions odemeyeGec(Kullanici kullanici, int adet) throws Exception {
        return mockMvc.perform(post("/odeme").param("adet", String.valueOf(adet))
                .with(user(kullanici.getEposta())).with(csrf()));
    }

    /** Sipariş verir ve iyzico'ya gönderilen sipariş numarasını döndürür. */
    private String siparisVer(int adet) throws Exception {
        odemeyeGec(ayse, adet).andExpect(status().isOk());
        verify(iyzico).formOlustur(any(), eq("http://localhost/odeme/sonuc"), eq("tr"));
        return "MOMIQ-" + oku(getir(ayse, "/api/premium"), "$.siparisler[0].id");
    }

    private void iyzicoDer(SiparisDurumu durum, String siparisNo, BigDecimal tutar) {
        when(iyzico.sonucuSor(any())).thenReturn(Optional.of(new OdemeSonucu(durum, siparisNo, tutar, "12345")));
    }

    private MvcResult iyzicodanDon(String token, String beklenen) throws Exception {
        return mockMvc.perform(post("/odeme/sonuc").param("token", token))
                .andExpect(redirectedUrl("/premium?odeme=" + beklenen)).andReturn();
    }
}
