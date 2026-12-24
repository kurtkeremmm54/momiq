package com.momiq.dto;

import com.momiq.model.RandevuTuru;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/** Randevu formu. */
public record RandevuIstegi(
        @NotBlank(message = "{hata.baslik}") @Size(max = 120, message = "{hata.uzun}") String baslik,
        @NotNull(message = "{hata.zorunlu}") RandevuTuru tur,
        @NotNull(message = "{hata.tarih}") LocalDateTime tarihSaat,
        @Size(max = 150, message = "{hata.uzun}") String yer,
        @Size(max = 1000, message = "{hata.uzun}") String aciklama,
        @Min(value = 0, message = "{hata.zorunlu}") @Max(value = 20160, message = "{hata.zorunlu}") Integer hatirlatmaDakika) {
}
