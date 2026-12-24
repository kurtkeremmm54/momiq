package com.momiq.servis;

import com.momiq.depo.KontrolListesiDeposu;
import com.momiq.dto.MaddeIstegi;
import com.momiq.model.KontrolMaddesi;
import com.momiq.model.Kullanici;
import com.momiq.model.ListeTuru;
import java.util.List;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Hastane çantası, doğum planı ve doktora sorulacaklar listeleri. */
@Service
@Transactional
public class ListeServisi {

    private final KontrolListesiDeposu listeDeposu;
    private final KullaniciServisi kullaniciServisi;
    private final MessageSource mesajlar;

    public ListeServisi(KontrolListesiDeposu listeDeposu, KullaniciServisi kullaniciServisi, MessageSource mesajlar) {
        this.listeDeposu = listeDeposu;
        this.kullaniciServisi = kullaniciServisi;
        this.mesajlar = mesajlar;
    }

    public List<KontrolMaddesi> listele() {
        return listeDeposu.findByKullaniciOrderById(kullaniciServisi.aktifKullanici());
    }

    public KontrolMaddesi ekle(MaddeIstegi istek) {
        return kaydet(new KontrolMaddesi(), kullaniciServisi.aktifKullanici(), istek);
    }

    public KontrolMaddesi guncelle(Long id, MaddeIstegi istek) {
        return kaydet(bul(id), kullaniciServisi.aktifKullanici(), istek);
    }

    public void sil(Long id) {
        listeDeposu.delete(bul(id));
    }

    /** Listelerin hazır önerilerini ekler. Öneriler mesajlar dosyasında "|" ile ayrılmıştır. */
    public void onerileriEkle(Kullanici kullanici) {
        for (ListeTuru tur : ListeTuru.values()) {
            String oneriler = mesajlar.getMessage("oneri." + tur, null, LocaleContextHolder.getLocale());
            for (String metin : oneriler.split("\\|")) {
                kaydet(new KontrolMaddesi(), kullanici, new MaddeIstegi(tur, metin.trim(), false));
            }
        }
    }

    private KontrolMaddesi kaydet(KontrolMaddesi madde, Kullanici kullanici, MaddeIstegi istek) {
        madde.setKullanici(kullanici);
        madde.setTur(istek.tur());
        madde.setMetin(istek.metin().trim());
        madde.setTamamlandi(istek.tamamlandi());
        return listeDeposu.save(madde);
    }

    private KontrolMaddesi bul(Long id) {
        return listeDeposu.findByIdAndKullanici(id, kullaniciServisi.aktifKullanici())
                .orElseThrow(IslemHatasi::bulunamadi);
    }
}
