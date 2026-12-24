package com.momiq.servis;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Asistanın yapay zekâdan önce çalışan güvenlik kuralları.
 * Şüphede kalınca sağlık ekibine yönlendirmeyi tercih eder.
 */
public final class AsistanKurallari {

    // Metinler önce sadelestir() ile küçük harfe ve Türkçe karaktersiz hâle çevrilir.
    private static final Pattern KRIZ = Pattern.compile(
            "intihar|kendime zarar|bebegime zarar|olmek istiyorum|yasamak istemiyorum|suicid|kill myself|hurt myself");

    private static final Pattern HAREKET = Pattern.compile(
            "(hareket|tekme|kipir|oyna).{0,40}(azal|\\baz\\b|\\byok|durdu|kesil|hissetm|hissedem|alamiyor|degis|yavas|farkli)"
                    + "|(hissetm|hissedem|azal|\\baz\\b|\\bhic\\b).{0,40}(hareket|tekme|kipir|oyna)"
                    + "|kipirdami|oynamiyor|tekme atmiyor|tekmelemiyor|hareket etmi|hareketsiz"
                    + "|(moving|movement|kick).{0,30}(less|stop|reduc|fewer|chang|slow)"
                    + "|(less|fewer|no|not|reduced|stopped).{0,20}(moving|movement|kick)");

    private static final Pattern ACIL = Pattern.compile(
            "kanama|kaniyor|kan gel|kan gor|lekelenme|suyum|su gel|sularim|siddetli|dayanilmaz|cok agri|cok kotu agri"
                    + "|bayil|bilinc|nobet|havale|nefes alam|nefes almakta|nefes dar|nefessiz|gogus agri|gogsumde|omuz agri"
                    + "|bulanik gor|gorme\\w* (bulan|bozuk|kayb)|goremiyor|isik cak|\\bates|dustum|kaza gecir|karnima darbe|zehirlen"
                    + "|(aniden|birden|\\bani\\b).{0,20}sis|yuzum sis|surekli kus|hicbir sey (yiyem|icem)"
                    + "|duzenli (kasil|sanci)|sancim|sancilarim|kasilmalarim|ikinma|bebek geliyor"
                    + "|bleed|severe|unbearable|faint|seizure|can.?t breathe|short of breath|chest pain|blurr|fever"
                    + "|water.{0,10}(broke|break)|contractions");

    private static final Pattern ILAC = Pattern.compile(
            "\\bilac|\\bhap\\b|\\bdoz|antibiyotik|agri kesici|antidepresan|parasetamol|ibuprofen|aspirin|\\bmg\\b"
                    + "|kac tane al|medicine|medication|\\bdose|painkiller|\\bpill");

    private static final Pattern TEST = Pattern.compile(
            "tahlil|(test|kan|idrar|ultrason|tarama|seker yukleme).{0,20}sonuc|sonucum|degerim|degerlerim"
                    + "|(test|blood|scan).{0,20}result");

    public enum Karar {
        KRIZ, HAREKET, ACIL, ILAC, TEST, SERBEST
    }

    private AsistanKurallari() {
    }

    public static Karar degerlendir(String soru) {
        String metin = sadelestir(soru);
        if (KRIZ.matcher(metin).find()) {
            return Karar.KRIZ;
        }
        if (HAREKET.matcher(metin).find()) {
            return Karar.HAREKET;
        }
        if (ACIL.matcher(metin).find()) {
            return Karar.ACIL;
        }
        if (ILAC.matcher(metin).find()) {
            return Karar.ILAC;
        }
        if (TEST.matcher(metin).find()) {
            return Karar.TEST;
        }
        return Karar.SERBEST;
    }

    /** "Şişlik" ile "sislik" aynı sayılsın diye Türkçe karakterleri sadeleştirir. */
    public static String sadelestir(String metin) {
        return metin.toLowerCase(Locale.forLanguageTag("tr"))
                .replace('ç', 'c').replace('ğ', 'g').replace('ı', 'i').replace('ö', 'o')
                .replace('ş', 's').replace('ü', 'u').replace('â', 'a').replace('î', 'i').replace('û', 'u')
                .replaceAll("\\s+", " ");
    }
}
