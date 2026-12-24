package com.momiq.dto;

import com.momiq.model.GebelikDurumu;
import jakarta.validation.constraints.NotNull;

/** Gebelik durumu değişikliği. */
public record DurumIstegi(@NotNull(message = "{hata.zorunlu}") GebelikDurumu durum) {
}
