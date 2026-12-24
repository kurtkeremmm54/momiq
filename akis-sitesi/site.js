// Sitenin çalışması: seçilen işlemi adım adım gösterir.
const ADIM_SURESI = 6000; // Otomatik oynatmada her adımın süresi (milisaniye)
const bul = id => document.getElementById(id);

let akis = AKISLAR[0];
let senaryo = '';
let sira = 0;          // 0: henüz düğmeye basılmadı, 1: ilk adım
let zamanlayici = null;

/** Seçilen senaryoda görünen adımlar. */
function adimlar() {
    return akis.adimlar.filter(adim => !adim.s || adim.s.includes(senaryo));
}

function akisSec(yeni) {
    akis = yeni;
    senaryoSec(akis.senaryolar[0]?.id ?? '');
}

function senaryoSec(yeni) {
    senaryo = yeni;
    git(0);
}

function git(yeniSira) {
    sira = Math.max(0, Math.min(yeniSira, adimlar().length));
    if (sira === adimlar().length) {
        durdur();
    }
    ciz();
    // Telefonda bölümler alt alta olduğu için açıklama görünür yere getirilir.
    if (sira > 0 && window.innerWidth < 1000) {
        bul('anlatim').scrollIntoView();
    }
}

// ---- Otomatik oynatma ----

function oynat() {
    clearInterval(zamanlayici);
    if (sira === adimlar().length) {
        sira = 0;
    }
    zamanlayici = setInterval(() => git(sira + 1), ADIM_SURESI);
    git(sira + 1);
}

function durdur() {
    clearInterval(zamanlayici);
    zamanlayici = null;
}

function oynatVeyaDurdur() {
    if (zamanlayici) {
        durdur();
        ciz();
    } else {
        oynat();
    }
}

function elleGit(yeniSira) {
    durdur();
    git(yeniSira);
}

// ---- Çizim ----

function ciz() {
    const liste = adimlar();
    const adim = liste[sira - 1];
    menuyuCiz();
    ekraniCiz(adim);
    kuleyiCiz(liste, adim);
    anlatimiCiz(liste, adim);
    altCubuguCiz(liste);
}

function dugme(metin, secili, islem) {
    const yeni = document.createElement('button');
    yeni.type = 'button';
    yeni.textContent = metin;
    yeni.setAttribute('aria-pressed', secili);
    yeni.addEventListener('click', islem);
    return yeni;
}

function menuyuCiz() {
    odagiKoru(bul('akislar'), AKISLAR.map(a => dugme(a.ad, a === akis, () => { durdur(); akisSec(a); })));
    bul('senaryolar').hidden = akis.senaryolar.length === 0;
    odagiKoru(bul('senaryolar').querySelector('div'),
        akis.senaryolar.map(s => dugme(s.ad, s.id === senaryo, () => { durdur(); senaryoSec(s.id); })));
}

/** Düğmeler yeniden çizilince klavye odağı kaybolmasın. */
function odagiKoru(kutu, yeniler) {
    const odaktaki = [...kutu.children].indexOf(document.activeElement);
    kutu.replaceChildren(...yeniler);
    kutu.children[odaktaki]?.focus();
}

function ekraniCiz(adim) {
    const ekran = bul('ekran');
    ekran.innerHTML = adim?.sonuc ?? akis.ekran(senaryo);
    const uyari = ekran.querySelector('.uyari');
    if (uyari && adim?.mesaj) {
        uyari.textContent = adim.mesaj;
        uyari.hidden = false;
    }
    const basilan = ekran.querySelector('.dugme');
    if (basilan) {
        basilan.classList.toggle('bekliyor', sira === 0);
        basilan.addEventListener('click', () => { sira = 0; oynat(); });
    }
}

function kuleyiCiz(liste, adim) {
    const gecilenler = liste.slice(0, sira);
    bul('kule').replaceChildren(...KATLAR.map(kat => {
        const satir = document.createElement('li');
        const son = gecilenler.filter(a => a.kat === kat.id).at(-1);
        const kullanilir = liste.some(a => a.kat === kat.id);
        satir.className = kat === KATLAR.find(k => k.id === adim?.kat) ? 'simdi ' + yonSinifi(adim)
            : son ? 'gecildi' : kullanilir ? '' : 'atlanir';
        const altMetin = !kullanilir ? 'Bu işlemde buraya gelinmez' : son ? son.sinif : kat.gorev;
        satir.innerHTML = `<b>${kat.ad}</b><span class="${son ? 'sinif' : ''}">${altMetin}</span><small>${kat.klasor}</small>`;
        return satir;
    }));
    paketiTasi(adim);
}

