package com.momiq.servis;

import com.google.gson.JsonParseException;
import com.iyzipay.Options;
import com.iyzipay.exception.HttpClientException;
import com.iyzipay.model.Address;
import com.iyzipay.model.BasketItem;
import com.iyzipay.model.BasketItemType;
import com.iyzipay.model.Buyer;
import com.iyzipay.model.CheckoutForm;
import com.iyzipay.model.CheckoutFormInitialize;
import com.iyzipay.model.Currency;
import com.iyzipay.model.PaymentGroup;
import com.iyzipay.model.Status;
import com.iyzipay.request.CreateCheckoutFormInitializeRequest;
import com.iyzipay.request.RetrieveCheckoutFormRequest;
import com.momiq.dto.OdemeFormu;
import com.momiq.model.Kullanici;
import com.momiq.model.Siparis;
import com.momiq.model.SiparisDurumu;
import com.momiq.model.SiparisUrun;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * iyzico'nun test ortamıyla (sandbox) konuşur; gerçek para çekilmez.
 * Kart bilgisi iyzico'nun formuna yazılır, Momiq'in sunucusuna hiç gelmez.
 */
@Service
public class OdemeServisi {

    private static final Logger GUNLUK = LoggerFactory.getLogger(OdemeServisi.class);
    private static final String TEST_ADRESI = "https://sandbox-api.iyzipay.com";
    private static final String TEST_ANAHTARI = "sandbox-";
    private static final Integer INCELEME_ONAYLANDI = 1;

    /** iyzico'nun bildirdiği ödeme sonucu. */
    public record OdemeSonucu(SiparisDurumu durum, String siparisNo, BigDecimal tutar, String iyzicoNo) {
    }

    private final Options ayarlar = new Options();

    public OdemeServisi(@Value("${momiq.iyzico.api-anahtari}") String apiAnahtari,
            @Value("${momiq.iyzico.gizli-anahtar}") String gizliAnahtar) {
        ayarlar.setApiKey(apiAnahtari.trim());
        ayarlar.setSecretKey(gizliAnahtar.trim());
        ayarlar.setBaseUrl(TEST_ADRESI);
    }

    /** Yalnızca test anahtarları kabul edilir; gerçek anahtar yazılırsa ödeme kapalı kalır. */
    public boolean acikMi() {
        return ayarlar.getApiKey().startsWith(TEST_ANAHTARI) && ayarlar.getSecretKey().startsWith(TEST_ANAHTARI);
    }

    /** Siparişi iyzico'ya gönderir ve ödeme formunu alır. iyzico'ya ulaşılamazsa veya reddederse boş döner. */
    public Optional<OdemeFormu> formOlustur(Siparis siparis, String donusAdresi, String dil) {
        CreateCheckoutFormInitializeRequest istek = new CreateCheckoutFormInitializeRequest();
        istek.setLocale(dil);
        istek.setConversationId(siparis.getSiparisNo());
        istek.setBasketId(siparis.getSiparisNo());
        istek.setPrice(siparis.getToplamTutar());
        istek.setPaidPrice(siparis.getToplamTutar());
        istek.setCurrency(Currency.TRY.name());
        istek.setPaymentGroup(PaymentGroup.PRODUCT.name());
        istek.setCallbackUrl(donusAdresi);
        istek.setEnabledInstallments(List.of(1));
        istek.setBuyer(alici(siparis.getKullanici()));
        istek.setBillingAddress(adres(siparis.getKullanici()));
        istek.setShippingAddress(adres(siparis.getKullanici()));
        istek.setBasketItems(siparis.getUrunler().stream().map(this::sepetUrunu).toList());
        try {
            CheckoutFormInitialize yanit = CheckoutFormInitialize.create(istek, ayarlar);
            if (yanit != null && Status.SUCCESS.getValue().equals(yanit.getStatus())) {
                return Optional.of(new OdemeFormu(siparis, yanit.getToken(), yanit.getCheckoutFormContent(),
                        yanit.getPaymentPageUrl()));
            }
            GUNLUK.warn("iyzico ödeme formunu açmadı. Hata kodu: {}", yanit == null ? "yok" : yanit.getErrorCode());
        } catch (HttpClientException | JsonParseException hata) {
            GUNLUK.warn("iyzico'ya bağlanılamadı: {}", hata.getClass().getSimpleName());
        }
        return Optional.empty();
    }

