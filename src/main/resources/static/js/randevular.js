// Aylık takvim ve randevu işlemleri.
const liste = document.getElementById('randevular');
const pencere = document.getElementById('randevu-penceresi');
const form = document.getElementById('randevu-formu');
const bugun = tarihOku(document.body.dataset.bugun);
let ay = new Date(bugun.getFullYear(), bugun.getMonth(), 1);
let randevular = [];
let duzenlenen = null;

/** Tarihi "2026-12-23" biçimine çevirir. */
function gunMetni(tarih) {
    const iki = sayi => String(sayi).padStart(2, '0');
    return `${tarih.getFullYear()}-${iki(tarih.getMonth() + 1)}-${iki(tarih.getDate())}`;
}

function takvimiCiz() {
    document.getElementById('ay-adi').textContent = ay.toLocaleDateString(DIL, { month: 'long', year: 'numeric' });
    const gunler = [];
    // Hafta pazartesi başlar. 1 Ocak 2024 bir pazartesidir, gün adları için kullanılır.
    for (let i = 1; i <= 7; i++) {
        gunler.push(oge('span', { class: 'gun-adi', 'aria-hidden': 'true' }, new Date(2024, 0, i).toLocaleDateString(DIL, { weekday: 'short' })));
    }
    for (let i = 0; i < (ay.getDay() + 6) % 7; i++) {
        gunler.push(oge('span'));
    }
    const gunSayisi = new Date(ay.getFullYear(), ay.getMonth() + 1, 0).getDate();
    for (let gun = 1; gun <= gunSayisi; gun++) {
        const tarih = new Date(ay.getFullYear(), ay.getMonth(), gun);
        const metin = gunMetni(tarih);
        const sayi = randevular.filter(randevu => randevu.tarihSaat.startsWith(metin)).length;
        gunler.push(oge('button', {
            type: 'button', class: sayi ? 'dolu' : '', 'aria-current': metin === document.body.dataset.bugun ? 'date' : null,
            'aria-label': tarih.toLocaleDateString(DIL, { day: 'numeric', month: 'long', weekday: 'long' }) + (sayi ? ', ' + m('randevuSayisi', sayi) : ''),
            onclick: () => formuAc(null, metin + 'T10:00')
        }, String(gun)));
    }
    document.getElementById('gunler').replaceChildren(...gunler);
}

function formuAc(randevu, tarihSaat) {
    duzenlenen = randevu?.id ?? null;
    form.reset();
    form.querySelector('.form-hata').hidden = true;
    document.getElementById('pencere-baslik').textContent = m(randevu ? 'randevuDuzenle' : 'yeniRandevu');
    if (randevu) {
        ['baslik', 'tur', 'yer', 'aciklama', 'hatirlatmaDakika'].forEach(ad => {
            form.elements[ad].value = randevu[ad] ?? '';
        });
    }
    form.elements.tarihSaat.value = randevu ? randevu.tarihSaat.slice(0, 16) : tarihSaat;
    pencere.showModal();
}

function randevuKarti(randevu) {
    const tarih = tarihOku(randevu.tarihSaat);
    return oge('li', { class: 'kart satir randevu' },
        oge('time', { datetime: randevu.tarihSaat, class: 'takvim-yapragi' },
            oge('b', {}, String(tarih.getDate())), oge('span', {}, tarih.toLocaleDateString(DIL, { month: 'short' }))),
        oge('div', {}, oge('strong', {}, randevu.baslik),
            oge('p', {}, [saatYaz(randevu.tarihSaat), m('randevu' + randevu.tur), randevu.yer].filter(Boolean).join(' · ')),
            randevu.aciklama ? oge('small', {}, randevu.aciklama) : null,
            tarih > new Date() ? oge('a', { href: `/api/randevular/${randevu.id}/takvim`, class: 'takvime-ekle' }, m('takvimeEkle')) : null),
        satirDugmeleri(randevu.baslik, () => formuAc(randevu),
            () => onaylaVeSil(m('randevuSilSoru', randevu.baslik), '/randevular/' + randevu.id, listele)));
}

async function listele() {
    randevular = await api('/randevular');
    takvimiCiz();
    const simdi = new Date();
    const gelecek = randevular.filter(randevu => tarihOku(randevu.tarihSaat) >= simdi);
    const gecmis = randevular.filter(randevu => tarihOku(randevu.tarihSaat) < simdi).reverse();
    liste.replaceChildren(
        oge('h2', {}, m('yaklasan')),
        gelecek.length ? oge('ul', { class: 'liste' }, ...gelecek.map(randevuKarti)) : bosDurum(m('randevuYok'), m('randevuYokMetin')),
        gecmis.length ? oge('details', {}, oge('summary', {}, m('gecmisRandevular', gecmis.length)), oge('ul', { class: 'liste' }, ...gecmis.map(randevuKarti))) : '');
}

formBagla(form, async veri => {
    await api('/randevular' + (duzenlenen ? '/' + duzenlenen : ''), duzenlenen ? 'PUT' : 'POST', {
        baslik: veri.get('baslik'), tur: veri.get('tur'), tarihSaat: veri.get('tarihSaat'),
        yer: veri.get('yer'), aciklama: veri.get('aciklama'),
        hatirlatmaDakika: veri.get('hatirlatmaDakika') ? Number(veri.get('hatirlatmaDakika')) : null
    });
    pencere.close();
    mesajGoster(m('kaydedildi'));
    await listele();
});

function ayDegistir(fark) {
    ay = new Date(ay.getFullYear(), ay.getMonth() + fark, 1);
    takvimiCiz();
}
document.getElementById('onceki-ay').addEventListener('click', () => ayDegistir(-1));
document.getElementById('sonraki-ay').addEventListener('click', () => ayDegistir(1));
document.getElementById('yeni').addEventListener('click', () => formuAc(null, document.body.dataset.bugun + 'T10:00'));
takvimiCiz();
yukle(liste, listele);
