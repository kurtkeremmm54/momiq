// Haftalık gelişim ekranı.
const secici = document.getElementById('hafta');
const kutu = document.getElementById('gelisim');
const bugunkuHafta = Math.min(42, Math.max(1, Number(document.body.dataset.hafta)));

/** Bebeğin boyunu tanıdık nesnelerle aynı ölçekte karşılaştırır. */
function boyKarsilastirmasi(boyCm) {
    const NESNELER = [['nesnePara', 2.6], ['nesneKart', 8.6], ['nesneKalem', 17.5], ['nesneKagit', 29.7], ['nesneKol', 60]];
    // Bebekten büyük ilk nesne ve bir öncekisi gösterilir.
    const sira = Math.max(1, NESNELER.findIndex(([, boy]) => boy > boyCm));
    const satirlar = [[m('bebegin'), boyCm, true], ...NESNELER.slice(sira - 1, sira + 1).map(([ad, boy]) => [m(ad), boy, false])];
    const enUzun = Math.max(...satirlar.map(([, boy]) => boy));

    return oge('div', { class: 'boylar' }, ...satirlar.map(([ad, boy, bebek]) => {
        const cubuk = oge('i', { class: bebek ? 'bebek' : '' });
        cubuk.style.width = Math.max(1.5, boy / enUzun * 100) + '%';
        return oge('div', {}, oge('span', {}, ad), oge('div', {}, cubuk), oge('b', {}, sayiYaz(boy) + ' cm'));
    }));
}

function bolum(sinif, baslik, metin) {
    return oge('section', { class: 'kart ' + sinif }, oge('h2', {}, baslik), oge('p', {}, metin));
}

async function haftayiGoster(hafta) {
    secici.value = hafta;
    document.getElementById('onceki').disabled = hafta <= 1;
    document.getElementById('sonraki').disabled = hafta >= 42;
    await yukle(kutu, async () => {
        const icerik = await api('/gelisim/' + hafta);
        const halka = oge('div', { class: 'halka', role: 'img', 'aria-label': m('haftaCizimi', hafta) });
        halkaCiz(halka, hafta);
        kutu.replaceChildren(
            oge('section', { class: 'kahraman' }, halka, oge('div', {},
                hafta === bugunkuHafta ? oge('p', { class: 'rozet' }, m('buHafta')) : null,
                oge('h2', { class: 'dev' }, m('haftaAdi', hafta)),
                icerik.benzetme ? oge('p', { class: 'buyuk' }, m('boyBenzetme', sayiYaz(icerik.boyCm), icerik.benzetme)) : null,
                icerik.boyCm ? oge('p', {}, oge('small', {}, m(hafta < 20 ? 'olcumPopo' : 'olcumTopuk'))) : null)),
            bolum('seftali', m('bebektekiGelisim'), icerik.gelisim),
            icerik.boyCm ? oge('section', { class: 'kart' }, oge('h2', {}, m('boyKarsilastirma')), boyKarsilastirmasi(icerik.boyCm)) : '',
            bolum('pembe', m('sendekiDegisim'), icerik.anneDegisimleri),
            bolum('adacayi', m('hazirlik'), icerik.hazirlik),
            kaynakBilgisi(icerik));
    });
}

function kaynakBilgisi(icerik) {
    return oge('p', { class: 'kaynak' },
        m('kaynakEtiketi') + ' ', oge('a', { href: icerik.kaynakAdresi, target: '_blank', rel: 'noopener noreferrer' }, icerik.kaynakAdi),
        oge('br'), m('gozdenGecirme', tarihYaz(icerik.sonGozdenGecirme)),
        ' · ', icerik.inceleyenUzmanRolu ? m('inceleyen', icerik.inceleyenUzmanRolu) : m('incelemeBekliyor'));
}

secici.addEventListener('change', () => haftayiGoster(Number(secici.value)));
document.getElementById('onceki').addEventListener('click', () => haftayiGoster(Number(secici.value) - 1));
document.getElementById('sonraki').addEventListener('click', () => haftayiGoster(Number(secici.value) + 1));
haftayiGoster(bugunkuHafta);
