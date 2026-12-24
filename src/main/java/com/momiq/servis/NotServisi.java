package com.momiq.servis;

import com.momiq.depo.NotDeposu;
import com.momiq.dto.NotIstegi;
import com.momiq.model.KisiselNot;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Kişisel notlar. */
@Service
@Transactional
public class NotServisi {

    private final NotDeposu notDeposu;
    private final KullaniciServisi kullaniciServisi;
    private final Clock saat;

    public NotServisi(NotDeposu notDeposu, KullaniciServisi kullaniciServisi, Clock saat) {
        this.notDeposu = notDeposu;
        this.kullaniciServisi = kullaniciServisi;
        this.saat = saat;
    }

    public List<KisiselNot> listele() {
        return notDeposu.findByKullaniciOrderByGuncellenmeDesc(kullaniciServisi.aktifKullanici());
    }

    public KisiselNot ekle(NotIstegi istek) {
        KisiselNot not = new KisiselNot();
        not.setKullanici(kullaniciServisi.aktifKullanici());
        return doldurVeKaydet(not, istek);
    }

    public KisiselNot guncelle(Long id, NotIstegi istek) {
        return doldurVeKaydet(bul(id), istek);
    }

    public void sil(Long id) {
        notDeposu.delete(bul(id));
    }

    private KisiselNot doldurVeKaydet(KisiselNot not, NotIstegi istek) {
        not.setBaslik(istek.baslik().trim());
        not.setMetin(istek.metin());
        not.setGuncellenme(LocalDateTime.now(saat));
        return notDeposu.save(not);
    }

    private KisiselNot bul(Long id) {
        return notDeposu.findByIdAndKullanici(id, kullaniciServisi.aktifKullanici())
                .orElseThrow(IslemHatasi::bulunamadi);
    }
}
