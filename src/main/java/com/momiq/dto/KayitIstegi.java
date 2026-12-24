package com.momiq.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Yeni hesap formu. */
public record KayitIstegi(
        @NotBlank(message = "{hata.ad}") @Size(max = 60, message = "{hata.ad}") String ad,
        @NotBlank(message = "{hata.eposta}") @Email(message = "{hata.eposta}") @Size(max = 120, message = "{hata.eposta}") String eposta,
        @NotBlank(message = "{hata.sifre}") @Size(min = 8, max = 72, message = "{hata.sifre}") String sifre) {
}
