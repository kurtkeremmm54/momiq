// Doktor raporu: kayıtları tek sayfada toplar. Kilo grafiğini kilo-grafigi.js çizer.
const ozetKutusu = document.getElementById('ozet');

function listeyiDoldur(id, satirlar) {
    document.getElementById(id).replaceChildren(...(satirlar.length ? satirlar : [m('raporBos')]).map(satir => oge('li', {}, satir)));
}

function gunlukSatiri(gunluk) {
    const belirtiler = (gunluk.belirtiler ?? '').split(',').filter(Boolean).map(belirti => m('belirti' + belirti)).join(', ');
    return [tarihYaz(gunluk.tarih), gunluk.ruhHali && m('ruh' + gunluk.ruhHali), belirtiler, gunluk.aciklama].filter(Boolean).join(' · ');
}

yukle(ozetKutusu, async () => {
    const rapor = await api('/premium/rapor');
    ozetKutusu.replaceChildren(
        oge('h2', {}, m('raporHafta', rapor.gebelik.hafta, rapor.gebelik.gun)),
        oge('p', {}, m('raporDogum', tarihYaz(rapor.gebelik.tahminiDogumTarihi))));
    listeyiDoldur('rapor-randevular', rapor.randevular.map(randevu =>
        [tarihYaz(randevu.tarihSaat), saatYaz(randevu.tarihSaat), randevu.baslik, randevu.yer].filter(Boolean).join(' · ')));
    listeyiDoldur('rapor-sorular', rapor.sorular.map(soru => soru.metin));
    listeyiDoldur('rapor-gunlukler', rapor.gunlukler.map(gunlukSatiri));
});

document.getElementById('yazdir').addEventListener('click', () => window.print());
