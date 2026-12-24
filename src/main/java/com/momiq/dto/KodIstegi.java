package com.momiq.dto;

import jakarta.validation.constraints.NotBlank;

/** Yakının girdiği davet kodu. */
public record KodIstegi(@NotBlank(message = "{hata.kod}") String kod) {
}
