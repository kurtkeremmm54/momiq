// Kişisel notlar.
const liste = document.getElementById('notlar');
const pencere = document.getElementById('not-penceresi');
const form = document.getElementById('not-formu');
let duzenlenen = null;

function formuAc(not) {
    duzenlenen = not?.id ?? null;
    form.reset();
    form.querySelector('.form-hata').hidden = true;
    form.elements.baslik.value = not?.baslik ?? '';
    form.elements.metin.value = not?.metin ?? '';
    document.getElementById('pencere-baslik').textContent = m(not ? 'notDuzenle' : 'yeniNot');
    pencere.showModal();
}

function notKarti(not) {
    return oge('article', { class: 'kart not' },
        oge('h2', {}, not.baslik), oge('p', {}, not.metin ?? ''),
        oge('footer', {}, oge('small', {}, tarihYaz(not.guncellenme)),
            satirDugmeleri(not.baslik, () => formuAc(not),
                () => onaylaVeSil(m('notSilSoru', not.baslik), '/notlar/' + not.id, listele))));
}

async function listele() {
    const notlar = await api('/notlar');
    liste.replaceChildren(...(notlar.length ? notlar.map(notKarti) : [bosDurum(m('notYok'), m('notYokMetin'))]));
}

formBagla(form, async veri => {
    await api('/notlar' + (duzenlenen ? '/' + duzenlenen : ''), duzenlenen ? 'PUT' : 'POST',
        { baslik: veri.get('baslik'), metin: veri.get('metin') });
    pencere.close();
    mesajGoster(m('kaydedildi'));
    await listele();
});

document.getElementById('yeni').addEventListener('click', () => formuAc());
yukle(liste, listele);
