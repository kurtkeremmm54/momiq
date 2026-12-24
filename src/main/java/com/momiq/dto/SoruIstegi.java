package com.momiq.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Asistana sorulan soru. */
public record SoruIstegi(@NotBlank(message = "{hata.soru}") @Size(max = 500, message = "{hata.uzun}") String soru) {
}
