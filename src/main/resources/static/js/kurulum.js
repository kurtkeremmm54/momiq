// Gebelik tarihini alır ve kaydetmeden önce haftayı gösterir.
const form = document.getElementById('kurulum-formu');
const onizleme = document.getElementById('onizleme');
const GUN_MS = 24 * 60 * 60 * 1000;

function secilenYontem() {
    return new FormData(form).get('yontem');
}

function alanlariGoster() {
    form.querySelectorAll('[data-yontem]').forEach(alan => {
        const secili = alan.dataset.yontem === secilenYontem();
        alan.hidden = !secili;
        alan.querySelector('input').required = secili;
    });
    haftayiGoster();
}

/** Yalnızca ön izleme içindir; asıl hesap sunucuda yapılır. */
function haftayiGoster() {
    const dogumIle = secilenYontem() === 'dogum';
    const deger = form.elements[dogumIle ? 'tahminiDogumTarihi' : 'sonAdetTarihi'].value;
    onizleme.hidden = !deger;
    if (!deger) {
        return;
    }
    const fark = Math.round((tarihOku(document.body.dataset.bugun) - tarihOku(deger)) / GUN_MS);
    const gecenGun = dogumIle ? 280 + fark : fark;
    onizleme.hidden = gecenGun < 0 || gecenGun > 301;
    onizleme.textContent = m('kurulumOnizleme', Math.floor(gecenGun / 7), gecenGun % 7);
}

form.addEventListener('change', alanlariGoster);
form.addEventListener('input', haftayiGoster);
alanlariGoster();

formBagla(form, async veri => {
    const dogumIle = veri.get('yontem') === 'dogum';
    await api('/gebelik', 'PUT', {
        tahminiDogumTarihi: dogumIle ? veri.get('tahminiDogumTarihi') : null,
        sonAdetTarihi: dogumIle ? null : veri.get('sonAdetTarihi'),
        saglikEkibiTelefonu: veri.get('saglikEkibiTelefonu')
    });
    location.href = '/ana-sayfa';
});
