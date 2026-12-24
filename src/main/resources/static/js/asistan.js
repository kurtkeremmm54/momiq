// Yapay zekâ asistanı. Sohbet yalnızca bu sayfada durur, sunucuda veya cihazda saklanmaz.
const sohbet = document.getElementById('sohbet');
const form = document.getElementById('soru-formu');
const soruAlani = form.elements.soru;

function balonEkle(sinif, ...icerik) {
    const balon = oge('div', { class: 'balon ' + sinif }, ...icerik);
    sohbet.append(balon);
    balon.scrollIntoView({ block: 'nearest' });
    return balon;
}

function paragraflar(metin) {
    return metin.split(/\n+/).filter(Boolean).map(parca => oge('p', {}, parca));
}

function kaynaklar(liste) {
    return oge('div', { class: 'kaynak' }, oge('strong', {}, m('kaynakEtiketi')), oge('ul', {}, ...liste.map(kaynak => oge('li', {},
        oge('a', { href: kaynak.kaynakAdresi, target: '_blank', rel: 'noopener noreferrer' }, kaynak.kaynakAdi),
        ' · ' + m('gozdenGecirme', tarihYaz(kaynak.sonGozdenGecirme)) + ' · '
            + (kaynak.inceleyenUzmanRolu ? m('inceleyen', kaynak.inceleyenUzmanRolu) : m('incelemeBekliyor'))))));
}

function yanitiGoster(yanit) {
    const acil = yanit.tur === 'ACIL';
    const icerik = [
        acil ? oge('strong', { class: 'acil-baslik' }, simge('uyari'), m('acilBaslik')) : null,
        ['KAYNAK_METNI', 'ULASILAMADI'].includes(yanit.tur) ? oge('p', { class: 'rozet' }, m(yanit.tur)) : null,
        ...paragraflar(yanit.metin),
        yanit.kaynaklar.length ? kaynaklar(yanit.kaynaklar) : null,
        yanit.kaynaklar.length ? oge('small', {}, m('asistanDipnot')) : null
    ];
    const balon = balonEkle(acil ? 'acil' : 'asistan', ...icerik);
    if (acil) {
        // Sayfadaki "Ara" düğmeleri yanıtın içinde de gösterilir; sohbet burada durdurulur.
        balon.append(document.querySelector('.uyari .dugmeler').cloneNode(true));
        document.getElementById('oneriler')?.remove();
    }
}

formBagla(form, async veri => {
    const soru = veri.get('soru').trim();
    if (!soru) {
        return;
    }
    balonEkle('ben', oge('p', {}, soru));
    form.reset();
    const bekleyen = balonEkle('asistan bekliyor', oge('p', {}, m('dusunuyor')));
    try {
        yanitiGoster(await api('/asistan', 'POST', { soru }));
    } catch (hata) {
        soruAlani.value = soru;
        throw hata;
    } finally {
        bekleyen.remove();
    }
});

// Enter gönderir, Shift+Enter yeni satıra geçer.
soruAlani.addEventListener('keydown', olay => {
    if (olay.key === 'Enter' && !olay.shiftKey) {
        olay.preventDefault();
        form.requestSubmit();
    }
});

document.querySelectorAll('#oneriler button').forEach(oneri => {
    oneri.addEventListener('click', () => {
        soruAlani.value = oneri.textContent;
        form.requestSubmit();
    });
});

async function onayDegistir(yontem) {
    try {
        await api('/asistan/onay', yontem);
        location.reload();
    } catch (hata) {
        mesajGoster(hata.message);
    }
}
document.getElementById('onayla')?.addEventListener('click', () => onayDegistir('PUT'));
document.getElementById('onayi-geri-al')?.addEventListener('click', () => onayDegistir('DELETE'));