function yonSinifi(adim) {
    return adim.hata ? 'hata' : adim.yon;
}

function paketiTasi(adim) {
    const paket = bul('paket');
    const satir = bul('kule').querySelector('.simdi');
    paket.hidden = !satir;
    if (satir) {
        paket.className = yonSinifi(adim);
        paket.textContent = adim.hata ? '!' : adim.yon === 'in' ? '↓' : '↑';
        paket.style.top = satir.offsetTop + satir.offsetHeight / 2 + 'px';
    }
}

function anlatimiCiz(liste, adim) {
    const kutu = bul('anlatim');
    kutu.scrollTop = 0;
    if (!adim) {
        kutu.innerHTML = `<h2>Soldaki düğmeye basın</h2>
            <p class="anlat">İstek katları tek tek iner, veritabanına ulaşır ve cevap ekrana döner. Her katta projede çalışan gerçek kodu göreceksiniz.</p>
            <ul class="renkler"><li class="in"><i>↓</i>İstek iniyor</li><li class="cik"><i>↑</i>Cevap dönüyor</li><li class="hata"><i>!</i>İşlem durdu</li></ul>`;
        return;
    }
    const yonMetni = adim.hata ? 'İşlem durdu' : adim.yon === 'in' ? 'İstek iniyor' : 'Cevap dönüyor';
    kutu.innerHTML = `<p class="konum"><span>Adım ${sira} / ${liste.length}</span><span class="${yonSinifi(adim)}">${yonMetni}</span></p>
        <h2>${adim.baslik}</h2>
        <p class="anlat">${adim.anlat}</p>
        <p class="tasinan"><span>Taşınan veri</span><b></b></p>`;
    kutu.querySelector('.tasinan b').textContent = adim.paket;
    if (adim.kod) {
        kutu.append(kodKutusu(adim));
    }
    if (sira === liste.length) {
        const ozet = document.createElement('p');
        ozet.className = 'ozet';
        ozet.innerHTML = '<b>Kısaca</b>';
        ozet.append(akis.ozet[senaryo]);
        kutu.append(ozet);
    }
}

function kodKutusu(adim) {
    const kutu = document.createElement('figure');
    const baslik = document.createElement('figcaption');
    baslik.textContent = adim.dosya;
    const kod = document.createElement('pre');
    for (const satir of adim.kod.split('\n')) {
        const yeni = document.createElement('code');
        yeni.classList.toggle('vurgu', satir.startsWith('»'));
        yeni.textContent = satir.replace('»', '') || ' ';
        kod.append(yeni);
    }
    kutu.append(baslik, kod);
    if (adim.degerler) {
        const degerler = document.createElement('p');
        degerler.textContent = adim.degerler;
        kutu.append(degerler);
    }
    return kutu;
}

function altCubuguCiz(liste) {
    bul('geri').disabled = sira === 0;
    bul('ileri').disabled = sira === liste.length;
    bul('oynat').textContent = zamanlayici ? 'Durdur' : sira === 0 ? 'Başlat' : sira === liste.length ? 'Baştan oynat' : 'Devam et';
    odagiKoru(bul('noktalar'), liste.map((adim, i) => {
        const nokta = dugme('', i + 1 === sira, () => elleGit(i + 1));
        nokta.className = i < sira ? yonSinifi(adim) : '';
        nokta.setAttribute('aria-label', `Adım ${i + 1}: ${adim.baslik}`);
        nokta.title = adim.baslik;
        return nokta;
    }));
}

// ---- Düğmeler ve klavye ----

bul('geri').addEventListener('click', () => elleGit(sira - 1));
bul('ileri').addEventListener('click', () => elleGit(sira + 1));
bul('oynat').addEventListener('click', oynatVeyaDurdur);

document.addEventListener('keydown', olay => {
    if (olay.key === 'ArrowRight') {
        elleGit(sira + 1);
    } else if (olay.key === 'ArrowLeft') {
        elleGit(sira - 1);
    } else if (olay.key === ' ' && !olay.target.closest('button')) {
        olay.preventDefault();
        oynatVeyaDurdur();
    }
});

window.addEventListener('resize', () => paketiTasi(adimlar()[sira - 1]));
document.fonts.ready.then(() => paketiTasi(adimlar()[sira - 1]));

akisSec(AKISLAR[0]);
