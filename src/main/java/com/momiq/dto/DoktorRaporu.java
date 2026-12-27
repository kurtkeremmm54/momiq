package com.momiq.dto;

import com.momiq.model.GunlukDurum;
import com.momiq.model.KontrolMaddesi;
import com.momiq.model.Randevu;
import java.util.List;

/** Doktora götürülecek özet. Kişisel notlar rapora girmez. */
public record DoktorRaporu(
        GebelikOzeti gebelik,
        List<Randevu> randevular,
        List<KontrolMaddesi> sorular,
        List<GunlukDurum> gunlukler) {
}
