#!/usr/bin/env bash
# iyzico test anahtarlarını sunucuya kaydeder. Yazdıklarınız ekranda görünmez, GitHub'a gitmez.
# Kullanım: sudo bash iyzico-anahtar.sh
set -euo pipefail
DOSYA="${MOMIQ_AYAR_DOSYASI:-/etc/momiq.env}"

if [ ! -w "$DOSYA" ]; then
    echo "$DOSYA yazılamıyor. Önce kur.sh çalışmış olmalı; bu dosyayı da sudo ile çalıştırın."
    exit 1
fi

oku() {
    local deger
    read -rsp "$1: " deger
    echo >&2
    if [[ ! "$deger" =~ ^sandbox-[A-Za-z0-9_-]+$ ]]; then
        echo "Bu bir test anahtarı değil. Anahtar 'sandbox-' ile başlamalı. Hiçbir şey değiştirilmedi." >&2
        exit 1
    fi
    printf '%s' "$deger"
}

API="$(oku 'API Anahtarı')"
GIZLI="$(oku 'Güvenlik Anahtarı (Secret Key)')"

umask 077
YENI="$(mktemp "$DOSYA.XXXX")"
grep -v '^IYZICO_' "$DOSYA" > "$YENI" || true
printf 'IYZICO_API_ANAHTARI=%s\nIYZICO_GIZLI_ANAHTAR=%s\n' "$API" "$GIZLI" >> "$YENI"
mv "$YENI" "$DOSYA"
systemctl restart momiq
echo "Anahtarlar kaydedildi. Momiq yeniden başlatılıyor."
