package com.momiq.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Kişisel not formu. */
public record NotIstegi(
        @NotBlank(message = "{hata.baslik}") @Size(max = 120, message = "{hata.uzun}") String baslik,
        @Size(max = 5000, message = "{hata.uzun}") String metin) {
}
