# Momiq – Hamilelik Takip Uygulaması

Türkçe öncelikli, telefonda ve tarayıcıda çalışan bir Spring Boot web uygulaması. Gebelik haftası, bebek gelişimi, tekme sayacı, kilo, randevu, not, kontrol listesi, kaynaklı asistan ve paylaşım izinlerini içerir.

> Bu uygulama genel bilgi verir; doktorun veya ebenin yerine geçmez. Sağlık içerikleri henüz bir uzman tarafından incelenmemiştir.

Tasarım ve mimari planı: [docs/tasarim-plani.md](docs/tasarim-plani.md)

## 1. Çalıştırma

**Gerekenler:** Java 17 veya üstü, MySQL 8. Maven kurmanız gerekmez, `mvnw` projeyle gelir.

**En kolay yol (Windows):** Proje klasöründeki `baslat.cmd` dosyasına çift tıklayın, sorulduğunda MySQL `root` şifrenizi yazın ve <http://localhost:8080> adresini açın.

Elle başlatmak için PowerShell'de proje klasöründe:

```powershell
$env:MOMIQ_VT_SIFRE = "mysql-sifreniz"
```

```powershell
.\mvnw.cmd spring-boot:run
```

Sonra tarayıcıda <http://localhost:8080> adresini açın. `momiq` veritabanı ve tablolar ilk açılışta kendiliğinden oluşur. Hızlıca görmek için karşılama ekranındaki **"Hesap açmadan demo ile dene"** düğmesini kullanın.

macOS/Linux: `MOMIQ_VT_SIFRE=... ./mvnw spring-boot:run`

**Testler** (MySQL gerekmez, bellek içi H2 kullanır):

```powershell
.\mvnw.cmd test
```

**Tek dosya olarak paketleme:** `.\mvnw.cmd package`, ardından `java -jar target/momiq-1.0.0.jar`

**Telefonda deneme:** Bilgisayar ve telefon aynı ağdayken `http://BILGISAYAR-IP:8080` açılır. Ana ekrana ekleme (PWA), çevrimdışı ekran ve sistem bildirimi için tarayıcılar HTTPS ister; bunlar bilgisayarda `localhost` üzerinde HTTPS olmadan da çalışır.

## 2. Ortam değişkenleri

