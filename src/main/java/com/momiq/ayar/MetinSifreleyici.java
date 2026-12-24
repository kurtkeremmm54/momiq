package com.momiq.ayar;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Kişisel metinleri veritabanına yazarken şifreler, okurken çözer (AES-GCM).
 * Modelde @Convert ile işaretlenen alanlarda kendiliğinden çalışır.
 */
@Component
@Converter
public class MetinSifreleyici implements AttributeConverter<String, String> {

    private static final Logger GUNLUK = LoggerFactory.getLogger(MetinSifreleyici.class);
    private static final String YONTEM = "AES/GCM/NoPadding";
    private static final int IV_UZUNLUGU = 12;
    private static final int ETIKET_BIT = 128;

    private final SecretKeySpec anahtar;
    private final SecureRandom rastgele = new SecureRandom();

    public MetinSifreleyici(@Value("${momiq.sifreleme-anahtari}") String parola) throws GeneralSecurityException {
        if (parola.startsWith("yalnizca-gelistirme")) {
            GUNLUK.warn("Geliştirme şifreleme anahtarı kullanılıyor. Gerçek kullanımda MOMIQ_SIFRELEME_ANAHTARI tanımlayın.");
        }
        // Parolanın SHA-256 özeti 32 baytlık AES anahtarı olarak kullanılır.
        byte[] ozet = MessageDigest.getInstance("SHA-256").digest(parola.getBytes(StandardCharsets.UTF_8));
        this.anahtar = new SecretKeySpec(ozet, "AES");
    }

    @Override
    public String convertToDatabaseColumn(String metin) {
        if (metin == null) {
            return null;
        }
        try {
            // Her kayıt için yeni bir başlangıç değeri (IV) üretilir ve metnin önüne eklenir.
            byte[] iv = new byte[IV_UZUNLUGU];
            rastgele.nextBytes(iv);
            Cipher sifreleyici = Cipher.getInstance(YONTEM);
            sifreleyici.init(Cipher.ENCRYPT_MODE, anahtar, new GCMParameterSpec(ETIKET_BIT, iv));
            byte[] sifreli = sifreleyici.doFinal(metin.getBytes(StandardCharsets.UTF_8));
            byte[] sonuc = ByteBuffer.allocate(iv.length + sifreli.length).put(iv).put(sifreli).array();
            return Base64.getEncoder().encodeToString(sonuc);
        } catch (GeneralSecurityException hata) {
            throw new IllegalStateException("Metin şifrelenemedi", hata);
        }
    }

    @Override
    public String convertToEntityAttribute(String kayitli) {
        if (kayitli == null) {
            return null;
        }
        try {
            byte[] veri = Base64.getDecoder().decode(kayitli);
            Cipher cozucu = Cipher.getInstance(YONTEM);
            cozucu.init(Cipher.DECRYPT_MODE, anahtar, new GCMParameterSpec(ETIKET_BIT, veri, 0, IV_UZUNLUGU));
            byte[] metin = cozucu.doFinal(veri, IV_UZUNLUGU, veri.length - IV_UZUNLUGU);
            return new String(metin, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException hata) {
            throw new IllegalStateException("Metin çözülemedi; şifreleme anahtarı değişmiş olabilir", hata);
        }
    }
}
