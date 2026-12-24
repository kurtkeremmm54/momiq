package com.momiq.dto;

import com.momiq.model.KiloBirimi;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Dil, birim ve görünüm tercihleri. */
public record TercihIstegi(
        @NotNull(message = "{hata.zorunlu}") @Pattern(regexp = "tr|en", message = "{hata.zorunlu}") String dil,
        @NotNull(message = "{hata.zorunlu}") KiloBirimi kiloBirimi,
        boolean sadeGorunum,
        boolean animasyonKapali,
        boolean buyukYazi) {
}
