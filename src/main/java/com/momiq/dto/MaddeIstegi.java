package com.momiq.dto;

import com.momiq.model.ListeTuru;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Kontrol listesi maddesi. */
public record MaddeIstegi(
        @NotNull(message = "{hata.zorunlu}") ListeTuru tur,
        @NotBlank(message = "{hata.madde}") @Size(max = 300, message = "{hata.uzun}") String metin,
        boolean tamamlandi) {
}
