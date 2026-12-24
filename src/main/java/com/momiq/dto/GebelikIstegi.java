package com.momiq.dto;

import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

/** Kurulum formu: iki tarihten yalnızca biri yeterlidir. */
public record GebelikIstegi(
        LocalDate sonAdetTarihi,
        LocalDate tahminiDogumTarihi,
        @Pattern(regexp = "[0-9+() ]{0,20}", message = "{hata.telefon}") String saglikEkibiTelefonu) {
}
