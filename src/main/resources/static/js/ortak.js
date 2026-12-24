// Bütün sayfaların kullandığı yardımcı fonksiyonlar.

const METINLER = JSON.parse(document.getElementById('metinler').textContent);
const DIL = document.documentElement.lang === 'en' ? 'en-GB' : 'tr-TR';
const LIBRE_KG = 0.45359237;

/** Çeviri metnini getirir; {0}, {1} yerlerine değerleri koyar. */
function m(anahtar, ...degerler) {
    const metin = METINLER[anahtar] ?? anahtar;
    return metin.replace(/\{(\d)\}/g, (_, sira) => degerler[sira] ?? '');
}

/** Sunucuya istek gönderir, JSON yanıtı döndürür. Hata olursa kullanıcıya gösterilebilir bir mesaj fırlatır. */
async function api(adres, yontem = 'GET', govde) {
    const csrf = document.querySelector('meta[name="csrf"]');
    let yanit;
    try {
        yanit = await fetch('/api' + adres, {
            method: yontem,
            headers: { 'Content-Type': 'application/json', [csrf.dataset.baslik]: csrf.content },
            body: govde === undefined ? undefined : JSON.stringify(govde)
        });
    } catch {
        throw new Error(m('baglantiYok'));
    }
    const metin = await yanit.text();
    if (yanit.ok) {
        return metin ? JSON.parse(metin) : null;
    }
    if (yanit.status === 401 || yanit.status === 403) {
        throw new Error(m('oturumBitti'));
    }
    let mesaj = m('genelHata');
    try {
        mesaj = JSON.parse(metin).mesaj ?? mesaj;
    } catch { /* Yanıt JSON değilse genel mesaj gösterilir. */ }
    throw new Error(mesaj);
}

/** HTML öğesi oluşturur. Metinler her zaman düz metin olarak eklenir; böylece zararlı kod çalışamaz. */
function oge(etiket, ozellikler = {}, ...cocuklar) {
    const yeni = document.createElement(etiket);
    for (const [ad, deger] of Object.entries(ozellikler)) {
        if (ad.startsWith('on')) {
            yeni.addEventListener(ad.slice(2), deger);
        } else if (deger !== null && deger !== undefined && deger !== false) {
            yeni.setAttribute(ad, deger === true ? '' : deger);
        }
    }
    yeni.append(...cocuklar.filter(cocuk => cocuk !== null && cocuk !== undefined));
    return yeni;
}

/** Simge dosyasından bir simge oluşturur. */
function simge(ad) {
    const SVG = 'http://www.w3.org/2000/svg';
    const svg = document.createElementNS(SVG, 'svg');
    svg.setAttribute('class', 'simge');
    svg.setAttribute('aria-hidden', 'true');
    const kullan = document.createElementNS(SVG, 'use');
    kullan.setAttribute('href', '/resimler/simgeler.svg#' + ad);
    svg.append(kullan);
    return svg;
}

/** Düzenle ve sil düğmeleri. */
function satirDugmeleri(ad, duzenle, sil) {
    return oge('div', { class: 'satir-dugmeleri' },
        duzenle && oge('button', { type: 'button', class: 'yuvarlak', 'aria-label': m('duzenle', ad), onclick: duzenle }, simge('kalem')),
        oge('button', { type: 'button', class: 'yuvarlak', 'aria-label': m('sil', ad), onclick: sil }, simge('cop')));
}

/** Kayıt yokken gösterilen açıklama. */
function bosDurum(baslik, aciklama) {
    return oge('div', { class: 'bos-durum' }, simge('filiz'), oge('h2', {}, baslik), oge('p', {}, aciklama));
}

/** Verileri yükler; hata olursa kutuda mesaj ve "Yeniden dene" düğmesi gösterir. */
async function yukle(kutu, islem) {
    try {
        await islem();
    } catch (hata) {
        kutu.replaceChildren(oge('div', { class: 'bos-durum', role: 'alert' },
            simge('uyari'), oge('p', {}, hata.message),
            oge('button', { type: 'button', class: 'dugme ikincil', onclick: () => yukle(kutu, islem) }, m('yenidenDene'))));
    }
}

/** Form gönderimini yönetir: düğmeyi kilitler, hatayı formun içinde gösterir. */
function formBagla(form, islem) {
    const hataKutusu = form.querySelector('.form-hata');
    const dugme = form.querySelector('button:not([type="button"])');
    form.addEventListener('submit', async olay => {
        olay.preventDefault();
        hataKutusu.hidden = true;
        dugme.disabled = true;
        try {
            await islem(new FormData(form));
        } catch (hata) {
            hataKutusu.textContent = hata.message;
            hataKutusu.hidden = false;
        } finally {
            dugme.disabled = false;
        }
    });
}

