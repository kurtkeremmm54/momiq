// Yeni hesap formu.
formBagla(document.getElementById('kayit-formu'), async veri => {
    await api('/hesap/kayit', 'POST', {
        ad: veri.get('ad'), eposta: veri.get('eposta'), sifre: veri.get('sifre')
    });
    location.href = '/kurulum';
});
