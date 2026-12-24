package com.momiq.servis;

import com.momiq.depo.SaglikIcerigiDeposu;
import com.momiq.dto.AsistanYaniti;
import com.momiq.dto.AsistanYaniti.Kaynak;
import com.momiq.dto.AsistanYaniti.Tur;
import com.momiq.model.BebekGelisim;
import com.momiq.model.SaglikIcerigi;
import com.momiq.servis.AsistanKurallari.Karar;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

/**
 * Asistanın akışı: 1) güvenlik kuralları, 2) kullanıcı onayı, 3) kaynak arama, 4) yanıt.
 * Sorular ve yanıtlar hiçbir yere kaydedilmez.
 */
@Service
public class AsistanServisi {

    private static final int EN_COK_KAYNAK = 3;
    private static final Pattern HAFTA_SORUSU = Pattern.compile("\\b(\\d{1,2})\\s*\\.?\\s*(?:nci|inci|uncu|th)?\\s*(?:hafta|week)");

    private final SaglikIcerigiDeposu icerikDeposu;
    private final GebelikServisi gebelikServisi;
    private final KullaniciServisi kullaniciServisi;
    private final YapayZekaIstemcisi yapayZeka;
    private final MessageSource mesajlar;

    public AsistanServisi(SaglikIcerigiDeposu icerikDeposu, GebelikServisi gebelikServisi,
            KullaniciServisi kullaniciServisi, YapayZekaIstemcisi yapayZeka, MessageSource mesajlar) {
        this.icerikDeposu = icerikDeposu;
        this.gebelikServisi = gebelikServisi;
        this.kullaniciServisi = kullaniciServisi;
        this.yapayZeka = yapayZeka;
        this.mesajlar = mesajlar;
    }

    public AsistanYaniti yanitla(String soru) {
        // Güvenlik kuralları, asistan kapalı olsa bile her zaman önce çalışır.
        Karar karar = AsistanKurallari.degerlendir(soru);
        switch (karar) {
            case KRIZ, HAREKET, ACIL:
                return new AsistanYaniti(Tur.ACIL, mesaj("asistan." + karar), List.of());
            case ILAC, TEST:
                return new AsistanYaniti(Tur.SINIR, mesaj("asistan." + karar), List.of());
            default:
                break;
        }

        if (!kullaniciServisi.aktifKullanici().isYapayZekaOnayi()) {
            return new AsistanYaniti(Tur.KAPALI, mesaj("asistan.KAPALI"), List.of());
        }

        List<Bulunan> bulunanlar = kaynaklariBul(soru);
        if (bulunanlar.isEmpty()) {
            return new AsistanYaniti(Tur.KAYNAK_YOK, mesaj("asistan.KAYNAK_YOK"), List.of());
        }

        Optional<String> yanit = yapayZeka.yanitla(soru, kaynakMetni(bulunanlar));
        if (yanit.isPresent()) {
            return new AsistanYaniti(Tur.YAPAY_ZEKA, yanit.get(), kaynakListesi(bulunanlar));
        }
        // Yapay zekâ bağlı değilse ya da ulaşılamıyorsa en ilgili kaynak metni olduğu gibi gösterilir.
        List<Bulunan> enIlgili = bulunanlar.subList(0, 1);
        Tur tur = yapayZeka.acikMi() ? Tur.ULASILAMADI : Tur.KAYNAK_METNI;
        return new AsistanYaniti(tur, enIlgili.get(0).metin(), kaynakListesi(enIlgili));
    }

    /** Sorudaki kelimelerle içeriklerin anahtar kelimelerini karşılaştırır, en çok eşleşenleri seçer. */
    private List<Bulunan> kaynaklariBul(String soru) {
        String sadeSoru = AsistanKurallari.sadelestir(soru);
        List<Bulunan> bulunanlar = new ArrayList<>();
        haftaIcerigi(sadeSoru).ifPresent(bulunanlar::add);

        for (SaglikIcerigi icerik : icerikDeposu.findAll()) {
            int puan = 0;
            for (String kelime : icerik.getAnahtarKelimeler().split(",")) {
                if (Pattern.compile("\\b" + Pattern.quote(kelime.trim())).matcher(sadeSoru).find()) {
                    puan++;
                }
            }
            if (puan > 0) {
                bulunanlar.add(new Bulunan(puan, icerik.getMetin(), new Kaynak(icerik.getBaslik(),
                        icerik.getKaynakAdi(), icerik.getKaynakAdresi(), icerik.getSonGozdenGecirme(),
                        icerik.getInceleyenUzmanRolu())));
            }
        }
        return bulunanlar.stream()
                .sorted(Comparator.comparingInt(Bulunan::puan).reversed())
                .limit(EN_COK_KAYNAK)
                .toList();
    }

    /** "20. haftada bebek nasıl?" gibi sorular için haftalık gelişim içeriğini kaynak yapar. */
    private Optional<Bulunan> haftaIcerigi(String sadeSoru) {
        Matcher eslesme = HAFTA_SORUSU.matcher(sadeSoru);
        if (!eslesme.find()) {
            return Optional.empty();
        }
        int hafta = Integer.parseInt(eslesme.group(1));
        if (hafta < 1 || hafta > GebelikServisi.SON_ICERIK_HAFTASI) {
            return Optional.empty();
        }
        BebekGelisim icerik = gebelikServisi.haftaIcerigi(hafta);
        String metin = icerik.getGelisim() + "\n\n" + icerik.getAnneDegisimleri();
        return Optional.of(new Bulunan(10, metin, new Kaynak(hafta + ". hafta", icerik.getKaynakAdi(),
                icerik.getKaynakAdresi(), icerik.getSonGozdenGecirme(), icerik.getInceleyenUzmanRolu())));
    }

    private String kaynakMetni(List<Bulunan> bulunanlar) {
        StringBuilder metin = new StringBuilder();
        for (Bulunan bulunan : bulunanlar) {
            metin.append("<kaynak baslik=\"").append(bulunan.kaynak().baslik()).append("\">\n")
                    .append(bulunan.metin()).append("\n</kaynak>\n");
        }
        return metin.toString();
    }

    private List<Kaynak> kaynakListesi(List<Bulunan> bulunanlar) {
        return bulunanlar.stream().map(Bulunan::kaynak).toList();
    }

    private String mesaj(String anahtar) {
        return mesajlar.getMessage(anahtar, null, LocaleContextHolder.getLocale());
    }

    private record Bulunan(int puan, String metin, Kaynak kaynak) {
    }
}