    /** Ödemenin sonucunu doğrudan iyzico'ya sorar. Yanıt alınamazsa boş döner. */
    public Optional<OdemeSonucu> sonucuSor(Siparis siparis) {
        RetrieveCheckoutFormRequest istek = new RetrieveCheckoutFormRequest();
        istek.setConversationId(siparis.getSiparisNo());
        istek.setToken(siparis.getToken());
        try {
            return Optional.ofNullable(CheckoutForm.retrieve(istek, ayarlar)).map(this::sonucaCevir);
        } catch (HttpClientException | JsonParseException hata) {
            GUNLUK.warn("Ödeme sonucu alınamadı: {}", hata.getClass().getSimpleName());
            return Optional.empty();
        }
    }

    /** Başarılı sayılması için iyzico'nun imzası doğru olmalı ve ödeme incelemede olmamalıdır. */
    OdemeSonucu sonucaCevir(CheckoutForm yanit) {
        SiparisDurumu durum = SiparisDurumu.BEKLIYOR;
        if ("FAILURE".equals(yanit.getPaymentStatus())) {
            durum = SiparisDurumu.BASARISIZ;
        } else if (Status.SUCCESS.getValue().equals(yanit.getStatus()) && "SUCCESS".equals(yanit.getPaymentStatus())) {
            if (!yanit.verifySignature(ayarlar.getSecretKey())) {
                GUNLUK.warn("iyzico yanıtının imzası doğrulanamadı.");
            } else if (INCELEME_ONAYLANDI.equals(yanit.getFraudStatus())) {
                durum = SiparisDurumu.BASARILI;
            }
        }
        return new OdemeSonucu(durum, yanit.getBasketId(), yanit.getPaidPrice(), yanit.getPaymentId());
    }

    /** SiparisUrun → BasketItem. Fiyat, adet ile çarpılmış ara toplamdır. */
    BasketItem sepetUrunu(SiparisUrun urun) {
        BasketItem kalem = new BasketItem();
        kalem.setId("URUN-" + urun.getId());
        kalem.setName(urun.getUrunAdi() + " x " + urun.getAdet());
        kalem.setCategory1("Üyelik");
        kalem.setItemType(BasketItemType.VIRTUAL.name());
        kalem.setPrice(urun.getAraToplam());
        return kalem;
    }

    /**
     * Kullanici → Buyer. Momiq kimlik numarası, soyad ve adres sormaz;
     * iyzico bunları zorunlu tuttuğu için test ortamında örnek değerler gönderilir.
     */
    Buyer alici(Kullanici kullanici) {
        Buyer alici = new Buyer();
        alici.setId("KULLANICI-" + kullanici.getId());
        alici.setName(kullanici.getAd());
        alici.setSurname("Kullanıcı");
        alici.setEmail(kullanici.isDemo() ? "demo@example.com" : kullanici.getEposta());
        alici.setIdentityNumber("11111111111");
        alici.setRegistrationAddress("Test Mahallesi No: 1");
        alici.setCity("Istanbul");
        alici.setCountry("Turkey");
        alici.setIp("85.34.78.112");
        return alici;
    }

    private Address adres(Kullanici kullanici) {
        Address adres = new Address();
        adres.setContactName(kullanici.getAd());
        adres.setAddress("Test Mahallesi No: 1");
        adres.setCity("Istanbul");
        adres.setCountry("Turkey");
        return adres;
    }
}
