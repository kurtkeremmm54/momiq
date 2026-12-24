package com.momiq.dto;

import com.momiq.model.TekmeOturumu;

/** Süren oturum ve sunucu saatine göre geçen süre. Oturum yoksa alan boştur. */
public record AktifOturum(TekmeOturumu oturum, long gecenSaniye) {
}
