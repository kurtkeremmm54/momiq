// Sitede anlatılan bütün işlemler. Metin değiştirmek için yalnızca bu dosyayı düzenleyin.
//
// Her adımda:
//   kat    : isteğin o anda bulunduğu katman
//   yon    : 'in' = istek veritabanına doğru iniyor, 'cik' = cevap ekrana doğru çıkıyor
//   sinif  : o katta çalışan dosya
//   kod    : projedeki gerçek kod ('»' ile başlayan satır vurgulanır, '…' atlanan satırlardır)
//   paket  : o anda taşınan veri
//   s      : adım yalnızca bu senaryolarda görünür (yoksa hepsinde)
//   mesaj  : örnek ekranda görünen uyarı,  sonuc: örnek ekranın son hali

const KATLAR = [
    { id: 'ekran', ad: 'Ekran', gorev: 'Tarayıcıda görünen sayfa', klasor: 'templates ve static/js' },
    { id: 'guvenlik', ad: 'Güvenlik', gorev: 'Kapıdaki kontrol', klasor: 'ayar klasörü' },
    { id: 'denetleyici', ad: 'Denetleyici', gorev: 'İsteği karşılar', klasor: 'denetleyici klasörü' },
    { id: 'servis', ad: 'Servis', gorev: 'Kuralları uygular', klasor: 'servis klasörü' },
    { id: 'depo', ad: 'Depo', gorev: 'Veritabanıyla konuşur', klasor: 'depo klasörü' },
    { id: 'mysql', ad: 'MySQL', gorev: 'Veriyi saklar', klasor: 'tablolar' }
];

const JAVA = 'src/main/java/com/momiq/';
const KAYNAK = 'src/main/resources/';

// ---- Birden çok işlemde aynı olan adımlar ----

/** Giriş yapmış kullanıcının API isteği güvenlikten geçer. */
function guvenlikGecis(adres, s) {
    return {
        s, kat: 'guvenlik', yon: 'in', sinif: 'GuvenlikAyarlari', baslik: 'Bu kişi giriş yapmış mı?',
        anlat: `İstek <b>${adres}</b> adresine geldi. Spring Security önce oturuma bakar. Giriş yapılmışsa ve sayfanın gizli güvenlik kodu (CSRF) doğruysa istek geçer.`,
        dosya: JAVA + 'ayar/GuvenlikAyarlari.java',
        kod: `http.authorizeHttpRequests(istek -> istek
        .requestMatchers(HERKESE_ACIK).permitAll()
»        .anyRequest().authenticated());`,
        paket: 'Oturum çerezi + CSRF kodu + JSON'
    };
}

/** Servis, kaydın kime ait olduğunu öğrenir. */
function kiminKaydi(s) {
    return {
        s, kat: 'servis', yon: 'in', sinif: 'KullaniciServisi', baslik: 'Kayıt kimin?',
        anlat: 'Kullanıcı numarası ekrandan alınmaz, çünkü değiştirilebilir. Servis giriş yapan kişiyi oturumdan öğrenir. Bunun için <b>kullanicilar</b> tablosuna da kısa bir sorgu gider.',
        dosya: JAVA + 'servis/KullaniciServisi.java',
        kod: `Authentication kimlik = SecurityContextHolder.getContext().getAuthentication();
…
»return kullaniciDeposu.findByEposta(kimlik.getName());`,
        paket: 'Kullanici (model)'
    };
}

const HATA_YAKALAYICI = {
    kat: 'denetleyici', yon: 'cik', hata: true, sinif: 'HataYakalayici', dosya: JAVA + 'denetleyici/HataYakalayici.java',
    kod: `@ExceptionHandler(IslemHatasi.class)
public ResponseEntity<Map<String, String>> islemHatasi(IslemHatasi hata) {
»    return yanit(hata.getDurum(), metin(hata.getMessage()));
}`
};

