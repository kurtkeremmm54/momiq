// Paylaşım izinleri: kod oluşturma, izinleri değiştirme, iptal ve gelen paylaşımlar.
const izinKutusu = document.getElementById('izinler');
const gelenKutusu = document.getElementById('gelenler');
const paylasimFormu = document.getElementById('paylasim-formu');
const IZINLER = ['haftaPaylas', 'randevuPaylas', 'kiloPaylas', 'notPaylas'];

function izinDegeri(veri) {
    const istek = { etiket: veri.get('etiket') };
    IZINLER.forEach(ad => { istek[ad] = veri.has(ad); });
    return istek;
}

function izinKarti(izin) {
    const anahtarlar = IZINLER.map(ad => oge('label', {}, oge('span', {}, m(ad)),
        oge('input', { type: 'checkbox', role: 'switch', checked: izin[ad], onchange: async olay => {
            try {
                await api('/paylasimlar/' + izin.id, 'PUT', { ...izin, [ad]: olay.target.checked });
                izin[ad] = olay.target.checked;
                mesajGoster(m('kaydedildi'));
            } catch (hata) {
                olay.target.checked = izin[ad];
                mesajGoster(hata.message);
            }
        } })));
    return oge('li', { class: 'kart' },
        oge('h3', {}, izin.etiket),
        izin.davetKodu
            ? oge('p', {}, m('kodBilgisi', tarihYaz(izin.kodSonTarihi)), oge('code', {}, izin.davetKodu))
            : oge('p', { class: 'rozet' }, m('kodKullanildi')),
        oge('fieldset', { class: 'anahtarlar' }, oge('legend', { class: 'gizli-metin' }, izin.etiket), ...anahtarlar),
        oge('button', { type: 'button', class: 'dugme tehlike', onclick: () => onaylaVeSil(m('paylasimSilSoru', izin.etiket), '/paylasimlar/' + izin.id, izinleriListele) }, m('paylasimIptal')));
}

async function izinleriListele() {
    const izinler = await api('/paylasimlar');
    izinKutusu.replaceChildren(izinler.length
        ? oge('ul', { class: 'liste' }, ...izinler.map(izinKarti))
        : bosDurum(m('paylasimYok'), m('paylasimYokMetin')));
}

/** Gelen paylaşımda yalnızca sahibinin izin verdiği bölümler dolu gelir. */
function gelenKarti(bilgi) {
    const bolumler = [];
    if (bilgi.hafta) {
        bolumler.push(oge('p', { class: 'buyuk' }, m('gelenHafta', bilgi.hafta.hafta, bilgi.hafta.gun, Math.max(0, bilgi.hafta.kalanGun))));
    }
    const listeEkle = (kayitlar, baslik, yaz) => {
        if (kayitlar?.length) {
            bolumler.push(oge('h4', {}, m(baslik)), oge('ul', {}, ...kayitlar.map(kayit => oge('li', {}, yaz(kayit)))));
        }
    };
    listeEkle(bilgi.randevular, 'randevuPaylas', r => [tarihYaz(r.tarihSaat) + ' ' + saatYaz(r.tarihSaat), r.baslik, r.yer].filter(Boolean).join(' · '));
    listeEkle(bilgi.kilolar, 'kiloPaylas', k => tarihYaz(k.tarih) + ' · ' + kiloYaz(k.kilo));
    listeEkle(bilgi.notlar, 'notPaylas', n => n.baslik + (n.metin ? ': ' + n.metin : ''));

    return oge('li', { class: 'kart lavanta' }, oge('h3', {}, bilgi.sahipAdi),
        ...(bolumler.length ? bolumler : [oge('p', {}, m('gelenBos'))]),
        oge('button', { type: 'button', class: 'dugme ikincil', onclick: () => onaylaVeSil(m('ayrilSoru', bilgi.sahipAdi), '/paylasimlar/gelen/' + bilgi.id, gelenleriListele) }, m('ayril')));
}

async function gelenleriListele() {
    const gelenler = await api('/paylasimlar/gelen');
    gelenKutusu.replaceChildren(gelenler.length
        ? oge('ul', { class: 'liste' }, ...gelenler.map(gelenKarti))
        : oge('p', { class: 'bilgi' }, m('gelenYok')));
}

if (paylasimFormu) {
    yukle(izinKutusu, izinleriListele);
    formBagla(paylasimFormu, async veri => {
        await api('/paylasimlar', 'POST', izinDegeri(veri));
        paylasimFormu.reset();
        await izinleriListele();
        izinKutusu.scrollIntoView();
    });
}

formBagla(document.getElementById('kod-formu'), async veri => {
    await api('/paylasimlar/kod', 'POST', { kod: veri.get('kod') });
    document.getElementById('kod-formu').reset();
    await gelenleriListele();
});
yukle(gelenKutusu, gelenleriListele);
