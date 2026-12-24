package com.momiq.dto;

import com.momiq.model.GebelikDurumu;
import java.time.LocalDate;

/** Tarihten hesaplanan güncel gebelik bilgisi. */
public record GebelikOzeti(
        int hafta,
        int gun,
        long kalanGun,
        int trimester,
        int ilerlemeYuzdesi,
        LocalDate sonAdetTarihi,
        LocalDate tahminiDogumTarihi,
        GebelikDurumu durum,
        String saglikEkibiTelefonu) {
}
