// Geçmiş oturumlar ve günün saatlerine göre dağılım. Sayılar yorumlanmaz, yalnızca gösterilir.
const liste = document.getElementById('oturumlar');
const DILIMLER = ['gece', 'sabah', 'ogleden', 'aksam']; // 00-06, 06-12, 12-18, 18-24

function dagilimiCiz(oturumlar) {
    const sayilar = [0, 0, 0, 0];
    oturumlar.flatMap(oturum => oturum.kayitlar).forEach(kayit => {
        sayilar[Math.floor(tarihOku(kayit.zaman).getHours() / 6)]++;
    });
    const enCok = Math.max(...sayilar);
    document.getElementById('dagilim-karti').hidden = enCok === 0;
    document.getElementById('dagilim').replaceChildren(oge('div', { class: 'sutunlar' }, ...sayilar.map((sayi, i) => {
        const sutun = oge('i');
        sutun.style.height = (enCok ? sayi / enCok * 100 : 0) + '%';
        return oge('div', {}, oge('b', {}, String(sayi)), oge('div', {}, sutun), oge('span', {}, m(DILIMLER[i])));
    })));
}

function turSayilari(oturum) {
    return ['TEKME', 'KIPIRTI', 'DONME']
        .map(tur => [tur, oturum.kayitlar.filter(kayit => kayit.tur === tur).length])
        .filter(([, sayi]) => sayi > 0)
        .map(([tur, sayi]) => m('hareket' + tur) + ' ' + sayi)
        .join(' · ');
}

function oturumSatiri(oturum) {
    const tarih = tarihYaz(oturum.baslangic, { day: 'numeric', month: 'long', weekday: 'long' });
    const sure = oturum.bitis ? sureYaz((tarihOku(oturum.bitis) - tarihOku(oturum.baslangic)) / 1000) : m('oturumSuruyor');
    return oge('li', { class: 'kart satir' },
        oge('div', {}, oge('strong', {}, tarih), oge('p', {}, m('oturumBilgisi', saatYaz(oturum.baslangic), sure, oturum.kayitlar.length)),
            oturum.kayitlar.length ? oge('small', {}, turSayilari(oturum)) : null),
        satirDugmeleri(tarih, null, () => onaylaVeSil(m('oturumSilSoru'), '/tekme-oturumlari/' + oturum.id, listele)));
}

async function listele() {
    const oturumlar = await api('/tekme-oturumlari');
    dagilimiCiz(oturumlar);
    liste.replaceChildren(oturumlar.length
        ? oge('ul', { class: 'liste' }, ...oturumlar.map(oturumSatiri))
        : bosDurum(m('oturumYok'), m('oturumYokMetin')));
}

yukle(liste, listele);
