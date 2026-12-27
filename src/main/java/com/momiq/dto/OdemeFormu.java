package com.momiq.dto;

import com.momiq.model.Siparis;

/** odeme.html sayfasına eklenen iyzico formu. Form açılmazsa kullanıcı sayfaAdresi'nden ödeyebilir. */
public record OdemeFormu(Siparis siparis, String token, String formIcerigi, String sayfaAdresi) {
}
