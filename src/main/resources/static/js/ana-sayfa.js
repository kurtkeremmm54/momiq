// Ana sayfa: bugünün gelişimi, kısayol özetleri ve günlük kayıt.
const bugunKutusu = document.getElementById('bugun-gelisim');

if (bugunKutusu) {
    yukle(bugunKutusu, async () => {
        const icerik = await api('/gelisim/' + document.body.dataset.hafta);
        bugunKutusu.replaceChildren(
            oge('p', { class: 'buyuk' }, icerik.gelisim),
            icerik.benzetme ? oge('p', {}, m('boyBenzetme', sayiYaz(icerik.boyCm), icerik.benzetme)) : '',
            oge('p', {}, oge('small', {}, m('kaynak', icerik.kaynakAdi))));
    });
}

/** Kısayol kartlarındaki son bilgileri doldurur. Bir istek başarısız olursa kart varsayılan metniyle kalır. */
async function ozetleriDoldur() {
    const yaz = (kimlik, metin) => {
        const kutu = document.getElementById(kimlik);
        if (kutu && metin) {
            kutu.textContent = metin;
        }
    };
    api('/kilolar').then(kilolar => {
        const son = kilolar.at(-1);
        yaz('ozet-kilo', son && m('sonKilo', kiloYaz(son.kilo), tarihYaz(son.tarih, { day: 'numeric', month: 'long' })));
    }).catch(() => {});
    api('/randevular').then(randevular => {
        const siradaki = randevular.find(randevu => tarihOku(randevu.tarihSaat) > new Date());
        yaz('ozet-randevu', siradaki && tarihYaz(siradaki.tarihSaat, { day: 'numeric', month: 'long', weekday: 'long' }) + ', ' + saatYaz(siradaki.tarihSaat));
    }).catch(() => {});
    api('/notlar').then(notlar => yaz('ozet-not', notlar.length && m('notSayisi', notlar.length))).catch(() => {});
    if (document.getElementById('ozet-tekme')) {
        api('/tekme-oturumlari').then(([son]) => {
            yaz('ozet-tekme', son && (son.bitis
                ? m('sonOturum', tarihYaz(son.baslangic, { day: 'numeric', month: 'long' }))
                : m('oturumSuruyor')));
        }).catch(() => {});
    }
}
ozetleriDoldur();

// ---- Günlük kayıt ----
const gunlukFormu = document.getElementById('gunluk-formu');
const gunlukSil = document.getElementById('gunluk-sil');

async function gunluguGetir() {
    const kayit = await api('/gunluk/bugun');
    const belirtiler = (kayit.belirtiler ?? '').split(',');
    gunlukFormu.reset();
    if (kayit.ruhHali) {
        gunlukFormu.elements.ruhHali.value = kayit.ruhHali;
    }
    gunlukFormu.querySelectorAll('[name="belirti"]').forEach(kutu => {
        kutu.checked = belirtiler.includes(kutu.value);
    });
    gunlukFormu.elements.aciklama.value = kayit.aciklama ?? '';
    gunlukSil.hidden = !kayit.id;
}
gunluguGetir().catch(hata => mesajGoster(hata.message));

formBagla(gunlukFormu, async veri => {
    await api('/gunluk/bugun', 'PUT', {
        ruhHali: veri.get('ruhHali'),
        belirtiler: veri.getAll('belirti').join(','),
        aciklama: veri.get('aciklama')
    });
    gunlukSil.hidden = false;
    mesajGoster(m('kaydedildi'));
});

gunlukSil.addEventListener('click', () => onaylaVeSil(m('gunlukSilSoru'), '/gunluk/bugun', gunluguGetir));
