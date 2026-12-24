// Kayıtları veya hesabı kalıcı olarak silme.
document.querySelectorAll('form[data-silme]').forEach(form => {
    formBagla(form, async veri => {
        const baslik = form.querySelector('h2').textContent;
        if (await onayla(m('kaliciSilSoru', baslik), m('silOnay'))) {
            await api(form.dataset.silme.replace('/api', ''), 'POST', { sifre: veri.get('sifre') });
            location.href = form.dataset.sonra;
        }
    });
});
