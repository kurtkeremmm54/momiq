package com.momiq.dto;

import com.momiq.model.Siparis;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Premium sayfasında gösterilen bilgiler. Premium yoksa bitiş tarihi boştur. */
public record PremiumDurumu(boolean odemeAcik, LocalDateTime bitis, BigDecimal fiyat, int gun, List<Siparis> siparisler) {
}