const AKISLAR = [
    // =====================================================================
    {
        id: 'giris', ad: 'Giriş yap',
        senaryolar: [{ id: 'dogru', ad: 'Şifre doğru' }, { id: 'yanlis', ad: 'Şifre yanlış' }],
        ekran: s => `<h2>Tekrar hoş geldin</h2>
            <p class="uyari" hidden></p>
            <label>E-posta<input readonly value="ayse@ornek.com"></label>
            <label>Şifre<input readonly type="password" value="${s === 'dogru' ? 'ornek-sifre-1' : 'yanlis'}"></label>
            <button type="button" class="dugme">Giriş yap</button>`,
        ozet: {
            dogru: 'Giriş formunu Spring Security karşılıyor. Kullanıcıyı servisimiz depodan buluyor, şifre BCrypt ile karşılaştırılıyor. Doğruysa oturum açılıyor ve ana sayfaya gidiliyor.',
            yanlis: 'Kullanıcı bulunsa bile şifre BCrypt karşılaştırmasından geçmezse oturum açılmıyor. Mesaj, e-postanın mı şifrenin mi yanlış olduğunu söylemiyor.'
        },
        adimlar: [
            {
                kat: 'ekran', yon: 'in', sinif: 'giris.html', baslik: 'Form gönderilir',
                anlat: 'Kullanıcı <b>Giriş yap</b>’a basar. Bu formda JavaScript yoktur, tarayıcı bilgileri doğrudan <b>/giris</b> adresine gönderir.',
                dosya: KAYNAK + 'templates/giris.html',
                kod: `»<form class="kart form" method="post" th:action="@{/giris}">
…
    <label><span th:text="#{alan.eposta}"></span><input type="email" name="eposta" autocomplete="username" required></label>
    <label><span th:text="#{alan.sifre}"></span><input type="password" name="sifre" autocomplete="current-password" required></label>`,
                paket: 'eposta + sifre'
            },
            {
                kat: 'guvenlik', yon: 'in', sinif: 'GuvenlikAyarlari', baslik: 'Spring Security isteği yakalar',
                anlat: 'Girişte bizim yazdığımız bir denetleyici çalışmaz. <b>/giris</b> adresine gelen formu Spring Security kendisi karşılar. Hangi alanların okunacağını biz bu ayarda söyledik.',
                dosya: JAVA + 'ayar/GuvenlikAyarlari.java',
                kod: `http.formLogin(giris -> giris
»        .loginPage("/giris")
        .usernameParameter("eposta")
        .passwordParameter("sifre")
        .successHandler(girisBasarili)
        .failureUrl("/giris?hata"));`,
                paket: 'eposta + sifre'
            },
            {
                kat: 'servis', yon: 'in', sinif: 'KullaniciServisi', baslik: '“Bu e-posta kimin?”',
                anlat: 'Spring Security kullanıcıyı tanımaz, servisimize sorar. Servis e-postadaki boşlukları siler, harfleri küçültür ve depoya iletir.',
                dosya: JAVA + 'servis/KullaniciServisi.java',
                kod: `public UserDetails loadUserByUsername(String eposta) {
»    Kullanici kullanici = kullaniciDeposu.findByEposta(duzenle(eposta))
            .orElseThrow(() -> new UsernameNotFoundException("Kullanıcı bulunamadı"));`,
                paket: 'ayse@ornek.com'
            },
            {
                kat: 'depo', yon: 'in', sinif: 'KullaniciDeposu', baslik: 'Metot adı SQL’e dönüşür',
                anlat: 'Bu metodun içi boştur. Spring Data JPA <b>findByEposta</b> adını okur ve “eposta sütununa göre bul” sorgusunu kendisi üretir.',
                dosya: JAVA + 'depo/KullaniciDeposu.java',
                kod: `public interface KullaniciDeposu extends JpaRepository<Kullanici, Long> {

»    Optional<Kullanici> findByEposta(String eposta);`,
                paket: 'ayse@ornek.com'
            },
            {
                kat: 'mysql', yon: 'in', sinif: 'kullanicilar', baslik: 'Tabloda arama yapılır',
                anlat: 'MySQL e-postası eşleşen satırı bulur. Şifre sorguya yazılmaz, çünkü karşılaştırma MySQL’de değil Java’da yapılır.',
                dosya: 'MySQL’e giden sorgu (kısaltılmış)', iz: 'GIRIS',
                kod: `select id, ad, …, eposta, …, sifre, …
from kullanicilar
»where eposta=?`,
                degerler: '? yerine: ayse@ornek.com',
                paket: '1 satır'
            },
            {
                kat: 'servis', yon: 'cik', sinif: 'KullaniciServisi', baslik: 'Satır, Java nesnesi olarak döner',
                anlat: 'Bulunan satır <b>Kullanici</b> modeline dönüşür. Servis, Spring Security’ye e-postayı ve veritabanındaki <b>şifrelenmiş</b> şifreyi verir.',
                dosya: JAVA + 'servis/KullaniciServisi.java',
                kod: `»return User.withUsername(kullanici.getEposta()).password(kullanici.getSifre()).roles("KULLANICI").build();`,
                paket: 'Kullanici (model), şifresi $2a$10$…'
            },
            {
                s: ['dogru'], kat: 'guvenlik', yon: 'cik', sinif: 'GuvenlikAyarlari', baslik: 'Şifreler uyuşuyor',
                anlat: 'Veritabanındaki şifre geri çözülemez. BCrypt, yazılan şifreyi aynı yöntemle işler ve sonuçları karşılaştırır. Uyuştuğu için <b>oturum açılır</b>.',
                dosya: JAVA + 'ayar/GuvenlikAyarlari.java',
                kod: `@Bean
public static PasswordEncoder sifreKodlayici() {
»    return new BCryptPasswordEncoder();
}`,
                paket: 'Giriş onaylandı'
            },
            {
                s: ['yanlis'], kat: 'guvenlik', yon: 'cik', hata: true, sinif: 'GuvenlikAyarlari', baslik: 'Şifreler uyuşmuyor',
                anlat: 'BCrypt karşılaştırması başarısız olur. Oturum açılmaz, tarayıcı <b>/giris?hata</b> adresine geri gönderilir.',
                dosya: JAVA + 'ayar/GuvenlikAyarlari.java',
                kod: `        .successHandler(girisBasarili)
»        .failureUrl("/giris?hata"));`,
                paket: 'Yönlendirme: /giris?hata'
            },
            {
                s: ['yanlis'], kat: 'ekran', yon: 'cik', hata: true, sinif: 'giris.html', baslik: 'Hata mesajı görünür',
                anlat: 'Sayfa yeniden açılır. Adreste <b>hata</b> olduğu için uyarı satırı görünür.',
                dosya: KAYNAK + 'templates/giris.html',
                kod: `»<p class="form-hata" role="alert" th:if="\${param.hata}" th:text="#{giris.hata}"></p>`,
                paket: 'HTML sayfası', mesaj: 'E-posta veya şifre hatalı. Yeniden dene.'
            },
            {
                s: ['dogru'], kat: 'guvenlik', yon: 'cik', sinif: 'GuvenlikAyarlari', baslik: 'Ana sayfaya yönlendirilir',
                anlat: 'Kullanıcının kayıtlı dili uygulanır. Sonra tarayıcıya “<b>/ana-sayfa</b> adresine git” denir. Bu yüzden iki istek vardır: önce giriş, sonra sayfa.',
                dosya: JAVA + 'ayar/GuvenlikAyarlari.java',
                kod: `String dil = kullaniciServisi.epostaIleBul(kimlik.getName()).getDil();
localeResolver.setLocale(istek, yanit, Locale.forLanguageTag(dil));
»yanit.sendRedirect(istek.getContextPath() + "/ana-sayfa");`,
                paket: 'Yönlendirme: /ana-sayfa'
            },
            {
                s: ['dogru'], kat: 'denetleyici', yon: 'in', sinif: 'SayfaDenetleyicisi', baslik: 'Denetleyici şimdi devreye girer',
                anlat: 'Tarayıcı yeni adresi ister. Artık oturum olduğu için güvenlikten geçer ve bizim denetleyicimize ulaşır. Gebelik bilgisi girilmemişse önce kurulum sayfası açılır.',
                dosya: JAVA + 'denetleyici/SayfaDenetleyicisi.java',
                kod: `@GetMapping("/ana-sayfa")
public String anaSayfa(Model model) {
»    return kurulumGerekli(model, "ana-sayfa");
}`,
                paket: 'Sayfa isteği + oturum çerezi'
            },
            {
                s: ['dogru'], kat: 'ekran', yon: 'cik', sinif: 'ana-sayfa.html', baslik: 'Ana sayfa açılır',
                anlat: 'Thymeleaf sayfayı kullanıcının bilgileriyle doldurur ve tarayıcıya gönderir. Giriş tamamlandı.',
                paket: 'HTML sayfası',
                sonuc: '<h2>Ana sayfa</h2><p class="tamam">Giriş yapıldı</p><p>Kullanıcı artık kendi kayıtlarını görebilir.</p>'
            }
        ]
    },
    // =====================================================================
    {
        id: 'kayit', ad: 'Hesap oluştur',
        senaryolar: [{ id: 'yeni', ad: 'Yeni e-posta' }, { id: 'var', ad: 'E-posta zaten kayıtlı' }],
        ekran: () => `<h2>Hesap oluştur</h2>
            <p class="uyari" hidden></p>
            <label>Adın<input readonly value="Ayşe"></label>
            <label>E-posta<input readonly value="ayse@ornek.com"></label>
            <label>Şifre<input readonly type="password" value="ornek-sifre-1"></label>
            <button type="button" class="dugme">Hesabımı oluştur</button>`,
        ozet: {
            yeni: 'Denetleyici formu kontrol ediyor, servis e-postanın boş olduğuna bakıp şifreyi BCrypt ile şifreliyor, depo kullanıcıyı kaydediyor. Sonra otomatik giriş yapılıyor.',
            var: 'Servis e-postanın kayıtlı olduğunu görünce hata fırlatıyor. HataYakalayici bunu düzgün bir mesaja çeviriyor. Veritabanına hiçbir şey yazılmıyor.'
        },
        adimlar: [
            {
                kat: 'ekran', yon: 'in', sinif: 'kayit.js', baslik: 'JavaScript formu gönderir',
                anlat: 'Formdaki bilgiler JSON’a çevrilir ve sayfa yenilenmeden <b>/api/hesap/kayit</b> adresine gönderilir.',
                dosya: KAYNAK + 'static/js/kayit.js',
                kod: `»await api('/hesap/kayit', 'POST', {
    ad: veri.get('ad'), eposta: veri.get('eposta'), sifre: veri.get('sifre')
});`,
                paket: 'JSON: ad, eposta, sifre'
            },
            {
                kat: 'guvenlik', yon: 'in', sinif: 'GuvenlikAyarlari', baslik: 'Bu adres herkese açık',
                anlat: 'Hesabı olmayan biri giriş yapamaz. Bu yüzden kayıt adresi, giriş gerektirmeyen adresler listesindedir. Güvenlik kodu (CSRF) yine kontrol edilir.',
                dosya: JAVA + 'ayar/GuvenlikAyarlari.java',
                kod: `private static final String[] HERKESE_ACIK = {
        "/", "/giris", "/kayit", "/gizlilik", "/error",
»        "/api/hesap/kayit", "/api/hesap/demo",`,
                paket: 'JSON + CSRF kodu'
            },
            {
                kat: 'denetleyici', yon: 'in', sinif: 'KullaniciDenetleyicisi', baslik: 'Denetleyici isteği alır',
                anlat: 'JSON, <b>KayitIstegi</b> (dto) nesnesine dönüşür. <b>@Valid</b> ad, e-posta ve şifre kurallarını denetler: örneğin şifre en az 8 karakter olmalıdır.',
                dosya: JAVA + 'denetleyici/KullaniciDenetleyicisi.java',
                kod: `@PostMapping("/kayit")
public void kayit(@Valid @RequestBody KayitIstegi istek, HttpServletRequest http) throws ServletException {
»    Kullanici kullanici = kullaniciServisi.kaydol(istek);
    girisYap(http, kullanici, istek.sifre());
}`,
                paket: 'KayitIstegi (dto)'
            },
            {
                kat: 'servis', yon: 'in', sinif: 'KullaniciServisi', baslik: 'E-posta daha önce alınmış mı?',
                anlat: 'Aynı e-postayla iki hesap açılamaz. Servis kaydetmeden önce depoya sorar.',
                dosya: JAVA + 'servis/KullaniciServisi.java',
                kod: `public Kullanici kaydol(KayitIstegi istek) {
    String eposta = duzenle(istek.eposta());
»    if (kullaniciDeposu.existsByEposta(eposta)) {
        throw new IslemHatasi(HttpStatus.CONFLICT, "hata.epostaKayitli");
    }`,
                paket: 'ayse@ornek.com'
            },
            {
                kat: 'mysql', yon: 'in', sinif: 'kullanicilar', baslik: 'MySQL kontrol eder',
                anlat: 'Depodaki <b>existsByEposta</b> metodu bu sorguya dönüşür. Bir satır bulunursa e-posta kullanılıyor demektir.',
                dosya: 'MySQL’e giden sorgu', iz: 'KAYIT',
                kod: `select id
from kullanicilar
»where eposta=?
limit ?`,
                degerler: '? yerine: ayse@ornek.com, 1',
                paket: 'Var mı, yok mu?'
            },
            {
                s: ['var'], kat: 'servis', yon: 'cik', hata: true, sinif: 'IslemHatasi', baslik: 'Servis işlemi durdurur',
                anlat: 'E-posta bulundu. Servis hata fırlatır ve aşağıdaki kayıt satırları hiç çalışmaz.',
                dosya: JAVA + 'servis/KullaniciServisi.java',
                kod: `if (kullaniciDeposu.existsByEposta(eposta)) {
»    throw new IslemHatasi(HttpStatus.CONFLICT, "hata.epostaKayitli");
}`,
                paket: 'IslemHatasi (409)'
            },
            {
                ...HATA_YAKALAYICI, s: ['var'], baslik: 'Hata düzgün bir mesaja çevrilir',
                anlat: '<b>HataYakalayici</b> fırlatılan hatayı yakalar ve mesajın metnini <b>mesajlar.properties</b> dosyasından bulur.',
                paket: '409 + { "mesaj": "…" }'
            },
            {
                s: ['var'], kat: 'ekran', yon: 'cik', hata: true, sinif: 'ortak.js', baslik: 'Uyarı formda görünür',
                anlat: 'JavaScript mesajı alıp formun üstünde gösterir. Yazılan bilgiler silinmez.',
                dosya: KAYNAK + 'static/js/ortak.js',
                kod: `} catch (hata) {
»    hataKutusu.textContent = hata.message;
    hataKutusu.hidden = false;`,
                paket: 'Hata mesajı', mesaj: 'Bu e-posta ile bir hesap var. Giriş yapmayı dene.'
            },
            {
                s: ['yeni'], kat: 'servis', yon: 'in', sinif: 'KullaniciServisi', baslik: 'Şifre şifrelenir',
                anlat: 'E-posta boşta. Servis <b>Kullanici</b> (model) nesnesini doldurur. Şifrenin kendisi değil, BCrypt sonucu saklanır.',
                dosya: JAVA + 'servis/KullaniciServisi.java',
                kod: `Kullanici kullanici = new Kullanici();
kullanici.setAd(ad);
kullanici.setEposta(eposta);
»kullanici.setSifre(sifreKodlayici.encode(sifre));`,
                paket: 'Kullanici (model)'
            },
            {
                s: ['yeni'], kat: 'depo', yon: 'in', sinif: 'KullaniciDeposu', baslik: 'save ile kaydedilir',
                anlat: '<b>save</b> metodunu biz yazmadık, <b>JpaRepository</b>’den hazır gelir. Kullanıcıyla birlikte, kapalı durumda bildirim ayarları da oluşturulur.',
                dosya: JAVA + 'servis/KullaniciServisi.java',
                kod: `»kullaniciDeposu.save(kullanici);

BildirimAyari ayar = new BildirimAyari();
ayar.setKullanici(kullanici);
bildirimAyariDeposu.save(ayar);`,
                paket: 'Kullanici (model)'
            },
            {
                s: ['yeni'], kat: 'mysql', yon: 'in', sinif: 'kullanicilar', baslik: 'Yeni satır eklenir',
                anlat: 'Hibernate nesneyi <b>insert</b> komutuna çevirir. Hemen ardından <b>bildirim_ayarlari</b> tablosuna da bir satır eklenir.',
                dosya: 'MySQL’e giden komut (kısaltılmış)', iz: 'KAYIT',
                kod: `»insert into kullanicilar
(ad, …, eposta, …, sifre, …)
values (?, …)`,
                degerler: '? yerine: Ayşe, ayse@ornek.com, $2a$10$… ve diğerleri',
                paket: '1 yeni satır'
            },
            {
                s: ['yeni'], kat: 'denetleyici', yon: 'cik', sinif: 'KullaniciDenetleyicisi', baslik: 'Otomatik giriş yapılır',
                anlat: 'Kullanıcı şifresini ikinci kez yazmasın diye denetleyici hemen oturum açar.',
                dosya: JAVA + 'denetleyici/KullaniciDenetleyicisi.java',
                kod: `http.getSession();
http.changeSessionId();
»http.login(kullanici.getEposta(), sifre);`,
                paket: '200 (başarılı)'
            },
            {
                s: ['yeni'], kat: 'ekran', yon: 'cik', sinif: 'kayit.js', baslik: 'Kurulum sayfası açılır',
                anlat: 'Cevap başarılı gelince JavaScript tarayıcıyı <b>/kurulum</b> sayfasına götürür.',
                dosya: KAYNAK + 'static/js/kayit.js',
                kod: `»location.href = '/kurulum';`,
                paket: 'Başarılı cevap',
                sonuc: '<h2>Gebelik bilgileri</h2><p class="tamam">Hesap oluşturuldu</p><p>Kullanıcı şimdi gebelik tarihini girer.</p>'
            }
        ]
    },
    // =====================================================================
    {
        id: 'kilo', ad: 'Kilo kaydet',
        senaryolar: [{ id: 'gecerli', ad: '64,5 kg' }, { id: 'hatali', ad: '645 kg (hatalı)' }, { id: 'oturumsuz', ad: 'Oturum kapanmış' }],
        ekran: s => `<h2>Yeni kayıt</h2>
            <p class="uyari" hidden></p>
            <label>Tarih<input readonly value="20.12.2026"></label>
            <label>Kilo (kg)<input readonly value="${s === 'hatali' ? '645' : '64,5'}"></label>
            <label>Not (isteğe bağlı)<input readonly value="Sabah"></label>
            <button type="button" class="dugme">Kaydet</button>`,
        ozet: {
            gecerli: 'Ekran JSON gönderiyor, denetleyici alıyor, servis kontrol ediyor, depo kaydediyor. Cevap aynı yoldan ekrana dönüyor.',
            hatali: 'Kontrol serviste yapıldığı için hatalı değer depoya hiç ulaşmıyor. Kullanıcı anlaşılır bir mesaj görüyor.',
            oturumsuz: 'Oturum kapanmışsa istek güvenlik katında duruyor. Denetleyici, servis ve depo hiç çalışmıyor.'
        },
        adimlar: [
            {
                kat: 'ekran', yon: 'in', sinif: 'kilo.js', baslik: 'JavaScript formu okur',
                anlat: 'Kullanıcı <b>Kaydet</b>’e basar. Yeni kayıtsa <b>POST</b>, düzenlemeyse <b>PUT</b> isteği gönderilir.',
                dosya: KAYNAK + 'static/js/kilo.js',
                kod: `const istek = {
    tarih: veri.get('tarih'), deger: Number(veri.get('deger')),
    birim: document.body.dataset.birim, aciklama: veri.get('aciklama')
};
»await api('/kilolar' + (duzenlenen ? '/' + duzenlenen : ''), duzenlenen ? 'PUT' : 'POST', istek);`,
                paket: 'JSON: tarih, deger, birim, aciklama'
            },
            guvenlikGecis('/api/kilolar', ['gecerli', 'hatali']),
            {
                s: ['oturumsuz'], kat: 'guvenlik', yon: 'in', hata: true, sinif: 'GuvenlikAyarlari', baslik: 'İstek kapıda durur',
                anlat: 'Oturum kapanınca sayfadaki güvenlik kodu (CSRF) da geçersiz olur. Spring Security isteği içeri almaz ve <b>403</b> (izin yok) cevabı verir.',
                dosya: KAYNAK + 'static/js/ortak.js',
                kod: `yanit = await fetch('/api' + adres, {
    method: yontem,
»    headers: { 'Content-Type': 'application/json', [csrf.dataset.baslik]: csrf.content },`,
                paket: '403'
            },
            {
                s: ['oturumsuz'], kat: 'ekran', yon: 'cik', hata: true, sinif: 'ortak.js', baslik: 'Kullanıcı uyarılır',
                anlat: 'JavaScript 401 veya 403 kodunu görünce oturumun bitmiş olabileceğini söyler.',
                dosya: KAYNAK + 'static/js/ortak.js',
                kod: `if (yanit.status === 401 || yanit.status === 403) {
»    throw new Error(m('oturumBitti'));
}`,
                paket: 'Hata mesajı', mesaj: 'Oturumun sona ermiş olabilir. Sayfayı yenileyip yeniden giriş yap.'
            },
            {
                s: ['gecerli', 'hatali'], kat: 'denetleyici', yon: 'in', sinif: 'KiloDenetleyicisi', baslik: 'Denetleyici isteği alır',
                anlat: 'JSON, <b>KiloIstegi</b> (dto) nesnesine dönüşür. Denetleyici hesap yapmaz, işi servise verir.',
                dosya: JAVA + 'denetleyici/KiloDenetleyicisi.java',
                kod: `@PostMapping
public KiloKaydi ekle(@Valid @RequestBody KiloIstegi istek) {
»    return kiloServisi.ekle(istek);
}`,
                paket: 'KiloIstegi (dto)'
            },
            kiminKaydi(['gecerli', 'hatali']),
            {
                s: ['gecerli'], kat: 'servis', yon: 'in', sinif: 'KiloServisi', baslik: 'Kurallar uygulanır',
                anlat: 'Değer libre ise kilograma çevrilir. 25 ile 350 kg arasında mı ve tarih gelecekte mi diye bakılır. 64,5 uygun, bilgiler <b>KiloKaydi</b> (model) nesnesine konur.',
                dosya: JAVA + 'servis/KiloServisi.java',
                kod: `»if (kilo.compareTo(EN_AZ) < 0 || kilo.compareTo(EN_COK) > 0) {
    throw IslemHatasi.gecersiz("hata.kilo");
}
…
kayit.setTarih(istek.tarih());
kayit.setKilo(kilo);
kayit.setAciklama(istek.aciklama());`,
                paket: 'KiloKaydi (model)'
            },
            {
                s: ['hatali'], kat: 'servis', yon: 'cik', hata: true, sinif: 'KiloServisi', baslik: '645 kg kabul edilmez',
                anlat: 'Değer 350’den büyük. Servis hata fırlatır, <b>depoya hiç gidilmez</b>.',
                dosya: JAVA + 'servis/KiloServisi.java',
                kod: `if (kilo.compareTo(EN_AZ) < 0 || kilo.compareTo(EN_COK) > 0) {
»    throw IslemHatasi.gecersiz("hata.kilo");
}`,
                paket: 'IslemHatasi (400)'
            },
            {
                ...HATA_YAKALAYICI, s: ['hatali'], baslik: 'Hata düzgün bir mesaja çevrilir',
                anlat: '<b>HataYakalayici</b> hatayı yakalar, metnini <b>mesajlar.properties</b> dosyasından bulur ve ekrana gönderir.',
                paket: '400 + { "mesaj": "…" }'
            },
            {
                s: ['hatali'], kat: 'ekran', yon: 'cik', hata: true, sinif: 'ortak.js', baslik: 'Uyarı formda görünür',
                anlat: 'Kullanıcı yanlışını görür ve düzeltebilir.',
                dosya: KAYNAK + 'static/js/ortak.js',
                kod: `} catch (hata) {
»    hataKutusu.textContent = hata.message;
    hataKutusu.hidden = false;`,
                paket: 'Hata mesajı', mesaj: 'Kilo değerini kontrol et. 25 ile 350 kg arasında olmalı.'
            },
            {
                s: ['gecerli'], kat: 'depo', yon: 'in', sinif: 'KiloDeposu', baslik: 'Depo kaydeder',
                anlat: '<b>save</b> metodu <b>JpaRepository</b>’den hazır gelir. Bu yüzden KiloDeposu dosyasında kaydetme kodu yoktur.',
                dosya: JAVA + 'servis/KiloServisi.java',
                kod: `»return kiloDeposu.save(kayit);`,
                paket: 'KiloKaydi (model)'
            },
            {
                s: ['gecerli'], kat: 'mysql', yon: 'in', sinif: 'kilo_kayitlari', baslik: 'Tabloya satır eklenir',
                anlat: 'Hibernate nesneyi <b>insert</b> komutuna çevirir. Açıklama kişisel olduğu için yazılmadan önce şifrelenir.',
                dosya: 'MySQL’e giden komut', iz: 'KILO',
                kod: `»insert into kilo_kayitlari
(aciklama, kilo, kullanici_id, tarih)
values (?, ?, ?, ?)`,
                degerler: '? yerine: LRAleMmn… (şifreli), 64.50, 1, 2026-12-20',
                paket: '1 yeni satır'
            },
            {
                s: ['gecerli'], kat: 'denetleyici', yon: 'cik', sinif: 'KiloDenetleyicisi', baslik: 'Kayıt JSON olarak döner',
                anlat: 'Kaydedilen nesne servisten denetleyiciye gelir. Spring onu JSON’a çevirir. Kullanıcı bilgisi <b>@JsonIgnore</b> ile gizlenmiştir.',
                dosya: 'Ekrana giden cevap', cevap: 'KILO',
                kod: `{"aciklama":"Sabah","id":1,"kilo":64.50,"tarih":"2026-12-20"}`,
                paket: '200 + JSON'
            },
            {
                s: ['gecerli'], kat: 'ekran', yon: 'cik', sinif: 'kilo.js', baslik: '“Kaydedildi” yazar, liste yenilenir',
                anlat: 'JavaScript mesajı gösterir ve listeyi yeniden ister. Sayfa baştan yüklenmez.',
                dosya: KAYNAK + 'static/js/kilo.js',
                kod: `duzenlemeyiBirak();
»mesajGoster(m('kaydedildi'));
await listele();`,
                paket: 'JSON',
                sonuc: '<h2>Kilo günlüğü</h2><p class="tamam">Kaydedildi</p><div class="satir"><b>64,5 kg</b><span>20 Aralık 2026</span><small>Sabah</small></div>'
            }
        ]
    },
    // =====================================================================
    {
        id: 'tekme', ad: 'Tekme say',
        senaryolar: [],
        ekran: () => `<h2>Tekme sayacı</h2>
            <p class="uyari" hidden></p>
            <p class="buyuk-sayi"><b>0</b> hareket</p>
            <button type="button" class="dugme">Tekme</button>
            <p class="kucuk">Sayım daha önce başlatıldı.</p>`,
        ozet: { '': 'Her basışta bir TekmeKaydi oluşuyor ve süren oturuma ekleniyor. Oturum kaydedilince içindeki hareket de kaydediliyor, bu yüzden ayrı bir TekmeKaydi deposu yok.' },
        adimlar: [
            {
                kat: 'ekran', yon: 'in', sinif: 'tekme-sayaci.js', baslik: 'Hangi düğmeye basıldı?',
                anlat: 'Düğmenin türü (TEKME, KIPIRTI veya DONME) ve süren oturumun numarası gönderilir.',
                dosya: KAYNAK + 'static/js/tekme-sayaci.js',
                kod: `»sayilariYaz(await api(\`/tekme-oturumlari/\${oturumId}/hareketler\`, 'POST', { tur: dugme.dataset.tur }));`,
                paket: 'JSON: {"tur":"TEKME"}'
            },
            guvenlikGecis('/api/tekme-oturumlari/1/hareketler'),
            {
                kat: 'denetleyici', yon: 'in', sinif: 'TekmeDenetleyicisi', baslik: 'Adresteki numara okunur',
                anlat: '<b>@PathVariable</b> adresteki oturum numarasını alır. Gelen tür <b>HareketIstegi</b> (dto) içindedir.',
                dosya: JAVA + 'denetleyici/TekmeDenetleyicisi.java',
                kod: `@PostMapping("/{id}/hareketler")
public TekmeOturumu hareketEkle(@PathVariable Long id, @Valid @RequestBody HareketIstegi istek) {
»    return tekmeServisi.hareketEkle(id, istek.tur());
}`,
                paket: 'HareketIstegi (dto)'
            },
            kiminKaydi(),
            {
                kat: 'mysql', yon: 'in', sinif: 'tekme_oturumlari', baslik: 'Oturum bulunur',
                anlat: 'Depo, oturumu hem numarasına hem sahibine göre arar. Başkasının oturumuna hareket eklenemez.',
                dosya: 'MySQL’e giden sorgu', iz: 'TEKME',
                kod: `select id, baslangic, bitis, kullanici_id
from tekme_oturumlari
»where id=? and kullanici_id=?`,
                degerler: '? yerine: 1, 1',
                paket: 'TekmeOturumu (model)'
            },
            {
                kat: 'servis', yon: 'in', sinif: 'TekmeServisi', baslik: 'Hareket oturuma eklenir',
                anlat: 'Servis yeni bir <b>TekmeKaydi</b> oluşturur, zamanını yazar ve oturumun listesine ekler.',
                dosya: JAVA + 'servis/TekmeServisi.java',
                kod: `TekmeKaydi kayit = new TekmeKaydi();
kayit.setOturum(oturum);
kayit.setTur(tur);
kayit.setZaman(LocalDateTime.now(saat));
»oturum.getKayitlar().add(kayit);
return tekmeDeposu.saveAndFlush(oturum);`,
                paket: 'TekmeOturumu + TekmeKaydi (model)'
            },
            {
                kat: 'depo', yon: 'in', sinif: 'TekmeDeposu', baslik: 'Oturumla birlikte kaydedilir',
                anlat: 'Depoya yalnızca oturum verilir. <b>CascadeType.ALL</b> sayesinde içindeki yeni hareket de kaydedilir.',
                dosya: JAVA + 'model/TekmeOturumu.java',
                kod: `»@OneToMany(mappedBy = "oturum", cascade = CascadeType.ALL, orphanRemoval = true)
@OrderBy("zaman, id")
private List<TekmeKaydi> kayitlar = new ArrayList<>();`,
                paket: 'TekmeOturumu (model)'
            },
            {
                kat: 'mysql', yon: 'in', sinif: 'tekme_kayitlari', baslik: 'Hareket satırı eklenir',
                anlat: '<b>oturum_id</b> sütunu, hareketin hangi sayıma ait olduğunu gösterir.',
                dosya: 'MySQL’e giden komut', iz: 'TEKME',
                kod: `»insert into tekme_kayitlari
(oturum_id, tur, zaman)
values (?, ?, ?)`,
                degerler: '? yerine: 1, TEKME, basıldığı an',
                paket: '1 yeni satır'
            },
            {
                kat: 'denetleyici', yon: 'cik', sinif: 'TekmeDenetleyicisi', baslik: 'Güncel oturum döner',
                anlat: 'Oturum, içindeki bütün hareketlerle birlikte JSON olarak ekrana gönderilir.',
                paket: '200 + JSON'
            },
            {
                kat: 'ekran', yon: 'cik', sinif: 'tekme-sayaci.js', baslik: 'Sayı artar',
                anlat: 'Ekran sayıyı kendisi tahmin etmez. Veritabanından dönen listenin uzunluğunu yazar.',
                dosya: KAYNAK + 'static/js/tekme-sayaci.js',
                kod: `»document.getElementById('toplam').textContent = oturum.kayitlar.length;`,
                paket: 'JSON',
                sonuc: '<h2>Tekme sayacı</h2><p class="buyuk-sayi"><b>1</b> hareket</p><p class="tamam">Tekme kaydedildi</p>'
            }
        ]
    },
    // =====================================================================
    {
        id: 'not', ad: 'Not kaydet',
        senaryolar: [],
        ekran: () => `<h2>Yeni not</h2>
            <p class="uyari" hidden></p>
            <label>Başlık<input readonly value="Doktora sor"></label>
            <label>Notun<textarea readonly rows="3">Demir hapi</textarea></label>
            <button type="button" class="dugme">Kaydet</button>`,
        ozet: { '': 'Notlar veritabanına şifreli yazılıyor. Şifreleme @Convert ile kendiliğinden çalıştığı için servis ve depo bunu düşünmek zorunda kalmıyor.' },
        adimlar: [
            {
                kat: 'ekran', yon: 'in', sinif: 'notlar.js', baslik: 'JavaScript notu gönderir',
                anlat: 'Başlık ve metin JSON olarak <b>/api/notlar</b> adresine gider.',
                dosya: KAYNAK + 'static/js/notlar.js',
                kod: `»await api('/notlar' + (duzenlenen ? '/' + duzenlenen : ''), duzenlenen ? 'PUT' : 'POST',
    { baslik: veri.get('baslik'), metin: veri.get('metin') });`,
                paket: 'JSON: baslik, metin'
            },
            guvenlikGecis('/api/notlar'),
            {
                kat: 'denetleyici', yon: 'in', sinif: 'NotDenetleyicisi', baslik: 'Denetleyici isteği alır',
                anlat: 'JSON, <b>NotIstegi</b> (dto) nesnesine dönüşür. <b>@Valid</b> başlığın boş olmadığını denetler.',
                dosya: JAVA + 'denetleyici/NotDenetleyicisi.java',
                kod: `@PostMapping
public KisiselNot ekle(@Valid @RequestBody NotIstegi istek) {
»    return notServisi.ekle(istek);
}`,
                paket: 'NotIstegi (dto)'
            },
            kiminKaydi(),
            {
                kat: 'servis', yon: 'in', sinif: 'NotServisi', baslik: 'Not nesnesi doldurulur',
                anlat: 'Servis bilgileri <b>KisiselNot</b> (model) nesnesine koyar ve kayıt zamanını ekler. Metin burada hâlâ okunabilir.',
                dosya: JAVA + 'servis/NotServisi.java',
                kod: `not.setBaslik(istek.baslik().trim());
not.setMetin(istek.metin());
not.setGuncellenme(LocalDateTime.now(saat));
»return notDeposu.save(not);`,
                paket: 'KisiselNot (model)'
            },
            {
                kat: 'depo', yon: 'in', sinif: 'MetinSifreleyici', baslik: 'Kayıttan hemen önce şifrelenir',
                anlat: 'Modelde <b>@Convert</b> yazan alanlar veritabanına giderken <b>MetinSifreleyici</b>’den geçer. Bunun için ayrıca bir metot çağırmayız.',
                dosya: JAVA + 'model/KisiselNot.java',
                kod: `»@Convert(converter = MetinSifreleyici.class)
@Column(columnDefinition = "text")
private String metin;`,
                paket: 'Şifreli metin'
            },
            {
                kat: 'mysql', yon: 'in', sinif: 'kisisel_notlar', baslik: 'Şifreli satır eklenir',
                anlat: 'Workbench’te tabloyu açan biri notu okuyamaz, yalnızca anlamsız harfler görür.',
                dosya: 'MySQL’e giden komut', iz: 'NOT',
                kod: `»insert into kisisel_notlar
(baslik, guncellenme, kullanici_id, metin)
values (?, ?, ?, ?)`,
                degerler: '? yerine: m0MqeaD6u2O/R5Z…, kayıt anı, 1, K5Yx61FW8H24m80…',
                paket: '1 yeni satır'
            },
            {
                kat: 'denetleyici', yon: 'cik', sinif: 'NotDenetleyicisi', baslik: 'Not, sahibine okunur döner',
                anlat: 'Java’daki nesnede metin zaten okunabilir haldedir. Not daha sonra tablodan okunurken de şifresi kendiliğinden çözülür.',
                paket: '200 + JSON'
            },
            {
                kat: 'ekran', yon: 'cik', sinif: 'notlar.js', baslik: 'Not listede görünür',
                anlat: 'Pencere kapanır, “Kaydedildi” yazar ve notlar yeniden listelenir.',
                dosya: KAYNAK + 'static/js/notlar.js',
                kod: `pencere.close();
»mesajGoster(m('kaydedildi'));
await listele();`,
                paket: 'JSON',
                sonuc: '<h2>Kişisel notlar</h2><p class="tamam">Kaydedildi</p><div class="satir"><b>Doktora sor</b><span>Demir hapi</span></div>'
            }
        ]
    },
    // =====================================================================
    {
        id: 'sil', ad: 'Kilo sil',
        senaryolar: [{ id: 'benim', ad: 'Kendi kaydı' }, { id: 'baskasi', ad: 'Başkasının kaydı' }],
        ekran: s => `<h2>Kilo günlüğü</h2>
            <p class="uyari" hidden></p>
            <div class="satir"><b>64,5 kg</b><span>20 Aralık 2026</span><small>${s === 'baskasi' ? 'Bu kayıt başka birine ait' : 'Sabah'}</small></div>
            <button type="button" class="dugme">Sil</button>`,
        ozet: {
            benim: 'Silmeden önce kayıt, numarası ve sahibiyle birlikte aranıyor. Bulunursa siliniyor.',
            baskasi: 'Kayıt hem numaraya hem sahibine göre arandığı için başkasının kaydı bulunamıyor ve silinemiyor.'
        },
        adimlar: [
            {
                kat: 'ekran', yon: 'in', sinif: 'ortak.js', baslik: 'Önce onay istenir',
                anlat: 'Kullanıcı onaylarsa kaydın numarası <b>DELETE</b> isteğiyle gönderilir. Başkasının kaydı ekranda görünmez; biri adresteki numarayı elle değiştirirse ne olacağını ikinci senaryo gösterir.',
                dosya: KAYNAK + 'static/js/ortak.js',
                kod: `if (!await onayla(metin, m('silOnay'))) {
    return;
}
try {
»    await api(adres, 'DELETE');`,
                paket: 'Kayıt numarası'
            },
            guvenlikGecis('/api/kilolar/1'),
            {
                kat: 'denetleyici', yon: 'in', sinif: 'KiloDenetleyicisi', baslik: 'Silme metodu çalışır',
                anlat: 'İstek <b>DELETE</b> olduğu için <b>@DeleteMapping</b> yazan metot seçilir.',
                dosya: JAVA + 'denetleyici/KiloDenetleyicisi.java',
                kod: `@DeleteMapping("/{id}")
public void sil(@PathVariable Long id) {
»    kiloServisi.sil(id);
}`,
                paket: 'id = 1'
            },
            kiminKaydi(),
            {
                kat: 'servis', yon: 'in', sinif: 'KiloServisi', baslik: 'Kayıt sahibiyle birlikte aranır',
                anlat: 'Yalnızca numarayla aramak güvenli olmazdı. Servis, kaydı giriş yapan kullanıcıyla birlikte arar.',
                dosya: JAVA + 'servis/KiloServisi.java',
                kod: `private KiloKaydi bul(Long id) {
»    return kiloDeposu.findByIdAndKullanici(id, kullaniciServisi.aktifKullanici())
            .orElseThrow(IslemHatasi::bulunamadi);
}`,
                paket: 'id + Kullanici'
            },
            {
                kat: 'depo', yon: 'in', sinif: 'KiloDeposu', baslik: 'Metot adı SQL’e dönüşür',
                anlat: 'Addaki <b>And</b>, sorguda <b>and</b> olur: numara <b>ve</b> kullanıcı eşleşmeli.',
                dosya: JAVA + 'depo/KiloDeposu.java',
                kod: `»Optional<KiloKaydi> findByIdAndKullanici(Long id, Kullanici kullanici);`,
                paket: 'id + Kullanici'
            },
            {
                kat: 'mysql', yon: 'in', sinif: 'kilo_kayitlari', baslik: 'Kayıt aranır',
                anlat: 'İki koşul birden doğruysa satır bulunur.',
                dosya: 'MySQL’e giden sorgu', iz: 'KILOSIL',
                kod: `select id, aciklama, kilo, kullanici_id, tarih
from kilo_kayitlari
»where id=? and kullanici_id=?`,
                degerler: '? yerine: kayıt numarası, giriş yapan kullanıcının numarası',
                paket: 'Var mı, yok mu?'
            },
            {
                s: ['baskasi'], kat: 'servis', yon: 'cik', hata: true, sinif: 'IslemHatasi', baslik: 'Kayıt bulunamadı',
                anlat: 'Kayıt var ama bu kullanıcının değil. Servis “bulunamadı” der, böylece kaydın varlığı bile belli olmaz.',
                dosya: JAVA + 'servis/IslemHatasi.java',
                kod: `public static IslemHatasi bulunamadi() {
»    return new IslemHatasi(HttpStatus.NOT_FOUND, "hata.bulunamadi");
}`,
                paket: 'IslemHatasi (404)'
            },
            {
                ...HATA_YAKALAYICI, s: ['baskasi'], baslik: 'Hata düzgün bir mesaja çevrilir',
                anlat: '<b>HataYakalayici</b> hatayı yakalar ve ekrana kısa bir mesaj gönderir.',
                paket: '404 + { "mesaj": "…" }'
            },
            {
                s: ['baskasi'], kat: 'ekran', yon: 'cik', hata: true, sinif: 'ortak.js', baslik: 'Mesaj görünür',
                anlat: 'Hiçbir şey silinmedi.',
                dosya: KAYNAK + 'static/js/ortak.js',
                kod: `} catch (hata) {
»    mesajGoster(hata.message);
}`,
                paket: 'Hata mesajı', mesaj: 'Bu kayıt bulunamadı. Silinmiş olabilir.'
            },
            {
                s: ['benim'], kat: 'servis', yon: 'in', sinif: 'KiloServisi', baslik: 'Kayıt bulundu, silinebilir',
                anlat: 'Servis bulunan kaydı depoya silmesi için verir.',
                dosya: JAVA + 'servis/KiloServisi.java',
                kod: `public void sil(Long id) {
»    kiloDeposu.delete(bul(id));
}`,
                paket: 'KiloKaydi (model)'
            },
            {
                s: ['benim'], kat: 'mysql', yon: 'in', sinif: 'kilo_kayitlari', baslik: 'Satır silinir',
                anlat: 'Deponun hazır <b>delete</b> metodu bu komuta dönüşür.',
                dosya: 'MySQL’e giden komut', iz: 'KILOSIL',
                kod: `»delete from kilo_kayitlari
where id=?`,
                degerler: '? yerine: 1',
                paket: '1 satır silindi'
            },
            {
                s: ['benim'], kat: 'ekran', yon: 'cik', sinif: 'ortak.js', baslik: '“Silindi” yazar, liste yenilenir',
                anlat: 'Cevap denetleyici üzerinden döner. JavaScript mesajı gösterir ve listeyi yeniden ister.',
                dosya: KAYNAK + 'static/js/ortak.js',
                kod: `await api(adres, 'DELETE');
»mesajGoster(m('silindi'));
await yenile();`,
                paket: '200 (başarılı)',
                sonuc: '<h2>Kilo günlüğü</h2><p class="tamam">Silindi</p><p>Kayıt artık listede yok.</p>'
            }
        ]
    }
];
