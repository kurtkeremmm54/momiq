package com.momiq.servis;

import static org.assertj.core.api.Assertions.assertThat;

import com.iyzipay.model.BasketItem;
import com.iyzipay.model.Buyer;
import com.iyzipay.model.CheckoutForm;
import com.momiq.model.Kullanici;
import com.momiq.model.SiparisDurumu;
import com.momiq.model.SiparisUrun;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Momiq modellerinin iyzico nesnelerine çevrilmesi ve yanıtın doğrulanması. İnternet gerektirmez. */
class IyzicoTesti {

    private static final String GIZLI = "sandbox-gizli";
    private final OdemeServisi odemeServisi = new OdemeServisi("sandbox-api", GIZLI);

    @Test
    void yalnizcaTestAnahtarlariKabulEdilir() {
        assertThat(odemeServisi.acikMi()).isTrue();
        assertThat(new OdemeServisi("", "").acikMi()).isFalse();
        assertThat(new OdemeServisi("gercek-api", "gercek-gizli").acikMi()).isFalse();
        assertThat(new OdemeServisi("sandbox-api", "gercek-gizli").acikMi()).isFalse();
    }

    @Test
    void siparisUrunuSepetUrununeCevrilir() {
        SiparisUrun urun = new SiparisUrun();
        urun.setUrunAdi("Momiq Premium");
        urun.setAdet(3);
        urun.setBirimFiyat(new BigDecimal("49.90"));
        BasketItem kalem = odemeServisi.sepetUrunu(urun);
        assertThat(kalem.getName()).isEqualTo("Momiq Premium x 3");
        assertThat(kalem.getPrice()).isEqualByComparingTo("149.70");
    }

    @Test
    void kullaniciAliciyaCevrilir() {
        Kullanici kullanici = new Kullanici();
        kullanici.setAd("Ayşe");
        kullanici.setEposta("ayse@ornek.com");
        Buyer alici = odemeServisi.alici(kullanici);
        assertThat(alici.getName()).isEqualTo("Ayşe");
        assertThat(alici.getEmail()).isEqualTo("ayse@ornek.com");
        kullanici.setDemo(true);
        assertThat(odemeServisi.alici(kullanici).getEmail()).isEqualTo("demo@example.com");
    }

    @Test
    void imzasiDogruOnayliOdemeBasarilidir() {
        OdemeServisi.OdemeSonucu sonuc = odemeServisi.sonucaCevir(yanit("SUCCESS", 1, GIZLI));
        assertThat(sonuc.durum()).isEqualTo(SiparisDurumu.BASARILI);
        assertThat(sonuc.siparisNo()).isEqualTo("MOMIQ-7");
        assertThat(sonuc.tutar()).isEqualByComparingTo("49.90");
    }

    @Test
    void imzaYanlissaVeyaIncelemedeyseBasariliSayilmaz() {
        assertThat(durum(yanit("SUCCESS", 1, "baska-anahtar"))).isEqualTo(SiparisDurumu.BEKLIYOR);
        assertThat(durum(yanit("SUCCESS", 0, GIZLI))).isEqualTo(SiparisDurumu.BEKLIYOR);
        assertThat(durum(yanit("INIT_THREEDS", null, GIZLI))).isEqualTo(SiparisDurumu.BEKLIYOR);
        assertThat(durum(yanit("FAILURE", null, GIZLI))).isEqualTo(SiparisDurumu.BASARISIZ);
        assertThat(durum(new CheckoutForm())).isEqualTo(SiparisDurumu.BEKLIYOR);
    }

    private SiparisDurumu durum(CheckoutForm yanit) {
        return odemeServisi.sonucaCevir(yanit).durum();
    }

    private CheckoutForm yanit(String odemeDurumu, Integer inceleme, String imzalayan) {
        CheckoutForm yanit = new CheckoutForm();
        yanit.setStatus("success");
        yanit.setPaymentStatus(odemeDurumu);
        yanit.setFraudStatus(inceleme);
        yanit.setPaymentId("12345");
        yanit.setCurrency("TRY");
        yanit.setBasketId("MOMIQ-7");
        yanit.setConversationId("MOMIQ-7");
        yanit.setPrice(new BigDecimal("49.90"));
        yanit.setPaidPrice(new BigDecimal("49.90"));
        yanit.setToken("token-1");
        yanit.setSignature(yanit.generateSignature(imzalayan, List.of(odemeDurumu, "12345", "TRY", "MOMIQ-7", "MOMIQ-7",
                yanit.getPaidPrice(), yanit.getPrice(), "token-1")));
        return yanit;
    }
}
