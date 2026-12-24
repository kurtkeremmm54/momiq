# Momiq – Tasarım ve Mimari Planı

Bu belge kod yazılmadan önce hazırlandı. Uygulamanın ekran akışını, bileşenlerini, veritabanını ve temel kararlarını anlatır.

## 1. Ekran akışı

```mermaid
flowchart TD
    A[Karşılama] --> B[Kayıt / Giriş]
    A --> D[Demo modu]
    B --> C[Gebelik bilgileri kurulumu]
    C --> E[Ana sayfa]
    D --> E
    B -->|Yalnızca paylaşım görecek yakın| P[Paylaşım izinleri]
    E --> F[Haftalık gelişim]
    E --> G[Tekme sayacı] --> H[Tekme geçmişi]
    E --> I[Kilo günlüğü] --> J[Kilo grafiği]
    E --> K[Takvim ve randevular]
    E --> L[Notlar]
    E --> M[Kontrol listeleri]
    E --> N[Yapay zekâ asistanı]
    E --> O[Daha fazla]
    O --> P
    O --> Q[Bildirim ayarları]
    O --> R[Gizlilik ve güvenlik] --> S[Dışa aktarma ve hesap silme]
    O --> T[Gebelik durumunu değiştirme] --> S
    O --> U[Görünüm, dil ve birim]
```

## 2. Ekranlar ne işe yarar?

| # | Ekran | Adres | Görevi |
|---|---|---|---|
| 1 | Karşılama | `/` | Uygulamayı tanıtır; kayıt, giriş ve demo seçeneklerini sunar |
| 2 | Kurulum | `/kurulum` | Son adet tarihi **veya** tahmini doğum tarihini alır, sonradan da değiştirir |
| 3 | Ana sayfa | `/ana-sayfa` | Hafta ve gün, kalan süre, bugünün özeti, kısayollar, ruh hâli kaydı |
| 4 | Haftalık gelişim | `/gelisim` | Haftanın çizimi, boy karşılaştırması, anne adayındaki değişiklikler, hazırlık |
| 5 | Tekme sayacı | `/tekme-sayaci` | Oturum başlatma, hareket kaydı, oturumu bitirme |
| 6 | Tekme geçmişi | `/tekme-gecmisi` | Geçmiş oturumlar ve saat dilimlerine göre dağılım |
| 7 | Kilo günlüğü | `/kilo` | Kilo ekleme, düzenleme, silme |
| 8 | Kilo grafiği | `/kilo-grafigi` | Veritabanındaki kayıtlardan çizilen grafik |
| 9 | Takvim ve randevular | `/randevular` | Aylık takvim, randevu işlemleri, takvime ekleme (.ics) |
| 10 | Notlar | `/notlar` | Kişisel notlar |
| 11 | Kontrol listeleri | `/listeler` | Hastane çantası, doğum planı, doktora sorulacaklar |
| 12 | AI sohbet | `/asistan` | Kaynaklı bilgilendirme |
| 13 | Paylaşım izinleri | `/paylasim` | Davet kodu, paylaşılacak bilgilerin seçimi, iptal |
| 14 | Bildirim ayarları | `/bildirimler` | Açma, kapatma, sessiz saat, geçici susturma |
| 15 | Gizlilik ve güvenlik | `/gizlilik` | Hangi veri neden tutuluyor, ne kadar saklanıyor |
| 16 | Dışa aktarma ve silme | `/hesap` | JSON indirme, kayıtları silme, hesabı silme |
| 17 | Gebelik durumu | `/gebelik-durumu` | Durum değişikliğini sakin bir dille kaydetme |

Yardımcı ekranlar: giriş, kayıt, daha fazla menüsü, ayarlar, paylaşılan bilgi görünümü, hata ve çevrimdışı ekranı.

## 3. Mimari

```
Tarayıcı (HTML + CSS + JavaScript)
   │  sayfa isteği            │  fetch ile JSON
   ▼                          ▼
SayfaDenetleyicisi      Diğer denetleyiciler (/api/...)
   └────────────┬─────────────┘
             Servis      iş kuralları, sahiplik denetimi
                │
              Depo       Spring Data JPA
                │
              MySQL
```

- **Denetleyici** isteği alır ve servise iletir; iş kuralı içermez.
- **Servis** her kayıt için "bu kayıt oturumu açan kişiye mi ait?" sorusunu sorgunun içinde sorar.
- **Depo** veritabanı sorgularını içerir.
- **DTO** (Java `record`) istemciden gelen veriyi taşır ve doğrular.
- Arayüz (interface) + uygulama sınıfı ikilisi, soyut sınıf veya ek katman yoktur. Tek zorunlu interface, Spring Data'nın depolarıdır.

