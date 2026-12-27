package com.momiq.servis;

import com.momiq.depo.BildirimAyariDeposu;
import com.momiq.depo.GebelikDeposu;
import com.momiq.depo.GunlukDurumDeposu;
import com.momiq.depo.KiloDeposu;
import com.momiq.depo.KontrolListesiDeposu;
import com.momiq.depo.KullaniciDeposu;
import com.momiq.depo.NotDeposu;
import com.momiq.depo.PaylasimDeposu;
import com.momiq.depo.RandevuDeposu;
import com.momiq.depo.SiparisDeposu;
import com.momiq.depo.TekmeDeposu;
import com.momiq.model.Kullanici;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Kullanıcının bütün verilerini dışa aktarma ve kalıcı olarak silme. */
@Service
@Transactional
public class VeriServisi {

    private final KullaniciServisi kullaniciServisi;
    private final KullaniciDeposu kullaniciDeposu;
    private final GebelikDeposu gebelikDeposu;
    private final TekmeDeposu tekmeDeposu;
    private final KiloDeposu kiloDeposu;
    private final RandevuDeposu randevuDeposu;
    private final NotDeposu notDeposu;
    private final KontrolListesiDeposu listeDeposu;
    private final GunlukDurumDeposu gunlukDeposu;
    private final BildirimAyariDeposu bildirimAyariDeposu;
    private final PaylasimDeposu paylasimDeposu;
    private final SiparisDeposu siparisDeposu;
    private final Clock saat;

    public VeriServisi(KullaniciServisi kullaniciServisi, KullaniciDeposu kullaniciDeposu,
            GebelikDeposu gebelikDeposu, TekmeDeposu tekmeDeposu, KiloDeposu kiloDeposu,
            RandevuDeposu randevuDeposu, NotDeposu notDeposu, KontrolListesiDeposu listeDeposu,
            GunlukDurumDeposu gunlukDeposu, BildirimAyariDeposu bildirimAyariDeposu,
            PaylasimDeposu paylasimDeposu, SiparisDeposu siparisDeposu, Clock saat) {
        this.kullaniciServisi = kullaniciServisi;
        this.kullaniciDeposu = kullaniciDeposu;
        this.gebelikDeposu = gebelikDeposu;
        this.tekmeDeposu = tekmeDeposu;
        this.kiloDeposu = kiloDeposu;
        this.randevuDeposu = randevuDeposu;
        this.notDeposu = notDeposu;
        this.listeDeposu = listeDeposu;
        this.gunlukDeposu = gunlukDeposu;
        this.bildirimAyariDeposu = bildirimAyariDeposu;
        this.paylasimDeposu = paylasimDeposu;
        this.siparisDeposu = siparisDeposu;
        this.saat = saat;
    }

    public Map<String, Object> disaAktar() {
        Kullanici kullanici = kullaniciServisi.aktifKullanici();
        Map<String, Object> veriler = new LinkedHashMap<>();
        veriler.put("disaAktarmaTarihi", LocalDateTime.now(saat));
        veriler.put("kullanici", kullanici);
        veriler.put("gebelikBilgisi", gebelikDeposu.findByKullanici(kullanici).orElse(null));
        veriler.put("tekmeOturumlari", tekmeDeposu.findByKullaniciOrderByBaslangicDesc(kullanici));
        veriler.put("kiloKayitlari", kiloDeposu.findByKullaniciOrderByTarihAscIdAsc(kullanici));
        veriler.put("randevular", randevuDeposu.findByKullaniciOrderByTarihSaat(kullanici));
        veriler.put("notlar", notDeposu.findByKullaniciOrderByGuncellenmeDesc(kullanici));
        veriler.put("kontrolListeleri", listeDeposu.findByKullaniciOrderById(kullanici));
        veriler.put("gunlukDurumlar", gunlukDeposu.findByKullaniciOrderByTarihDesc(kullanici));
        veriler.put("bildirimAyarlari", bildirimAyariDeposu.findByKullanici(kullanici).orElse(null));
        veriler.put("paylasimIzinleri", paylasimDeposu.findBySahipOrderById(kullanici));
        veriler.put("siparisler", siparisDeposu.findByKullaniciOrderByIdDesc(kullanici));
        return veriler;
    }

    /** Hesap kalır, bütün gebelik ve sağlık kayıtları silinir. */
    public void kayitlariSil(String sifre) {
        kullaniciServisi.sifreyiDogrula(sifre);
        Kullanici kullanici = kullaniciServisi.aktifKullanici();
        gebelikDeposu.deleteByKullanici(kullanici);
        tekmeDeposu.deleteByKullanici(kullanici);
        kiloDeposu.deleteByKullanici(kullanici);
        randevuDeposu.deleteByKullanici(kullanici);
        notDeposu.deleteByKullanici(kullanici);
        listeDeposu.deleteByKullanici(kullanici);
        gunlukDeposu.deleteByKullanici(kullanici);
        paylasimDeposu.deleteBySahip(kullanici);
        bildirimAyariDeposu.findByKullanici(kullanici).ifPresent(ayar -> {
            ayar.setBildirimlerAcik(false);
            ayar.setSonBildirilenHafta(null);
            ayar.setSonGunlukBildirim(null);
        });
    }

    /** Hesabı siler. Bağlı kayıtları veritabanı kendiliğinden siler (ON DELETE CASCADE). */
    public void hesabiSil(String sifre) {
        kullaniciServisi.sifreyiDogrula(sifre);
        kullaniciDeposu.delete(kullaniciServisi.aktifKullanici());
    }
}
