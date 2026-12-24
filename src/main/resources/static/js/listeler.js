// Kontrol listeleri: işaretleme, ekleme, düzenleme ve silme.
const kutu = document.getElementById('maddeler');
const form = document.getElementById('madde-formu');
const sekmeler = [...document.querySelectorAll('[role="tab"]')];
let maddeler = [];
let seciliTur = sekmeler[0].dataset.tur;

async function maddeKaydet(madde, degisiklik) {
    try {
        await api('/listeler/' + madde.id, 'PUT', { tur: madde.tur, metin: madde.metin, tamamlandi: madde.tamamlandi, ...degisiklik });
        await listele();
    } catch (hata) {
        mesajGoster(hata.message);
        goster();
    }
}

/** Satırı düzenleme alanına çevirir. */
function maddeyiDuzenle(madde, satir) {
    const alan = oge('input', { value: madde.metin, maxlength: 300, 'aria-label': m('maddeMetni'), required: true });
    satir.replaceChildren(oge('form', { class: 'satir-ici', onsubmit: olay => {
        olay.preventDefault();
        maddeKaydet(madde, { metin: alan.value });
    } }, alan, oge('button', { class: 'dugme' }, m('kaydet')),
        oge('button', { type: 'button', class: 'dugme ikincil', onclick: goster }, m('vazgec'))));
    alan.focus();
}

function maddeSatiri(madde) {
    const satir = oge('li', { class: 'madde' });
    satir.append(
        oge('label', {}, oge('input', { type: 'checkbox', checked: madde.tamamlandi,
            onchange: olay => maddeKaydet(madde, { tamamlandi: olay.target.checked }) }), oge('span', {}, madde.metin)),
        satirDugmeleri(madde.metin, () => maddeyiDuzenle(madde, satir),
            () => onaylaVeSil(m('maddeSilSoru', madde.metin), '/listeler/' + madde.id, listele)));
    return satir;
}

function goster() {
    sekmeler.forEach(sekme => {
        const secili = sekme.dataset.tur === seciliTur;
        sekme.setAttribute('aria-selected', secili);
        sekme.tabIndex = secili ? 0 : -1;
    });
    document.getElementById('liste-karti').setAttribute('aria-labelledby', 'sekme-' + seciliTur);
    document.getElementById('liste-notu').textContent = m('listeNotu' + seciliTur);

    const secilenler = maddeler.filter(madde => madde.tur === seciliTur);
    const tamamlanan = secilenler.filter(madde => madde.tamamlandi).length;
    const ilerleme = document.getElementById('ilerleme');
    ilerleme.max = Math.max(1, secilenler.length);
    ilerleme.value = tamamlanan;
    document.getElementById('ilerleme-metni').textContent = m('listeIlerleme', tamamlanan, secilenler.length);
    kutu.replaceChildren(secilenler.length
        ? oge('ul', { class: 'liste' }, ...secilenler.map(maddeSatiri))
        : bosDurum(m('listeBos'), m('listeBosMetin')));
}

async function listele() {
    maddeler = await api('/listeler');
    goster();
}

sekmeler.forEach((sekme, sira) => {
    sekme.addEventListener('click', () => { seciliTur = sekme.dataset.tur; goster(); });
    sekme.addEventListener('keydown', olay => {
        const yon = { ArrowRight: 1, ArrowLeft: -1 }[olay.key];
        if (yon) {
            const yeni = sekmeler[(sira + yon + sekmeler.length) % sekmeler.length];
            yeni.click();
            yeni.focus();
        }
    });
});

formBagla(form, async veri => {
    await api('/listeler', 'POST', { tur: seciliTur, metin: veri.get('metin'), tamamlandi: false });
    form.reset();
    await listele();
});

yukle(kutu, listele);
