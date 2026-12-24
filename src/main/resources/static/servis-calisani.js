// PWA servis çalışanı: yalnızca tasarım dosyalarını saklar.
// Sağlık verisi içeren sayfalar ve /api yanıtları hiçbir zaman cihazda saklanmaz.
const DEPO = 'uygulama-v1';
const DOSYALAR = ['/cevrimdisi.html', '/css/stil.css', '/resimler/simge.svg', '/resimler/simgeler.svg',
    '/yazi-tipleri/figtree-latin-wght-normal.woff2', '/yazi-tipleri/figtree-latin-ext-wght-normal.woff2',
    '/yazi-tipleri/literata-latin-wght-normal.woff2', '/yazi-tipleri/literata-latin-ext-wght-normal.woff2'];

self.addEventListener('install', olay => {
    olay.waitUntil(caches.open(DEPO).then(depo => depo.addAll(DOSYALAR)).then(() => self.skipWaiting()));
});

self.addEventListener('activate', olay => {
    olay.waitUntil(caches.keys()
        .then(adlar => Promise.all(adlar.filter(ad => ad !== DEPO).map(ad => caches.delete(ad))))
        .then(() => self.clients.claim()));
});

self.addEventListener('fetch', olay => {
    const adres = new URL(olay.request.url);
    if (olay.request.mode === 'navigate') {
        // Sayfalar her zaman sunucudan gelir; bağlantı yoksa çevrimdışı ekranı gösterilir.
        olay.respondWith(fetch(olay.request).catch(() => caches.match('/cevrimdisi.html')));
    } else if (DOSYALAR.includes(adres.pathname)) {
        olay.respondWith(fetch(olay.request).catch(() => caches.match(adres.pathname)));
    }
});

// Bildirime dokununca uygulama açılır.
self.addEventListener('notificationclick', olay => {
    olay.notification.close();
    olay.waitUntil(self.clients.openWindow('/ana-sayfa'));
});
