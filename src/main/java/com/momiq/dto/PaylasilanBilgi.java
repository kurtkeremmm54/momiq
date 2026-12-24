package com.momiq.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Yakının görebildiği bilgiler. Paylaşılmayan alanlar boştur (null). */
public record PaylasilanBilgi(
        Long id,
        String sahipAdi,
        Hafta hafta,
        List<PaylasilanRandevu> randevular,
        List<PaylasilanKilo> kilolar,
        List<PaylasilanNot> notlar) {

    public record Hafta(int hafta, int gun, long kalanGun) {
    }

    public record PaylasilanRandevu(String baslik, LocalDateTime tarihSaat, String yer) {
    }

    public record PaylasilanKilo(LocalDate tarih, BigDecimal kilo) {
    }

    public record PaylasilanNot(String baslik, String metin) {
    }
}
