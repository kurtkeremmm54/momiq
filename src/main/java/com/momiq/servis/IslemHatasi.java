package com.momiq.servis;

import org.springframework.http.HttpStatus;

/** Kullanıcıya gösterilecek, beklenen hatalar. Mesajın metni mesajlar.properties dosyasındadır. */
public class IslemHatasi extends RuntimeException {

    private final HttpStatus durum;

    public IslemHatasi(HttpStatus durum, String mesajAnahtari) {
        super(mesajAnahtari);
        this.durum = durum;
    }

    /** Kayıt yoksa ya da başka bir kullanıcıya aitse aynı yanıt verilir. */
    public static IslemHatasi bulunamadi() {
        return new IslemHatasi(HttpStatus.NOT_FOUND, "hata.bulunamadi");
    }

    public static IslemHatasi gecersiz(String mesajAnahtari) {
        return new IslemHatasi(HttpStatus.BAD_REQUEST, mesajAnahtari);
    }

    public HttpStatus getDurum() {
        return durum;
    }
}
