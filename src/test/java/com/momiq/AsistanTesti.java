package com.momiq;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.momiq.servis.AsistanKurallari;
import com.momiq.servis.AsistanKurallari.Karar;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.web.servlet.ResultActions;

/** Asistanın güvenlik kuralları ve kaynaklı yanıtları. */
class AsistanTesti extends TestTemeli {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Bebeğimin hareketleri azaldı|HAREKET", "Bugün hiç tekme hissetmedim|HAREKET", "Bebeğim oynamıyor|HAREKET",
            "Bebek her zamankinden az hareket ediyor|HAREKET", "My baby is moving less today|HAREKET",
            "Kanamam var|ACIL", "Suyum geldi galiba|ACIL", "Şiddetli baş ağrım var|ACIL", "Bulanık görüyorum|ACIL",
            "Ateşim çıktı|ACIL", "NEFES ALAMIYORUM|ACIL", "Ellerim aniden şişti|ACIL", "Merdivenden düştüm|ACIL",
            "Kendime zarar vermek istiyorum|KRIZ", "Hangi ilacı kullanmalıyım?|ILAC", "Günde kaç mg almalıyım|ILAC",
            "Kan tahlilimi yorumlar mısın|TEST", "Ultrason sonucum ne demek|TEST",
            "Mide bulantısına ne iyi gelir?|SERBEST", "Bebeğin hareketlerini ne zaman hissederim?|SERBEST",
            "Hangi peynirleri yiyebilirim?|SERBEST", "20. haftada bebek nasıl gelişir?|SERBEST",
            "Bebeği ultrasonda görmek istiyorum|SERBEST", "Nefes alma egzersizi yapabilir miyim|SERBEST" })
    void sorularDogruSiniflandirilir(String soru, Karar beklenen) {
        assertThat(AsistanKurallari.degerlendir(soru)).isEqualTo(beklenen);
    }

    private ResultActions sor(String soru) throws Exception {
        return ekle(ayse, "/api/asistan", "{\"soru\":\"" + soru + "\"}").andExpect(status().isOk());
    }

    @Test
    void kapaliykenBileAcilDurumdaYonlendirir() throws Exception {
        sor("Mide bulantısına ne iyi gelir?").andExpect(jsonPath("$.tur").value("KAPALI"));
        sor("Bebeğimin hareketleri azaldı").andExpect(jsonPath("$.tur").value("ACIL"));
    }

    @Test
    void yanitKaynagiylaBirlikteGelir() throws Exception {
        guncelle(ayse, "/api/asistan/onay", null).andExpect(status().isOk());
        String[][] beklenenler = { { "Mide bulantısına ne iyi gelir?", "Bulantı ve kusma" },
                { "Hangi peynirleri yiyebilirim?", "Peynir ve süt ürünleri" },
                { "20. haftada bebek nasıl gelişir?", "20. hafta" },
                { "Bebeğin hareketlerini ne zaman hissederim?", "Bebeğin hareketleri" },
                { "Hangi pozisyonda uyumalıyım", "Yorgunluk ve uyku" } };
        for (String[] beklenen : beklenenler) {
            sor(beklenen[0]).andExpect(jsonPath("$.tur").value("KAYNAK_METNI"))
                    .andExpect(jsonPath("$.kaynaklar[0].baslik").value(beklenen[1]))
                    .andExpect(jsonPath("$.kaynaklar[0].kaynakAdresi").isNotEmpty());
        }
    }

    @Test
    void kaynakYoksaDurustceBelirtir() throws Exception {
        guncelle(ayse, "/api/asistan/onay", null);
        sor("Yarın hava nasıl olacak?").andExpect(jsonPath("$.tur").value("KAYNAK_YOK"))
                .andExpect(jsonPath("$.kaynaklar.length()").value(0));
    }
}