/** Ekranın altında kısa bir mesaj gösterir. */
function mesajGoster(metin, adres) {
    const kutu = document.getElementById('mesajlar');
    const mesaj = oge('p', {}, metin, adres ? oge('a', { href: adres }, m('ac')) : null);
    kutu.append(mesaj);
    setTimeout(() => mesaj.remove(), adres ? 12000 : 4000);
}

/** Onay penceresi açar; kullanıcı kabul ederse true döner. */
function onayla(metin, dugmeMetni) {
    const pencere = document.getElementById('onay-penceresi');
    const [vazgec, kabul] = pencere.querySelectorAll('button');
    document.getElementById('onay-metni').textContent = metin;
    kabul.textContent = dugmeMetni;
    pencere.showModal();
    return new Promise(sonuc => {
        const kapat = cevap => {
            pencere.close();
            sonuc(cevap);
        };
        vazgec.onclick = () => kapat(false);
        kabul.onclick = () => kapat(true);
        pencere.oncancel = () => sonuc(false); // Esc tuşu
    });
}

/** Onay alıp siler, sonra listeyi yeniler. */
async function onaylaVeSil(metin, adres, yenile) {
    if (!await onayla(metin, m('silOnay'))) {
        return;
    }
    try {
        await api(adres, 'DELETE');
        mesajGoster(m('silindi'));
        await yenile();
    } catch (hata) {
        mesajGoster(hata.message);
    }
}

// ---- Tarih ve sayı biçimleri ----

/** "2026-12-23" metnini saat dilimi kayması olmadan tarihe çevirir. */
function tarihOku(metin) {
    const [gun, saat = '00:00'] = metin.split('T');
    const [yil, ay, ayinGunu] = gun.split('-').map(Number);
    const [saatDegeri, dakika] = saat.split(':').map(Number);
    return new Date(yil, ay - 1, ayinGunu, saatDegeri, dakika);
}

function tarihYaz(metin, secenekler = { day: 'numeric', month: 'long', year: 'numeric' }) {
    return tarihOku(metin).toLocaleDateString(DIL, secenekler);
}

function saatYaz(metin) {
    return tarihOku(metin).toLocaleTimeString(DIL, { hour: '2-digit', minute: '2-digit' });
}

function sayiYaz(sayi, basamak = 1) {
    return sayi.toLocaleString(DIL, { maximumFractionDigits: basamak });
}

/** Kilogramı kullanıcının seçtiği birime çevirir. */
function birimeCevir(kg) {
    return document.body.dataset.birim === 'LB' ? kg / LIBRE_KG : kg;
}

function kiloYaz(kg) {
    return sayiYaz(birimeCevir(kg)) + ' ' + document.body.dataset.birim.toLowerCase();
}

/** Saniyeyi 05:32 veya 1:05:32 biçiminde yazar. */
function sureYaz(saniye) {
    const iki = sayi => String(sayi).padStart(2, '0');
    const saat = Math.floor(saniye / 3600);
    const dakika = Math.floor(saniye / 60) % 60;
    return (saat ? saat + ':' : '') + iki(dakika) + ':' + iki(Math.floor(saniye % 60));
}

document.querySelectorAll('time.tarih').forEach(zaman => {
    zaman.textContent = tarihYaz(zaman.dateTime);
});

// Vazgeç düğmeleri bulundukları pencereyi kapatır.
document.querySelectorAll('[data-kapat]').forEach(dugme => {
    dugme.addEventListener('click', () => dugme.closest('dialog').close());
});

// ---- Çevrimdışı uyarısı ve PWA ----

function baglantiyiGoster() {
    document.getElementById('cevrimdisi-seridi').hidden = navigator.onLine;
}
window.addEventListener('online', baglantiyiGoster);
window.addEventListener('offline', baglantiyiGoster);
baglantiyiGoster();

if ('serviceWorker' in navigator) {
    navigator.serviceWorker.register('/servis-calisani.js').catch(() => { /* PWA desteği isteğe bağlıdır. */ });
}

// ---- Hatırlatmalar: yalnızca kullanıcı açtıysa, sayfa açıkken dakikada bir bakılır ----

async function hatirlatmalaraBak() {
    try {
        for (const bildirim of await api('/bildirimler/bekleyenler', 'POST')) {
            mesajGoster(m('bildirim' + bildirim.tur), bildirim.adres);
            // Kilit ekranında görünebilecek bildirim, konusunu söylemez.
            if (document.hidden && 'Notification' in window && Notification.permission === 'granted') {
                const kayit = await navigator.serviceWorker.ready;
                kayit.showNotification(document.body.dataset.uygulama, { body: m('bildirimGenel'), icon: '/resimler/simge-192.png' });
            }
        }
    } catch { /* Bağlantı yoksa bir sonraki dakikada yeniden denenir. */ }
}

if (document.body.dataset.bildirim === 'true') {
    hatirlatmalaraBak();
    setInterval(hatirlatmalaraBak, 60000);
}
