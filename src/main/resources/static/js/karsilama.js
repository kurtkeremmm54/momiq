// Karşılama ekranı: demo modunu başlatır.
const demoDugmesi = document.getElementById('demo');

demoDugmesi.addEventListener('click', async () => {
    demoDugmesi.disabled = true;
    try {
        await api('/hesap/demo', 'POST');
        location.href = '/ana-sayfa';
    } catch (hata) {
        const kutu = document.getElementById('hata');
        kutu.textContent = hata.message;
        kutu.hidden = false;
        demoDugmesi.disabled = false;
    }
});
