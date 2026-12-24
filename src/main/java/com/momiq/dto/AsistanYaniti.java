package com.momiq.dto;

import java.time.LocalDate;
import java.util.List;

/** Asistanın yanıtı ve dayandığı kaynaklar. */
public record AsistanYaniti(Tur tur, String metin, List<Kaynak> kaynaklar) {

    public enum Tur {
        ACIL,
        SINIR,
        KAPALI,
        KAYNAK_YOK,
        KAYNAK_METNI,
        ULASILAMADI,
        YAPAY_ZEKA
    }

    public record Kaynak(String baslik, String kaynakAdi, String kaynakAdresi, LocalDate sonGozdenGecirme,
            String inceleyenUzmanRolu) {
    }
}
