package com.momiq;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Bildirim tercihleri ve hatırlatmaların ne zaman gösterildiği. */
class BildirimTesti extends TestTemeli {

    @BeforeEach
    void gebelikEkle() throws Exception {
        guncelle(ayse, "/api/gebelik", "{\"tahminiDogumTarihi\":\"2026-10-30\"}");
    }

    private void ayarla(boolean acik, String ek) throws Exception {
        guncelle(ayse, "/api/bildirimler/ayarlar", "{\"bildirimlerAcik\":" + acik + ",\"randevuHatirlatma\":true,\"haftalikOzet\":true,"
                + "\"gunlukHatirlatma\":true,\"gunlukSaat\":\"20:30\",\"sessizBaslangic\":\"22:00\",\"sessizBitis\":\"08:00\"" + ek + "}")
                .andExpect(status().isOk());
    }

    private void beklenen(int sayi) throws Exception {
        ekle(ayse, "/api/bildirimler/bekleyenler", null).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(sayi));
    }

    @Test
    void bildirimlerBastaKapalidirVeTercihlerKaydedilir() throws Exception {
        getir(ayse, "/api/bildirimler/ayarlar").andExpect(jsonPath("$.bildirimlerAcik").value(false));
        ayarla(true, "");
        getir(ayse, "/api/bildirimler/ayarlar").andExpect(jsonPath("$.bildirimlerAcik").value(true))
                .andExpect(jsonPath("$.gunlukHatirlatma").value(true)).andExpect(jsonPath("$.gunlukSaat").value("20:30:00"));
        getir(elif, "/api/bildirimler/ayarlar").andExpect(jsonPath("$.bildirimlerAcik").value(false));
    }

    @Test
    void randevuBirKezVeZamanindaHatirlatilir() throws Exception {
        ekle(ayse, "/api/randevular", "{\"baslik\":\"Kontrol\",\"tur\":\"DOKTOR\",\"tarihSaat\":\"2026-06-15T14:00\",\"hatirlatmaDakika\":60}");
        beklenen(0); // Bildirimler kapalı
        ayarla(true, "");
        beklenen(0); // Henüz erken
        saatiAyarla("2026-06-15T13:05");
        beklenen(1);
        beklenen(0); // İkinci kez gösterilmez
    }

    @Test
    void gunlukVeHaftalikHatirlatma() throws Exception {
        ayarla(true, "");
        beklenen(0);
        saatiAyarla("2026-06-15T20:45");
        ekle(ayse, "/api/bildirimler/bekleyenler", null).andExpect(jsonPath("$[0].tur").value("GUNLUK"));
        beklenen(0);
        saatiAyarla("2026-06-19T12:00"); // 21. hafta başladı
        ekle(ayse, "/api/bildirimler/bekleyenler", null).andExpect(jsonPath("$[0].tur").value("HAFTALIK"));
    }

    @Test
    void sessizSaatteVeSusturulmusken() throws Exception {
        ayarla(true, "");
        saatiAyarla("2026-06-15T23:00");
        beklenen(0);
        saatiAyarla("2026-06-15T20:45");
        ayarla(true, ",\"susturSaat\":8");
        beklenen(0);
        ayarla(true, ",\"susturSaat\":0");
        beklenen(1);
    }

    @Test
    void durumDegisinceBildirimlerKapanirVeKendiligindenAcilmaz() throws Exception {
        ayarla(true, "");
        guncelle(ayse, "/api/gebelik/durum", "{\"durum\":\"SONA_ERDI\"}");
        saatiAyarla("2026-06-19T20:45");
        beklenen(0);
        guncelle(ayse, "/api/gebelik/durum", "{\"durum\":\"DEVAM_EDIYOR\"}");
        getir(ayse, "/api/bildirimler/ayarlar").andExpect(jsonPath("$.bildirimlerAcik").value(false));
        beklenen(0);
    }
}
