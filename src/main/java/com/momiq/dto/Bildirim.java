package com.momiq.dto;

/** Gösterilecek bir hatırlatma. Kilit ekranında görülebileceği için sağlık bilgisi içermez. */
public record Bildirim(String tur, String adres) {
}
