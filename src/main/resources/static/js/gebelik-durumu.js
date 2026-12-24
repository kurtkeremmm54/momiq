// Gebelik durumunu değiştirme.
formBagla(document.getElementById('durum-formu'), async veri => {
    await api('/gebelik/durum', 'PUT', { durum: veri.get('durum') });
    location.href = '/ana-sayfa';
});