| Değişken | Varsayılan | Açıklama |
|---|---|---|
| `MOMIQ_VT_SIFRE` | boş | MySQL şifresi |
| `MOMIQ_VT_KULLANICI` | `root` | MySQL kullanıcısı |
| `MOMIQ_VT_ADRES` | `jdbc:mysql://localhost:3306/momiq?createDatabaseIfNotExist=true` | Veritabanı adresi |
| `MOMIQ_SIFRELEME_ANAHTARI` | geliştirme anahtarı | Kişisel metinleri şifreler. Gerçek kullanımda uzun, rastgele bir değer verin ve kaybetmeyin; değişirse eski notlar okunamaz |
| `MOMIQ_PORT` | `8080` | Sunucu portu |
| `MOMIQ_GUVENLI_CEREZ` | `false` | HTTPS ile yayınlarken `true` yapın |
| `MOMIQ_YAPAY_ZEKA_ACIK` | `false` | `true` ise asistan Claude modeline bağlanır |
| `ANTHROPIC_API_KEY` | – | Yalnızca yapay zekâ açıkken gerekir ([Claude Console](https://platform.claude.com)); kullanım ücretlidir |
| `IYZICO_API_ANAHTARI`, `IYZICO_GIZLI_ANAHTAR` | – | iyzico **test** anahtarları (`sandbox-` ile başlar). Boşsa Premium ödemesi kapalıdır |

Bütün ayarlar açıklamalarıyla [application.properties](src/main/resources/application.properties) dosyasındadır. **Uygulamanın adı** oradaki `momiq.uygulama-adi` satırından değişir.

## 3. Teknolojiler

| Katman | Teknoloji | Ne işe yarıyor? |
|---|---|---|
| Backend | Java 17, Spring Boot 4.2 | Uygulamanın temeli |
| Web | Spring Web MVC, Thymeleaf | HTML sayfaları ve JSON uç noktaları |
| Veri | Spring Data JPA, Hibernate, MySQL | Kayıtların saklanması |
| Güvenlik | Spring Security | Giriş, oturum, CSRF koruması, BCrypt |
| Arayüz | HTML, CSS, JavaScript | Ek kütüphane veya derleme adımı yok; grafikler SVG ile çizilir |
| Asistan | Anthropic Java kütüphanesi | İsteğe bağlı Claude bağlantısı |
| Test | JUnit, MockMvc, H2 | Otomatik testler |

## 4. Klasör yapısı

```
src/main/java/com/momiq/
├── MomiqUygulamasi.java   Başlangıç noktası
├── ayar/                  Güvenlik, dil, şifreleme, içerik yükleme
├── denetleyici/           Sayfalar ve /api uç noktaları
├── servis/                İş kuralları
├── depo/                  Veritabanı sorguları
├── model/                 Tablolar ve seçenek listeleri (enum)
└── dto/                   Formlardan gelen ve ekrana giden veriler (record)

src/main/resources/
├── templates/             HTML sayfaları (parcalar/duzen.html ortak iskelet)
├── static/css, js, resimler, yazi-tipleri
├── icerik/                Haftalık içerik ve asistan kaynakları (JSON)
├── mesajlar.properties    Türkçe metinler
├── mesajlar_en.properties İngilizce metinler
└── application.properties

src/test/java/com/momiq/   Testler
docs/                      Tasarım planı ve veritabanı şeması
```

**Bir istek nasıl ilerler?** `kilo-takibi.html` formu → `kilo.js` → `POST /api/kilolar` → `KiloDenetleyicisi` → `KiloServisi` → `KiloDeposu` → `kilo_kayitlari` tablosu.

Sınıf, metot ve değişken adları Türkçedir. Yalnızca Spring'in belirlediği adlar İngilizce kalır (`findBy...`, `loadUserByUsername`, `localeResolver`).

## 5. Veritabanı

Tam SQL: [docs/veritabani-semasi.sql](docs/veritabani-semasi.sql)

| Tablo | İçeriği | İlişki |
|---|---|---|
| `kullanicilar` | Hesap ve görünüm tercihleri | Ana tablo |
| `gebelik_bilgileri` | Tahmini doğum tarihi, durum | Kullanıcı ile 1-1 |
| `bildirim_ayarlari` | Bildirim tercihleri | Kullanıcı ile 1-1 |
| `tekme_oturumlari` | Sayım oturumları | Kullanıcı ile 1-n |
| `tekme_kayitlari` | Oturumdaki tek tek hareketler | Oturum ile 1-n |
| `kilo_kayitlari` | Kilo günlüğü (her zaman kg) | Kullanıcı ile 1-n |
| `randevular` | Randevular | Kullanıcı ile 1-n |
| `kisisel_notlar` | Notlar (şifreli) | Kullanıcı ile 1-n |
| `kontrol_listeleri` | Liste maddeleri (şifreli) | Kullanıcı ile 1-n |
| `gunluk_durumlar` | Günlük ruh hâli ve belirti | Kullanıcı ile 1-n, günde bir kayıt |
| `paylasim_izinleri` | Yakınlara verilen izinler | Sahip ve izleyici olarak iki kullanıcı |
| `siparisler` | Premium siparişleri ve ödeme durumu (kart bilgisi tutulmaz) | Kullanıcı ile 1-n |
| `siparis_urunleri` | Siparişteki ürünler: ad, adet, birim fiyat | Sipariş ile 1-n |
| `bebek_gelisimleri` | 42 haftalık içerik | Ortak içerik |
| `saglik_icerikleri` | Asistanın kaynak metinleri | Ortak içerik |

## 6. API uç noktaları

Kayıt ve demo dışındaki bütün `/api` adresleri giriş ister. Veri değiştiren isteklerde CSRF başlığı gerekir; `ortak.js` içindeki `api()` bunu ekler.

| Yöntem | Adres | Görev |
|---|---|---|
| POST | `/giris`, `/cikis` | Giriş ve çıkış (form) |
| POST | `/api/hesap/kayit`, `/api/hesap/demo` | Hesap veya demo hesabı açma |
| PUT | `/api/hesap/tercihler` | Dil, birim, görünüm |
| GET | `/api/hesap/disa-aktar` | Bütün verileri JSON olarak indirme |
| POST | `/api/hesap/kayitlari-sil`, `/api/hesap/hesabi-sil` | Kalıcı silme (şifre ister) |
| GET, PUT | `/api/gebelik` | Gebelik özeti, tarih kaydetme |
| PUT | `/api/gebelik/durum` | Gebelik durumunu değiştirme |
| GET | `/api/gelisim/{hafta}` | Haftalık içerik |
| GET, POST | `/api/tekme-oturumlari` | Geçmiş, yeni oturum |
| GET | `/api/tekme-oturumlari/aktif` | Süren oturum |
| POST | `/api/tekme-oturumlari/{id}/hareketler` | Hareket ekleme |
| DELETE | `/api/tekme-oturumlari/{id}/hareketler/son` | Son hareketi geri alma |
| POST | `/api/tekme-oturumlari/{id}/bitir` | Oturumu bitirme |
| DELETE | `/api/tekme-oturumlari/{id}` | Oturumu silme |
| GET, POST, PUT, DELETE | `/api/kilolar`, `/api/kilolar/{id}` | Kilo kayıtları |
| GET, POST, PUT, DELETE | `/api/randevular`, `/api/randevular/{id}` | Randevular |
| GET | `/api/randevular/{id}/takvim` | Takvim dosyası (.ics) |
| GET, POST, PUT, DELETE | `/api/notlar`, `/api/notlar/{id}` | Notlar |
| GET, POST, PUT, DELETE | `/api/listeler`, `/api/listeler/{id}` | Kontrol listesi maddeleri |
| GET, PUT, DELETE | `/api/gunluk/bugun` | Bugünün ruh hâli ve belirtileri |
| GET, PUT | `/api/bildirimler/ayarlar` | Bildirim tercihleri |
| POST | `/api/bildirimler/bekleyenler` | O an gösterilecek hatırlatmalar |
| GET, POST, PUT, DELETE | `/api/paylasimlar`, `/api/paylasimlar/{id}` | Verilen izinler |
| POST | `/api/paylasimlar/kod` | Davet kodunu kullanma |
| GET, DELETE | `/api/paylasimlar/gelen`, `/api/paylasimlar/gelen/{id}` | Benimle paylaşılanlar |
| POST | `/api/asistan` | Soru sorma |
| PUT, DELETE | `/api/asistan/onay` | Asistanı açma, kapatma |
| GET | `/api/premium` | Üyelik bilgisi ve siparişler |
| POST | `/odeme` | Sipariş oluşturma ve ödeme sayfası (HTML) |
| POST | `/api/premium/siparisler/{id}/kontrol` | Yarıda kalan ödemenin sonucunu sorma |
| GET | `/api/premium/rapor` | Doktor raporu (yalnızca Premium) |
| POST | `/odeme/sonuc` | iyzico'nun ödeme sonunda döndüğü adres |

## 7. Test sonuçları

27 Aralık 2026: **85 test çalıştı, 85'i geçti.**

| Sınıf | Test | Kapsam |
|---|---|---|
| `GebelikTesti` | 17 | Hafta hesabı, tarih değişikliği, durum değişikliği, 42 haftanın içeriği |
| `KayitTesti` | 10 | Kilo, tekme oturumu, randevu, not, liste, günlük kayıt, şifreleme |
| `BildirimTesti` | 5 | Tercihlerin kaydı, sessiz saat, susturma, durum değişince kapanma |
| `GuvenlikTesti` | 10 | Giriş, başkasının kaydına erişememe, paylaşım, dışa aktarma, silme, demo |
| `AsistanTesti` | 27 | Acil durum kuralları, kaynaklı yanıt, kaynak yokken dürüst yanıt |
| `OdemeTesti` | 11 | Sipariş, ödeme sayfası, tekrar gelen sonuç, yanlış tutar, süre, doktor raporu (iyzico'nun taklidiyle) |
| `IyzicoTesti` | 5 | Modellerin iyzico nesnelerine çevrilmesi, yalnızca test anahtarı kabulü, yanıtın imzası |

Ayrıca MySQL 8.0 üzerinde tarayıcıyla elle denendi: kayıt, kurulum, ekleme-düzenleme-silme akışları, 320 px genişlikte büyük yazı, İngilizce arayüz ve sunucu kapalıyken çevrimdışı ekran.

## 8. Asistan nasıl çalışır?

1. `AsistanKurallari` soruyu inceler. Acil belirti, hareket azalması, ilaç veya test sorusuysa hazır yönlendirme gösterilir; yapay zekâ çağrılmaz.
2. Kullanıcı asistanı açmadıysa yanıt verilmez.
3. `saglik_icerikleri` tablosunda ilgili kaynak aranır. Kaynak yoksa bu açıkça söylenir.
4. Yapay zekâ bağlıysa yalnızca soru ve bulunan kaynak metinleri gönderilir. Bağlı değilse kaynak metni olduğu gibi gösterilir.

Yapay zekâ açıldığında soru metni Anthropic'e gider; varsayılan Claude Opus 5.6 modelinde istekler orada 30 güne kadar saklanabilir. Bu bilgi kullanıcıya onaydan önce gösterilir.

## 9. İçerik ve kaynaklar

İçerikler [icerik](src/main/resources/icerik) klasöründeki JSON dosyalarındadır ve her açılışta veritabanına yüklenir. Bu yüzden değişiklikleri veritabanında değil dosyada yapın.

- NHS "Best Start in Life" haftalık rehberi ve NHS gebelik sayfaları ([Open Government Licence](https://www.nationalarchives.gov.uk/doc/open-government-licence/version/3/)); Türkçe özetlenmiştir.
- T.C. Sağlık Bakanlığı, [Doğum Öncesi Bakım Yönetim Rehberi (2018)](https://platform.who.int/docs/default-source/mca-documents/policy-documents/guideline/TUR-MN-21-01-GUIDELINE-2018-tur-Antenatal-Care-Management-Guidelines.pdf): tehlike işaretleri ve izlem haftaları.

Bir uzman inceleme yaptığında ilgili kayda `inceleyenUzmanRolu` yazılır (örneğin `"Kadın hastalıkları ve doğum uzmanı"`) ve `sonGozdenGecirme` tarihi güncellenir. Ekrandaki "Uzman incelemesi bekliyor" yazısı kendiliğinden değişir.

Yazı tipleri (Literata, Figtree) açık lisanslıdır; lisansları `static/yazi-tipleri` içindedir. Çizimler ve simgeler bu proje için hazırlanmıştır.

## 10. Bilinen eksiklikler ve sınırlamalar

- **Uzman onayı yok.** İçerikler kaynaklarıyla karşılaştırıldı ama bir sağlık uzmanı incelemedi. Gerçek kullanıcılara açmadan önce bu inceleme şarttır.
- **Gerçek Claude API'siyle denenmedi.** Bağlantı, yerel bir taklit sunucuyla sınandı; gerçek anahtarla yanıt kalitesi ayrıca denenmelidir.
- **Acil durum kuralları kelime eşleştirir.** Beklenmedik ifadeleri kaçırabilir veya gereksiz yere uyarabilir.
- **Bildirimler uygulama bir sekmede açıkken çalışır.** Uygulama kapalıyken bildirim için Web Push altyapısı gerekir. Randevuyu telefon takvimine eklemek bunun pratik yoludur.
- **Sağlık içerikleri yalnızca Türkçedir.** İngilizce seçilince arayüz değişir, içerik Türkçe kalır.
- **Şifreleme serbest metinleri kapsar.** Tarih, kilo değeri, ruh hâli seçimi, randevu başlığı ve yeri ile telefon şifrelenmez.
- **Sunucu tek makinedir.** Uygulama ve veritabanı aynı EC2 sunucusunda çalışır; düzenli yedek ayrıca kurulmalıdır.
- E-posta doğrulama, şifre sıfırlama ve art arda hatalı giriş engeli yoktur.
- Saatler Türkiye saatine göredir (`momiq.saat-dilimi`).
- Tekil gebeliğe göre hazırlanmıştır; çoğul gebelik için ayrı içerik yoktur.
- KVKK aydınlatma metni ve hukuki uygunluk için uzman desteği alınmalıdır.

## 11. Premium ve iyzico

Ödeme yalnızca iyzico'nun **test ortamında** (sandbox) çalışır; gerçek para çekilmez. `sandbox-` ile başlamayan anahtarlar kabul edilmez.

1. Kullanıcı `/premium` sayfasında süreyi seçip **Ödemeye geç** der. `SiparisServisi` siparişi `siparisler` ve `siparis_urunleri` tablolarına "bekliyor" olarak kaydeder.
2. `OdemeServisi`, Momiq modellerini iyzico nesnelerine çevirir: `Kullanici` → `Buyer` ve `Address`, `SiparisUrun` → `BasketItem`, `Siparis` → `CreateCheckoutFormInitializeRequest`.
3. iyzico'nun gönderdiği form (`CheckoutFormInitialize`) `odeme.html` sayfasına eklenir. Kart bilgisi doğrudan iyzico'ya gider, Momiq'in sunucusuna gelmez.
4. Ödeme bitince tarayıcı `/odeme/sonuc` adresine döner. Bu istekten yalnızca `token` alınır.
5. Sonuç `RetrieveCheckoutFormRequest` ile iyzico'ya ayrıca sorulur. İmza, tutar ve sipariş numarası uyuşuyorsa Premium açılır.

iyzico'nun kodu yalnızca ödeme sayfasında çalışabilir (`Content-Security-Policy`) ve o sayfada sağlık bilgisi bulunmaz. iyzico'ya ad, e-posta ve sipariş tutarı gönderilir; Momiq'in sormadığı kimlik numarası ve adres yerine test değerleri kullanılır. Gerçek ödemeye geçmek için bu bilgilerin alınması, satış sözleşmesi, iade koşulları ve iyzico üye iş yeri başvurusu gerekir.

Sunucuda anahtarları girmek için: `sudo bash momiq/sunucu/iyzico-anahtar.sh`

## 12. Yayınlama: GitHub ve AWS

Site, AWS EC2 üzerindeki Ubuntu sunucusunda çalışır. Kodun yolu: bilgisayar → GitHub → EC2.

1. Bilgisayarda testler çalıştırılır ve kod gönderilir: `git push`
2. Sunucuda `bash momiq/sunucu/guncelle.sh` çalıştırılır. Betik son kodu GitHub'dan alır, derler ve siteyi yeniden başlatır.

- `sunucu/kur.sh`: Java, MySQL ve Caddy'yi (HTTPS) kurar, uygulamayı hizmet olarak başlatır.
- `sunucu/guncelle.sh`: Siteyi GitHub'daki son sürüme getirir. Yeni sürüm açılmazsa eskisine döner.
- Şifreler GitHub'da değil, yalnızca sunucudaki `/etc/momiq.env` dosyasındadır.

Bu proje ders kapsamında hazırlanmıştır.
