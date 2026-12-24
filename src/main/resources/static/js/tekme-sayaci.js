// Tekme sayacı: oturumu kullanıcı başlatır ve bitirir.
const sayac = document.getElementById('sayac');
const bos = document.getElementById('sayac-bos');
const suruyor = document.getElementById('sayac-suruyor');
let oturumId = null;
let zamanlayici = null;

function goster(oturum, gecenSaniye) {
    sayac.querySelector('.yukleniyor')?.remove();
    bos.hidden = Boolean(oturum);
    suruyor.hidden = !oturum;
    clearInterval(zamanlayici);
    if (!oturum) {
        return;
    }
    oturumId = oturum.id;
    const baslangic = Date.now() - gecenSaniye * 1000;
    const sureyiYaz = () => {
        document.getElementById('sure').textContent = sureYaz((Date.now() - baslangic) / 1000);
    };
    sureyiYaz();
    zamanlayici = setInterval(sureyiYaz, 1000);
    sayilariYaz(oturum);
}

function sayilariYaz(oturum) {
    document.getElementById('toplam').textContent = oturum.kayitlar.length;
    document.getElementById('geri-al').disabled = oturum.kayitlar.length === 0;
    suruyor.querySelectorAll('[data-tur]').forEach(dugme => {
        dugme.querySelector('b').textContent = oturum.kayitlar.filter(kayit => kayit.tur === dugme.dataset.tur).length;
    });
}

/** Bir düğme işlemini çalıştırır, hata olursa kısa mesaj gösterir. */
async function dene(islem) {
    try {
        await islem();
    } catch (hata) {
        mesajGoster(hata.message);
    }
}

document.getElementById('baslat').addEventListener('click', () => dene(async () => {
    const aktif = await api('/tekme-oturumlari', 'POST');
    goster(aktif.oturum, aktif.gecenSaniye);
}));

suruyor.querySelectorAll('[data-tur]').forEach(dugme => {
    dugme.addEventListener('click', () => dene(async () => {
        sayilariYaz(await api(`/tekme-oturumlari/${oturumId}/hareketler`, 'POST', { tur: dugme.dataset.tur }));
    }));
});

document.getElementById('geri-al').addEventListener('click', () => dene(async () => {
    sayilariYaz(await api(`/tekme-oturumlari/${oturumId}/hareketler/son`, 'DELETE'));
}));

document.getElementById('bitir').addEventListener('click', () => dene(async () => {
    await api(`/tekme-oturumlari/${oturumId}/bitir`, 'POST');
    goster(null);
    mesajGoster(m('oturumKaydedildi'), '/tekme-gecmisi');
}));

yukle(sayac, async () => {
    const aktif = await api('/tekme-oturumlari/aktif');
    goster(aktif.oturum, aktif.gecenSaniye);
});
