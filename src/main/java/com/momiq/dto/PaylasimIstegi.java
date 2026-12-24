package com.momiq.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Paylaşım izni formu. İşaretlenmeyen hiçbir bilgi paylaşılmaz. */
public record PaylasimIstegi(
        @NotBlank(message = "{hata.etiket}") @Size(max = 60, message = "{hata.uzun}") String etiket,
        boolean haftaPaylas,
        boolean randevuPaylas,
        boolean kiloPaylas,
        boolean notPaylas) {
}
