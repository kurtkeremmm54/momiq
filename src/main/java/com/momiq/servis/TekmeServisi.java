package com.momiq.servis;

import com.momiq.depo.TekmeDeposu;
import com.momiq.dto.AktifOturum;
import com.momiq.model.HareketTuru;
import com.momiq.model.Kullanici;
import com.momiq.model.TekmeKaydi;
import com.momiq.model.TekmeOturumu;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Hareket sayım oturumları. Yalnızca kaydeder; sayılardan sağlık sonucu çıkarmaz. */
@Service
@Transactional
public class TekmeServisi {

    private final TekmeDeposu tekmeDeposu;
    private final KullaniciServisi kullaniciServisi;
    private final Clock saat;

    public TekmeServisi(TekmeDeposu tekmeDeposu, KullaniciServisi kullaniciServisi, Clock saat) {
        this.tekmeDeposu = tekmeDeposu;
        this.kullaniciServisi = kullaniciServisi;
        this.saat = saat;
    }

    public AktifOturum aktifOturum() {
        return tekmeDeposu.findFirstByKullaniciAndBitisIsNull(kullaniciServisi.aktifKullanici())
                .map(this::sureyleBirlikte)
                .orElse(new AktifOturum(null, 0));
    }

    /** Yeni oturum başlatır; zaten süren bir oturum varsa onu döndürür. */
    public AktifOturum baslat() {
        Kullanici kullanici = kullaniciServisi.aktifKullanici();
        TekmeOturumu oturum = tekmeDeposu.findFirstByKullaniciAndBitisIsNull(kullanici).orElseGet(() -> {
            TekmeOturumu yeni = new TekmeOturumu();
            yeni.setKullanici(kullanici);
            yeni.setBaslangic(LocalDateTime.now(saat));
            return tekmeDeposu.save(yeni);
        });
        return sureyleBirlikte(oturum);
    }

    public TekmeOturumu hareketEkle(Long oturumId, HareketTuru tur) {
        TekmeOturumu oturum = surenOturum(oturumId);
        TekmeKaydi kayit = new TekmeKaydi();
        kayit.setOturum(oturum);
        kayit.setTur(tur);
        kayit.setZaman(LocalDateTime.now(saat));
        oturum.getKayitlar().add(kayit);
        return tekmeDeposu.saveAndFlush(oturum);
    }

    /** Yanlışlıkla basılan son hareketi geri alır. */
    public TekmeOturumu sonHareketiSil(Long oturumId) {
        TekmeOturumu oturum = surenOturum(oturumId);
        if (!oturum.getKayitlar().isEmpty()) {
            oturum.getKayitlar().remove(oturum.getKayitlar().size() - 1);
        }
        return oturum;
    }

    public TekmeOturumu bitir(Long oturumId) {
        TekmeOturumu oturum = surenOturum(oturumId);
        oturum.setBitis(LocalDateTime.now(saat));
        return oturum;
    }

    public List<TekmeOturumu> gecmis() {
        return tekmeDeposu.findByKullaniciOrderByBaslangicDesc(kullaniciServisi.aktifKullanici());
    }

    public void sil(Long oturumId) {
        tekmeDeposu.delete(bul(oturumId));
    }

    private TekmeOturumu surenOturum(Long oturumId) {
        TekmeOturumu oturum = bul(oturumId);
        if (oturum.getBitis() != null) {
            throw IslemHatasi.gecersiz("hata.oturumBitti");
        }
        return oturum;
    }

    private TekmeOturumu bul(Long oturumId) {
        return tekmeDeposu.findByIdAndKullanici(oturumId, kullaniciServisi.aktifKullanici())
                .orElseThrow(IslemHatasi::bulunamadi);
    }

    private AktifOturum sureyleBirlikte(TekmeOturumu oturum) {
        long saniye = Duration.between(oturum.getBaslangic(), LocalDateTime.now(saat)).toSeconds();
        return new AktifOturum(oturum, saniye);
    }
}
