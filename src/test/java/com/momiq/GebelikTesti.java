package com.momiq;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.momiq.dto.GebelikOzeti;
import com.momiq.model.GebelikBilgisi;
import com.momiq.servis.GebelikServisi;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Gebelik haftası hesabı, tarih değişikliği ve durum değişikliği. */
class GebelikTesti extends TestTemeli {

    @ParameterizedTest(name = "{0} gün önce son adet: {1} hafta {2} gün, {3}. trimester")
    @CsvSource({ "0,0,0,1", "6,0,6,1", "7,1,0,1", "90,12,6,1", "91,13,0,2", "143,20,3,2", "195,27,6,2", "196,28,0,3", "280,40,0,3", "287,41,0,3" })
    void haftaVeGunDogruHesaplanir(int gecenGun, int hafta, int gun, int trimester) {
        LocalDate bugun = LocalDate.of(2026, 6, 15);
        GebelikBilgisi bilgi = new GebelikBilgisi();
        bilgi.setTahminiDogumTarihi(bugun.minusDays(gecenGun).plusDays(280));

        GebelikOzeti ozet = GebelikServisi.hesapla(bilgi, bugun);

        assertThat(ozet.hafta()).isEqualTo(hafta);
        assertThat(ozet.gun()).isEqualTo(gun);
        assertThat(ozet.trimester()).isEqualTo(trimester);
        assertThat(ozet.kalanGun()).isEqualTo(280 - gecenGun);
    }

    @Test
    void sonAdetTarihindenDogumTarihiBulunur() throws Exception {
        guncelle(ayse, "/api/gebelik", "{\"sonAdetTarihi\":\"2026-01-23\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tahminiDogumTarihi").value("2026-10-30"))
                .andExpect(jsonPath("$.hafta").value(20))
                .andExpect(jsonPath("$.gun").value(3));
    }

    @Test
    void tarihDegisinceHaftaGuncellenir() throws Exception {
        guncelle(ayse, "/api/gebelik", "{\"tahminiDogumTarihi\":\"2026-10-30\"}").andExpect(jsonPath("$.hafta").value(20));
        guncelle(ayse, "/api/gebelik", "{\"tahminiDogumTarihi\":\"2026-10-16\"}").andExpect(jsonPath("$.hafta").value(22));
        getir(ayse, "/api/gebelik").andExpect(jsonPath("$.hafta").value(22)).andExpect(jsonPath("$.gun").value(3));
    }

    @Test
    void zamanIlerleyinceHaftaKendiligindenArtar() throws Exception {
        guncelle(ayse, "/api/gebelik", "{\"tahminiDogumTarihi\":\"2026-10-30\"}");
        saatiAyarla("2026-06-22T12:00");
        getir(ayse, "/api/gebelik").andExpect(jsonPath("$.hafta").value(21));
    }

    @Test
    void gecersizTarihlerKabulEdilmez() throws Exception {
        guncelle(ayse, "/api/gebelik", "{\"sonAdetTarihi\":\"2026-06-16\"}").andExpect(status().isBadRequest());
        guncelle(ayse, "/api/gebelik", "{\"tahminiDogumTarihi\":\"2025-01-01\"}").andExpect(status().isBadRequest());
        guncelle(ayse, "/api/gebelik", "{}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mesaj").isNotEmpty());
    }

    @Test
    void ilkKurulumdaListeOnerileriEklenirSonraTekrarlanmaz() throws Exception {
        guncelle(ayse, "/api/gebelik", "{\"tahminiDogumTarihi\":\"2026-10-30\"}");
        int ilkSayi = Integer.parseInt(oku(getir(ayse, "/api/listeler"), "$.length()"));
        guncelle(ayse, "/api/gebelik", "{\"tahminiDogumTarihi\":\"2026-10-16\"}");
        assertThat(ilkSayi).isGreaterThan(20);
        getir(ayse, "/api/listeler").andExpect(jsonPath("$.length()").value(ilkSayi));
    }

    @Test
    void takipSurmuyorkenBebekEkranlariAcilmaz() throws Exception {
        guncelle(ayse, "/api/gebelik", "{\"tahminiDogumTarihi\":\"2026-10-30\"}");
        getir(ayse, "/gelisim").andExpect(status().isOk());
        guncelle(ayse, "/api/gebelik/durum", "{\"durum\":\"SONA_ERDI\"}").andExpect(status().isOk());
        getir(ayse, "/gelisim").andExpect(redirectedUrl("/ana-sayfa"));
        getir(ayse, "/tekme-sayaci").andExpect(redirectedUrl("/ana-sayfa"));
    }

    @Test
    void butunHaftalarinKaynakliIcerigiVardir() throws Exception {
        for (int hafta = 1; hafta <= 42; hafta++) {
            getir(ayse, "/api/gelisim/" + hafta).andExpect(status().isOk())
                    .andExpect(jsonPath("$.hafta").value(hafta))
                    .andExpect(jsonPath("$.kaynakAdi").isNotEmpty())
                    .andExpect(jsonPath("$.sonGozdenGecirme").isNotEmpty());
        }
    }
}
