package com.momiq.servis;

import com.momiq.depo.RandevuDeposu;
import com.momiq.dto.RandevuIstegi;
import com.momiq.model.Randevu;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Randevu işlemleri ve takvim dosyası (.ics) üretimi. */
@Service
@Transactional
public class RandevuServisi {

    private static final DateTimeFormatter ICS_TARIH = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");

    private final RandevuDeposu randevuDeposu;
    private final KullaniciServisi kullaniciServisi;
    private final Clock saat;

    public RandevuServisi(RandevuDeposu randevuDeposu, KullaniciServisi kullaniciServisi, Clock saat) {
        this.randevuDeposu = randevuDeposu;
        this.kullaniciServisi = kullaniciServisi;
        this.saat = saat;
    }

    public List<Randevu> listele() {
        return randevuDeposu.findByKullaniciOrderByTarihSaat(kullaniciServisi.aktifKullanici());
    }

    public Randevu ekle(RandevuIstegi istek) {
        Randevu randevu = new Randevu();
        randevu.setKullanici(kullaniciServisi.aktifKullanici());
        return doldurVeKaydet(randevu, istek);
    }

    public Randevu guncelle(Long id, RandevuIstegi istek) {
        return doldurVeKaydet(bul(id), istek);
    }

    public void sil(Long id) {
        randevuDeposu.delete(bul(id));
    }

    /**
     * Telefon veya bilgisayar takvimine eklenebilen dosyayı hazırlar.
     * Takvim uyarıları kilit ekranında görülebildiği için başlık ve açıklama dosyaya yazılmaz.
     */
    public String takvimDosyasi(Long id) {
        Randevu randevu = bul(id);
        StringBuilder ics = new StringBuilder();
        satirEkle(ics, "BEGIN:VCALENDAR");
        satirEkle(ics, "VERSION:2.0");
        satirEkle(ics, "PRODID:-//Momiq//Randevu//TR");
        satirEkle(ics, "BEGIN:VEVENT");
        satirEkle(ics, "UID:randevu-" + randevu.getId() + "@momiq");
        satirEkle(ics, "DTSTAMP:" + utc(LocalDateTime.now(saat)));
        satirEkle(ics, "DTSTART:" + utc(randevu.getTarihSaat()));
        satirEkle(ics, "DTEND:" + utc(randevu.getTarihSaat().plusMinutes(30)));
        satirEkle(ics, "SUMMARY:Randevu");
        if (randevu.getYer() != null && !randevu.getYer().isBlank()) {
            satirEkle(ics, "LOCATION:" + icsMetni(randevu.getYer()));
        }
        if (randevu.getHatirlatmaDakika() != null) {
            satirEkle(ics, "BEGIN:VALARM");
            satirEkle(ics, "ACTION:DISPLAY");
            satirEkle(ics, "DESCRIPTION:Randevu");
            satirEkle(ics, "TRIGGER:-PT" + randevu.getHatirlatmaDakika() + "M");
            satirEkle(ics, "END:VALARM");
        }
        satirEkle(ics, "END:VEVENT");
        satirEkle(ics, "END:VCALENDAR");
        return ics.toString();
    }

    private Randevu doldurVeKaydet(Randevu randevu, RandevuIstegi istek) {
        randevu.setBaslik(istek.baslik().trim());
        randevu.setTur(istek.tur());
        randevu.setTarihSaat(istek.tarihSaat());
        randevu.setYer(istek.yer());
        randevu.setAciklama(istek.aciklama());
        randevu.setHatirlatmaDakika(istek.hatirlatmaDakika());
        randevu.setHatirlatildi(false); // Saat değişmiş olabilir, yeniden hatırlatılsın.
        return randevuDeposu.save(randevu);
    }

    private Randevu bul(Long id) {
        return randevuDeposu.findByIdAndKullanici(id, kullaniciServisi.aktifKullanici())
                .orElseThrow(IslemHatasi::bulunamadi);
    }

    private void satirEkle(StringBuilder ics, String satir) {
        ics.append(satir).append("\r\n"); // Takvim biçimi bu satır sonunu ister.
    }

    private String utc(LocalDateTime yerel) {
        return yerel.atZone(saat.getZone()).withZoneSameInstant(ZoneOffset.UTC).format(ICS_TARIH);
    }

    private String icsMetni(String metin) {
        return metin.replace("\\", "\\\\").replace(",", "\\,").replace(";", "\\;").replaceAll("\\R", " ");
    }
}
