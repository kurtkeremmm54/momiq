package com.momiq.dto;

import com.momiq.model.KiloBirimi;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Kilo formu. Değer, seçilen birimle gönderilir. */
public record KiloIstegi(
        @NotNull(message = "{hata.tarih}") LocalDate tarih,
        @NotNull(message = "{hata.kilo}") BigDecimal deger,
        @NotNull(message = "{hata.zorunlu}") KiloBirimi birim,
        @Size(max = 500, message = "{hata.uzun}") String aciklama) {
}
