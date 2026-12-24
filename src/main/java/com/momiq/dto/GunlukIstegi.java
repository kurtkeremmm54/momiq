package com.momiq.dto;

import com.momiq.model.RuhHali;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Bugünün isteğe bağlı ruh hâli ve belirti kaydı. */
public record GunlukIstegi(
        RuhHali ruhHali,
        @Size(max = 300, message = "{hata.uzun}") @Pattern(regexp = "[A-Z_,]*", message = "{hata.zorunlu}") String belirtiler,
        @Size(max = 500, message = "{hata.uzun}") String aciklama) {
}
