package com.momiq.denetleyici;

import com.momiq.servis.IslemHatasi;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** API hatalarını tek biçimde döndürür: { "mesaj": "..." } */
@RestControllerAdvice(annotations = RestController.class)
public class HataYakalayici {

    private static final Logger GUNLUK = LoggerFactory.getLogger(HataYakalayici.class);

    private final MessageSource mesajlar;

    public HataYakalayici(MessageSource mesajlar) {
        this.mesajlar = mesajlar;
    }

    @ExceptionHandler(IslemHatasi.class)
    public ResponseEntity<Map<String, String>> islemHatasi(IslemHatasi hata) {
        return yanit(hata.getDurum(), metin(hata.getMessage()));
    }

    /** Form doğrulama hatalarında ilk uyarı gösterilir. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> dogrulamaHatasi(MethodArgumentNotValidException hata) {
        ObjectError ilkHata = hata.getBindingResult().getAllErrors().get(0);
        return yanit(HttpStatus.BAD_REQUEST, ilkHata.getDefaultMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> okunamayanVeri() {
        return yanit(HttpStatus.BAD_REQUEST, metin("hata.okunamadi"));
    }

    /** Günlüğe hatanın türü ve yeri yazılır; mesajı sağlık verisi içerebileceği için yazılmaz. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> beklenmeyenHata(Exception hata) {
        StackTraceElement yer = hata.getStackTrace().length > 0 ? hata.getStackTrace()[0] : null;
        GUNLUK.error("Beklenmeyen hata: {} ({})", hata.getClass().getName(), yer);
        return yanit(HttpStatus.INTERNAL_SERVER_ERROR, metin("hata.genel"));
    }

    private String metin(String anahtar) {
        return mesajlar.getMessage(anahtar, null, LocaleContextHolder.getLocale());
    }

    private ResponseEntity<Map<String, String>> yanit(HttpStatus durum, String mesaj) {
        return ResponseEntity.status(durum).body(Map.of("mesaj", mesaj));
    }
}
