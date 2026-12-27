// Premium: üyelik durumu, süre seçimi ve siparişler. Ödeme /odeme sayfasında yapılır.
const SECENEKLER = [1, 3, 6]; // Kaç dönem alınabileceği
const kutu = document.getElementById('premium');
const form = document.getElementById('odeme-formu');
const gecmis = document.getElementById('gecmis');

function lira(tutar) {
    return tutar.toLocaleString(DIL, { style: 'currency', currency: 'TRY' });
}

function durumuCiz(durum) {
    if (durum.bitis) {
        kutu.replaceChildren(oge('h2', {}, m('premiumAcik')), oge('p', {}, m('premiumBitis', tarihYaz(durum.bitis))),
            oge('a', { class: 'dugme', href: '/rapor' }, m('raporuAc')));
    } else {
        kutu.replaceChildren(oge('h2', {}, m('premiumFiyat', lira(durum.fiyat), durum.gun)), oge('p', {}, m('premiumNe')));
        if (!durum.odemeAcik) {
            kutu.append(oge('p', {}, oge('strong', {}, m('odemeKapali'))));
        }
    }
    form.hidden = Boolean(durum.bitis) || !durum.odemeAcik;
    form.elements.adet.replaceChildren(...SECENEKLER.map(adet =>
        oge('option', { value: adet }, m('sureSecenegi', adet * durum.gun, lira(adet * durum.fiyat)))));
}

function siparisSatiri(siparis) {
    const kontrol = siparis.durum === 'BEKLIYOR'
        ? oge('button', { type: 'button', class: 'dugme ikincil', onclick: () => kontrolEt(siparis.id) }, m('odemeKontrol')) : null;
    const urunler = siparis.urunler.map(urun => urun.urunAdi + ' x ' + urun.adet).join(', ');
    return oge('li', { class: 'satir' },
        oge('div', {}, oge('strong', {}, lira(siparis.toplamTutar) + ' · ' + m('durum' + siparis.durum)),
            oge('p', {}, urunler), oge('small', {}, tarihYaz(siparis.olusturma))), kontrol);
}

async function goster() {
    const durum = await api('/premium');
    durumuCiz(durum);
    gecmis.hidden = durum.siparisler.length === 0;
    gecmis.querySelector('ul').replaceChildren(...durum.siparisler.map(siparisSatiri));
}

/** Ödemeden sonra sayfaya dönülmediyse sonucu iyzico'ya yeniden sordurur. */
async function kontrolEt(id) {
    try {
        mesajGoster(m('odeme' + await api('/premium/siparisler/' + id + '/kontrol', 'POST')));
        await goster();
    } catch (hata) {
        mesajGoster(hata.message);
    }
}

// Ödemeden dönünce adreste sonuç yazar: /premium?odeme=BASARILI
const sonuc = new URLSearchParams(location.search).get('odeme');
if (['BASARILI', 'BASARISIZ', 'BEKLIYOR', 'HATA'].includes(sonuc)) {
    mesajGoster(m('odeme' + sonuc));
    history.replaceState(null, '', '/premium');
}
yukle(kutu, goster);
