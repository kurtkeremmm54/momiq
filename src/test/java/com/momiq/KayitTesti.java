package com.momiq;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Kilo, tekme oturumu, randevu, not, liste ve günlük kayıt işlemleri. */
class KayitTesti extends TestTemeli {

    @Autowired
    private EntityManager veritabani;

    @Test
    void kiloEklenirDuzenlenirSilinir() throws Exception {
        String id = oku(ekle(ayse, "/api/kilolar", "{\"tarih\":\"2026-06-10\",\"deger\":62.4,\"birim\":\"KG\",\"aciklama\":\"Sabah\"}")
                .andExpect(status().isOk()), "$.id");
        guncelle(ayse, "/api/kilolar/" + id, "{\"tarih\":\"2026-06-11\",\"deger\":63,\"birim\":\"KG\"}").andExpect(status().isOk());
        getir(ayse, "/api/kilolar").andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].kilo").value(63.0)).andExpect(jsonPath("$[0].tarih").value("2026-06-11"));
        sil(ayse, "/api/kilolar/" + id).andExpect(status().isOk());
        getir(ayse, "/api/kilolar").andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void libreKilogramaCevrilir() throws Exception {
        ekle(ayse, "/api/kilolar", "{\"tarih\":\"2026-06-10\",\"deger\":150,\"birim\":\"LB\"}")
                .andExpect(jsonPath("$.kilo").value(68.04));
    }

    @Test
    void hataliKiloKabulEdilmez() throws Exception {
        ekle(ayse, "/api/kilolar", "{\"tarih\":\"2026-06-10\",\"deger\":6,\"birim\":\"KG\"}").andExpect(status().isBadRequest());
        ekle(ayse, "/api/kilolar", "{\"tarih\":\"2026-06-16\",\"deger\":60,\"birim\":\"KG\"}").andExpect(status().isBadRequest());
        ekle(ayse, "/api/kilolar", "{\"deger\":\"abc\"}").andExpect(status().isBadRequest());
    }

    @Test
    void kilolarTariheGoreSiralanir() throws Exception {
        ekle(ayse, "/api/kilolar", "{\"tarih\":\"2026-06-10\",\"deger\":63,\"birim\":\"KG\"}");
        ekle(ayse, "/api/kilolar", "{\"tarih\":\"2026-05-10\",\"deger\":61,\"birim\":\"KG\"}");
        getir(ayse, "/api/kilolar").andExpect(jsonPath("$[0].kilo").value(61.0)).andExpect(jsonPath("$[1].kilo").value(63.0));
    }

