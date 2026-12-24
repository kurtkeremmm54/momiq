// Bildirim ayarları.
const form = document.getElementById('bildirim-formu');
const ANAHTARLAR = ['bildirimlerAcik', 'randevuHatirlatma', 'haftalikOzet', 'gunlukHatirlatma'];
const SAATLER = ['gunlukSaat', 'sessizBaslangic', 'sessizBitis'];

function goster(ayar) {
    ANAHTARLAR.forEach(ad => { form.elements[ad].checked = ayar[ad]; });
    SAATLER.forEach(ad => { form.elements[ad].value = ayar[ad].slice(0, 5); });
    form.elements.susturSaat.value = '';
    const susturuldu = ayar.susturmaBitis && tarihOku(ayar.susturmaBitis) > new Date();
    document.getElementById('susturma-durumu').textContent = susturuldu
        ? m('susturuldu', tarihYaz(ayar.susturmaBitis) + ' ' + saatYaz(ayar.susturmaBitis)) : '';
    // Ana anahtar kapalıyken alt seçenekler değiştirilemez görünür.
    ANAHTARLAR.slice(1).forEach(ad => { form.elements[ad].disabled = !ayar.bildirimlerAcik; });
}

/** Tarayıcının bildirim iznini yalnızca kullanıcı bildirimleri açtığında ister. */
async function tarayiciIzni(acik) {
    const kutu = document.getElementById('tarayici-izni');
    if (!('Notification' in window)) {
        kutu.textContent = m('izinDesteklenmiyor');
        return;
    }
    if (acik && Notification.permission === 'default') {
        await Notification.requestPermission();
    }
    kutu.textContent = m('izin' + Notification.permission);
}

form.elements.bildirimlerAcik.addEventListener('change', olay => {
    ANAHTARLAR.slice(1).forEach(ad => { form.elements[ad].disabled = !olay.target.checked; });
});

formBagla(form, async veri => {
    const istek = { susturSaat: veri.get('susturSaat') === '' ? null : Number(veri.get('susturSaat')) };
    ANAHTARLAR.forEach(ad => { istek[ad] = form.elements[ad].checked; });
    SAATLER.forEach(ad => { istek[ad] = veri.get(ad); });
    goster(await api('/bildirimler/ayarlar', 'PUT', istek));
    mesajGoster(m('kaydedildi'));
    await tarayiciIzni(istek.bildirimlerAcik);
});

api('/bildirimler/ayarlar').then(goster).catch(hata => mesajGoster(hata.message));
tarayiciIzni(false);
