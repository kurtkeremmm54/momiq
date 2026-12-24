package com.momiq.dto;

import com.momiq.model.HareketTuru;
import jakarta.validation.constraints.NotNull;

/** Tekme sayacında basılan düğme. */
public record HareketIstegi(@NotNull(message = "{hata.zorunlu}") HareketTuru tur) {
}