## 4. Veritabanı

```mermaid
erDiagram
    kullanicilar ||--o| gebelik_bilgileri : "1-1"
    kullanicilar ||--o| bildirim_ayarlari : "1-1"
    kullanicilar ||--o{ tekme_oturumlari : "1-n"
    tekme_oturumlari ||--o{ tekme_kayitlari : "1-n"
    kullanicilar ||--o{ kilo_kayitlari : "1-n"
    kullanicilar ||--o{ randevular : "1-n"
    kullanicilar ||--o{ kisisel_notlar : "1-n"
    kullanicilar ||--o{ kontrol_listeleri : "1-n"
    kullanicilar ||--o{ gunluk_durumlar : "1-n"
    kullanicilar ||--o{ paylasim_izinleri : "sahip"
    kullanicilar |o--o{ paylasim_izinleri : "izleyici"
    bebek_gelisimleri
    saglik_icerikleri
```

`bebek_gelisimleri` ve `saglik_icerikleri` herkese ortak içerik tablolarıdır. Her satırda kaynak adı, kaynak adresi, inceleyen uzman rolü ve son gözden geçirme tarihi bulunur.

Kullanıcı silindiğinde ona ait bütün satırlar veritabanı düzeyinde silinir (`ON DELETE CASCADE`).

## 5. Temel kararlar

1. **Tek gerçek tarih:** Yalnızca tahmini doğum tarihi saklanır. Son adet tarihi girilirse 280 gün eklenir. Hafta her istekte yeniden hesaplanır, bu yüzden tarih değişince her ekran kendiliğinden güncellenir.
2. **Kilo hep kilogram saklanır.** Libre yalnızca gösterimde çevrilir.
3. **Asistan önce güvenlik kurallarına bakar.** Acil olabilecek ifadelerde yapay zekâ hiç çağrılmaz. Diğer sorularda yalnızca `saglik_icerikleri` tablosundaki kaynaklı metinler kullanılır.
4. **Bildirimler açık onayla başlar.** Gebelik durumu değişince kapanır, kendiliğinden açılmaz.
5. **Paylaşım hesap bazlıdır.** Herkese açık bağlantı yoktur; yakının kendi hesabı olur, davet kodunu girer ve yalnızca seçilen bilgileri okur.
6. **Serbest metinler şifreli saklanır** (AES-GCM): notlar, günlük notu, randevu açıklaması, kilo notu, kontrol listesi maddeleri.
7. **Demo modu** her tıklamada ayrı, geçici bir hesap açar; 24 saat sonra silinir.

## 6. Tasarım dili

| Rol | Renk | Kullanım |
|---|---|---|
| Krem | `#FBF5EE` | Sayfa zemini |
| Mürdüm | `#3D2A3C` | Metin |
| Gül kurusu | `#8C3B5E` | Ana düğme ve vurgu |
| Yumuşak pembe | `#F4D3D8` | 2. trimester, kart zemini |
| Lavanta | `#DAD1EE` | 3. trimester, kart zemini |
| Şeftali | `#FBDCC4` | 1. trimester, kart zemini |
| Adaçayı | `#C4D2BB` | Tamamlanan işler, sakin bilgi |

- **Başlıklar:** Literata. **Metin:** Figtree. İkisi de Türkçe karakter destekler ve projeyle birlikte gelir.
- **İmza öğesi:** 40 taç yapraklı gebelik halkası. Her yaprak bir haftadır; ortasında o haftaya özgü bebek çizimi vardır.
- **Bileşenler:** kart, düğme, form alanı, bilgi kutusu, liste satırı, pencere (`dialog`), anahtar (switch), sekme, boş durum, yükleniyor iskeleti, kısa mesaj (toast), alt gezinme çubuğu (mobil), yan menü (geniş ekran).
- **Erişilebilirlik:** en az 4,5:1 metin kontrastı, 44 px dokunma alanı, klavye odağı, ekran okuyucu etiketleri, büyük yazı ve animasyon kapatma seçenekleri, durumların renk dışında metin/ikonla da belirtilmesi.

## 7. Test planı

Gebelik haftası hesabı, tarih değişikliği, kilo, tekme oturumu, randevu, bildirim tercihleri; ayrıca başka kullanıcının kaydına erişememe, asistan güvenlik kuralları, paylaşım izinleri, dışa aktarma ve hesap silme.
