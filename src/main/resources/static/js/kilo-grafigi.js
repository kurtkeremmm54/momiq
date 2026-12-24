// Kilo grafiği: veritabanındaki kayıtlardan SVG çizgi grafik oluşturur.
const kutu = document.getElementById('grafik');
const SVG = 'http://www.w3.org/2000/svg';
const YUKSEKLIK = 320;
const BOSLUK = { sol: 48, sag: 16, ust: 28, alt: 32 };
let kayitlar = [];

function svgOge(etiket, ozellikler, metin) {
    const yeni = document.createElementNS(SVG, etiket);
    Object.entries(ozellikler).forEach(([ad, deger]) => yeni.setAttribute(ad, deger));
    if (metin) {
        yeni.textContent = metin;
    }
    return yeni;
}

/** Eksendeki yuvarlak değerleri seçer (örneğin 60, 62, 64). */
function eksenDegerleri(enAz, enCok) {
    const adim = [0.5, 1, 2, 5, 10, 20, 50, 100].find(aday => (enCok - enAz) / aday <= 5) ?? 200;
    const ilk = Math.floor(enAz / adim) * adim;
    const degerler = [];
    for (let deger = ilk; deger < enCok + adim; deger += adim) {
        degerler.push(deger);
    }
    return degerler;
}

function ciz() {
    const genislik = Math.max(280, kutu.clientWidth);
    const noktalar = kayitlar.map(kayit => ({
        zaman: tarihOku(kayit.tarih).getTime(), deger: birimeCevir(kayit.kilo),
        etiket: tarihYaz(kayit.tarih), kilo: kiloYaz(kayit.kilo)
    }));
    const degerler = noktalar.map(nokta => nokta.deger);
    const eksen = eksenDegerleri(Math.min(...degerler) - 0.5, Math.max(...degerler) + 0.5);
    const ilkZaman = noktalar[0].zaman;
    const sonZaman = noktalar.at(-1).zaman;

    const x = zaman => sonZaman === ilkZaman ? genislik / 2
        : BOSLUK.sol + (zaman - ilkZaman) / (sonZaman - ilkZaman) * (genislik - BOSLUK.sol - BOSLUK.sag - 8);
    const y = deger => YUKSEKLIK - BOSLUK.alt
        - (deger - eksen[0]) / (eksen.at(-1) - eksen[0]) * (YUKSEKLIK - BOSLUK.ust - BOSLUK.alt);

    const svg = svgOge('svg', { viewBox: `0 0 ${genislik} ${YUKSEKLIK}`, height: YUKSEKLIK, role: 'img',
        'aria-label': m('grafikOzeti', noktalar.length, noktalar[0].kilo, noktalar.at(-1).kilo) });
    eksen.forEach(deger => {
        svg.append(svgOge('line', { class: 'izgara', x1: BOSLUK.sol, x2: genislik - BOSLUK.sag, y1: y(deger), y2: y(deger) }));
        svg.append(svgOge('text', { class: 'eksen', x: BOSLUK.sol - 8, y: y(deger) + 4, 'text-anchor': 'end' }, sayiYaz(deger)));
    });
    const kisaTarih = zaman => new Date(zaman).toLocaleDateString(DIL, { day: 'numeric', month: 'short' });
    svg.append(svgOge('text', { class: 'eksen', x: x(ilkZaman), y: YUKSEKLIK - 8, 'text-anchor': sonZaman === ilkZaman ? 'middle' : 'start' }, kisaTarih(ilkZaman)));
    if (sonZaman !== ilkZaman) {
        svg.append(svgOge('text', { class: 'eksen', x: x(sonZaman), y: YUKSEKLIK - 8, 'text-anchor': 'end' }, kisaTarih(sonZaman)));
    }
    svg.append(svgOge('polyline', { class: 'cizgi', points: noktalar.map(nokta => `${x(nokta.zaman)},${y(nokta.deger)}`).join(' ') }));
    noktalar.forEach(nokta => svg.append(svgOge('circle', { class: 'nokta', cx: x(nokta.zaman), cy: y(nokta.deger), r: 4.5 })));

    ipucuEkle(svg, noktalar, x, y);
}

/** İmleç veya klavye ile en yakın kaydın değerini gösterir. */
function ipucuEkle(svg, noktalar, x, y) {
    const kilavuz = svgOge('line', { class: 'kilavuz', y1: BOSLUK.ust, y2: YUKSEKLIK - BOSLUK.alt, visibility: 'hidden' });
    svg.insertBefore(kilavuz, svg.querySelector('.cizgi'));
    const ipucu = oge('p', { class: 'ipucu', role: 'status' });
    let secili = noktalar.length - 1;

    const goster = sira => {
        secili = Math.max(0, Math.min(noktalar.length - 1, sira));
        const nokta = noktalar[secili];
        kilavuz.setAttribute('x1', x(nokta.zaman));
        kilavuz.setAttribute('x2', x(nokta.zaman));
        kilavuz.setAttribute('visibility', 'visible');
        ipucu.replaceChildren(oge('strong', {}, nokta.kilo), ' · ' + nokta.etiket);
        svg.querySelectorAll('.nokta').forEach((daire, i) => daire.classList.toggle('secili', i === secili));
    };
    svg.addEventListener('pointermove', olay => {
        const yer = olay.clientX - svg.getBoundingClientRect().left;
        const uzaklik = noktalar.map(nokta => Math.abs(x(nokta.zaman) - yer));
        goster(uzaklik.indexOf(Math.min(...uzaklik)));
    });
    svg.setAttribute('tabindex', '0');
    svg.addEventListener('keydown', olay => {
        if (olay.key === 'ArrowLeft' || olay.key === 'ArrowRight') {
            olay.preventDefault();
            goster(secili + (olay.key === 'ArrowLeft' ? -1 : 1));
        }
    });
    kutu.replaceChildren(ipucu, svg);
    goster(secili);
}

yukle(kutu, async () => {
    kayitlar = await api('/kilolar');
    if (kayitlar.length === 0) {
        kutu.replaceChildren(bosDurum(m('kiloYok'), m('kiloYokMetin')));
        return;
    }
    ciz();
    const tablo = document.getElementById('tablo');
    tablo.hidden = false;
    tablo.querySelector('tbody').replaceChildren(...kayitlar.map(kayit =>
        oge('tr', {}, oge('td', {}, tarihYaz(kayit.tarih)), oge('td', {}, kiloYaz(kayit.kilo)))));
    window.addEventListener('resize', ciz);
});
