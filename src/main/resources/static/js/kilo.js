// Kilo günlüğü: ekleme, düzenleme ve silme.
const form = document.getElementById('kilo-formu');
const liste = document.getElementById('kilolar');
const vazgec = document.getElementById('vazgec');
let duzenlenen = null;

function duzenlemeyiBirak() {
    duzenlenen = null;
    form.reset();
    vazgec.hidden = true;
    document.getElementById('form-baslik').textContent = m('yeniKilo');
}

function duzenle(kayit) {
    duzenlenen = kayit.id;
    form.elements.tarih.value = kayit.tarih;
    form.elements.deger.value = birimeCevir(kayit.kilo).toFixed(1);
    form.elements.aciklama.value = kayit.aciklama ?? '';
    vazgec.hidden = false;
    document.getElementById('form-baslik').textContent = m('kiloDuzenle');
    form.scrollIntoView();
    form.elements.deger.focus();
}

function kiloSatiri(kayit) {
    const tarih = tarihYaz(kayit.tarih);
    return oge('li', { class: 'kart satir' },
        oge('div', {}, oge('strong', { class: 'sayi' }, kiloYaz(kayit.kilo)), oge('p', {}, tarih),
            kayit.aciklama ? oge('small', {}, kayit.aciklama) : null),
        satirDugmeleri(tarih, () => duzenle(kayit),
            () => onaylaVeSil(m('kiloSilSoru', tarih), '/kilolar/' + kayit.id, async () => { duzenlemeyiBirak(); await listele(); })));
}

async function listele() {
    const kilolar = await api('/kilolar');
    liste.replaceChildren(kilolar.length
        ? oge('ul', { class: 'liste' }, ...kilolar.reverse().map(kiloSatiri))
        : bosDurum(m('kiloYok'), m('kiloYokMetin')));
}

formBagla(form, async veri => {
    const istek = {
        tarih: veri.get('tarih'), deger: Number(veri.get('deger')),
        birim: document.body.dataset.birim, aciklama: veri.get('aciklama')
    };
    await api('/kilolar' + (duzenlenen ? '/' + duzenlenen : ''), duzenlenen ? 'PUT' : 'POST', istek);
    duzenlemeyiBirak();
    mesajGoster(m('kaydedildi'));
    await listele();
});

vazgec.addEventListener('click', duzenlemeyiBirak);
yukle(liste, listele);
