// Haftaya göre değişen özgün bebek çizimi ve 40 taç yapraklı gebelik halkası.
// Görselleri değiştirmek için yalnızca bu dosyayı düzenlemek yeterlidir.

/** Bebeğin çizimini SVG metni olarak döndürür. Orta nokta (0, 0), yarıçap yaklaşık 85 birimdir. */
function bebekSvg(hafta) {
    if (hafta < 4) {
        // İlk günler: hücre kümesi
        return [[0, 0], [15, 5], [-13, 9], [6, -15], [-9, -9], [3, 17]]
            .map(([x, y]) => `<circle class="ten" cx="${x}" cy="${y}" r="10"/>`).join('');
    }
    if (hafta < 9) {
        // Embriyo: kıvrık gövde, kuyruk ve giderek büyüyen tomurcuklar
        const olcek = 0.36 + (hafta - 4) * 0.09;
        const tomurcuk = hafta >= 6 ? '<path class="kol" d="M4 6 L-12 14"/><path class="kol" d="M2 34 L-14 38"/>' : '';
        const goz = hafta >= 6 ? '<circle class="goz" cx="-14" cy="-26" r="4"/>' : '';
        return `<g transform="scale(${olcek})">
            <circle class="kese" cx="-44" cy="30" r="17"/><path class="kordon" d="M-30 24 Q-16 18 -4 20"/>
            <path class="ten" d="M-4 -52 C-34 -52 -38 -14 -16 -8 C-4 -4 -8 8 -8 18 C-8 40 -14 52 -28 54 C-10 66 24 52 28 14 C31 -20 26 -52 -4 -52 Z"/>
            ${tomurcuk}${goz}</g>`;
    }
    // Fetüs: haftalar ilerledikçe büyür, başın gövdeye oranı azalır.
    const ilerleme = (Math.min(hafta, 40) - 9) / 31;
    const olcek = 0.64 + ilerleme * 0.4;
    const bas = 37 - ilerleme * 8;
    const kalinlik = 11 + ilerleme * 8;
    const sac = hafta >= 21 ? `<path class="sac" d="M${-20 - bas * 0.2} ${-36 - bas * 0.93} Q${-20 + bas * 0.9} ${-40 - bas} ${-20 + bas * 0.93} ${-34}"/>` : '';
    const goz = hafta >= 26 && hafta % 2 === 0
        ? '<circle class="goz" cx="-38" cy="-34" r="3"/>'
        : '<path class="cizgi" d="M-43 -34 q5 4 10 0"/>';
    // Son haftalarda bebek çoğunlukla baş aşağı durur.
    const yon = hafta >= 36 ? 'rotate(160)' : '';
    return `<g transform="${yon} scale(${olcek})">
        <path class="kordon" d="M-6 26 C-34 34 -52 20 -66 34 S-60 66 -78 62"/>
        <path class="ten" d="M-10 -22 C24 -34 54 -6 50 30 C47 58 18 68 -2 56 C-16 47 -14 18 -10 -22 Z"/>
        <path class="uzuv" stroke-width="${kalinlik}" d="M24 48 L-22 26 L-32 58 L-44 58"/>
        <circle class="ten" cx="-20" cy="-36" r="${bas}"/>${sac}
        <path class="cizgi" d="M-8 -36 q7 -7 9 1 q0 6 -6 7"/>${goz}
        <path class="cizgi" d="M-45 -20 q5 5 10 1"/><circle class="yanak" cx="-36" cy="-25" r="5"/>
        <path class="uzuv" stroke-width="${kalinlik * 0.75}" d="M8 -4 L-14 12 L-36 0"/></g>`;
}

/** Her yaprak bir haftadır: geçen haftalar dolu, içinde bulunulan hafta vurgulu çizilir. */
function halkaCiz(kutu, hafta) {
    const yapraklar = Array.from({ length: 40 }, (_, i) => {
        const sira = i + 1;
        const donem = sira < 14 ? 'bir' : sira < 28 ? 'iki' : 'uc';
        const durum = sira < hafta ? 'gecen' : sira === Math.min(hafta, 40) ? 'simdi' : 'gelecek';
        return `<path class="yaprak ${donem} ${durum}" transform="rotate(${i * 9})" d="M0 -106 C9 -114 9 -132 0 -140 C-9 -132 -9 -114 0 -106Z"/>`;
    }).join('');
    kutu.innerHTML = `<svg viewBox="-146 -146 292 292" aria-hidden="true">${yapraklar}
        <circle class="rahim" r="98"/><g class="bebek-cizimi">${bebekSvg(hafta)}</g></svg>`;
}

document.querySelectorAll('[data-cizim-hafta]').forEach(kutu => halkaCiz(kutu, Number(kutu.dataset.cizimHafta)));