    @Test
    void tekmeOturumuBaslarKaydederBiter() throws Exception {
        String id = oku(ekle(ayse, "/api/tekme-oturumlari", null).andExpect(status().isOk()), "$.oturum.id");
        String adres = "/api/tekme-oturumlari/" + id;
        ekle(ayse, adres + "/hareketler", "{\"tur\":\"TEKME\"}").andExpect(jsonPath("$.kayitlar.length()").value(1));
        ekle(ayse, adres + "/hareketler", "{\"tur\":\"DONME\"}").andExpect(jsonPath("$.kayitlar[1].tur").value("DONME"));
        ekle(ayse, adres + "/hareketler", "{\"tur\":\"KIPIRTI\"}");
        sil(ayse, adres + "/hareketler/son").andExpect(jsonPath("$.kayitlar.length()").value(2));

        saatiAyarla("2026-06-15T12:20");
        getir(ayse, "/api/tekme-oturumlari/aktif").andExpect(jsonPath("$.gecenSaniye").value(1200));
        ekle(ayse, adres + "/bitir", null).andExpect(jsonPath("$.bitis").value("2026-06-15T12:20:00"));
        ekle(ayse, adres + "/hareketler", "{\"tur\":\"TEKME\"}").andExpect(status().isBadRequest());

        veritabani.flush();
        veritabani.clear();
        getir(ayse, "/api/tekme-oturumlari").andExpect(jsonPath("$[0].kayitlar.length()").value(2));
        sil(ayse, adres).andExpect(status().isOk());
        getir(ayse, "/api/tekme-oturumlari").andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void ayniAndaTekOturumSurer() throws Exception {
        String ilk = oku(ekle(ayse, "/api/tekme-oturumlari", null), "$.oturum.id");
        assertThat(oku(ekle(ayse, "/api/tekme-oturumlari", null), "$.oturum.id")).isEqualTo(ilk);
    }

    @Test
    void randevuEklenirDuzenlenirSilinir() throws Exception {
        String id = oku(ekle(ayse, "/api/randevular", "{\"baslik\":\"Kontrol\",\"tur\":\"DOKTOR\",\"tarihSaat\":\"2026-06-20T14:30\",\"yer\":\"Poliklinik, 2. kat\",\"aciklama\":\"Gizli bilgi\",\"hatirlatmaDakika\":60}")
                .andExpect(status().isOk()), "$.id");
        guncelle(ayse, "/api/randevular/" + id, "{\"baslik\":\"Ebe izlemi\",\"tur\":\"EBE\",\"tarihSaat\":\"2026-06-21T09:00\",\"yer\":\"Poliklinik, 2. kat\",\"hatirlatmaDakika\":60}")
                .andExpect(jsonPath("$.baslik").value("Ebe izlemi")).andExpect(jsonPath("$.tarihSaat").value("2026-06-21T09:00:00"));

        // Takvim dosyası saati doğru dilimde yazar, randevunun konusunu yazmaz.
        getir(ayse, "/api/randevular/" + id + "/takvim").andExpect(status().isOk())
                .andExpect(content().string(containsString("DTSTART:20260621T060000Z")))
                .andExpect(content().string(containsString("TRIGGER:-PT60M")))
                .andExpect(content().string(containsString("Poliklinik\\, 2. kat")))
                .andExpect(content().string(not(containsString("Ebe izlemi"))));

        sil(ayse, "/api/randevular/" + id).andExpect(status().isOk());
        getir(ayse, "/api/randevular").andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void notlarVeritabanindaSifreliSaklanir() throws Exception {
        String id = oku(ekle(ayse, "/api/notlar", "{\"baslik\":\"Özel\",\"metin\":\"Çok gizli şey\"}").andExpect(status().isOk()), "$.id");
        veritabani.flush();
        veritabani.clear();
        Object ham = veritabani.createNativeQuery("select metin from kisisel_notlar where id = " + id).getSingleResult();
        assertThat(String.valueOf(ham)).doesNotContain("gizli");
        getir(ayse, "/api/notlar").andExpect(jsonPath("$[0].metin").value("Çok gizli şey"));
        guncelle(ayse, "/api/notlar/" + id, "{\"baslik\":\"Yeni\",\"metin\":\"Metin\"}").andExpect(jsonPath("$.baslik").value("Yeni"));
        sil(ayse, "/api/notlar/" + id).andExpect(status().isOk());
    }

    @Test
    void listeMaddesiEklenirIsaretlenirSilinir() throws Exception {
        String id = oku(ekle(ayse, "/api/listeler", "{\"tur\":\"DOGUM_PLANI\",\"metin\":\"Müzik\",\"tamamlandi\":false}").andExpect(status().isOk()), "$.id");
        guncelle(ayse, "/api/listeler/" + id, "{\"tur\":\"DOGUM_PLANI\",\"metin\":\"Müzik listesi\",\"tamamlandi\":true}")
                .andExpect(jsonPath("$.tamamlandi").value(true)).andExpect(jsonPath("$.metin").value("Müzik listesi"));
        sil(ayse, "/api/listeler/" + id).andExpect(status().isOk());
        getir(ayse, "/api/listeler").andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void gunlukKayitGundeBirTanedir() throws Exception {
        guncelle(ayse, "/api/gunluk/bugun", "{\"ruhHali\":\"MUTLU\",\"belirtiler\":\"KRAMP\"}").andExpect(status().isOk());
        guncelle(ayse, "/api/gunluk/bugun", "{\"ruhHali\":\"YORGUN\",\"belirtiler\":\"\"}").andExpect(status().isOk());
        getir(ayse, "/api/gunluk/bugun").andExpect(jsonPath("$.ruhHali").value("YORGUN"));
        sil(ayse, "/api/gunluk/bugun").andExpect(status().isOk());
        getir(ayse, "/api/gunluk/bugun").andExpect(jsonPath("$.id").isEmpty());
    }
}
