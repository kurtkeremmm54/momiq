package com.momiq.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

/** Bildirim ayarları formu. */
public record BildirimIstegi(
        boolean bildirimlerAcik,
        boolean randevuHatirlatma,
        boolean haftalikOzet,
        boolean gunlukHatirlatma,
        @NotNull(message = "{hata.saat}") LocalTime gunlukSaat,
        @NotNull(message = "{hata.saat}") LocalTime sessizBaslangic,
        @NotNull(message = "{hata.saat}") LocalTime sessizBitis,
        // Boşsa susturma değişmez, 0 ise susturma kaldırılır.
        @Min(value = 0, message = "{hata.zorunlu}") @Max(value = 720, message = "{hata.zorunlu}") Integer susturSaat) {
}
