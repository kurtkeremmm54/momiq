// Dil, birim ve görünüm tercihleri.
formBagla(document.getElementById('ayar-formu'), async veri => {
    await api('/hesap/tercihler', 'PUT', {
        dil: veri.get('dil'), kiloBirimi: veri.get('kiloBirimi'),
        sadeGorunum: veri.has('sadeGorunum'), animasyonKapali: veri.has('animasyonKapali'), buyukYazi: veri.has('buyukYazi')
    });
    location.reload();
});
